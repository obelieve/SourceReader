#!/usr/bin/env bash
set -euo pipefail
channel=${1:-beta}
version=${2:?Specify plugin version}
args=()
case "$channel" in
  stable) ;;
  beta) args+=(-F channel=beta) ;;
  *) echo 'Expected stable or beta' >&2; exit 2 ;;
esac
xml_id=$(python3 - "$version" <<'PY'
import io,sys,zipfile,xml.etree.ElementTree as ET
with zipfile.ZipFile('SourceReaderPlugin.zip') as archive:
    with zipfile.ZipFile(io.BytesIO(archive.read('SourceReaderPlugin/lib/source-reader.jar'))) as jar:
        plugin=ET.fromstring(jar.read('META-INF/plugin.xml'))
if plugin.findtext('id')!='local.reader.sources' or plugin.findtext('version')!=sys.argv[1]:
    sys.exit('Unexpected plugin ID or version')
print(plugin.findtext('id'))
PY
)
echo "Verified $xml_id $version ($channel)"
if [[ ${3:-} == --check ]]; then exit 0; fi
: "${PUBLISH_TOKEN:?Missing Marketplace token}"
curl --fail-with-body --silent --show-error \
  -H "Authorization: Bearer $PUBLISH_TOKEN" -F "xmlId=$xml_id" \
  -F file=@SourceReaderPlugin.zip ${args[@]+"${args[@]}"} https://plugins.jetbrains.com/api/updates/upload
