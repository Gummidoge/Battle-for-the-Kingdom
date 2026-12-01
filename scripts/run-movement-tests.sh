#!/usr/bin/env bash

set -euo pipefail

cd "$(dirname "$0")/.."

TEST_DIR=$(mktemp -d)
trap 'rm -rf "$TEST_DIR"' EXIT

mkdir -p "$TEST_DIR/model"
mkdir -p "$TEST_DIR/exception"
mkdir -p "$TEST_DIR/out"

for file in tests/fixtures/model/*.java.stub; do
    name=$(basename "$file" .stub)
    cp "$file" "$TEST_DIR/model/$name"
done

for file in tests/fixtures/exception/*.java.stub; do
    name=$(basename "$file" .stub)
    cp "$file" "$TEST_DIR/exception/$name"
done

cp tests/fixtures/MovementControllerTest.java.stub \
    "$TEST_DIR/MovementControllerTest.java"

echo "========================================"
echo " Isolated Movement Controller Tests"
echo "========================================"
echo "Using temporary model fixtures."
echo ""

javac -d "$TEST_DIR/out" \
    "$TEST_DIR"/model/*.java \
    "$TEST_DIR"/exception/*.java \
    src/service/Pathfinder.java \
    src/service/MovementController.java \
    "$TEST_DIR/MovementControllerTest.java"

java -cp "$TEST_DIR/out" MovementControllerTest
