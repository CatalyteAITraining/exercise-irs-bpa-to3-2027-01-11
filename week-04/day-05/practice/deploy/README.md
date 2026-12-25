# How the screen would be deployed

We read these files together. Nothing here is run today, and you type nothing. Your own first deploy comes with the capstone.

## Open the folder again

The exercise is over. In terminals 1, 2 and 3, press **Ctrl+C**. Then in VS Code open the folder `week-04` with **File** > **Open Folder**. You need it for these files, which are in `day-05/practice/deploy`, and then for your own code of the week.

## What the build leaves

In `1-the-build/`, open `files.txt`, and then `index.html`. The command `npx vite build` made them from this morning's screen.

**Your turn, 1 minute:** where are your components? Find the line that names the file.

## The files go to a web server

`2-the-web-server/case-desk.conf` holds three rules for the web server nginx. A builder image takes the build's files and these rules, and makes a new image from them.

**Your turn, on paper:** what does the server send for each address?

| The browser asks for | The server sends |
|---|---|
| `/desk.svg` | |
| `/config.json` | |
| `/cases/1050` | |

## The cluster runs the image

In `3-the-cluster/`:

- `screen.yaml`: the Deployment and the service, the two objects that you know from last Friday. New is the end of the Deployment: it puts the settings into the pod as a file.
- `settings-test.yaml` and `settings-production.yaml`: one object, a config map, written once for each place.
- `routes.yaml`: two routes with one host name.

**Your turn, on paper:**

1. Which object is written two times, once for test and once for production? What is the difference?
2. Is it right to put a password in any of these files?
3. The browser asks for `/`, for `/config.json` and for `/api/cases`. Which route fits each one best, and who answers?

## What is true of these files, and what is not

- The build is real. With the first two folders we made an image on 2026-12-23, started it in a container, and asked for the addresses in the table.
- On 2026-12-24 we gave the files in `3-the-cluster/` to a real cluster, and they worked: at one address it sent the page and `config.json`, and for `/api/cases` the case service, in a later version, answered that we had to sign in. For that we changed three things: where the image is, the host name, and the name of the config map. The names and addresses that you see in the files are made up.
- This morning's screen doesn't read `config.json` yet. Here its sign-in server shares the screen's address, because Vite passes the requests on. For a sign-in server at an address of its own, the screen would first have to ask for this file.
