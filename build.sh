#!/usr/bin/env bash
# Builds activity_<ID>.jar and huffman_<ID>.jar with source files included.
set -euo pipefail
ID="${1:-XXXXXXX}"
cd "$(dirname "$0")"
rm -rf build && mkdir -p build/activity build/huffman

javac --release 17 -d build/activity activity/src/*.java
cp activity/src/*.java build/activity/
jar --create --file "activity_${ID}.jar" --main-class ActivitySelection -C build/activity .

javac --release 17 -d build/huffman huffman/src/*.java
cp huffman/src/*.java build/huffman/
jar --create --file "huffman_${ID}.jar" --main-class Main -C build/huffman .

echo "Built activity_${ID}.jar and huffman_${ID}.jar"
