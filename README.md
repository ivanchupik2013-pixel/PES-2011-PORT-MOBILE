# ZUDIX-PSP

Проект Android-приложения на базе открытого эмулятора PPSSPP.

## Выбранный дизайн
Классическое меню PSP: сине-голубой фон с мягкими волнами, горизонтальные разделы и библиотека игр. Подробности — в [DESIGN.md](DESIGN.md).

## Структура
- `engine/ppsspp` — исходный код PPSSPP, подключённый как Git submodule.
- `.github/workflows/android-apk.yml` — ручная сборка Android APK через GitHub Actions.
- `DESIGN.md` — план интерфейса ZUDIX-PSP.

## Как запустить сборку
Сборка автоматически запускается после каждого обновления ветки `main`. Её также можно запустить вручную во вкладке **Actions** репозитория, выбрав **Build ZUDIX-PSP Android APK**.

Сборка пока использует оригинальный интерфейс PPSSPP. Название, иконка и меню ZUDIX-PSP будут изменены отдельным этапом.

## Получение исходников
```bash
git clone --recurse-submodules https://github.com/ivanchupik2013-pixel/PES-2011-PORT-MOBILE.git
```

## Лицензия и игры
PPSSPP — отдельный открытый проект. При распространении производных сборок необходимо соблюдать его лицензию и сохранять требуемые уведомления. Используйте только законно полученные копии игр.


---

# PES 2011 Android shell

The `app/` module contains the separate PES 2011 Android menu/import shell.

## Current implementation
- Landscape Android menu and team selection.
- User-selected ISO import into app-private storage.
- Basic ISO-9660 volume descriptor inspection.
- `app/src/main/java/com/zudix/pes2012demo/Ps2Engine.java` defines the interface between the app and a future embedded PS2 engine.

## Important status
The PES 2011 app does **not** contain an operational PS2 emulator yet. `Ps2Engine` is only an integration contract; it does not boot games. The ISO inspector is not a full PS2 disc validator. No BIOS or game image is bundled.

## Build the PES Android shell
Open the project in Android Studio or run `gradle :app:assembleDebug`. The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

The later engine integration must provide a real implementation of `Ps2Engine`, connect its video surface and lifecycle to the Android activity, and preserve the upstream emulator license notices. Users must supply their own legally obtained BIOS and game image.
