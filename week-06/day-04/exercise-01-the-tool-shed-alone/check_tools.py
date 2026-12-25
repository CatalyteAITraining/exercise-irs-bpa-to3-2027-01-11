"""Supplied, for check.py. You don't need to read it."""
import json, os, re, secrets, shutil, signal, socket, subprocess, sys, tempfile, time, urllib.error, urllib.request
from pathlib import Path

HERE = Path(__file__).resolve().parent
OUT = shutil.ignore_patterns("target", "release", "work", ".git", "__pycache__", "local.properties")
left, closing = [], []


def look(line, good):
    """Adds a line to what is left, unless the test holds. Gives back whether it held."""
    if not good and line not in left: left.append(line)
    return bool(good)


def finish(check, done):
    """Runs the check, tidies up, and prints what is left."""
    try: check()
    except Stop as e: look(str(e), False)
    except Exception as e:
        if os.environ.get("CHECK_DEBUG"): raise
        look(f"the check itself stopped: {e!r}"[:300], False)
    finally:
        for close in reversed(closing): close()
    if left: print(f"Not yet: {len(left)} left.", *("- " + l for l in left), sep="\n")
    else: print("Done: " + done)
    sys.exit(1 if left else 0)


class Stop(Exception):
    """Nothing more can be checked."""


def run(cmd, cwd=HERE, env=None, timeout=300):
    """(exit code, everything it printed)"""
    try: p = subprocess.Popen([str(c) for c in cmd], cwd=cwd, env=env, stdin=subprocess.DEVNULL, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True, errors="replace", start_new_session=True)
    except FileNotFoundError: return 127, f"{cmd[0]} is not installed"
    try: said = p.communicate(timeout=timeout)[0]; return p.returncode, said
    except subprocess.TimeoutExpired: os.killpg(p.pid, signal.SIGKILL); p.communicate(); return 124, "it took too long"


# ---- Files and forms

def read(name):
    path = HERE / name
    return path.read_text(errors="replace").replace("\r\n", "\n") if path.is_file() else ""


def words(text): return len(re.findall(r"\w+", text))


# ---- A database of the check's own, on the class's server

def settings():
    """The settings of local.properties. The environment wins, as it does for the service."""
    found = dict(l.split("=", 1) for l in read("local.properties").split("\n") if "=" in l and not l.startswith("#"))
    if not found: raise Stop("there is no local.properties in this folder: make it from local.properties.example")
    return {k: os.environ.get(k) or v.strip() for k, v in found.items()}


class Database:
    def __init__(self, ending=""):
        self.set = settings()
        m = re.match(r"jdbc:postgresql://([^:/]+)(?::(\d+))?/", self.set.get("TOOLSHED_DB_URL", ""))
        if not m: raise Stop("TOOLSHED_DB_URL in local.properties is not an address like jdbc:postgresql://localhost:5432/toolshed")
        self.host, self.port = m[1], m[2] or "5432"
        self.name = f"toolshed_check_{secrets.token_hex(4)}{ending}"
        self.url = f"jdbc:postgresql://{self.host}:{self.port}/{self.name}"
        code, said = self.sql(f"CREATE DATABASE {self.name}")
        if code: raise Stop("the check could not make a database of its own: " + (said.strip().split("\n")[0] or "psql said nothing"))
        closing.append(lambda: self.sql(f"DROP DATABASE IF EXISTS {self.name} WITH (FORCE)"))

    def sql(self, text, db="postgres"):
        word = self.set.get("TOOLSHED_DB_PASSWORD")
        return run(["psql", "-h", self.host, "-p", self.port, "-U", self.set.get("TOOLSHED_DB_USER", "postgres"), "-d", db, "-X", "-q", "-A", "-t", "-c", text],
                   env={**os.environ, **({"PGPASSWORD": word} if word else {})}, timeout=30)


def clean(**more):
    """An environment without the tool shed's settings, so that only those of the check count. Each Java program of the check gets 512 MB at most."""
    java = f"-Xmx512m -Djava.io.tmpdir={tempfile.gettempdir()} {os.environ.get('JAVA_TOOL_OPTIONS', '')}".strip()
    return {**{k: v for k, v in os.environ.items() if not re.match(r"TOOLSHED_|SPRING_|SERVER_|LOGGING_|MANAGEMENT_", k)}, "JAVA_TOOL_OPTIONS": java, **more}


def folder():
    path = Path(tempfile.mkdtemp(prefix="check-")); closing.append(lambda: shutil.rmtree(path, ignore_errors=True)); return path


def copy_to(place):
    shutil.copytree(HERE, place, ignore=OUT); return place


# ---- The running service

def free_port():
    with socket.socket() as s: s.bind(("127.0.0.1", 0)); return s.getsockname()[1]


def jar_of(project):
    code, said = run(["sh", "./mvnw", "-q", "-B", "-DskipTests", "package"], project, clean())
    jars = sorted((project / "target").glob("*.jar"))
    if code or not jars: raise Stop("the service can't be built. ./mvnw -DskipTests package says why: " + next((l for l in said.split("\n") if "ERROR" in l), said[-200:])[:220])
    return jars[0]


class Service:
    def __init__(self, jar, database, env=None, wait=60):
        self.port, self.log = free_port(), folder() / "service.log"
        env = dict(clean(**(env or {})), TOOLSHED_DB_URL=database.url, TOOLSHED_DB_USER=database.set.get("TOOLSHED_DB_USER", ""),
                    TOOLSHED_DB_PASSWORD=database.set.get("TOOLSHED_DB_PASSWORD", ""))
        self.p = subprocess.Popen(["java", "-jar", str(jar), f"--server.port={self.port}"], cwd=self.log.parent, env=env,
                                  stdout=open(self.log, "w"), stderr=subprocess.STDOUT, start_new_session=True)
        closing.append(self.stop)
        end = time.time() + wait
        while self.call("/actuator/health/liveness")[0] == 0:
            if self.p.poll() is not None or time.time() > end:
                told = [l for l in self.lines() if re.search(r"Description:|Caused by|does not exist|ERROR|Exception", l)] or self.lines()[-1:] or [""]
                raise Stop("the service does not start: " + told[-1].strip()[:220])
            time.sleep(0.3)

    def lines(self): return self.log.read_text(errors="replace").splitlines()

    def call(self, path, body=None, head=None):
        """(status, answer, seconds). Status 0 when nothing answers."""
        began = time.time()
        req = urllib.request.Request(f"http://127.0.0.1:{self.port}{path}", json.dumps(body).encode() if body else None, {"Content-Type": "application/json", **(head or {})})
        try:
            with urllib.request.urlopen(req, timeout=40) as a: status, text = a.status, a.read().decode()
        except urllib.error.HTTPError as e: status, text = e.code, e.read().decode(errors="replace")
        except OSError as e: status, text = 0, str(e)
        return status, text, time.time() - began

    def stop(self):
        try: os.killpg(self.p.pid, signal.SIGTERM); self.p.wait(20)
        except (ProcessLookupError, subprocess.TimeoutExpired): pass


def stop_services():
    """Stops the services that run so far."""
    for close in [c for c in closing if isinstance(getattr(c, "__self__", None), Service)]: closing.remove(close); close()


# ---- The files for the platform

def rendered(root, name):
    """{(kind, name): object} of one environment."""
    sys.path.insert(0, str(HERE / "tools"))
    import miniyaml
    tool = next((t for t in (["kustomize", "build"], ["oc", "kustomize"], ["kubectl", "kustomize"]) if shutil.which(t[0])), None)
    if not tool: raise Stop("none of kustomize, oc and kubectl is installed on this machine: tell your trainer")
    code, said = run([*tool, Path(root) / "deploy/overlays" / name])
    if code: raise Stop(f"./render {name} stops: " + (said.strip().split("\n")[-1] or "it says nothing")[-260:].replace(str(root) + "/", ""))
    return {(d["kind"], d["metadata"]["name"]): d for d in miniyaml.load_all(said) if isinstance(d, dict)}
