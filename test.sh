#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"
mkdir -p build/classes
javac --release 8 -d build/classes src/main/java/io/offlinedecimal/kit/DecimalKit.java src/test/java/io/offlinedecimal/kit/DecimalKitTest.java
java -cp build/classes io.offlinedecimal.kit.DecimalKitTest
