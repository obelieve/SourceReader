#!/bin/bash
set -eu
cd "$(dirname "$0")"
ide="${1:-/Applications/Android Studio.app}"
if [[ -d "$ide/Contents/lib" ]]; then ide="$ide/Contents"; fi
mkdir -p build/classes
stage=$(mktemp -d build/package.XXXXXXXX)
trap 'rm -rf "$stage"' EXIT
mkdir -p "$stage/SourceReader/lib" "$stage/META-INF"
if [[ -n ${2:-} ]]; then
  bash release-tag.sh "v$2" >/dev/null
  sed "s|<version>[^<]*</version>|<version>$2</version>|" resources/META-INF/plugin.xml > "$stage/META-INF/plugin.xml"
else
  cp resources/META-INF/plugin.xml "$stage/META-INF/"
fi
javac -proc:none --release 17 -encoding UTF-8 -cp "$ide/lib/*" -d "$stage/classes" src/reader/*.java
jar cf "$stage/SourceReader/lib/source-reader.jar" -C "$stage/classes" reader -C "$stage" META-INF/plugin.xml LICENSE
(cd "$stage" && zip -q SourceReader.zip SourceReader/lib/source-reader.jar)
cp -R "$stage/classes/reader" build/classes/
mv "$stage/SourceReader.zip" SourceReader.zip
