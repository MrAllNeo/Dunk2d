#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
: "${JAVA_HOME:?Set JAVA_HOME to a JDK}"
mkdir -p build/lifecycle-fixed
"$JAVA_HOME/bin/javac" -encoding UTF-8 --release 8 -d build/lifecycle-fixed $(find tests/lifecycle -name '*.java') src/com/berkay/sokakbasket/MainActivity.java
"$JAVA_HOME/bin/java" -cp build/lifecycle-fixed com.berkay.sokakbasket.ActivityStartupTest
