#!/bin/sh
# The dependency scan: builds the jar, then asks the OSV database about every library inside it. No job of the pipeline runs it yet.
# It needs the network, and OSV-Scanner 2.7.1: one file, free, no account. It ends with code 1 when it finds a weakness.
# It reads the jar and not pom.xml: pom.xml names only the libraries that we chose, and the jar holds all that we ship.
set -e
command -v osv-scanner >/dev/null 2>&1 || { echo "osv-scanner is not installed on this machine. Read dependency-scan.txt instead."; exit 127; }
./mvnw -B -q -DskipTests package
osv-scanner scan source --no-ignore --x-plugins java/archive target
