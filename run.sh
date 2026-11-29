#!/usr/bin/env bash

if [ ! -f "bin/com/foodorder/Main.class" ]; then
    echo "[INFO] Binaries not found. Running build.sh first..."
    ./build.sh
fi

java -Dfile.encoding=UTF-8 -cp bin com.foodorder.Main
