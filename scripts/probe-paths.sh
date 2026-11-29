#!/usr/bin/env bash
# Etap 1: sprawdza, którą drogą adb ma dostęp do plików aplikacji na telefonie.
set -u
PKG=es.dudek.zakwasek
EXT=/sdcard/Android/data/$PKG/files/coach
TMP=$(mktemp -d); trap 'rm -rf "$TMP"' EXIT

echo "== Uruchamiam aplikację (zapis probe.txt)"
adb shell am start -W -n $PKG/.MainActivity >/dev/null; sleep 2

echo "== A) external files: $EXT"
if adb pull "$EXT/probe.txt" "$TMP/ext.txt" >/dev/null 2>&1; then echo "   pull OK: $(cat "$TMP/ext.txt")"; else echo "   pull BŁĄD"; fi
echo "ping-ext $(date +%T)" > "$TMP/ping.txt"
if adb push "$TMP/ping.txt" "$EXT/ping.txt" >/dev/null 2>&1; then echo "   push OK"; else echo "   push BŁĄD"; fi

echo "== B) run-as (pamięć wewnętrzna)"
if out=$(adb exec-out run-as $PKG cat files/coach/probe.txt 2>&1) && [[ $out == zakwasek* ]]; then echo "   odczyt OK: $out"; else echo "   odczyt BŁĄD: $out"; fi
if echo "ping-int $(date +%T)" | adb shell "run-as $PKG sh -c 'cat > files/coach/ping.txt'" 2>&1; then echo "   zapis OK (sprawdź na ekranie po Odśwież)"; else echo "   zapis BŁĄD"; fi

echo "== Ponownie uruchamiam aplikację — na ekranie powinny być oba ping.txt"
adb shell am force-stop $PKG; adb shell am start -n $PKG/.MainActivity >/dev/null
