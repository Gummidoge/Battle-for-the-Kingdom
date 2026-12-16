#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
BUILD_DIR=$(mktemp -d)
trap 'rm -rf "$BUILD_DIR"' EXIT
javac -d "$BUILD_DIR" src/model/*.java src/exception/*.java src/service/*.java src/app/Main.java src/app/ConsoleGame.java src/app/VisualGame.java tests/ConsoleGameFullMatchTest.java tests/CharacterArtTest.java
java -Djava.awt.headless=true -cp "$BUILD_DIR" ConsoleGameFullMatchTest
java -Djava.awt.headless=true -cp "$BUILD_DIR" CharacterArtTest
echo 'PASS: Console full match, Swing compile, all six illustrated sprites'
