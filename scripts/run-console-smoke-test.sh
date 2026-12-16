#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
BUILD_DIR=$(mktemp -d)
trap 'rm -rf "$BUILD_DIR"' EXIT
javac -d "$BUILD_DIR" src/model/*.java src/exception/*.java src/service/*.java src/app/Main.java src/app/ConsoleGame.java
printf 'select 4\nselect 1\nmove 1 0\nstatus\nend\nselect 4\nspecial\nend\nquit\n' | java -cp "$BUILD_DIR" app.Main > "$BUILD_DIR/console.out"
grep -q 'Cannot select that unit' "$BUILD_DIR/console.out"
grep -q 'Selected P1 Warrior' "$BUILD_DIR/console.out"
grep -q 'Moved to (1, 0)' "$BUILD_DIR/console.out"
grep -q 'Player 2.*turn' "$BUILD_DIR/console.out"
grep -q 'Warrior used Shield' "$BUILD_DIR/console.out"
grep -q 'Game exited' "$BUILD_DIR/console.out"
echo 'PASS: Console selection, invalid ownership, movement, turns, Shield and exit'
