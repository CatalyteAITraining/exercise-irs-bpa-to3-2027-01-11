# Week 6, day 1: lines for the "Your turn" slides

You type these with your trainer. There is one small service, `practice/letters`. It takes the text of a letter, signs it, and puts it into a folder named `outbox`. The exercises don't use it, so what you change here may stay. In VS Code, open the folder `week-06/day-01` with **File** > **Open Folder**. All names and letters are made up.

Nothing here needs a container on your workstation, and nothing here needs a database.

# Morning

## 1.1 Say what each line adds

Open `practice/one-stage.txt`. It is an image file for the service, in one stage. It works. On paper:

1. Write what each of the five lines does, in three or four words. Line 3 runs Maven; its two flags come in a few minutes.
2. The image that runs needs Java and the jar. Mark what else this image holds, and which line put it there.

## 1.1 Write the two stages

In VS Code, make a new file `practice/letters/Containerfile`. The name has a capital C and no ending. Type the first stage, line by line, as your trainer explains it:

```dockerfile
FROM registry.access.redhat.com/ubi9/openjdk-21:1.23 AS build
COPY pom.xml .
COPY src src
RUN mvn -B -DskipTests package
```

Leave one line empty, and type the second stage:

```dockerfile
FROM registry.access.redhat.com/ubi9/openjdk-21-runtime:1.23
COPY --from=build /home/default/target/letters-1.2.0.jar letters.jar
USER 185
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "letters.jar"]
```

Save. Open a terminal (**Terminal** > **New Terminal**), and let a small program read your file:

```sh
cd practice/letters
./read-containerfile
```

You should see `Stage 1 "build"`, and then `Stage 2, the image that will run`. The program builds nothing. It only says what it understood.

Now make a mistake on purpose. In the `COPY --from` line, take `/home/default/` out, so that the path starts with `target/`. Save, and run `./read-containerfile` again. You should see `copies from stage build: /target/letters-1.2.0.jar`. A path after `--from` is read from `/`, the top of that stage, and no jar is there. Put `/home/default/` back.

## 1.1 Read what a build printed

Open `practice/build-logs/letters-built.txt`. It is what Docker printed while it built your file. The number of a line is the one that VS Code shows at the left edge.

1. Find the line where the second stage starts. Which line of your `Containerfile` asked for it?
2. Find the line that says that Maven left the tests out.
3. Find the line where the jar moves into the image that will run.

## 1.2 Find out why a build stopped

Somebody added a folder for the letters. In the second stage, after its `FROM`, they wrote two lines:

```dockerfile
WORKDIR /letters
RUN mkdir outbox
```

Open `practice/build-logs/letters-stopped.txt`. Start at the end, and go up.

1. Which line says what went wrong? Write its number.
2. Which instruction asked for it?
3. Who made the folder `/letters`, and who tried to write in it?

## 1.2 Give the folder to every user number

Mend it in your own file. Change the second stage of `practice/letters/Containerfile`, so that it starts with these four lines. The `COPY --from` line and the rest stay below them:

```dockerfile
FROM registry.access.redhat.com/ubi9/openjdk-21-runtime:1.23
USER root
WORKDIR /letters
RUN mkdir outbox && chmod g+w outbox
```

`&&` runs the second command only if the first one worked. `chmod g+w` lets the folder's group write in it. In the terminal:

```sh
./read-containerfile
```

You should see `last USER line: 185`. The file says `USER root` too, but the last `USER` line counts for the image that runs.

What would the program say if you forgot `USER 185` at the end? Try it, and then put the line back.

Which number does a real platform pick? Open `practice/build-logs/on-a-cluster.txt`. The command `id` prints the user's number and its groups. You should see `uid=1008750000`, and root's group beside it. Below that stands what the cluster said when it was asked for user 0.

## 1.2 Take a name apart

On paper. This is the name of an image:

```text
registry.access.redhat.com/ubi9/openjdk-21-runtime:1.23
```

1. Which part is the registry, and which is the tag?
2. Two builds of the case desk both had the tag `latest`, one in January and one in February. A copy that started today runs `latest`: which build is it?
3. Somebody reports a fault in 2.4.0. When does that number help you?

# Afternoon

## 1.3 Ask the two questions

Open the folder `week-06/day-01` again, and a new terminal. Build the jar, and start it. Leave it running:

```sh
cd practice/letters
./mvnw -q -DskipTests package
java -jar target/letters-1.2.0.jar
```

You should see `Started LettersApplication` near the end. Open a second terminal with **+**, and ask:

```sh
cd practice/letters
curl -i http://localhost:8080/actuator/health/liveness
curl -i http://localhost:8080/actuator/health/readiness
```

You should see `200` and `{"status":"UP"}`, twice. Now take the outbox away, and ask again. `mv` gives the folder another name:

```sh
mv outbox outbox-away
curl -i http://localhost:8080/actuator/health/readiness
```

You should still see `200`. The service can't keep one letter now, and it still says that it is ready. Bring the folder back:

```sh
mv outbox-away outbox
```

## 1.3 Put the outbox into readiness

The service has a health part named `outbox`: open `src/main/java/letters/OutboxHealthIndicator.java`, and look at its last method. Nothing asks that part for readiness yet.

In `src/main/resources/application.yml`, find `endpoint:` near the end. It has no `s`. Under it stands `health:`, and under that `show-components: always`. Write three lines under `show-components: always`. `group:` starts at the same depth as `show-components:`

```yaml
      group:
        readiness:
          include: readinessState,outbox
```

In the first terminal, stop the service with **Ctrl+C**. Build it and start it again:

```sh
./mvnw -q -DskipTests package
java -jar target/letters-1.2.0.jar
```

In the second terminal:

```sh
curl -i http://localhost:8080/actuator/health/readiness
mv outbox outbox-away
curl -i http://localhost:8080/actuator/health/readiness
curl -i http://localhost:8080/actuator/health/liveness
mv outbox-away outbox
curl -i http://localhost:8080/actuator/health/readiness
```

You should see `200`, then `503` for readiness and `200` for liveness, and `200` at the end. Nobody started the service again.

If readiness says `200` all the time, look at the word above `health:` in your file. Under `endpoints:`, with an `s`, these lines change nothing, and no error tells you.

## 1.3 Wait, or restart?

On paper. For each fault, choose: should the platform **wait** and send no requests, or **restart** the copy?

1. The database is away for three minutes.
2. The program hangs. It has answered nothing for ten minutes, and it will not answer again.
3. The copy started five seconds ago, and it still reads its settings.

## 1.4 One jar, two sets of settings

The first terminal still runs the service. Open `settings/day.env`. It has one line, `SERVER_PORT=8080`. Make a new file beside it, `settings/night.env`, with three lines:

```text
SERVER_PORT=8090
LOGGING_LEVEL_LETTERS=DEBUG
LETTERS_SENDER=Night-desk
```

There is no space and there are no quotes: each line is `NAME=value`. In the second terminal, start the same jar with these settings. You don't build it again:

```sh
env $(cat settings/night.env) java -jar target/letters-1.2.0.jar
```

`cat` prints the file, `$( )` puts those words into the command, and `env` gives them to the program that follows. They are set for this one program, and not for your terminal. Open a third terminal with **+**, and send a letter to each:

```sh
curl -H "Content-Type: text/plain" -d "Your form is ready." http://localhost:8080/api/letters
curl -H "Content-Type: text/plain" -d "Your form is ready." http://localhost:8090/api/letters
```

You should see two letters in the outbox. The first is signed `The help desk`, and the second is signed `Night-desk`. `application.yml` in the jar still says `The help desk`: the environment wins over the file.

Look in the second terminal. You should see a line with `DEBUG` and `Letter written`. The first terminal has no such line.

Stop both services with **Ctrl+C**.

## 1.4 From a setting's name to a variable's name

On paper. Write in capitals, put `_` in place of each dot, and take each `-` out. What are the variables for these settings?

1. `spring.application.name`
2. `spring.datasource.url`
3. `spring.jpa.open-in-view`

## If you are stuck

- **`Port 8080 was already in use`**: another service still runs. Stop it in its terminal with **Ctrl+C**.
- **`Unable to access jarfile`**: you are not in `practice/letters`, or the build did not run. Type `cd` to the folder, and build again.
- **The service does not start, and names a `Health contributor`**: the word after `include:` is wrong. The part is named `outbox`.
- **`No such file or directory` after `mv`**: the folder has the other name already. Look at the list of files in VS Code.
- **Don't start a program with the Run button (▶).** It starts in another folder, and the service looks for `outbox` in the folder where it started. Use the terminal.
- **You want to start again.** In `week-06/day-01`, run `python3 ../../reset.py week-06/day-01/practice`. It removes your changes in the practice.

If your workstation runs containers, you can build your file too. In `practice/letters`:

```sh
docker build -f Containerfile -t letters:1.2.0 .
```
