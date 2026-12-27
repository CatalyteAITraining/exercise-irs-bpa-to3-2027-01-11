# Week 6, day 4: lines for the "Your turn" slides

You type these with your trainer. They use the case desk's service in `practice/desk`, and not the exercise's. What you change here may stay. In VS Code, open the folder `week-06/day-04` with **File** > **Open Folder**, and then a terminal with **Terminal** > **New Terminal**. All names are made up.

## Read four pods

The folder `practice/pods` has one file for each pod, `pod-a.txt` to `pod-d.txt`. Take each one in the same order: status, events, log, the log of the copy before. For each pod, write three things on paper:

1. What do you see first?
2. Which line names the cause? Copy it.
3. What would you change?

In pod A, the image's name begins with `image-registry.openshift-image-registry.svc:5000`. That is the cluster's own registry, and that part is right. Wednesday's files have a made-up name in that place, `registry.example.com`.

All four come from a real cluster that we tried. A few events with `connection refused` in the first seconds of a start are normal: the program doesn't listen yet. If they stop and another line comes, look at that one.

Four words in these files:

- `--tail=60` prints only the last 60 lines of a log.
- `deployment/case-desk` in place of a pod's name lets `oc` pick the pod.
- `Status:` in `oc describe pod` is a coarser word than the column `STATUS`. Read the column, and `State:`.
- `kubelet` is the platform's program on each machine that starts the containers and asks the checks.

## Make a crash at the start

First build the case desk's jar. It takes about a minute the first time:

```sh
cd practice/desk
./mvnw -q -DskipTests package
```

You should see nothing, and the prompt comes back. Now start it with no settings at all, as a pod whose settings somebody forgot. Then ask how it ended:

```sh
java -jar target/case-desk-2.4.0.jar
echo $?
```

You should see a long log that ends in a stack trace, and then `1`. The last line that begins with `Caused by` is this one:

```text
Caused by: java.lang.IllegalArgumentException: 'url' must start with "jdbc"
```

`echo $?` prints the exit code of the last command. Type it at once: every command in between has an exit code too. What did the service miss? The line doesn't name the setting: look for `url:` in `src/main/resources/application.yml`. If the service starts and doesn't crash, this terminal knows the address already. Open a new one.

## End a program from outside

Give the service its settings:

```sh
cp local.properties.example local.properties
```

If your server asks for a password, write it in `local.properties`, after `CASEDESK_DB_PASSWORD=`. Then start the service again:

```sh
java -jar target/case-desk-2.4.0.jar
```

Wait for `Started CaseDeskApplication`. Open a second terminal with the **+** of the terminal panel. Ask the two paths, the right one and one that somebody typed from memory:

```sh
curl -i http://localhost:8080/actuator/health/readiness
curl -i http://localhost:8080/health/readiness
```

The first answers `HTTP/1.1 200`. The second answers `HTTP/1.1 401`, and not 404: the case desk asks for a sign-in on every address that it doesn't know.

A pod whose check asks the second path is never ready, and the service has no fault.

Now end the service from the second terminal, as the platform does with a copy that takes too much memory. `pkill -f` sends a signal to every program whose command line holds this text, and `-9` is the signal that ends it at once:

```sh
pkill -9 -f case-desk-2.4.0.jar
```

Go back to the first terminal, and type:

```sh
echo $?
```

You should see `137`: that is 128 and 9. The word `Killed` may stand above it. Look at the last line of the log. Does it say why the program ended? The number `143` is another one: 128 and 15, so the program was asked to stop, and it had time to close things.

If `database "casedesk" does not exist`: open a new terminal, type `source ../../week-02/connect.sh`, then `createdb casedesk`, and close that terminal.

## Copy a folder, with the names that begin with a dot

This one is for you to try alone, if you want to: part A of the exercise gives you the same two commands.

In VS Code's terminal, go to the folder `practice/move`. It has a folder `from-parcels` and a folder `letters`. If you are still in `practice/desk`:

```sh
cd ../move/letters
cp -r ../from-parcels/. .
ls -A
```

You should see `.checks`, `about.txt` and `letters.txt`. The dot after `from-parcels/` takes everything in it, also the names that begin with a dot. With a star, `../from-parcels/*`, the folder `.checks` stays behind, and nobody tells you. `ls -A` shows such names. Now look for what still belongs to the old service, and compare the two folders. In `-rni`, `r` looks into all folders, `n` gives the line numbers, and `i` takes capitals and small letters as the same:

```sh
grep -rni "parcels" .
diff ../from-parcels/about.txt about.txt
```

You should see four lines from `grep`, from two files, each with its number, and nothing from `diff`: the two files are the same.

## Get the exercise ready

Do this before the clock starts. Open the exercise's folder, `week-06/day-04/exercise-01-the-tool-shed-alone`, with **File** > **Open Folder**, and a new terminal. If the case desk still runs, stop it with **Ctrl+C**.

```sh
source ../../../week-02/connect.sh
createdb toolshed
createdb toolshed_test
cp local.properties.example local.properties
```

If `createdb` says `already exists`, that is fine. If your server asks for a password, write it in `local.properties`, after `TOOLSHED_DB_PASSWORD=`. Git never sees this file. Then:

```sh
./mvnw test
```

You should see `Tests run: 4, Failures: 0, Errors: 0` and `BUILD SUCCESS`. If not, tell your trainer now.

At last, three forms that you'll need. In PostgreSQL, a date and a whole number is the date that many days later:

```sh
psql -c "SELECT DATE '2027-02-15' + 14"
```

You should see `2027-03-01`.

`UPDATE` fills a column in every row that is there, each from its own row. The table `box` is made for this one line, and is gone right after it:

```sh
psql -c "CREATE TEMP TABLE box (bought DATE, checked DATE); INSERT INTO box (bought) VALUES ('2027-02-15'); UPDATE box SET checked = bought + 14; SELECT checked FROM box"
```

You should see `2027-03-01` again.

And this makes a column refuse an empty value from now on. This `box` is gone right after its line, too:

```sh
psql -c "CREATE TEMP TABLE box (color TEXT); ALTER TABLE box ALTER COLUMN color SET NOT NULL"
```

You should see `ALTER TABLE` at the end.
