#!/usr/bin/env python3
"""Runs your pipeline file on copies of your work, three times, and reads gates.md down to the secret scan:  python3 check.py
Your files and your databases stay as they are. It needs psql, gitleaks and local.properties."""
import re, secrets, shutil, string, sys
from check_tools import Database, Stop, answer, clean, copy_to, finish, folder, look, read, run, words

FAILING = """package casedesk;

import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.Test;

class PutInByTheCheckTests {

    @Test
    void fails() {
        fail("put in by the check");
    }
}
"""


def pipeline(place, plant):
    """(exit code, whether a jar was released, output) of the pipeline on a copy, with one thing planted in it."""
    work, db, tests = copy_to(place), Database(), Database("_test")
    if plant == "test": (work / "src/test/java/casedesk/PutInByTheCheckTests.java").write_text(FAILING)
    if plant == "key":   # made up at this moment. It opens nothing
        key = "ghp_" + "".join(secrets.choice(string.ascii_letters + string.digits) for _ in range(36))
        (work / "src/main/resources/import-notes.properties").write_text(f"desk.reports.token={key}\n")
    (work / "local.properties").write_text(f"CASEDESK_DB_URL={db.url}\nCASEDESK_TEST_DB_URL={tests.url}\nCASEDESK_DB_USER={db.set.get('CASEDESK_DB_USER', '')}\n"
                                           f"CASEDESK_DB_PASSWORD={db.set.get('CASEDESK_DB_PASSWORD', '')}\nCASEDESK_IMPORT_KEY=\n")
    who = ["git", "-c", "user.name=check", "-c", "user.email=check@example.com"]
    for cmd in (["init", "-q"], ["add", "-A"], ["commit", "-q", "-m", "a copy for the check"]): run([*who, *cmd], work, clean())
    code, said = run([sys.executable, "tools/pipeline.py"], work, clean())
    return code, any((work / "release").glob("*.jar")), said


def said_why(said):
    if "it took too long" in said: return "the pipeline did not end in five minutes. Close other programs, and run the check again"
    return next((l.strip(" |") for l in said.split("\n") if re.search(r"NOT RUN|FAILED|ERROR|took too long", l)), "")[:220]


def check():
    if not shutil.which("gitleaks"): raise Stop("gitleaks is not installed on this machine: tell your trainer")
    place = folder()
    # One pipeline after the other, so that a small workstation is enough.
    runs = {}
    for plant in ("good", "test", "key"):
        runs[plant] = pipeline(place / plant, plant)
        if runs[plant][0] == 124: raise Stop(said_why("it took too long"))
        if runs[plant][0] == 2: break
    good, test, key = [runs.get(plant, runs["good"]) for plant in ("good", "test", "key")]
    if look("the pipeline file can't be run: " + said_why(good[2]), good[0] != 2):
        look("your own work must still be released, and it is not: " + said_why(good[2]), good[0] == 0 and good[1])
        look("with a failing test in the work, the run still passes", test[0] == 1)
        look("with a failing test in the work, a release is made", not test[1])
        look("with a key in a file, the run still passes", key[0] == 1)
        look("with a key in a file, a release is made", not key[1])
    form = read("gates.md")
    for part in form.split("\n## ")[1:4]:
        for line, few in (("The line that I changed", 2), ("What RESULT said", 3), ("Was a release made", 1)):
            look(f"gates.md, {part.split(chr(10))[0]}: \"{line}\" needs an answer", words(answer(part, line)) >= few)
    for line in ("The key that I planted", "The weak password that I tried", "What follows from these two"):
        look(f"gates.md: \"{line}\" needs an answer", words(answer(form, line)) >= 4)


finish(check, "a failing test and a planted key both stop the release, and your notes are written. Your trainer reads them.")
