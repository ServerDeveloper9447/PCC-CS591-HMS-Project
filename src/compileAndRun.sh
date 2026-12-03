#!/bin/bash

if ! command -v javac >/dev/null 2>&1; then
    echo "Error: javac is required." >&2
    exit 1
fi

if ! command -v java >/dev/null 2>&1; then
    echo "Error: java is required." >&2
    exit 1
fi

current_dir="$(basename "$PWD")"

if [ "$current_dir" = "src" ]; then
    cd ..
fi

javac src/hospital/**/*.java
cd src
javac hospital/Main.java
java hospital/Main
