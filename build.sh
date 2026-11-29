#!/usr/bin/env bash
set -e

echo "========================================================"
echo " Compiling Food Ordering Management System (LSPU OOP)"
echo "========================================================"

mkdir -p bin

find src -name "*.java" > sources.txt

if [ ! -s sources.txt ]; then
    echo "[ERROR] No Java source files found."
    rm -f sources.txt
    exit 1
fi

echo "Compiling Java sources..."
javac -encoding UTF-8 -d bin @sources.txt
rm -f sources.txt

echo "[SUCCESS] Build completed! Classes output to bin/"
echo "Run using: ./run.sh"
