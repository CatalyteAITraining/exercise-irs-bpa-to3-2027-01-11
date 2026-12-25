# Exercise 1: Write the test environment

**Goal:** After this exercise, you can describe a second environment of a service in three small files, and show line by line how it differs from the first.

**Scenario:** The case desk's files for the platform are ready for dev, where the programmers try their work. Now the testers need an environment of their own. It runs the version before, because they still test that one. It runs three copies, and each copy may use more memory and holds fewer connections to the database. You write that environment. The desk, its people and its data are made up.

**Where you work:** the folder `week-06/day-02/exercise-01-write-the-test-environment` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Commands go in a VS Code terminal (**Terminal** > **New Terminal**). AI tools: none.

**Start from:** the supplied files. There is a base and a dev environment, and no test environment.

**What you have:**

- `deploy/base/`: what is the same in every environment: a ConfigMap, a Deployment, a Service and a Route.
- `deploy/overlays/dev/`: the dev environment: a `kustomization.yaml` and two patches.
- `render`: `./render dev` prints what the platform would get for dev. It sends nothing.
- `check.py`: the check. It only reads your files.
- `on-a-cluster.txt`: what a real cluster printed. It is for "Finished early?".

You don't need the Java source, `tools/` or `Containerfile` today.

**What you need to know first:**

- `resources:` names what an environment starts from. The path `../../base` starts at the folder of the `kustomization.yaml`.
- `namespace:` writes the project's name into every object. `resources:` names the folder to start from.
- `images:` finds an image by the name in the base, and gives it a registry's name (`newName`) and a version (`newTag`). Write the version in quotation marks.
- `replicas:` finds a Deployment by its name, and gives it a number of copies (`count`).
- A patch names its object with `kind:` and `metadata:` `name:`. Then it holds the path to what changes, and nothing more. A container in it is found by its own `name:`.
- A patch counts only when `kustomization.yaml` names it under `patches:`.
- In a ConfigMap every value is text: `"5"`, and not `5`.
- `Mi` is a unit for memory, the mebibyte: 1024 x 1024 bytes, a little more than a megabyte.

**The two environments.** Test gets what stands in this table. Everything else in test is as in the base.

| | dev | test |
|---|---|---|
| Project on the platform | `casedesk-dev` | `casedesk-test` |
| Version of the same image | 2.4.0 | 2.3.0 |
| Copies | 1 | 3 |
| Most memory for a copy | 640Mi | 896Mi |
| Most connections to the database for a copy (`SPRING_DATASOURCE_HIKARI_MAXIMUMPOOLSIZE`) | 10 | 5 |

**Done when:** `python3 check.py` prints a line that starts `Done:`.

It looks for these:

- `./render test` shows the five values of the table.
- Nothing else in test differs from the base.
- `deploy/base` and `deploy/overlays/dev` are as they were supplied.

### Step 1. Read the base and dev

Why: you write only what is different, so you must know what is there.

1. Open the five files in `deploy/base`. For each value in the table's column for dev, find where it stands. Two of them are not in the base.
2. Open the three files in `deploy/overlays/dev`. Which two values does dev have of its own that the table does not name?
3. In the terminal, in the exercise folder, print what dev gets:

```sh
./render dev
```

You should see four objects, with `---` between them, and `namespace: casedesk-dev` in each.

### Step 2. Write the first file for test

Why: this file says where test starts from, and names everything that test has of its own.

File: `deploy/overlays/test/kustomization.yaml`.

1. Make the folder `deploy/overlays/test`, and in it the file `kustomization.yaml`.
2. Write its first two lines, `apiVersion:` and `kind:`, as dev has them.
3. Give it the project of test, the base, the image with test's version, and three copies. Dev has no `replicas:`, because one copy is what the base says.

Start from the base, and not from dev. Leave `patches:` out for now. Then, in the terminal:

```sh
./render test
```

You should see four objects in `casedesk-test`, with `replicas: 3` and `case-desk:2.3.0`.

### Step 3. Give each copy more memory

Why: the memory stands deep inside the Deployment, so it takes a patch.

File: `deploy/overlays/test/size.yaml`.

1. Make the file. Dev's `size.yaml` has the same path as far as `resources:`. Test changes the limit for memory, and dev changes a request.
2. Name the file under `patches:` in test's `kustomization.yaml`.

```sh
./render test | grep memory
```

You should see `896Mi`, and below it `320Mi` as before.

### Step 4. Give each copy fewer connections

Why: three copies with 10 connections each would take 30 from the database.

File: `deploy/overlays/test/settings.yaml`.

1. Make the file: a patch for the ConfigMap, with one setting.
2. Name it under `patches:` too.

```sh
./render test | grep POOL
```

You should see `SPRING_DATASOURCE_HIKARI_MAXIMUMPOOLSIZE: "5"`.

### Step 5. Compare the two environments

Why: a wrong value is easy to miss in one long file, and easy to see beside the other.

In the terminal:

```sh
diff <(./render dev) <(./render test)
```

You should see lines with `<`, from dev, and lines with `>`, from test. Go through the table, and find each value. Two more lines differ, and the table does not name them. Why does test have the values of the base there?

### Step 6. Check it

Why: the check compares the whole of test with the base, also where you did not look.

In the terminal:

```sh
python3 check.py
```

You should see a line that starts `Done:` in a second or two. After `Not yet:`, each line says what is missing. Then look at what Git sees:

```sh
git status --short .
git add deploy/overlays/test
git status --short .
```

You should see `??` first, and then an `A` before each of your three files. A new file is not in a commit until `git add` names it, also with `git commit -am`. You don't need to commit.

### If you are stuck

- **`Usage: ./render dev   or   ./render test`**: there is no `deploy/overlays/test/kustomization.yaml`. Look at the folder's name and the file's name.
- **`./render test` prints an error with `no such file or directory`**: a path under `resources:` or `patches:` is wrong. `../../base` starts at your file's folder.
- **`no resource matches strategic merge patch`**: the kind or the name in a patch is not the one in the base. Both objects have names of their own: `case-desk` and `case-desk-settings`.
- **The memory is still 640Mi**: is `size.yaml` named under `patches:`? Does `memory:` stand under `limits:`?
- **There are two containers in what test prints**: the container's name in your patch is not `case-desk`.
- **`something in deploy/base or deploy/overlays/dev is not as it was supplied`**: `git restore deploy/base deploy/overlays/dev` puts both back. Your work in `test` stays.
- **`None of kustomize, oc and kubectl is installed on this machine`**: tell your trainer. Until it is there, write the files, and look at a neighbor's screen for the results.
- **You pressed the Run button (▶)**: it runs the file from another folder. Use the terminal.
- **You want to start again.** In the exercise folder, run `python3 ../../../reset.py week-06/day-02/exercise-01-write-the-test-environment`. It removes your changes.

### Finished early? Go further. Nothing here is checked

1. A setting has the same value in dev and in test, and other values nowhere. Where should it stand? Find one line in dev or in test that could move to the base if both environments wanted it, and say what the move would touch. Don't move it: the check wants the base as it is.
2. Add a third environment, `demo`, with one copy and version 2.4.0. How many lines did you need?
3. Open `on-a-cluster.txt`: what a real cluster printed for dev. Find three values from dev's files. What would stand there for test?

### Afterwards, together

1. Test runs 2.3.0, and dev runs 2.4.0. In which file, and in which line, does that stand?
2. A colleague changes the memory in the base to 700Mi. What happens in dev, and what in test?
3. Which two values did only dev have? Why is it better that test does not have them?
