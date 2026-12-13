#!/bin/bash
set -eu
cd "$(dirname "$0")"
ide="${1:-/Applications/Android Studio.app}"
mkdir -p build/classes build/SourceReaderPlugin/lib
javac -proc:none --release 17 -encoding UTF-8 -cp "$ide/Contents/lib/*" -d build/classes src/reader/*.java
jar cf build/SourceReaderPlugin/lib/source-reader.jar -C build/classes reader -C resources META-INF/plugin.xml
(cd build && zip -q ../SourceReaderPlugin.zip SourceReaderPlugin/lib/source-reader.jar)
