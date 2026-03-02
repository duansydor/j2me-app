#!/bin/bash
rm -rf build && mkdir build
mkdir -p engine/jar
javac -source 7 -target 7 -cp bin/microemulator.jar:bin/stubs.java -d build src/*.java
jar cvfm engine/jar/game.jar src/manifest.mf -C build .
