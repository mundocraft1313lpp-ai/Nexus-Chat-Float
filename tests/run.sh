#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT
javac -d "$TMP" app/src/main/java/br/com/nexus/chatfloat/{Geometry,UrlPolicy}.java tests/LogicTest.java
java -cp "$TMP" br.com.nexus.chatfloat.LogicTest
