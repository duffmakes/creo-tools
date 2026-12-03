#!/usr/bin/env bash
# Off-Creo logic test: compiles src/ against hand-written PTC stand-ins (devtest/stubs) and runs
# every command against a fake session (nested assembly, repeated part, pre-set material,
# suppressed component, read-only part, missing material dir). Does NOT prove the real API names:
# for that, compile against the real jars with devtest/compile_real.sh.
set -euo pipefail
R="$(cd "$(dirname "$0")/.." && pwd)"; W="$(mktemp -d)"; trap 'rm -rf "$W"' EXIT
javac -d "$W/stubs" $(find "$R/devtest/stubs" -name '*.java')
mkdir -p "$W/root/build" "$W/matlib"; touch "$W/matlib/al6061.mtl"
javac --release 11 -Xlint:all -cp "$W/stubs" -sourcepath "$R/src" -d "$W/root/build/classes" "$R/src/com/creotools/Main.java"
javac -cp "$W/stubs:$W/root/build/classes" -d "$W/test" "$R/devtest/Harness.java"
cp "$R/creo-tools.properties" "$W/root/"; echo "material_dir=$W/matlib" > "$W/root/build/generated.properties"
TEMP="$W" java -cp "$W/stubs:$W/root/build/classes:$W/test" -Dmatdir="$W/matlib" Harness 2>/dev/null | grep -v '^\[creo-tools\]'
