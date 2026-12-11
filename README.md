# meydan

An Android 3DS frontend that looks and moves like a Windows Phone 8.1 app.
It is written from blank. Only the emulator core comes from Azahar, behind one
interface.

Status: step 1 and 2 of the build order. The repo skeleton, the token file and
the strings file are in place. The UI and the core are not built yet.

## Modules

| Module | Role |
|---|---|
| `app` | One activity. Wires `ui-metro` and `core-bridge`. Nothing else. |
| `ui-metro` | Tokens, widgets, pages, navigation, strings. It must not import the core. |
| `core-bridge` | The only place that knows the Azahar core. It must not import Compose. |
| `core` | Azahar core, as an unmodified git submodule. Not added yet. |

## Build

Needs JDK 17 and Android SDK 35.

```
./gradlew :app:assembleDebug
```

## Rules

- All numbers live in `ui-metro/src/main/kotlin/dev/meydan/ui/metro/MetroTokens.kt`.
- All user-visible text lives in `ui-metro/src/main/res/values/strings.xml`.
- Every size is scaled by `s = screenWidthDp / 480`.
- No Material, no AppCompat, no Android dialogs, menus, toasts, switches or
  progress widgets.
- Measure, then set the token. Do not change a number without a measurement.

## Verification

Targets and measured numbers: `design/bench.md`.

## License

meydan is licensed under GPLv3. See `LICENSE`.

The core is [Azahar](https://github.com/azahar-emu/azahar), GPLv3, used
unmodified as a submodule. See `NOTICE`.

Source of this build: https://github.com/jaxenisr/meydan
