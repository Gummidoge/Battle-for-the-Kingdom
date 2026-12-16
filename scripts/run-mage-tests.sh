#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
BUILD_DIR=$(mktemp -d)
trap 'rm -rf "$BUILD_DIR"' EXIT
javac -d "$BUILD_DIR" src/model/*.java src/exception/*.java src/service/*.java tests/MageHealingIntegrationTest.java
java -cp "$BUILD_DIR" MageHealingIntegrationTest
