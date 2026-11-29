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

## Timer przerwy a MIUI — ustawienia na telefonie

Timer działa przy zgaszonym ekranie dzięki foreground service + dokładnemu alarmowi, ale MIUI potrafi
ubijać aplikacje w tle. Ustaw raz (nazwy z angielskiego MIUI 14):

1. **Settings → Apps → Manage apps → Zakwasek → Autostart** — włącz.
2. **Settings → Apps → Manage apps → Zakwasek → Battery saver** — **No restrictions**.
3. **Settings → Apps → Manage apps → Zakwasek → Notifications** — *Show notifications* włączone;
   w kanale **„Koniec przerwy”** włącz *Floating notifications* i *Lock screen notifications*.
4. **Recent apps** (kwadrat na pasku) → przytrzymaj kartę Zakwaska → **ikona kłódki** (Lock).
5. Dźwięk końca przerwy respektuje tryb cichy/DND telefonu; wibracja działa zawsze.
