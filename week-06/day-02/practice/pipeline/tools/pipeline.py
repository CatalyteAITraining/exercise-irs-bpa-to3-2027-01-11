#!/usr/bin/env python3
"""Runs a GitHub Actions pipeline file on this machine. Supplied; you don't change it.

    ./pipeline              run .github/workflows/release.yml
    ./pipeline --list       show its jobs, and which jobs each one needs
    ./pipeline FILE         run another pipeline file

It follows GitHub's rules for the parts it knows:
  - a job runs when every job it `needs` has passed; otherwise it is skipped
  - jobs with no `needs` don't wait for each other
  - a step fails when its command ends with a code that is not 0; the job's later steps are skipped, and the job fails
  - `continue-on-error: true` on a step hides that step's failure from the job
  - `if: always()` makes a step or a job run whatever happened before it
  - a job with `if: failure()` runs only when a job that it needs, directly or through other jobs, has failed
  - every job names its machine with `runs-on:`
What differs here: jobs run one after another, in this folder, with this machine's programs. On GitHub each job
gets a new machine and a fresh copy of the repository. Steps that say `uses:` are actions from GitHub; they are
not run here. A part of the file that this program does not know stops it with exit code 2, before any job runs.
Exit code: 0 the run passed, 1 the run failed, 2 the file could not be read or run here.
"""
import json, os, re, subprocess, sys, tempfile, time
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import miniyaml  # noqa: E402

TOP = {"name", "run-name", "on", "env", "defaults", "jobs", "permissions", "concurrency"}
JOB = {"name", "runs-on", "needs", "if", "env", "steps", "services", "timeout-minutes", "permissions", "defaults", "environment", "continue-on-error"}
STEP = {"name", "id", "uses", "with", "run", "env", "shell", "working-directory", "if", "continue-on-error", "timeout-minutes"}
USES = {
    "actions/checkout": "your files are already in this folder",
    "actions/setup-java": "this machine's own Java is used",
    "actions/upload-artifact": "nothing is uploaded from this machine",
}


class NotHere(Exception):
    """The file is wrong, or asks for something this program does not do."""


def condition(text, where):
    """always, success or failure, from the text after `if:`."""
    if text is None:
        return "success"
    t = str(text).strip()
    m = re.fullmatch(r"\$\{\{(.*)\}\}", t, re.S)
    t = re.sub(r"\s+", "", m[1] if m else t)
    known = {"always()": "always", "success()": "success", "failure()": "failure", "!cancelled()": "always"}
    if t in known:
        return known[t]
    raise NotHere(f"{where}: `if: {text}` is not worked out on this machine. It knows always(), success() and failure()")


def flag(value, where):
    if value is None or value is False:
        return False
    if value is True:
        return True
    raise NotHere(f"{where}: continue-on-error must be true or false")


def read(path):
    try:
        doc = miniyaml.load(Path(path).read_text())
    except FileNotFoundError:
        raise NotHere(f"There is no file {path}")
    except miniyaml.YamlError as e:
        raise NotHere(f"{path} is not read as YAML: {e}")
    if not isinstance(doc, dict) or not isinstance(doc.get("jobs"), dict) or not doc["jobs"]:
        raise NotHere(f"{path}: a pipeline file needs `jobs:` with at least one job under it")
    for key in doc:
        if key not in TOP:
            raise NotHere(f"{path}: the key `{key}` at the left edge is not known here")
    jobs = {}
    for job_id, job in doc["jobs"].items():
        where = f"job `{job_id}`"
        if not isinstance(job, dict):
            raise NotHere(f"{where}: nothing is written under it")
        for key in job:
            if key not in JOB:
                raise NotHere(f"{where}: the key `{key}` is not known here" + (". Is it indented too little? Steps belong under `steps:`" if key in STEP else ""))
        if flag(job.get("continue-on-error"), where):
            raise NotHere(f"{where}: `continue-on-error: true` on a whole job is not run here. GitHub's reference does not say what the jobs that need it do")
        if not job.get("runs-on"):
            raise NotHere(f"{where}: it has no `runs-on:`. GitHub does not accept a job that does not name its machine, for example runs-on: ubuntu-latest")
        needs = job.get("needs") or []
        needs = [needs] if isinstance(needs, str) else needs
        if not isinstance(needs, list) or not all(isinstance(n, str) for n in needs):
            raise NotHere(f"{where}: `needs` takes one job name, or a list of them: needs: [a, b]")
        steps = job.get("steps")
        if not isinstance(steps, list) or not steps:
            raise NotHere(f"{where}: it has no `steps:`")
        read_steps = []
        for number, step in enumerate(steps, 1):
            at = f"{where}, step {number}"
            if not isinstance(step, dict):
                raise NotHere(f"{at}: a step starts with `- name:`, `- run:` or `- uses:`")
            for key in step:
                if key not in STEP:
                    raise NotHere(f"{at}: the key `{key}` is not known here")
            if ("run" in step) == ("uses" in step):
                raise NotHere(f"{at}: a step has `run:` or `uses:`, one of the two")
            if "run" in step and not isinstance(step["run"], str):
                raise NotHere(f"{at}: `run:` must be followed by a command")
            if step.get("shell") not in (None, "bash", "sh"):
                raise NotHere(f"{at}: shell `{step['shell']}` is not run here")
            read_steps.append({**step, "_if": condition(step.get("if"), at), "_soft": flag(step.get("continue-on-error"), at)})
        jobs[job_id] = {"needs": needs, "if": condition(job.get("if"), where), "steps": read_steps, "env": job.get("env") or {},
                        "services": list(job.get("services") or {}), "dir": ((job.get("defaults") or {}).get("run") or {}).get("working-directory")}
    for job_id, job in jobs.items():
        for n in job["needs"]:
            if n not in jobs:
                raise NotHere(f"job `{job_id}` needs `{n}`, and the file has no job of that name. The jobs are: {', '.join(jobs)}")
    order, left = [], list(jobs)
    while left:
        ready = [j for j in left if all(n in order for n in jobs[j]["needs"])]
        if not ready:
            raise NotHere(f"these jobs need each other in a circle: {', '.join(left)}")
        order.append(ready[0]); left.remove(ready[0])
    defaults = ((doc.get("defaults") or {}).get("run") or {})
    return {"name": doc.get("name") or Path(path).name, "jobs": jobs, "order": order, "env": doc.get("env") or {}, "dir": defaults.get("working-directory")}


def git(*args):
    p = subprocess.run(["git", *args], capture_output=True, text=True)
    return p.stdout.strip() if p.returncode == 0 else ""


def fill(text, env, where):
    """Puts the values in for ${{ ... }}."""
    known = {"github.sha": git("rev-parse", "HEAD"), "github.ref_name": git("branch", "--show-current"), "github.workspace": os.getcwd()}

    def one(m):
        name = m[1].strip()
        if name in known:
            return known[name]
        if name.startswith("env.") and name[4:] in env:
            return str(env[name[4:]])
        raise NotHere(f"{where}: ${{{{ {name} }}}} has no value on this machine. It knows github.sha, github.ref_name, github.workspace and env.NAME")
    return re.sub(r"\$\{\{(.*?)\}\}", one, str(text))


def run_step(step, env, folder, where):
    """The exit code of one `run:` step. Its output goes to the screen as it comes."""
    shell = step.get("shell")
    with tempfile.NamedTemporaryFile("w", suffix=".sh", delete=False) as f:
        f.write(fill(step["run"], env, where))
    command = {None: ["bash", "-e", f.name], "bash": ["bash", "--noprofile", "--norc", "-eo", "pipefail", f.name], "sh": ["sh", "-e", f.name]}[shell]
    try:
        p = subprocess.Popen(command, cwd=folder, env=env, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True, errors="replace")
        for line in p.stdout:
            print("      | " + line.rstrip("\n"), flush=True)
        return p.wait()
    finally:
        os.unlink(f.name)


def before(jobs, job_id):
    """Every job that this one needs, directly or through other jobs."""
    found, todo = [], list(jobs[job_id]["needs"])
    while todo:
        n = todo.pop()
        if n not in found:
            found.append(n); todo += jobs[n]["needs"]
    return found


def run(flow, summary_file=None):
    base = {**os.environ, "CI": "true", "GITHUB_WORKSPACE": os.getcwd(), "GITHUB_SHA": git("rev-parse", "HEAD"), "GITHUB_REF_NAME": git("branch", "--show-current")}
    results, why = {}, {}
    print(f"Pipeline `{flow['name']}`, run on this machine. Jobs: {', '.join(flow['order'])}\n", flush=True)
    for job_id in flow["order"]:
        job = flow["jobs"][job_id]
        bad = [n for n in job["needs"] if results[n] != "passed"]
        if job["if"] == "success" and bad:
            results[job_id], why[job_id] = "skipped", f"it needs {bad[0]}, and {bad[0]} {'failed' if results[bad[0]] == 'failed' else 'was skipped'}"
            print(f"JOB {job_id}: SKIPPED, because {why[job_id]}\n", flush=True)
            continue
        if job["if"] == "failure" and not any(results[a] == "failed" for a in before(flow["jobs"], job_id)):
            results[job_id], why[job_id] = "skipped", "it runs only when a job that it needs has failed"
            print(f"JOB {job_id}: SKIPPED, because {why[job_id]}\n", flush=True)
            continue
        waits = f", after {' and '.join(job['needs'])}" if job["needs"] else ", waiting for no other job"
        print(f"JOB {job_id}{waits}", flush=True)
        if any("run" in s for s in job["steps"]) and not any(str(s.get("uses", "")).startswith("actions/checkout") for s in job["steps"]):
            print("  note: this job has no actions/checkout step. On GitHub it would start in an empty folder, without your files", flush=True)
        for service in job["services"]:
            print(f"  service {service}: not started here. On GitHub it runs beside the job; here the job uses this machine's own", flush=True)
        env = {**base, **{k: str(v) for k, v in flow["env"].items()}, **{k: str(v) for k, v in job["env"].items()}}
        failed, started = None, time.time()
        for number, step in enumerate(job["steps"], 1):
            title = step.get("name") or step.get("uses") or str(step["run"]).strip().split("\n")[0]
            where = f"job `{job_id}`, step {number}"
            if (step["_if"] == "success" and failed) or (step["_if"] == "failure" and not failed):
                print(f"  step {number}  {title}: skipped", flush=True)
                continue
            if "uses" in step:
                note = USES.get(str(step["uses"]).split("@")[0], "an action from GitHub, not run on this machine")
                print(f"  step {number}  uses {step['uses']}: not run here ({note})", flush=True)
                continue
            print(f"  step {number}  {title}", flush=True)
            step_env = {**env, **{k: fill(v, env, where) for k, v in (step.get("env") or {}).items()}}
            folder = step.get("working-directory") or job["dir"] or flow["dir"] or "."
            code = run_step(step, step_env, folder, where)
            if code == 0:
                continue
            if step["_soft"]:
                print(f"      ended with code {code}. continue-on-error is true, so the job goes on as if it had passed", flush=True)
                continue
            print(f"      ended with code {code}: this step FAILED", flush=True)
            failed = failed or f"step {number}, \"{title}\", ended with code {code}"
        results[job_id] = "failed" if failed else "passed"
        why[job_id] = failed or ""
        print(f"JOB {job_id}: {results[job_id].upper()} ({time.time() - started:.0f} s)\n", flush=True)
    ok = "failed" not in results.values()
    print("RESULT")
    width = max(len(j) for j in results)
    for job_id in flow["order"]:
        print(f"  {job_id:{width}}  {results[job_id]:8}" + (f" {why[job_id]}" if why[job_id] else ""))
    print("The run PASSED." if ok else "The run FAILED.")
    if summary_file:
        Path(summary_file).write_text(json.dumps({"passed": ok, "jobs": results, "why": why}))
    return 0 if ok else 1


def main(args):
    summary = None
    if "--summary" in args:
        i = args.index("--summary"); summary = args[i + 1]; del args[i: i + 2]
    listing = "--list" in args
    files = [a for a in args if not a.startswith("--")]
    path = files[0] if files else ".github/workflows/release.yml"
    try:
        flow = read(path)
        if listing:
            for job_id in flow["order"]:
                needs = flow["jobs"][job_id]["needs"]
                print(f"{job_id}: " + (f"needs {', '.join(needs)}" if needs else "needs no other job"))
            return 0
        return run(flow, summary)
    except NotHere as e:
        print(f"NOT RUN: {e}", file=sys.stderr)
        return 2


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
