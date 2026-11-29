# Zakwasek

Prywatny trener do ćwiczeń (Android, offline, bez kont). Kotlin + Jetpack Compose, minSdk 33.

## Build i instalacja

```fish
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Wymagania: JDK 17+ (działa na 25), Android SDK w `~/Android/Sdk` z platformą 37 (`local.properties`).

## Baza ćwiczeń

Źródło: [free-exercise-db](https://github.com/yuhonas/free-exercise-db) (Unlicense, domena publiczna).
Wybór, polskie nazwy, wzorce ruchu, sprzęt i wskazówki: `tools/exercises_pl.tsv`.

```fish
git clone --depth 1 https://github.com/yuhonas/free-exercise-db tools/.cache/fedb
python3 -I tools/build_exercises.py tools/.cache/fedb   # -> app/src/main/assets/exercises.json + img/*.webp
```

## Wymiana plików z laptopem

Katalog na telefonie: `/sdcard/Android/data/es.dudek.zakwasek/files/coach/`
(zweryfikowane na MIUI 14; zapasowo `adb exec-out run-as es.dudek.zakwasek …`).

- `profile.json` — miejsca i sprzęt (tworzony z domyślnego przy pierwszym uruchomieniu).
