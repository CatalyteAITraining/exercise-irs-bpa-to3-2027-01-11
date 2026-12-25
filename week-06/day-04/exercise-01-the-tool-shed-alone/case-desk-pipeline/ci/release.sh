#!/bin/sh
# The pipeline's last step: builds the jar of this commit and puts it in release/, where the next stage takes it.
set -e
./mvnw -B -q -DskipTests package
mkdir -p release
commit=$(git rev-parse --short HEAD)
cp target/tool-shed-*.jar "release/tool-shed-$commit.jar"
echo "RELEASED: release/tool-shed-$commit.jar"
