#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p build/audio-tests
"$JAVA_HOME/bin/javac" -encoding UTF-8 --release 8 -d build/audio-tests $(find tests/audio -name '*.java') src/com/berkay/sokakbasket/GameAudio.java
"$JAVA_HOME/bin/java" -cp build/audio-tests com.berkay.sokakbasket.AudioLifecycleTest
