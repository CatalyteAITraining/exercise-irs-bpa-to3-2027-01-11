"""Builds the folder board: a small Git repository with a history. Run it with: python3 make-board.py

The notice board and its team are made up. You do not need to read this code.
"""
import os
import pathlib
import shutil
import subprocess

HERE = pathlib.Path(__file__).resolve().parent / "board"
RENDER = pathlib.Path(__file__).resolve().parent.parent / "exercise-01-one-commit-for-a-release/desk/render"

DEPLOYMENT = """apiVersion: apps/v1
kind: Deployment
metadata:
  name: notice-board
spec:
  replicas: 1
  selector:
    matchLabels:
      app: notice-board
  template:
    metadata:
      labels:
        app: notice-board
    spec:
      containers:
        - name: notice-board
          image: notice-board
          envFrom:
            - configMapRef:
                name: notice-board-settings
"""
SETTINGS = """apiVersion: v1
kind: ConfigMap
metadata:
  name: notice-board-settings
data:
  BOARD_NOTICES_ON_A_PAGE: "{notices}"
"""
BASE = """apiVersion: kustomize.config.k8s.io/v1beta1
kind: Kustomization
resources:
  - settings.yaml
  - deployment.yaml
"""


def overlay(name, tag):
    return f"""# The {name} environment.
apiVersion: kustomize.config.k8s.io/v1beta1
kind: Kustomization
namespace: board-{name}
resources:
  - ../../base
images:
  - name: notice-board
    newName: registry.example.com/board/notice-board
    newTag: "{tag}"
patches:
  - path: settings.yaml
"""


DEV, TEST = "deploy/overlays/dev/", "deploy/overlays/test/"
STEPS = [
    ("2027-02-08", "The notice board, with 1.1.0 in dev and in test",
     {"deploy/base/kustomization.yaml": BASE, "deploy/base/deployment.yaml": DEPLOYMENT, "deploy/base/settings.yaml": SETTINGS.format(notices=10),
      DEV + "kustomization.yaml": overlay("dev", "1.1.0"), DEV + "settings.yaml": SETTINGS.format(notices=3),
      TEST + "kustomization.yaml": overlay("test", "1.1.0"), TEST + "settings.yaml": SETTINGS.format(notices=3)}),
    ("2027-02-09", "Promote 1.2.0 to dev", {DEV + "kustomization.yaml": overlay("dev", "1.2.0")}),
    ("2027-02-10", "Promote 1.2.0 to test", {TEST + "kustomization.yaml": overlay("test", "1.2.0")}),
    ("2027-02-11", "Test shows five notices on a page", {TEST + "settings.yaml": SETTINGS.format(notices=5)}),
    ("2027-02-12", "Promote 1.3.0 to dev, and more notices there",
     {DEV + "kustomization.yaml": overlay("dev", "1.3.0"), DEV + "settings.yaml": SETTINGS.format(notices=8)}),
]


def git(*words, day="2027-02-08"):
    settings = {k: v for k, v in os.environ.items() if not k.startswith("GIT_")}
    settings.update(GIT_CONFIG_NOSYSTEM="1", GIT_CONFIG_GLOBAL=os.devnull,
                    GIT_AUTHOR_NAME="Board Team", GIT_AUTHOR_EMAIL="board-team@example.com", GIT_AUTHOR_DATE=f"{day}T14:00:00 +0000",
                    GIT_COMMITTER_NAME="Board Team", GIT_COMMITTER_EMAIL="board-team@example.com", GIT_COMMITTER_DATE=f"{day}T14:00:00 +0000")
    subprocess.run(["git", *words], cwd=HERE, env=settings, check=True, stdout=subprocess.DEVNULL)


shutil.rmtree(HERE, ignore_errors=True)
HERE.mkdir()
git("init", "--quiet", "--initial-branch=main")
shutil.copy(RENDER, HERE / "render")
(HERE / "render").chmod(0o755)
for day, message, files in STEPS:
    for name, text in files.items():
        (HERE / name).parent.mkdir(parents=True, exist_ok=True)
        (HERE / name).write_text(text, encoding="utf-8", newline="\n")
    git("-c", "core.autocrlf=false", "add", "--chmod=+x", "render")
    git("-c", "core.autocrlf=false", "add", ".")
    git("commit", "--quiet", "-m", message, day=day)
print("The folder board is ready. It holds a repository with 5 commits.")
