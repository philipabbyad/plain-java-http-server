#!/usr/bin/env bash
# The whole "build tool", one step per line. This is roughly what
# `mvn package` does for you, minus dependency downloads and plugins.
set -euo pipefail
cd "$(dirname "$0")"

rm -rf out
mkdir -p out/classes out/test-classes

echo "1. compile   src/  -> out/classes"
javac -d out/classes $(find src -name '*.java')

echo "2. compile   test/ -> out/test-classes  (classpath includes the app classes)"
javac -d out/test-classes -cp out/classes $(find test -name '*.java')

echo "3. test"
java -cp out/classes:out/test-classes com.example.plainhttp.GreeterTest

echo "4. package   out/classes -> out/app.jar  (manifest records the Main-Class)"
jar --create --file out/app.jar --main-class com.example.plainhttp.Main -C out/classes .

echo "Done. Run it with:  java -jar out/app.jar"
