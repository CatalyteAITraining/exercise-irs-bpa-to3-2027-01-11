"""Check week <NN>'s setup: python reference-app/check_setup.py, with the week's environment active.

The pattern for a week with its own environment: setup.sh makes reference-app/.venv and runs this check.
It checks Python 3.10 or later, that this terminal runs a virtual environment, that the week's packages
are in it, that the notebooks' kernel runs this terminal's Python, and that the Codex CLI answers and is
signed in. Nothing is sent to a model. Continue when it prints Setup OK. Add the week's own checks (its
application's page opens, its tests pass) to main().
"""
import importlib.metadata
import os
import pathlib
import shutil
import subprocess
import sys

ACTIVATE = "source reference-app/.venv/bin/activate (from the course folder)"
SETUP = "bash reference-app/setup.sh (from the course folder)"
CODEX_INSTALL = "curl -fsSL https://chatgpt.com/codex/install.sh | sh"
PACKAGES = ("pytest", "ipykernel")  # the import names of requirements.txt's packages
KERNEL = "python3"  # the kernel every notebook of the week names in its metadata


def check_python(missing, found):
    """Python 3.10 or later, run from a virtual environment this terminal has active."""
    found.append(f"Python {sys.version.split()[0]}")
    if sys.version_info < (3, 10):
        missing.append("Python 3.10 or later: tell your trainer which Python python3 --version shows")
    active = os.environ.get("VIRTUAL_ENV")
    if not active or sys.prefix == sys.base_prefix:
        missing.append(f"the environment is not active in this terminal: run {ACTIVATE}, "
                       "then python reference-app/check_setup.py")
        return False
    if pathlib.Path(active).resolve() != pathlib.Path(sys.prefix).resolve():
        missing.append(f"this check ran with another Python than the active environment: run {ACTIVATE}, "
                       "then python reference-app/check_setup.py")
        return False
    found.append(f"environment {sys.prefix}")
    return True


def check_packages(missing, found):
    """Each of the week's packages imports in this environment."""
    ready = True
    for name in PACKAGES:
        try:
            __import__(name)
            found.append(f"{name} {importlib.metadata.version(name)}")
        except ImportError:
            missing.append(f"{name}: run {SETUP}, then {ACTIVATE}")
            ready = False
    return ready


def check_kernel(missing, found):
    """The notebooks' kernel runs the same Python as this terminal's python3."""
    from jupyter_client.kernelspec import NoSuchKernel
    from jupyter_client.manager import start_new_kernel

    shell = shutil.which("python3")
    terminal = subprocess.run([shell, "-c", "import sys; print(sys.prefix)"], capture_output=True,
                              text=True, timeout=60).stdout.strip() if shell else ""
    said = []

    def keep(message):
        if message["msg_type"] == "stream":
            said.append(message["content"]["text"])

    try:
        manager, client = start_new_kernel(kernel_name=KERNEL, startup_timeout=60)
    except (NoSuchKernel, RuntimeError, OSError) as failure:
        missing.append(f"the notebooks' kernel {KERNEL} did not start ({failure}): run {SETUP}")
        return
    try:
        client.execute_interactive("import sys; print(sys.prefix)", timeout=60, output_hook=keep)
    finally:
        client.stop_channels()
        manager.shutdown_kernel(now=True)
    kernel = "".join(said).strip()
    if not terminal or not kernel or pathlib.Path(kernel).resolve() != pathlib.Path(terminal).resolve():
        missing.append(f"the notebooks' kernel {KERNEL} runs the Python in {kernel or 'nothing'}, and this "
                       f"terminal's python3 the one in {terminal or 'nothing'}: run {ACTIVATE}, then "
                       f"python -m ipykernel install --user --name {KERNEL}, then run this check again")
    else:
        found.append("the notebooks' kernel runs this Python")


def check_codex(missing, found):
    """The Codex CLI answers, and is signed in. Nothing is sent to a model."""
    codex = shutil.which("codex")
    if not codex:
        missing.append(f"Codex CLI: install it with {CODEX_INSTALL}, open a new terminal, then sign in "
                       "with codex login (in a hosted workspace, codex login --device-auth)")
        return
    try:
        version = subprocess.run([codex, "--version"], capture_output=True, text=True, timeout=60)
        status = subprocess.run([codex, "login", "status"], capture_output=True, text=True, timeout=60)
    except (OSError, subprocess.TimeoutExpired) as failure:
        missing.append(f"Codex CLI did not answer ({failure}): install it again with {CODEX_INSTALL}")
        return
    said = (version.stdout.strip() or version.stderr.strip()).splitlines()
    if version.returncode or not said:
        missing.append(f"Codex CLI did not give its version: install it again with {CODEX_INSTALL}")
    elif status.returncode:
        missing.append("Codex CLI is not signed in: run codex login, or in a hosted workspace "
                       "codex login --device-auth")
    else:
        found.append(f"{said[0]}, signed in")


def main():
    missing, found = [], []
    if check_python(missing, found) and check_packages(missing, found):
        check_kernel(missing, found)
    check_codex(missing, found)
    if missing:
        if found:
            print("OK: " + "; ".join(found))
        print("Missing:\n" + "\n".join(f"- {item}" for item in missing))
        print("Fix each item, then run bash reference-app/setup.sh again.")
        return 1
    print("Setup OK: " + "; ".join(found))
    return 0


if __name__ == "__main__":
    sys.exit(main())
