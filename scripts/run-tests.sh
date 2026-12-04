#!/usr/bin/env bash

set -euo pipefail

cd "$(dirname "$0")/.."

BUILD_DIR=$(mktemp -d)
trap 'rm -rf "$BUILD_DIR"' EXIT

echo "========================================"
echo " Battle for the Kingdom - Automated Tests"
echo "========================================"

javac -version

echo ""
echo "Running pathfinding tests..."

javac -d "$BUILD_DIR" \
    src/service/Pathfinder.java \
    tests/PathfinderTest.java

java -cp "$BUILD_DIR" PathfinderTest

if [[ -f tests/ExceptionTest.java ]]; then

    echo ""
    echo "Running exception tests..."

    javac -d "$BUILD_DIR" \
        src/exception/*.java \
        tests/ExceptionTest.java

    java -cp "$BUILD_DIR" ExceptionTest

else
    echo "SKIPPED: Exception suite not available."
fi

echo ""
echo "========================================"
echo " All executed test suites passed!"
echo "========================================"
