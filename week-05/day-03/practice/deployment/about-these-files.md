# About these files

A cluster is the group of machines that runs the containers. None runs for you today. The two projects and their names are made up.

- `settings-test.txt` and `settings-live.txt`: the settings that the service gets in each project. They were written for this training. A password is never in such a list, only the name of the secret that holds it.
- `events.txt`: what a real cluster wrote about a later version of the service, on 2026-12-24, when we started it with the same misspelled setting. The names of the project and the machine were changed, the columns were moved closer together, and two kinds of lines were left out. Under `LAST SEEN` stands how long ago the cluster last did it, so the oldest is at the top. By then it had started the container again and again. `BackOff` means that the cluster waits before it starts the container once more.
- `case-desk.log`: what the service itself wrote. It comes from a real run of the case desk that failed, shortened, and with its times changed.
