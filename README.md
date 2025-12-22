# Personal Assistant on Android

## Goals
- Assist the phone owner with information in one place
- This app should create a scrollable page with information from all apps that the phone owner can simply scroll and read
  - Each app should have a separate heading, similar to start of a new section. The underlying items should be similar to buttons that can be clicked by the owner to take an action
  - Possible action is to set up a alarm

## What to do
- Any new notification on the phone should be read by this app
- Any information about the notification from the target application should be read by the app as well
- Follow strict security practices because the app will be tested on my active device and I don't want to get hacked

## What not to do
- Not interested in scraping all applications to find what happened in the past

## Security Concerns
- This app can access anything on the phone, including other apps data.
- Information doesn't need to flow out of this app, not even to other applications on the phone or on network
- The app should prevent any screenshots as well when the app is in view.

---

## Development Plan (v0.1 – 2025-12-20)

### Milestone 0: Baseline and Safety [ DONE ]
- Enforce no screenshots when the app is visible (FLAG_SECURE).
- Do not declare any network permissions.
- Keep all data in-memory initially; no persistence outside app process.

### Milestone 1: Notification Intake (Read-Only) [ DONE ]
- Implement a `NotificationListenerService` to receive new notifications (user will need to grant listener access in system settings).
- Extract minimal safe fields: app package, posted time, title, text snippet.
- Store entries in a thread-safe in-memory store exposed to UI as read-only stream.

### Milestone 2: Scrollable Unified Feed [ DONE ]
- Update the main screen to show a scrollable list of sections per app with items underneath (initially: simple flat list with app headers inline; can iterate later).
- Tapping an item: no external navigation yet; only UI feedback.

### Milestone 3: Filter notifications by app [ DONE ]
- User should be able to fold a section by clicking the section heading to hide the notifications from that app temporarily.

### Milestone 3.5: Fix the color theme [ DONE ]
- Change the color theme to match the system theme.

### Milestone 4: In comes AI Agent [ IN PROGRESS ]
- Build an AI agent based on JetBrains Koog (https://www.jetbrains.com/koog/, available on Maven Central) that consumes the notifications from apps
- The agent will consume the content from the notification to take an action, or do something else.
- For now, we will only change formatting of the notification text to be in a consistent format.
- When a notification entry is clicked, it will populate a JSON object in memory that can consumed by the app to take different type of actions. To start with we can start with JSON entries like - app name, sender name, message, notification time.
- If there are multiple notifications from the same app, then the AI agent should try to combine them into as few entries as possible, which will require some clustering logic.

### Milestone 5: Actions – Set Alarm (Local-Only)
- Provide a simple action button to set an alarm using `AlarmClock.ACTION_SET_ALARM` intent.
- No data leaves the device; action stays within system alarm app.

### Milestone 6: Tests
- Unit tests for the in-memory store (add/clear/order/group behavior).
- Instrumented test to verify `FLAG_SECURE` is enabled on `MainActivity` window.

### Milestone 7: Hardening and UX polish (Next)
- Sectioned list by application with headers.
- Settings screen to enable/disable categories.
- Optional persistence with encrypted storage (only if required and approved).
- Clear affordance to pause notification intake.

### Security Notes
- Avoid logging sensitive content in production builds.
- No network stack and no exporting of components (except required listener binding).
- Minimize data retained; keep in-memory only for v0.1.
  - In-memory notification store is capped to the most recent 300 entries to avoid unbounded growth.
  - Android backups are disabled (`android:allowBackup="false"`).
  - UI updates from notification callbacks are marshalled to the main thread to avoid thread-safety issues.

### Future Features
- Answer phone calls and take notes (voice recognition)
- Read notifications and combine information from multiple notifications to provide a single entry for the user
- Identify emails and take necessary action using Gmail/FastMail API
  - spam deletion
  - archive for payments
- When user clicks an entry, then the information from the entry should be pulled into a standard JSON (in memory) format that can be consumed by top-level actions in this app. The actions will only be enabled if applicable for a certain item. Actions can be, for example:
  - Set an alarm
  - Send a message to a contact (confirmation required)
  - Go to the corresponding app
  - Delete in the corresponding app (this should only be enabled for supported apps) (confirmation required)

---

## Build, Install, and Test on a Physical Android Device

The quickest path is to install a debug build on your phone. A release build is optional if you want a distributable APK.

### Option A — Android Studio (Debug APK)
1. Open this project in Android Studio.
2. From the top menu: Build → Build Bundle(s) / APK(s) → Build APK(s).
3. When the build finishes, Studio shows a notification with a “locate” link.
   - Output path: `app/build/outputs/apk/debug/app-debug.apk`.
4. Install on device:
   - Via USB: enable Developer options and USB debugging on the phone, connect via USB, then click Run in Studio, or install the APK using `adb install -r app/build/outputs/apk/debug/app-debug.apk`.
   - Without USB: share the APK to the phone (Drive/AirDrop/email), then open it and allow “Install unknown apps” for the app you use to open the file (Files/Drive/etc.).

### Option B — Command Line (Debug APK)
1. From project root:
   - macOS/Linux: `./gradlew assembleDebug`
   - Windows: `gradlew.bat assembleDebug`
2. APK path: `app/build/outputs/apk/debug/app-debug.apk`.
3. Install with ADB (USB debugging enabled on device):
   - Verify device: `adb devices` (should show the device as "device").
   - Install: `adb install -r app/build/outputs/apk/debug/app-debug.apk`.
   - Alternatively: `./gradlew installDebug` builds and installs in one step.

### Optional — Release APK (Signed)
Use Android Studio: Build → Generate Signed Bundle / APK → APK → create/select a keystore → choose `release` → finish.
The signed file will be at `app/build/outputs/apk/release/app-release.apk`.

### First‑run permissions and settings
- Notification access is required for the unified feed: Settings → Notifications → Notification access → enable for “PAandroid”.
- On Android 13+ accept the post-notifications permission prompt if shown on first launch.
- For stability on some OEMs, consider disabling battery optimizations for the app if notification capture is inconsistent.
 - In‑app shortcut: if access isn’t granted, the app’s first screen shows a button “Enable notification access” that opens the correct Settings page. After enabling, return to the app to see notifications.

### Running tests on a device (instrumented tests)
Instrumented tests (like `FlagSecureTest`) run on an emulator or connected device:
1. Connect a device with USB debugging enabled (or start an emulator).
2. In Android Studio: Run → Run ‘All Tests in …’ under `app/src/androidTest`, or use Gradle:
   - `./gradlew connectedAndroidTest`
3. Unit tests (host JVM) run without a device:
   - `./gradlew testDebugUnitTest`

### Finding and installing `adb` (Android Debug Bridge)
- Via Android Studio (recommended):
  - Android Studio → Preferences (Settings on Windows) → Appearance & Behavior → System Settings → Android SDK → SDK Tools tab.
  - Ensure “Android SDK Platform-Tools” is installed. `adb` path on macOS: `~/Library/Android/sdk/platform-tools/adb`.
- Via Homebrew on macOS (CLI):
  - `brew install android-platform-tools`
  - Binary is typically at `/opt/homebrew/bin/adb` (Apple Silicon) or `/usr/local/bin/adb` (Intel).
- Add to PATH (if needed):
  - Temporary (current shell): `export PATH="$HOME/Library/Android/sdk/platform-tools:$PATH"`
  - Permanent: add the same line to your shell profile (`~/.zshrc` for zsh, `~/.bashrc` or `~/.bash_profile` for bash), then `source` it or restart Terminal.
- Verify: `adb version` and `which adb` should work.
- If you set `ANDROID_SDK_ROOT` or `ANDROID_HOME`, `adb` is at `$ANDROID_SDK_ROOT/platform-tools/adb` or `$ANDROID_HOME/platform-tools/adb`.

### Troubleshooting
- If Gradle sync fails, install the required SDK/platform tools for compile/target SDK 36 in Android Studio.
- If `adb install` reports `INSTALL_FAILED_UPDATE_INCOMPATIBLE`, uninstall the existing app first or use `-r` to replace.
- If the APK won’t open from a file manager, enable “Install unknown apps” for that app in system settings.

---

## License

This project is licensed under the MIT License. See the `LICENSE` file for details.