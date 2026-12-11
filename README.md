# NCalculator

A simple, minimal black-themed calculator for Android. One screen, no
dependencies, no extra permissions — just a full keypad and an expression
display with a live result preview.

## Features

- **Arithmetic**: `+`, `−`, `×`, `÷`, decimals, percent (`%`), sign toggle (`±`),
  backspace, and all-clear
- **Correct operator precedence** (`2+3×4 = 14`) via a small recursive-descent
  parser in `MainActivity` — no expression libraries
- **Live preview**: the result updates as you type; division by zero and
  overflow show `Error` instead of crashing
- **Forgiving input**: one dot per number, operators replace each other instead
  of stacking, leading zeros collapse, and after `=` a digit starts fresh while
  an operator continues from the result
- **Minimal black UI**: pure-black theme with no action bar, custom-styled keys
  with ripple feedback, a fixed-height keypad, and a custom vector adaptive
  launcher icon
- **State-safe**: the current expression survives Activity recreation
  (e.g. process death) via `onSaveInstanceState`

## Requirements

| | |
| --- | --- |
| Min Android | 5.0 (API 21) |
| Compile / Target SDK | 36 / 34 |
| Language | Java 17 |
| Dependencies | None — Android framework only |

Package / application ID: `com.n.calculator`

## Building

Open the project root in **AIDE+** and build/run the `debug` variant, or import
it into **Android Studio** (AGP 8.13.0, JDK 17 or newer) and run the `:app`
module on a device or emulator.

## Project structure

```
app/src/main/
├── java/com/n/calculator/
│   └── MainActivity.java
├── res/
│   ├── layout/main.xml
│   ├── values/
│   ├── values-v21/
│   ├── drawable/
│   └── mipmap-anydpi-v26/, mipmap-mdpi/
└── AndroidManifest.xml
```

## License

Released under the [MIT License](LICENSE).
