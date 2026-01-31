# Elevator Code Watch App

An Android Wear OS app that displays today's elevator code. The code changes daily and is generated deterministically based on the current date.

## Features

- Displays a 4-digit elevator code that changes daily
- Shows the current date
- Clean, readable interface optimized for watch screens
- Dark theme for better battery life

## How It Works

The app generates a consistent 4-digit code based on the current date. The code is calculated using a simple hash function that combines the year and day of year, ensuring:
- The same code is displayed for everyone on the same day
- The code changes automatically each day
- No internet connection required

## Building the App

### Using Android Studio

1. Open the project in Android Studio
2. Ensure you have Android SDK 34 installed
3. Connect a Wear OS device or emulator
4. Select your device from the device dropdown
5. Click Run (▶️) to build and install

### Deploying to Pixel Watch 3

See [DEPLOYMENT.md](DEPLOYMENT.md) for detailed instructions on deploying to a physical Pixel Watch 3.

**Quick steps:**
1. Enable Developer Mode on your watch (Settings → System → About → Tap Build number 7 times)
2. Enable ADB debugging in Developer options
3. Connect via USB or Wi‑Fi debugging
4. Build and run from Android Studio, or use `./gradlew assembleDebug && adb install app/build/outputs/apk/debug/app-debug.apk`

**Note:** You may need to add launcher icons. Android Studio can generate these automatically using the Image Asset Studio (right-click `res` → New → Image Asset).

## Requirements

- Android Studio Hedgehog or later
- Android SDK 34
- Wear OS device or emulator (API level 26+)
- Gradle 8.2+

## Project Structure

```
androidWatch/
├── app/
│   ├── src/main/
│   │   ├── java/com/elevatorcode/watch/
│   │   │   └── MainActivity.kt
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   └── activity_main.xml
│   │   │   └── values/
│   │   │       ├── strings.xml
│   │   │       └── colors.xml
│   │   └── AndroidManifest.xml
│   └── build.gradle
├── build.gradle
├── settings.gradle
└── README.md
```

## Customization

To modify the code generation algorithm, edit the `generateElevatorCode()` method in `MainActivity.kt`. The current implementation uses a simple modulo operation, but you can replace it with any deterministic algorithm you prefer.

## License

This project is open source and available for personal use.
