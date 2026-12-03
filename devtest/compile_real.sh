#!/usr/bin/env bash
# Compile src/ against the real PTC jars copied from Creo's Common Files\text\java into lib/ (git-ignored).
set -euo pipefail
R="$(cd "$(dirname "$0")/.." && pwd)"; REL="${1:-11}"; W="$(mktemp -d)"; trap 'rm -rf "$W"' EXIT
CP="$(ls "$R"/lib/*.jar | tr '\n' ':')"
javac --release "$REL" -Xlint:all -cp "$CP" -sourcepath "$R/src" -d "$W" "$R/src/com/creotools/Main.java"
echo "OK: compiles against real jars (release $REL)"
