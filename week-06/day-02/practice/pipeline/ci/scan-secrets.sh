#!/bin/sh
# The secret scan: gitleaks' own rules, on the files of this folder. Ends with code 1 when it finds a key.
command -v gitleaks >/dev/null 2>&1 || { echo "gitleaks is not installed on this machine. Tell your trainer."; exit 127; }
gitleaks dir . --no-banner --no-color --redact --verbose
