#!/bin/sh
# Puts the lists into target/, where the van's computer takes them. A stand-in for a release.
mkdir -p target && cp lists/* target/ && echo "SENT: $(ls lists | wc -l | tr -d ' ') file(s), now in target/"
