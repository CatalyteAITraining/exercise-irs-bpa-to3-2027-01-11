#!/usr/bin/env python3
"""Tries this morning's work on copies, and says what is left:  python3 check.py a   (or b, or c; with no letter, all three parts)
For part C it looks at the form only: the trainer judges the cause.
Your files, your databases and your running services stay as they are. Parts a and b need psql, gitleaks, kustomize (or oc) and local.properties."""
import datetime, json, re, secrets, shutil, string, sys
from check_tools import HERE, Database, Service, Stop, clean, copy_to, finish, folder, jar_of, look, read, rendered, run, stop_services, words

FLOW, SETTINGS = ".github/workflows/release.yml", "ci/pipeline.properties"
FAILING = """package toolshed;

import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.Test;

class PutInByTheCheckTests {

    @Test
    void fails() {
        fail("put in by the check");
    }
}
"""
def flat(text): return " ".join(text.replace("`", " ").split())


# ---- Part A

def pipeline(place, plant):
    """(exit code, whether a jar was released, output) of the pipeline on a copy, with one thing planted in it."""
    work, db, tests = copy_to(place), Database(), Database("_test")
    if plant == "test": (work / "src/test/java/toolshed/PutInByTheCheckTests.java").write_text(FAILING)
    if plant == "key":   # made up at this moment. It opens nothing
        key = "ghp_" + "".join(secrets.choice(string.ascii_letters + string.digits) for _ in range(36))
        (work / "src/main/resources/shed-notes.properties").write_text(f"shed.reports.token={key}\n")
    ours = {"TOOLSHED_DB_URL": db.url, "TOOLSHED_TEST_DB_URL": tests.url, "TOOLSHED_DB_USER": db.set.get("TOOLSHED_DB_USER", ""), "TOOLSHED_DB_PASSWORD": db.set.get("TOOLSHED_DB_PASSWORD", "")}
    (work / "local.properties").write_text("".join(f"{k}={v}\n" for k, v in ours.items()))
    who = ["git", "-c", "user.name=check", "-c", "user.email=check@example.com"]
    for cmd in (["init", "-q"], ["add", "-A"], ["commit", "-q", "-m", "a copy for the check"]): run([*who, *cmd], work, clean())
    code, said = run([sys.executable, "tools/pipeline.py"], work, clean())
    return code, any((work / "release").glob("*.jar")), said


def said_why(said):
    if "it took too long" in said: return "the pipeline did not end in five minutes. Close other programs, and run the check again"
    return next((l.strip(" |") for l in said.split("\n") if re.search(r"NOT RUN|FAILED|ERROR|cannot stat|took too long", l)), "")[:220]


def part_a():
    missing = [f for f in (FLOW, SETTINGS, "ci/test.sh", "ci/scan-secrets.sh", "ci/release.sh") if not (HERE / f).is_file()]
    if missing: return look(f"part A: the pipeline has not moved here yet: there is no {missing[0]}", False)
    named = [f"part A: {path}, line {number}, still belongs to the case desk" for path in [FLOW, *sorted(p.relative_to(HERE).as_posix() for p in (HERE / "ci").iterdir() if p.is_file())]
             for number, line in enumerate(read(path).split("\n"), 1) if re.search(r"case-?desk", line.split(" #")[0], re.I) and not line.lstrip().startswith("#")]
    for line in named: look(line, False)
    given = dict(l.split("=", 1) for l in read(SETTINGS).split("\n") if "=" in l and not l.startswith("#"))
    absent = [k for k in ("TOOLSHED_DB_URL", "TOOLSHED_TEST_DB_URL", "TOOLSHED_DB_USER", "TOOLSHED_DB_PASSWORD") if k not in given]
    right = [look(f"part A: on GitHub the service would find no setting {', '.join(absent)}: {SETTINGS} does not give it", not absent)]
    if not absent and not named:   # on GitHub there is one database, and both addresses must name it
        started = re.search(r"^\s*POSTGRES_DB:\s*[\"']?([\w-]+)", read(FLOW), re.M)
        for key in ("TOOLSHED_DB_URL", "TOOLSHED_TEST_DB_URL"):
            name = given[key].split("?")[0].rpartition("/")[2].strip()
            right.append(look(f"part A: {SETTINGS}: {key} names the database {name}, and {FLOW} starts one with the name {started[1] if started else '(none)'}", started and started[1] == name))
        right.append(look(f"part A: the name of the tests' database in {SETTINGS} must end in _test", name.endswith("_test")))
    if named or not all(right): return   # a wrong name costs seconds: the three runs below take minutes
    if not shutil.which("gitleaks"): raise Stop("gitleaks is not installed on this machine: tell your trainer")
    place, runs = folder(), {}
    for plant in ("good", "test", "key"):   # one after the other, so that a small workstation is enough
        runs[plant] = pipeline(place / plant, plant)
        if runs[plant][0] == 124: raise Stop(said_why("it took too long"))
        if runs[plant][0] == 2: break
    good, test, key = [runs.get(plant, runs["good"]) for plant in ("good", "test", "key")]
    if look("part A: the pipeline file can't be run: " + said_why(good[2]), good[0] != 2):
        if look("part A: your own work must be released, and it is not: " + said_why(good[2]), good[0] == 0 and good[1]):
            look("part A: with a failing test in the work, the run still passes or a release is made", test[0] == 1 and not test[1])
            look("part A: with a key in a file, the run still passes or a release is made", key[0] == 1 and not key[1])


# ---- Part B

def loans(service):
    status, text, _ = service.call("/api/loans")
    return {l["id"]: l for l in json.loads(text)} if status == 200 else {}


def due(day): return str(datetime.date.fromisoformat(day) + datetime.timedelta(14))


def statements(path):
    """The SQL of a migration, without its comments and spaces."""
    return flat(re.sub(r"--[^\n]*", "", path.read_text(errors="replace"))) if path.is_file() else ""


def part_b():
    migrations = HERE / "src/main/resources/db/migration"
    begun = "V3__due_date.sql"
    if not list(migrations.glob("V4*")) and statements(migrations / begun) == statements(HERE / "release-1.1.0/src/main/resources/db/migration" / begun) != "":
        return look(f"part B: {begun} has only the statement that was supplied. Write the two that its comment lines ask for", False)
    saved = Database()
    code, said = saved.sql(read("saved-loans.sql"), saved.name)
    if code: raise Stop("the check could not load saved-loans.sql: " + said.strip()[-200:])
    ask = lambda text: saved.sql(text, saved.name)[1].strip()
    old = "SELECT string_agg(concat_ws(',', loan_id, tool_code, member, lent_on, coalesce(returned_on::text, '-')), ';' ORDER BY loan_id) FROM loan"
    before = ask(old)
    jar = jar_of(copy_to(folder() / "shed"))
    look(f"part B: the build makes {jar.name}, and not version 1.1.0", jar.name == "tool-shed-1.1.0.jar")
    image = rendered(HERE, "dev")[("Deployment", "tool-shed")]["spec"]["template"]["spec"]["containers"][0]["image"]
    look(f"part B: dev would run {image.rpartition('/')[2]}, and not version 1.1.0", image == "registry.example.com/toolshed/tool-shed:1.1.0")
    try: service = Service(jar, saved)
    except Stop as e:
        look("part B: on the saved loans the new release does not start: " + str(e).removeprefix("the service does not start: "), False)
        look("part B: a saved loan is lost or changed", ask(old) == before)
        return
    look("part B: a saved loan is lost or changed", ask(old) == before)
    column = ask("SELECT 1 FROM information_schema.columns WHERE table_name = 'loan' AND column_name = 'due_on'")
    if look("part B: the table loan has no column due_on", column):
        code, got = saved.sql("INSERT INTO loan (tool_code, member, lent_on) VALUES ('LADDER-2', 'M-150', '2027-02-19') RETURNING coalesce(due_on::date::text, 'none')", saved.name)
        got = got.strip()
        if code == 0: saved.sql("DELETE FROM loan WHERE member = 'M-150'", saved.name)
        look("part B: the database still lets a loan be saved without a due date", code or got != "none")
        look(f"part B: a loan that is saved without a due date is not refused. It gets the date {got}, whatever its lending day", code or got in ("none", due("2027-02-19")))
        rows = [l.split("|") for l in ask("SELECT loan_id, lent_on, due_on::date FROM loan ORDER BY loan_id").split("\n") if "|" in l]
        wrong = ", ".join(number for number, lent, until in rows if until != due(lent))
        look(f"part B: the due date is not the lending day and 14 days for the saved loans {wrong}", not wrong)
    shown = loans(service)
    if look("part B: GET /api/loans shows the saved loans no longer", len(shown) == before.count(";") + 1):
        look("part B: GET /api/loans shows no dueOn, or a wrong one", all(l.get("dueOn") == due(l["lentOn"]) for l in shown.values()))
        look("part B: GET /api/loans has lost a field that it had in 1.0.0", all({"id", "tool", "member", "lentOn", "returnedOn"} <= set(l) for l in shown.values()))
    lend = lambda tool, day: service.call("/api/loans", {"tool": tool, "member": "M-150", "lentOn": day})
    status, text, _ = lend("LADDER-2", "2027-02-19")
    if look(f"part B: a new loan must still be saved with 201. The answer is {status}", status == 201):
        look("part B: the answer to a new loan does not hold the right dueOn", json.loads(text).get("dueOn") == "2027-03-05")
        look("part B: a tool that is out must still be refused with 409", lend("LADDER-2", "2027-02-20")[0] == 409)
    look("part B: a member number of another form must still be refused with 400", service.call("/api/loans", {"tool": "LADDER-1", "member": "104", "lentOn": "2027-02-19"})[0] == 400)
    look("part B: taking a tool back must still work", service.call("/api/loans/7/return", {"returnedOn": "2027-02-19"})[0] == 200)
    given = {"lendsATool", "refusesAToolThatIsOut", "lendsAToolAgainWhenItIsBack", "refusesAMemberNumberOfAnotherForm"}
    tests = "\n".join(p.read_text(errors="replace") for p in (HERE / "src/test/java").rglob("*.java"))
    gone = sorted(n for n in given if not re.search(r"@Test\s+(?:public\s+)?void\s+" + n + r"\b", tests))
    look(f"part B: an earlier test is gone: {', '.join(gone)}", not gone)
    stop_services()


# ---- Part C, and the page to hand in

LABELS = {"lost": "How I know that no saved loan", "lines": "The line or lines of evidence.txt", "cause": "The cause, in one sentence"}


def answers():
    """What stands after each label of hand-in.md, up to the next label or heading."""
    text, found = read("hand-in.md"), {}
    for key, label in LABELS.items():
        m = re.search(r"^- " + re.escape(label) + r"[^\n]*?:(.*?)(?=^- (?:" + "|".join(map(re.escape, LABELS.values())) + r")|^## |\Z)", text, re.M | re.S)
        found[key] = m[1] if m else ""
    return found


def exact(text):
    """The numbers, and the names that are more than a plain word, in a text."""
    plain = [w.strip(".,:;()\"'") for w in flat(text).split()]
    return set(re.findall(r"\d+", text)) | {w for n, w in enumerate(plain) if re.search(r".[A-Z]|[a-z][/_.=-][a-z]", w) or n and w[:1].isupper()}


def part_c():
    """The form only. Whether the cause is the right one, the trainer reads."""
    said, evidence = answers(), read("failing-pod/evidence.txt")
    recorded = [flat(l) for l in evidence.split("\n")]
    lines = [l for l in (flat(l).removeprefix("- ").strip(" .\"") for l in said["lines"].split("\n")) if len(l) > 8]
    if look("part C: hand-in.md has no line of the evidence yet", lines):
        strange = [l for l in lines if not any(l in r for r in recorded)]
        look(f"part C: this does not stand in evidence.txt. Copy the line only, with nothing beside it: {strange[0][:90] if strange else ''}", not strange)
    look("part C: the cause needs a sentence", words(said["cause"]) >= 5)
    look("part C: the cause needs an exact name or number from the evidence", any(w in exact(evidence) if w.isdigit() else w in flat(evidence) for w in exact(said["cause"])))


def form_b(): look(f"part B: hand-in.md: \"{LABELS['lost']} ...\" needs a sentence", words(answers()["lost"]) >= 4)


PARTS = {"a": ([part_a], "the pipeline guards the tool shed."),
         "b": ([part_b, form_b], "release 1.1.0 keeps every saved loan, and each one has its due date."),
         "c": ([part_c], "the form of part C is complete. Your trainer judges the cause.")}


def check():
    for part in chosen:
        for test in PARTS[part][0]:
            try: test()
            except Stop as e: look(str(e), False)
    code, status = run(["git", "status", "--porcelain", "--", "."])
    if not code: look("something in this folder is not committed. git status names it", not status.strip())


chosen = [a.lower() for a in sys.argv[1:]] or list(PARTS)
if set(chosen) - set(PARTS): sys.exit("Usage: python3 check.py a   (or b, or c; with no letter, all three parts)")
finish(check, " ".join(PARTS[p][1] if n == 0 else PARTS[p][1][0].upper() + PARTS[p][1][1:] for n, p in enumerate(chosen)))
