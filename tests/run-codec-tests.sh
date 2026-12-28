#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT
if command -v javac >/dev/null 2>&1; then
  compiler=(javac)
else
  compiler=(java -m jdk.compiler/com.sun.tools.javac.Main)
fi
"${compiler[@]}" -encoding UTF-8 -d "$tmp" \
  app/src/main/java/zetaria/idioma/keyboard/GlyphCodec.java tests/GlyphCodecTest.java
java -cp "$tmp" zetaria.idioma.keyboard.GlyphCodecTest
