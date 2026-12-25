# Week 6, day 2: lines for the "Your turn" slides

You type these with your trainer. They are about a made-up parcel counter, and not about the case desk. The exercises don't use them, so what you change here may stay. In VS Code, open the folder `week-06/day-02` with **File** > **Open Folder**, and open a new terminal. Nothing here is sent anywhere, and you need no platform.

To put this folder back as it was: `python3 ../../reset.py week-06/day-02/practice`, in the folder `week-06/day-02`.

# Morning

## 2.1 What happens to each copy

Open `practice/sizes/four-copies.md`. It shows four copies, with what each one asked for and what it does now. On paper, write one of these beside each letter:

- it goes on as before
- it goes on, and it is slower
- it can be ended, and started again
- it never starts

Then compare with a neighbor. For B, say which number made the difference.

## 2.2 Follow a request

Open `practice/join/parcels.yaml`. It holds a Deployment, a Service and a Route. Three pairs of words must be the same: the Route's `to:` and the Service's name, the Service's `selector:` and the copies' `labels:`, and the port's name in the Route and in the Service. Find the pair that does not match. Then ask the script:

```sh
cd practice/join
python3 who-answers.py
```

You should see this:

```text
Route    -> Service parcels, port http
Service  -> copies with the label app: parcel: 0
No copy has that label. Nobody answers.
```

Mend one line in `parcels.yaml`, save, and run it again. You should see `A request reaches the program.` as the last line.

## 2.3 Two places for six settings

Open `practice/settings/six-settings.md`. On paper, write **C** beside each setting that may stand in a ConfigMap, and **S** beside each one that belongs in a Secret. Ask one question each time: may everybody in the team read this?

## 2.3 Read a value in base64

In the same terminal:

```sh
echo -n otter | base64
echo -n b3R0ZXI= | base64 -d; echo
```

The `|` hands what the first command prints to the second one. You should see `b3R0ZXI=`, and then `otter`. You needed no key and no password for the way back. What does that say about a Secret in a file?

## 2.4 One base, two environments

```sh
cd ../parcels
./render home
./render shop
```

`home` is ready. `shop` is not: it has a project and the base, and nothing of its own. Look for `image: parcels` in what `shop` prints. No registry and no version stand there.

**1. The version and the number of copies.** Open `deploy/overlays/shop/kustomization.yaml`. At its end, write:

```yaml
images:
  - name: parcels
    newName: registry.example.com/post/parcels
    newTag: "1.7"
replicas:
  - name: parcels
    count: 2
```

Save, and run `./render shop` again. You should see `replicas: 2` and `image: registry.example.com/post/parcels:1.7`.

**2. A patch for a setting.** Make a new file, `deploy/overlays/shop/settings.yaml`. It holds the object's kind, its name, and only what changes:

```yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: parcels-settings
data:
  PARCELS_SHELVES: "60"
```

The quotation marks make the 60 a text. In a ConfigMap every value is text. Now run:

```sh
./render shop | grep SHELVES
```

`grep` keeps only the lines with the word after it. You should see `"40"`. The file is there, and nobody named it. At the end of `kustomization.yaml`, write:

```yaml
patches:
  - path: settings.yaml
```

Run the same command again. You should see `"60"`.

**3. A patch for a container.** Make `deploy/overlays/shop/size.yaml`:

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: parcels
spec:
  template:
    spec:
      containers:
        - name: counter
          resources:
            limits:
              memory: 384Mi
```

The Deployment is found by its kind and its name, `parcels`. The container is found by its own name, `counter`. Add `- path: size.yaml` under `patches:`. Then compare the two environments:

```sh
diff <(./render home) <(./render shop)
```

`diff` prints the lines that differ. Each `<( )` hands it what the command inside prints. You should see six places: the shelves, the project twice, the copies, the version and the memory. A line with `<` is from `home`, and a line with `>` is from `shop`.

**4. Two new files, for Git.**

```sh
git status --short .
git add deploy/overlays/shop
git status --short .
```

A new file has `??` first, and `A` after `git add`. Without `git add`, a commit leaves it out, also with `git commit -am`. You don't need to commit.

# Afternoon

## 2.5 A code at the end of a command

You start again after the break and an exercise. Open the folder `week-06/day-02` again with **File** > **Open Folder**, and open a new terminal.

```sh
cd practice/pipeline
sh ci/check-lists.sh
echo $?
```

You should see `Every parcel has a weight.` and `0`. `$?` is the code that the last command ended with. Now open `lists/monday.csv`, write a new last line `P-104,` with no weight, and save. Run the two commands again. You should see `No weight: 5:P-104,` and `1`.

Then type this:

```sh
sh ci/check-lists.sh || true
echo $?
```

You should see the same message, and `0`. `|| true` means: if that fails, say that it went well.

## 2.5 Which job waits for which

Open `practice/pipeline/.github/workflows/release.yml`. It has two jobs. On paper, draw a box for each, and an arrow from a job to each one that waits for it. Then ask:

```sh
./pipeline --list
```

You should see that both need no other job. So your drawing has no arrow.

## 2.6 Read a run

`P-104` still has no weight. Run the pipeline:

```sh
./pipeline
```

Read from the end. You should see this:

```text
RESULT
  lists  failed   step 2, "Look at every parcel", ended with code 1
  send   passed  
The run FAILED.
```

Then go up to `JOB lists`, and find the line that says why. The run failed, and the list was still sent.

Under `send:`, write one line, at the same depth as `runs-on:`. It means: run `send` only if `lists` passed.

```yaml
    needs: [lists]
```

Run `./pipeline` again. You should see `send   skipped  it needs lists, and lists failed`. Now `./pipeline --list` says `send: needs lists`.

## 2.6 Find the test that failed in a green run

Open `practice/runs/a-green-run.txt`. It is a real run of the case desk's pipeline. Read from the end: every job passed. One test failed all the same. Find its name. Then say which words after `run: ./ci/test.sh` could do this. They stand in practice 2.5, "A code at the end of a command".

## 2.7 A failure that may be hidden

Two lines let a run go on after a failure. Each has a good use.

**1. A job that only tells.** At the end of the file, write a job of your own. `tell:` stands at the same depth as `send:`.

```yaml
  tell:
    needs: [lists, send]
    if: always()
    runs-on: ubuntu-latest
    steps:
      - name: Say that the run ended
        run: echo "The run has ended. Look at RESULT."
```

Run `./pipeline`. You should see `lists` failed, `send` skipped, and `tell` passed. Your job ran after a failure, and nothing was sent.

**2. A step that only advises.** Under the step `Look at every parcel`, write a line at the same depth as `run:`

```yaml
        continue-on-error: true
```

Run `./pipeline` again. Now `lists` passed and `send` passed, and the bad list was sent. Here the line does harm: this step was our gate. Take the line out again. Take `P-104,` out of `lists/monday.csv` too, and run `./pipeline` once more. You should see `The run PASSED.`

## 2.7 Look for a key

Make a key that opens nothing. The command makes it up now, and writes it into a new file. Never write a real key in a file, to try this or for anything else.

```sh
python3 -c "import secrets; print('van.token=ghp_' + secrets.token_hex(18))" > lists/van.properties
./pipeline
sh ci/scan-secrets.sh
echo $?
```

The pipeline passes: none of its jobs looks for keys. The scan ends with `1`, and names three things that you need: `RuleID: github-pat`, `File: lists/van.properties` and `Line: 1`. It writes `REDACTED` in place of the key.

Now a password that a person made up:

```sh
echo 'password: parcels2027' > lists/van.properties
sh ci/scan-secrets.sh
echo $?
```

You should see `no leaks found` and `0`.

Take both away. The pipeline made a copy of the file with the key, and the scan does not look there:

```sh
rm lists/van.properties
ls target
rm -r target
```

You should see `monday.csv` and `van.properties` before you remove the folder.

## 2.7 Read a scan of the libraries

Open `practice/scans/one-library.txt`, and then `practice/scans/nothing-found.txt`. On paper:

1. In the first file, two weaknesses stand for one library. Which one version mends both?
2. The second file ends with `No issues found`. At how many packages did the scan look? Read the line above it.

### If you are stuck

- **`cd: practice/...: No such file or directory`**: the terminal is in another folder. Open the folder `week-06/day-02` again, and open a new terminal.
- **`No such file or directory` and a name with a space or `.yaml.txt`**: the new file has another name or stands in another folder. It belongs beside `kustomization.yaml`.
- **`no resource matches strategic merge patch`**: the kind or the name in your patch is not the one in the base. The message names what your file says.
- **Your patch made a second container**: the container's name in the patch is not `counter`.
- **`None of kustomize, oc and kubectl is installed on this machine`**, or **`gitleaks is not installed on this machine`**: tell your trainer. Read along with a neighbor until it is there.
- **`NOT RUN:`**: the pipeline file can't be read. The message names the job and the step. Look at the spaces at the start of your line.
- **You pressed the Run button (▶)**: it runs the file from another folder. Use the terminal.
