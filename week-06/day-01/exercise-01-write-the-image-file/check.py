#!/usr/bin/env python3
"""Reads your Containerfile and build-log.md, and says what is left. It builds nothing and changes nothing:  python3 check.py"""
import fnmatch, posixpath, re, sys
from check_tools import HERE, answer, finish, look, read, rows, words

sys.path.insert(0, str(HERE / "tools"))
import containerfile

RED_HAT = ("registry.access.redhat.com/", "registry.redhat.io/")
HOME = "/home/default"


def folder_and_user(stage, line):
    """Where a stage works, and as whom, when it reaches this line. Red Hat's two Java images start as user 185 in /home/default."""
    user, folder, given = "185", HOME, set()
    for at, word, rest in stage["steps"]:
        if at >= line: break
        if word == "USER": user = rest.split()[0].split(":")[0]
        if word == "WORKDIR": folder = posixpath.normpath(posixpath.join(folder, rest.split()[0]))
        if word == "RUN" and re.search(r"\b(chown|chmod|install)\b", rest) and user in ("0", "root"): given.add(rest)
    return folder, user, user in ("0", "root") or folder in (HOME, "/tmp") or any(folder in g or re.search(r"\s\.(\s|$)", g) for g in given)


def sources(stage, line, folder, command):
    """What is wrong with the project files that a stage has when it reaches this line, or None. It looks for pom.xml and src, and for mvnw and .mvn when Maven is started with them."""
    need = ["pom.xml", "src"] + (["mvnw", ".mvn"] if "mvnw" in command else [])
    got = set()
    for c in stage["copies"]:
        if c["line"] >= line or c["from"] is not None: continue
        to = posixpath.normpath(posixpath.join(folder_and_user(stage, c["line"])[0], c["to"]))
        for what in c["what"]:
            path = posixpath.normpath(what.lstrip("/") or ".")
            found = [HERE] if path == "." else sorted(HERE.glob(path))
            if not found: return f"Containerfile, line {c['line']}: this build would stop. Your project folder has no {what}"
            if path == "." and to == folder: got |= set(need)
            for f in found:
                name = f.relative_to(HERE).as_posix()
                if to == posixpath.join(folder, name) or (f.is_file() and to == posixpath.dirname(posixpath.join(folder, name))): got.add(name)
                if f == HERE / "src" and to == folder: return f"Containerfile, line {c['line']}: COPY takes what is in src, and not the folder itself. Name the folder at the end too: COPY src src"
    if "src/main" in got: got.add("src")
    missing = [n for n in need if n not in got]
    return f"Containerfile, line {line}: Maven runs in {folder}, and this is not there yet: {', '.join(missing)}" if missing else None


def image():
    try: stages = containerfile.stages(read("Containerfile"))
    except containerfile.Unreadable as e:
        return look(f"Containerfile: {e}" if read("Containerfile") else "there is no file named Containerfile in this folder, or it is empty", False)
    last, earlier = stages[-1], stages[:-1]
    names = {s["name"] for s in earlier if s["name"]} | {str(i) for i in range(len(earlier))}
    taken = [c for c in last["copies"] if c["from"] in names]
    if not look("Containerfile: one stage must build the jar, and a second one must run it and take the jar from the first", earlier and taken): return
    look("Containerfile: every stage must start from one of the two Red Hat images", all(s["image"].startswith(RED_HAT) or s["image"] in names for s in stages))
    base = last["image"].split("@")[0].rsplit("/", 1)[-1].split(":")[0]
    look("Containerfile: the image that runs still holds Maven and the compiler", not re.fullmatch(r"openjdk-\d+", base) and last["image"] not in names)
    look("Containerfile: the image that runs takes files from your project folder. It needs only the jar", not [c for c in last["copies"] if c["from"] is None])
    user = (last["user"] or "").split(":")[0]
    look("Containerfile: the last USER line of the image that runs must be a number, and not 0", user.isdigit() and int(user) > 0)

    made = [(s, l, r) for s in earlier for l, w, r in s["steps"] if w == "RUN" and re.search(r"\b(mvn|mvnw)\b", r)]
    if not look("Containerfile: no stage before the last one runs Maven", made): return
    stage, line, command = made[-1]
    folder, user, writes = folder_and_user(stage, line)
    look(f"Containerfile, line {line}: Maven would run the tests here, and a build has no database for them", re.search(r"-D(skipTests|maven\.test\.skip)", command))
    look(f"Containerfile, line {line}: this build would stop. Maven runs in {folder}: who may write there?", writes)
    if stage["image"] not in names and not re.search(r"\bcd\s|\s(-f|--file)\b", command): look((wrong := sources(stage, line, folder, command)) or "", not wrong)
    jar, wanted = posixpath.join(folder, "target/case-desk-2.4.0.jar"), [w if w.startswith("/") else "/" + w for c in taken for w in c["what"]]
    look(f"Containerfile: the last stage looks for the jar at {', '.join(wanted)}, and Maven does not put it there", any(fnmatch.fnmatch(jar, w) or fnmatch.fnmatch(posixpath.dirname(jar), w.rstrip("/")) for w in wanted))
    ports = [p.split("/")[0] for _, w, r in last["steps"] if w == "EXPOSE" for p in r.split()]
    look("Containerfile: the last stage must say with EXPOSE that the service listens on 8080", "8080" in ports)
    places = [c["to"] for c in taken]
    if last["start"]:
        start = " ".join(last["start"][1]).split()
        look(f"Containerfile: {last['start'][0]} must start Java with your jar", "-jar" in start and any(posixpath.basename(w) == "java" for w in start))
        named, there, at = [w for w in start if w.endswith(".jar")], [], folder_and_user(last, 10**6)[0]
        for c in taken:
            to = posixpath.join(folder_and_user(last, c["line"])[0], c["to"])
            there.append(to if to.endswith(".jar") else posixpath.join(to, posixpath.basename(jar)))
        if named: look(f"Containerfile: it starts {named[0]}, and the jar was copied to another place", any(fnmatch.fnmatch(t, posixpath.join(at, named[0])) for t in there))
    else:
        look("Containerfile: nothing says what the image starts. Name a command, or put the jar where the image looks for one", any(p.rstrip("/") == "/deployments" or p.startswith("/deployments/") for p in places))
    return stages


def step_of(log, number):
    """The text of the build step that a line of the log belongs to."""
    if not 1 <= number <= len(log): return ""
    return next((m[1] for l in reversed(log[:number]) if (m := re.match(r"step \d+/\d+\s?:\s*(.*)", l, re.I))), "")


def number(cell):
    m = re.search(r"\d+", cell); return int(m[0]) if m else 0


def logs(stages):
    form, first, second = read("build-log.md"), read("build-logs/build-1.txt").split("\n"), read("build-logs/build-2.txt").split("\n")
    table = rows(form, "build-1.txt")
    kinds = [("FROM", lambda l: stages and l == stages[0]["line"]),
             ("RUN", lambda l: stages and any(l == at and w == "RUN" and "mvn" in r for s in stages[:-1] for at, w, r in s["steps"])),
             ("COPY", lambda l: stages and any(l == c["line"] and c["from"] is not None for c in stages[-1]["copies"]))]
    start = next((n for n, l in enumerate(first, 1) if re.match(r"step \d+/\d+\s?:\s*FROM", l, re.I)), 0)
    texts = [lambda t: t and t == step_of(first, start), lambda t: "mvn" in t, lambda t: t.startswith("COPY") and "--from" in t]
    if look("build-log.md: the table about build-1.txt has lost a row", len(table) >= 3):
        for row, right, (_, mine) in zip(table, texts, kinds):
            if not look(f"build-log.md, \"{row[0]}\": both cells need the number of a line", len(row) >= 3 and number(row[1]) and number(row[2])): continue
            look(f"build-log.md, \"{row[0]}\": line {number(row[1])} of build-1.txt belongs to another step", right(step_of(first, number(row[1]))))
            if stages: look(f"build-log.md, \"{row[0]}\": line {number(row[2])} of your Containerfile asks for something else", mine(number(row[2])))
    at = number(answer(form, "The line of build-2.txt that says why it stopped"))
    look("build-log.md: name the one line of build-2.txt that says why the build stopped, with the file or the folder", 1 <= at <= len(second) and re.match(r"\[ERROR\].*:\s*/\S+", second[at - 1]))
    for line in ("What the build could not do", "Why it could not do that", "One way to mend it", "Another way to mend it"):
        look(f"build-log.md: \"{line}\" needs a sentence", words(answer(form, line)) >= 4)


finish(lambda: logs(image()), "your Containerfile follows the rules, and both logs are read. Your trainer reads your sentences.")
