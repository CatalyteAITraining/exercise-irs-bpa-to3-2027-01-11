"""Reads the part of YAML that pipeline files and Kubernetes files use. Supplied; you don't change it.

It needs nothing but Python. It reads: mappings, lists, plain and quoted text, numbers, true and false,
lists and mappings on one line ([a, b] and {a: b}), blocks of text after | or >, comments, and several
documents divided by ---. It refuses, with the line number: tabs, anchors (&name), aliases (*name),
tags (!name) and text that goes on over several lines without | or >.
"""
import re


class YamlError(Exception):
    pass


_INT = re.compile(r"[-+]?[0-9]+$")
_FLOAT = re.compile(r"[-+]?([0-9]+\.[0-9]*|\.[0-9]+)([eE][-+]?[0-9]+)?$")
_ESC = {"n": "\n", "t": "\t", '"': '"', "\\": "\\", "/": "/", "0": "\0", "r": "\r", " ": " "}


def load_all(text):
    """Every document in the text, as a list."""
    docs, part, first = [], [], 1
    lines = text.replace("\r\n", "\n").split("\n")
    for number, raw in enumerate(lines, 1):
        if raw.rstrip() == "---" or raw.startswith("--- "):
            if any(_significant(l) for _, l in part):
                docs.append(_Reader(part).document())
            part, first = [], number + 1
            if raw.startswith("--- ") and raw[4:].strip() and not raw[4:].strip().startswith("#"):
                raise YamlError(f"line {number}: put nothing after ---")
        elif raw.rstrip() == "...":
            continue
        else:
            part.append((number, raw))
    if any(_significant(l) for _, l in part):
        docs.append(_Reader(part).document())
    return docs


def load(text):
    """The one document in the text. None when the text is empty."""
    docs = load_all(text)
    if len(docs) > 1:
        raise YamlError("more than one document: this file should hold one")
    return docs[0] if docs else None


def _significant(raw):
    s = raw.strip()
    return bool(s) and not s.startswith("#")


def _indent(raw, number):
    lead = raw[: len(raw) - len(raw.lstrip(" \t"))]
    if "\t" in lead:
        raise YamlError(f"line {number}: a tab at the start of the line. YAML wants spaces")
    return len(lead)


def _plain(text):
    if text in ("", "~", "null", "Null", "NULL"):
        return None
    if text in ("true", "True", "TRUE"):
        return True
    if text in ("false", "False", "FALSE"):
        return False
    if _INT.match(text):
        return int(text)
    if _FLOAT.match(text):
        return float(text)
    return text


def _quoted(text, number):
    """(the text inside the quotes that open `text`, what follows the closing quote)"""
    quote, out, i = text[0], [], 1
    while i < len(text):
        c = text[i]
        if quote == "'":
            if c == "'":
                if text[i + 1: i + 2] == "'":
                    out.append("'"); i += 2; continue
                return "".join(out), text[i + 1:]
            out.append(c)
        else:
            if c == "\\":
                nxt = text[i + 1: i + 2]
                if nxt not in _ESC:
                    raise YamlError(f"line {number}: \\{nxt} inside double quotes is not read here")
                out.append(_ESC[nxt]); i += 2; continue
            if c == '"':
                return "".join(out), text[i + 1:]
            out.append(c)
        i += 1
    raise YamlError(f"line {number}: a quote is opened and never closed")


def _no_comment(text):
    """Plain text without its comment."""
    if text.startswith("#"):
        return ""
    cut = re.search(r"\s#", text)
    return (text[: cut.start()] if cut else text).rstrip()


def _flow(text, number):
    """(the value that opens `text`, what follows it). For text inside [ ] or { }."""
    text = text.lstrip()
    if not text:
        raise YamlError(f"line {number}: a value is missing")
    if text[0] in "\"'":
        return _quoted(text, number)
    if text[0] == "[":
        items, rest = [], text[1:].lstrip()
        while True:
            if not rest:
                raise YamlError(f"line {number}: [ is opened and not closed on the same line")
            if rest[0] == "]":
                return items, rest[1:]
            value, rest = _flow(rest, number)
            items.append(value)
            rest = rest.lstrip()
            if rest[:1] == ",":
                rest = rest[1:].lstrip()
            elif rest[:1] != "]":
                raise YamlError(f"line {number}: inside [ ], a comma or ] is missing")
    if text[0] == "{":
        pairs, rest = {}, text[1:].lstrip()
        while True:
            if not rest:
                raise YamlError(f"line {number}: {{ is opened and not closed on the same line")
            if rest[0] == "}":
                return pairs, rest[1:]
            key, rest = _flow(rest, number)
            rest = rest.lstrip()
            if rest[:1] != ":":
                raise YamlError(f"line {number}: inside {{ }}, a colon is missing after {key!r}")
            rest = rest[1:].lstrip()
            if rest[:1] and rest[:1] in ",}":
                value = None
            else:
                value, rest = _flow(rest, number)
            pairs[key] = value
            rest = rest.lstrip()
            if rest[:1] == ",":
                rest = rest[1:].lstrip()
            elif rest[:1] != "}":
                raise YamlError(f"line {number}: inside {{ }}, a comma or }} is missing")
    end = re.search(r"[,\]\}]|:\s|:$", text)
    word = text[: end.start()] if end else text
    return _plain(word.strip()), text[len(word):]


def _value(text, number):
    """The value written on one line after a key or a dash."""
    text = text.strip()
    if text[:1] and text[:1] in "&*!%@`":
        raise YamlError(f"line {number}: {text[:1]} starts something that is not read here. Put the text in quotes if it is plain text")
    if text[:1] and text[:1] in "\"'":
        value, rest = _quoted(text, number)
        if rest.strip() and not rest.strip().startswith("#"):
            raise YamlError(f"line {number}: text after the closing quote")
        return value
    if text[:1] and text[:1] in "[{":
        value, rest = _flow(text, number)
        if rest.strip() and not rest.strip().startswith("#"):
            raise YamlError(f"line {number}: text after the closing bracket")
        return value
    text = _no_comment(text)
    if re.search(r":(\s|$)", text):
        raise YamlError(f"line {number}: a colon followed by a space, inside a value that has no quotes around it. Put the whole value in quotes, or write | after the key and put the text on the next line")
    return _plain(text)


def _key_and_rest(content, number):
    """(key, the text after the colon) of a line of a mapping, or None when the line is not `key: ...`."""
    if content[:1] and content[:1] in "\"'":
        try:
            key, rest = _quoted(content, number)
        except YamlError:
            return None
        if rest[:1] == ":" and (len(rest) == 1 or rest[1] in " \t"):
            return key, rest[1:].strip()
        return None
    if content[:1] and content[:1] in "[{":
        return None
    m = re.search(r":(\s|$)", content)
    hash_ = re.search(r"(^|\s)#", content)
    if not m or (hash_ and hash_.start() < m.start()):
        return None
    key = content[: m.start()].strip()
    return (str(key) if key else None), content[m.end():].strip()


class _Reader:
    def __init__(self, lines):
        self.lines, self.at = list(lines), 0

    def _next(self):
        """(index, number, indent, content) of the next line that holds something, or None."""
        i = self.at
        while i < len(self.lines):
            number, raw = self.lines[i]
            if _significant(raw):
                return i, number, _indent(raw, number), raw.strip()
            i += 1
        return None

    def document(self):
        first = self._next()
        if first is None:
            return None
        value = self._node(first[2])
        rest = self._next()
        if rest is not None:
            raise YamlError(f"line {rest[1]}: this line is indented less than the lines above it belong to, or it is not `key: value`")
        return value

    def _node(self, indent):
        i, number, found, content = self._next()
        if found != indent:
            raise YamlError(f"line {number}: wrong indentation")
        if content == "-" or content.startswith("- "):
            return self._list(indent)
        if _key_and_rest(content, number) is not None:
            return self._mapping(indent)
        self.at = i + 1
        following = self._next()
        if following is not None and following[2] > indent:
            raise YamlError(f"line {following[1]}: text that goes on over several lines. Use | or put it on one line")
        return _value(content, number)

    def _block_text(self, header, parent, number):
        """The text after | or >. `parent` is the indentation of the line that holds the key."""
        m = re.match(r"([|>])([-+]?)\s*(#.*)?$", header)
        if not m:
            raise YamlError(f"line {number}: after | or > only - or + may follow")
        style, chomp = m[1], m[2]
        taken, block = [], None
        while self.at < len(self.lines):
            n, raw = self.lines[self.at]
            if raw.strip() == "":
                taken.append(""); self.at += 1; continue
            ind = _indent(raw, n)
            if ind <= parent:
                break
            if block is None:
                block = ind
            if ind < block:
                raise YamlError(f"line {n}: this line of the text block starts further left than its first line")
            taken.append(raw[block:]); self.at += 1
        while taken and taken[-1] == "":
            taken.pop()
        if style == "|":
            text = "\n".join(taken)
        else:
            text, previous_blank = "", True
            for line in taken:
                if line == "":
                    text += "\n"; previous_blank = True
                else:
                    text += ("" if previous_blank else " ") + line; previous_blank = False
        if chomp != "-" and taken:
            text += "\n"
        return text

    def _after_key(self, rest, indent, number):
        """The value of a key whose line is at `indent`, with `rest` written after the colon."""
        if rest[:1] and rest[:1] in "|>":
            return self._block_text(rest, indent, number)
        if rest and not rest.startswith("#"):
            following = self._next()
            if following is not None and following[2] > indent and not rest.startswith(("[", "{", '"', "'")):
                if _key_and_rest(following[3], following[1]) is not None or following[3].startswith("- "):
                    raise YamlError(f"line {following[1]}: this line is indented too far. It stands under line {number}, which already has its value")
                raise YamlError(f"line {following[1]}: text that goes on over several lines. Write | after the colon of line {number}, or put it on one line")
            return _value(rest, number)
        following = self._next()
        if following is None:
            return None
        _, _, found, content = following
        if found > indent:
            return self._node(found)
        if found == indent and (content == "-" or content.startswith("- ")):
            return self._list(indent)
        return None

    def _mapping(self, indent):
        result = {}
        while True:
            following = self._next()
            if following is None:
                return result
            i, number, found, content = following
            if found < indent:
                return result
            if found > indent:
                raise YamlError(f"line {number}: this line does not start where the lines around it start. Lines that belong together start in the same column: look at the line above it too. If it goes on with the text of the line above, write | after that line's colon")
            if content == "-" or content.startswith("- "):
                return result
            pair = _key_and_rest(content, number)
            if pair is None or pair[0] is None:
                raise YamlError(f"line {number}: expected `key: value` here")
            key, rest = pair
            if key in result:
                raise YamlError(f"line {number}: the key {key!r} is written twice")
            self.at = i + 1
            result[key] = self._after_key(rest, indent, number)

    def _list(self, indent):
        result = []
        while True:
            following = self._next()
            if following is None:
                return result
            i, number, found, content = following
            if found < indent or not (content == "-" or content.startswith("- ")):
                if found > indent:
                    raise YamlError(f"line {number}: indented further than the lines it stands with")
                return result
            if found > indent:
                raise YamlError(f"line {number}: indented further than the list it stands in")
            rest = content[1:]
            inner = indent + 1 + (len(rest) - len(rest.lstrip(" ")))
            rest = rest.strip()
            if rest == "" or rest.startswith("#"):
                self.at = i + 1
                nxt = self._next()
                result.append(self._node(nxt[2]) if nxt is not None and nxt[2] > indent else None)
            elif rest == "-" or rest.startswith("- ") or _key_and_rest(rest, number) is not None:
                # The item starts on the dash's own line: read on as if the dash were spaces.
                self.lines[i] = (number, " " * inner + rest)
                result.append(self._node(inner))
            elif rest[:1] and rest[:1] in "|>":
                self.at = i + 1
                result.append(self._block_text(rest, indent, number))
            else:
                self.at = i + 1
                nxt = self._next()
                if nxt is not None and nxt[2] > indent and not rest.startswith(("[", "{", '"', "'")):
                    raise YamlError(f"line {nxt[1]}: text that goes on over several lines. Use | or put it on one line")
                result.append(_value(rest, number))
