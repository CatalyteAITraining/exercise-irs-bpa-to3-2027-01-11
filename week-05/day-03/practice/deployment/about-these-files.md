# About these files

A cluster is the group of machines that runs the containers. There is none behind these files today. The project, its names and its versions are made up.

- `settings-test.txt` and `settings-live.txt`: the settings that the service gets in each project. They were written for this training. A password is never in such a list, only the name of the secret that holds it.
- `events.txt`: what the cluster did with the service in the live project. It was written for this training, in the form of a cluster's event list. `BackOff` means that the cluster waits before it starts the container once more.
- `case-desk.log`: what the service itself wrote. It comes from a real run of the case desk that failed, shortened, and with its times changed.
