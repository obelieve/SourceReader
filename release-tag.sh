#!/usr/bin/env bash
set -eu
tag=${1:-}
n='(0|[1-9][0-9]*)'
if [[ ! $tag =~ ^v$n\.$n\.$n(-beta\.[1-9][0-9]*)?$ ]]; then
  echo 'Expected v1.2.3 or v1.2.3-beta.1' >&2
  exit 1
fi
channel=stable
if [[ $tag == *-beta.* ]]; then channel=beta; fi
echo "version=${tag#v}"
echo "channel=$channel"
