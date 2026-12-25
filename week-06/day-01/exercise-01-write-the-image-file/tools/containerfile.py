#!/usr/bin/env python3
"""Reads a Containerfile and says what it understood. Supplied; you don't change it.

    ./read-containerfile            reads the file named Containerfile in this folder

It does not build the image, and it does not judge your file. It catches what a build would refuse at once:
a word that is no instruction, a stage that does not exist, a file with no FROM.
"""
import json, re, sys
from pathlib import Path

KNOWN = {"FROM", "RUN", "COPY", "ADD", "USER", "WORKDIR", "ENV", "ARG", "EXPOSE", "ENTRYPOINT", "CMD", "LABEL", "VOLUME", "HEALTHCHECK", "SHELL", "STOPSIGNAL", "ONBUILD"}


class Unreadable(Exception):
    pass


def instructions(text):
    """[(line number, INSTRUCTION, the rest)], with lines that end in a backslash joined."""
    found, held, start = [], "", 0
    for number, raw in enumerate(text.split("\n"), 1):
        line = raw.strip()
        if not held and (not line or line.startswith("#")):
            continue
        if held and line.startswith("#"):
            continue
        if not held:
            start = number
        if line.endswith("\\"):
            held += line[:-1] + " "
            continue
        whole = (held + line).strip(); held = ""
        if not whole:
            continue
        word, _, rest = whole.partition(" ")
        if word.upper() not in KNOWN:
            raise Unreadable(f"line {start}: `{word}` is not an instruction. A line starts with one of: FROM, COPY, RUN, USER, WORKDIR, ENV, EXPOSE, ENTRYPOINT, CMD")
        found.append((start, word.upper(), rest.strip()))
    if held:
        raise Unreadable(f"line {start}: the line ends with a backslash, and nothing follows")
    return found


def words(rest):
    """The words of COPY or of a command in the form ["a", "b"] or a b."""
    if rest.startswith("["):
        try:
            return [str(w) for w in json.loads(rest)]
        except ValueError:
            raise Unreadable(f'`{rest}` starts with [ and is not a list of quoted words like ["java", "-jar", "app.jar"]')
    return rest.split()


def stages(text):
    """The stages of the file: [{name, image, line, steps: [(line, INSTRUCTION, rest)], copies, user, start}]"""
    result = []
    for line, word, rest in instructions(text):
        if word == "ARG" and not result:
            continue
        if word == "FROM":
            m = re.fullmatch(r"(?:--platform=\S+\s+)?(\S+)(?:\s+[aA][sS]\s+(\S+))?", rest)
            if not m:
                raise Unreadable(f"line {line}: FROM takes an image, and then perhaps AS and a name: FROM image AS build")
            result.append({"name": m[2], "image": m[1], "line": line, "steps": [], "copies": [], "user": None, "start": None})
            continue
        if not result:
            raise Unreadable(f"line {line}: {word} comes before the first FROM")
        stage = result[-1]
        stage["steps"].append((line, word, rest))
        if word == "USER":
            stage["user"] = rest.split()[0] if rest else ""
        elif word in ("ENTRYPOINT", "CMD"):
            stage["start"] = (word, words(rest))
        elif word in ("COPY", "ADD"):
            parts, source = words(rest), None
            options = [p for p in parts if p.startswith("--")]
            paths = [p for p in parts if not p.startswith("--")]
            for option in options:
                if option.startswith("--from="):
                    source = option[7:]
                elif not re.match(r"--(chown|chmod|link|parents|exclude|checksum|keep-git-dir)\b", option):
                    raise Unreadable(f"line {line}: {word} has no option `{option.split('=')[0]}`. To copy from an earlier stage, write --from=NAME")
            if len(paths) < 2:
                raise Unreadable(f"line {line}: {word} takes what to copy, and then where to put it")
            if source is not None:
                names = [s["name"] for s in result[:-1]] + [str(i) for i in range(len(result) - 1)]
                if source not in names and "/" not in source and ":" not in source:
                    raise Unreadable(f"line {line}: --from={source}, and no earlier stage has that name. Earlier stages: {', '.join(n for n in names if n and not n.isdigit()) or 'none has a name'}")
            stage["copies"].append({"line": line, "from": source, "what": paths[:-1], "to": paths[-1]})
    if not result:
        raise Unreadable("the file has no FROM, so it has no image to start from")
    return result


def describe(found):
    for number, stage in enumerate(found, 1):
        last = number == len(found)
        name = f' "{stage["name"]}"' if stage["name"] else ""
        print(f"Stage {number}{name}" + (", the image that will run" if last else "") + f": starts from {stage['image']}")
        for copy in stage["copies"]:
            where = f"from stage {copy['from']}" if copy["from"] is not None else "from your project folder"
            what = [w if copy["from"] is None or w.startswith("/") else "/" + w for w in copy["what"]]   # after --from, a build reads from /
            print(f"    copies {where}: {' '.join(what)} -> {copy['to']}")
        for line, word, rest in stage["steps"]:
            if word == "RUN":
                print(f"    runs: {rest[:90]}")
        if last:
            print("    last USER line: " + (stage["user"] if stage["user"] is not None else "none, so the user is the one that the starting image names"))
            print("    starts with: " + (f"{stage['start'][0]} {' '.join(stage['start'][1])}" if stage["start"] else "no ENTRYPOINT or CMD, so the starting image's own command runs"))
    print("\nThis is what the file says. Nothing was built. Whether it is right is for you to judge.")


if __name__ == "__main__":
    path = sys.argv[1] if len(sys.argv) > 1 else "Containerfile"
    try:
        describe(stages(Path(path).read_text()))
    except FileNotFoundError:
        sys.exit(f"There is no file {path} in this folder.")
    except Unreadable as e:
        sys.exit(f"NOT READ: {e}")
