# What I tried on the pipeline

Put a failing test into the work first. Then try each way, copy the words of RESULT, and put the pipeline file back.

## `|| true` after a command

- The line that I changed or added: `run: ./ci/test.sh || true`
- What RESULT said about each job: tests passed, secrets passed, release passed. The log above still says `Tests run: 15, Failures: 1`
- Was a release made: yes, with a failing test in it

## `continue-on-error: true` on a step

- The line that I changed or added: `continue-on-error: true`, under the step that runs the tests
- What RESULT said about each job: tests passed, secrets passed, release passed
- Was a release made: yes

## `if: always()` on the release

- The line that I changed or added: `if: always()` under `release:`
- What RESULT said about each job: tests failed, secrets passed, release passed. The run FAILED
- Was a release made: yes, and that is the worst: the run is red and the jar is there

## The secret scan

- The key that I planted, with the file and the line that the scan named: a made-up token in src/main/resources/import-notes.properties, line 1. The scan named the rule github-pat, that file and line 1
- The weak password that I tried, and what the scan said about it: `password: casedesk2027` in the same file. No leaks found
- What follows from these two: the scan knows the forms of keys. It does not know that a word is a password, so a person must still read the change

## The dependency scan (dependency-scan.txt): together, after the exercise

- The library, its version, and the version that mends it: commons-text 1.9, mended in 1.10.0. Its weakness is critical, 9.8
- What we should do about it before the next release: take version 1.10.0 or later, run the tests and scan again
