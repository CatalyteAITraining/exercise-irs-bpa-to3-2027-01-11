#!/bin/sh
# The pipeline's secret scan: looks through the files of this folder for what looks like a key or a token.
# It ends with code 1 when it finds one. Its rules are gitleaks' own; .gitleaks.toml adds what to leave out.
set -e
if ! command -v gitleaks >/dev/null 2>&1; then
    if [ -n "$GITHUB_ACTIONS" ]; then . ci/get-gitleaks.sh
    else echo "gitleaks is not installed on this machine. Tell your trainer."; exit 127
    fi
fi
gitleaks dir . --no-banner --no-color --redact --verbose
