# Deploying to Pixel Watch 3

## Prerequisites

1. **Android Studio** - Make sure you have Android Studio installed with:
   - Android SDK Platform 34
   - Android SDK Build-Tools
   - Android SDK Platform-Tools (includes ADB)

2. **Watch Setup** - Enable Developer Mode on your Pixel Watch 3

## Step 1: Enable Developer Mode on Pixel Watch 3

1. Open **Settings** on your watch
2. Scroll down and tap **System**
3. Tap **About**
4. Tap **Build number** 7 times (you'll see a message "You are now a developer!")
5. Go back to **System** → **Developer options**
6. Enable:
   - **ADB debugging**
   - **Debug over Wi‑Fi** (optional, for wireless debugging)

## Step 2: Connect Watch to Computer

### Option A: USB Connection (Recommended for first time)
1. Connect your watch to your computer using a USB cable (you may need a USB-C adapter)
2. On your watch, when prompted, tap **Allow USB debugging** and check **Always allow from this computer**
3. Verify connection by running in terminal:
   ```bash
   adb devices
   ```
   You should see your watch listed

### Option B: Wi‑Fi Debugging (Wireless)
1. On your watch: **Settings** → **System** → **Developer options** → **Wireless debugging** → Enable
2. Note the IP address and port shown (e.g., `192.168.1.100:12345`)
3. On your computer, run:
   ```bash
   adb connect 192.168.1.100:12345
   ```
   Replace with your watch's IP and port
4. On your watch, tap **Allow** when prompted
5. Verify connection:
   ```bash
   adb devices
   ```

## Step 3: Build and Install the App

### Using Android Studio (Easiest):

1. **Open the project** in Android Studio
2. **Select your watch** as the deployment target:
   - In the toolbar, click the device dropdown
   - You should see your "Pixel Watch 3" listed
   - If not, make sure ADB connection is established (check `adb devices`)
3. **Build and Run**:
   - Click the green ▶️ (Run) button, or
   - Press `Shift + F10` (Windows/Linux) or `Control + R` (Mac)
4. Android Studio will:
   - Build the APK
   - Install it on your watch
   - Launch the app

### Using Command Line:

1. **Navigate to project directory**:
   ```bash
   cd /Users/maximodelvalle/Development/androidWatch
   ```

2. **Build the debug APK**:
   ```bash
   ./gradlew assembleDebug
   ```
   (On Mac/Linux, you may need: `chmod +x gradlew` first)

3. **Install on your watch**:
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```
   
   The `-r` flag reinstalls if the app already exists.

4. **Launch the app**:
   ```bash
   adb shell am start -n com.elevatorcode.watch/.MainActivity
   ```

## Step 4: Access the App on Your Watch

After installation, the app will appear in your watch's app drawer:
- Swipe up from the watch face
- Look for **"Elevator Code"** app
- Tap to open

**To access Settings:**
- Long-press anywhere on the main screen to open import/settings

## Troubleshooting

### Watch not detected by ADB

1. **Check USB connection**: Try a different cable or USB port
2. **Restart ADB server**:
   ```bash
   adb kill-server
   adb start-server
   adb devices
   ```
3. **Check watch settings**: Make sure ADB debugging is enabled
4. **Allow on watch**: When you connect, make sure to tap "Allow" on the watch's permission prompt

### Build errors

1. **Sync Gradle**: In Android Studio, click **File** → **Sync Project with Gradle Files**
2. **Clean and rebuild**: **Build** → **Clean Project**, then **Build** → **Rebuild Project**
3. **Check SDK version**: Ensure you have Android SDK Platform 34 installed

### App installs but won't open

1. **Check watch compatibility**: Pixel Watch 3 should support Wear OS apps
2. **View logs**:
   ```bash
   adb logcat | grep -i elevatorcode
   ```
3. **Uninstall and reinstall**:
   ```bash
   adb uninstall com.elevatorcode.watch
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```

### Wi‑Fi debugging disconnects

- Make sure watch and computer are on the same Wi‑Fi network
- Reconnect using: `adb connect IP:PORT` (same IP/port from watch settings)

## Building a Release APK (Optional)

For a release build (smaller size, optimized):

```bash
./gradlew assembleRelease
```

The APK will be at: `app/build/outputs/apk/release/app-release.apk`

**Note:** Release builds may require signing. For testing, debug builds work fine.

## Useful ADB Commands

- **List connected devices**: `adb devices`
- **View logs**: `adb logcat`
- **Uninstall app**: `adb uninstall com.elevatorcode.watch`
- **List installed packages**: `adb shell pm list packages | grep elevator`
- **Restart watch**: `adb reboot`
- **Take screenshot**: `adb exec-out screencap -p > screenshot.png`

## Next Steps

Once deployed, you can:
- Import codes manually in Settings
- Fetch codes from a JSON URL (make sure to use your computer's IP address for localhost servers)
- The app will display today's code automatically

Happy coding! 🎉
