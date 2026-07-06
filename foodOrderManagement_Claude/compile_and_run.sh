#!/bin/bash
# From the project root: ./compile_and_run.sh
ROOT="$(cd "$(dirname "$0")" && pwd)"
mkdir -p "$ROOT/out"
javac -sourcepath "$ROOT/src" -d "$ROOT/out" "$ROOT/src/Main.java" && java -cp "$ROOT/out" Main
