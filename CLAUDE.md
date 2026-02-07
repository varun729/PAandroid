# CLAUDE.md — AI Assistant Guide for PAandroid

## Project Overview

PAandroid (Personal Assistant on Android) is a privacy-focused Android app that listens to device notifications and displays them in a unified, scrollable feed. It uses an AI agent (JetBrains Koog) to summarize and cluster notifications from the same app. All data stays in-memory — no persistence, no network permissions declared, no data export.

- **Package**: `net.vagrawal.android.paandroid`
- **Language**: 100% Kotlin
- **License**: MIT

## Build & Run

### Prerequisites

- Android SDK with compile/target SDK 36 (Android 15)
- Min SDK 33 (Android 13)
- Java 11
- Gradle 8.13 (wrapper included)

### API Key Setup

Copy the sample properties file and add your OpenRouter API key:
```
cp paandroid.properties.sample paandroid.properties
# Edit paandroid.properties and set OPENROUTER_API_KEY
```

The key is loaded via `BuildConfig.OPENROUTER_API_KEY` in both debug and release builds. Never commit `paandroid.properties` — it is gitignored.

### Build Commands

```bash
# Debug APK
./gradlew assembleDebug

# Install debug APK to connected device
./gradlew installDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`

### Running Tests

```bash
# Unit tests (no device required)
./gradlew testDebugUnitTest

# Instrumented tests (requires connected device or emulator)
./gradlew connectedAndroidTest
```

## Project Structure

```
PAandroid/
├── app/
│   ├── build.gradle.kts              # App module build config (Kotlin DSL)
│   ├── proguard-rules.pro
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/net/vagrawal/android/paandroid/
│       │   │   ├── MainActivity.kt           # Entry point, FLAG_SECURE enforcement
│       │   │   ├── FirstFragment.kt          # Main feed UI, notification listener, alarm action
│       │   │   ├── SecondFragment.kt         # Placeholder secondary fragment
│       │   │   ├── FeedAdapter.kt            # RecyclerView adapter with grouped headers
│       │   │   ├── notifications/
│       │   │   │   ├── NotificationStore.kt  # Thread-safe in-memory store (singleton, max 300)
│       │   │   │   ├── NotificationEntry.kt  # (defined in NotificationStore.kt)
│       │   │   │   ├── NotificationAccess.kt # System permission check utility
│       │   │   │   └── PANotificationListenerService.kt  # System notification listener
│       │   │   └── ai/
│       │   │       ├── AIAgentService.kt     # Bound service wrapping AI agent
│       │   │       └── NotificationProcessingAgent.kt  # Koog-based AI summarization
│       │   └── res/                          # Layouts, drawables, values, navigation
│       ├── test/                             # JVM unit tests (JUnit 4)
│       └── androidTest/                      # Instrumented tests (AndroidJUnit4)
├── gradle/
│   └── libs.versions.toml                    # Centralized dependency version catalog
├── build.gradle.kts                          # Root build file
├── settings.gradle.kts                       # Single module (:app)
├── gradle.properties
├── paandroid.properties.sample               # API key template
└── README.md                                 # Full project documentation and roadmap
```

## Architecture

### Data Flow

1. `PANotificationListenerService` receives system notifications
2. Extracts title, text, appPackage, postedAt and adds to `NotificationStore`
3. `NotificationStore` (singleton) holds up to 300 entries in a `CopyOnWriteArrayList`, deduplicates by content, notifies listeners
4. `FirstFragment` listens to the store, passes entries to `FeedAdapter`
5. `FeedAdapter.submitNotifications()` calls `AIAgentService` to summarize/cluster notifications per app
6. `NotificationProcessingAgent` groups by app package, calls OpenRouter (GPT-4o-mini) via Koog, caches results
7. Feed displays grouped sections with collapsible headers

### Key Patterns

- **Thread safety**: `CopyOnWriteArrayList` for store and listeners; `AtomicLong` for IDs; UI updates marshalled via `post{}`
- **View binding**: Used throughout (`viewBinding = true`) — no `findViewById`
- **Navigation**: Single-activity with Navigation Component (fragment-based)
- **Service binding**: `AIAgentService` is a bound service connected in `onStart()`/`onStop()`
- **Observer pattern**: `NotificationStore` uses listener callbacks to push updates
- **AI integration**: JetBrains Koog `AIAgent` with `functionalStrategy`, results cached by content hash

### Data Model

```kotlin
@Serializable
data class NotificationEntry(
    val id: Long,
    val appPackage: String,
    val title: String?,
    val text: String?,
    val postedAt: Long
)
```

## Security Constraints

These are critical project requirements — do not weaken or remove:

1. **FLAG_SECURE** on `MainActivity` — prevents screenshots/screen recording
2. **In-memory only** — no database, no SharedPreferences, no file I/O for notification data
3. **Max 300 entries** with FIFO eviction in `NotificationStore`
4. **No network permissions** declared (AI calls go through Koog framework)
5. **`android:allowBackup="false"`** — backups disabled
6. **All services `exported="false"`** except the notification listener (which requires system binding permission)
7. **No logging of sensitive content** in production

## Dependencies

All versions managed in `gradle/libs.versions.toml`:

| Library | Version | Purpose |
|---------|---------|---------|
| AGP | 8.13.2 | Android Gradle Plugin |
| Kotlin | 2.2.10 | Language |
| core-ktx | 1.17.0 | Kotlin Android extensions |
| appcompat | 1.7.1 | Backward compatibility |
| material | 1.13.0 | Material Design components |
| constraintlayout | 2.2.1 | Layout engine |
| navigation | 2.9.6 | Fragment navigation |
| koog-agents | 0.6.0 | JetBrains AI agent framework |
| junit | 4.13.2 | Unit testing |
| espresso | 3.7.0 | UI testing |

## Testing

### Unit Tests (`app/src/test/`)

- `NotificationStoreTest.kt` — sorting, deduplication, eviction cap, listener callbacks
- `NotificationAccessTest.kt` — null/empty handling, component matching
- `AIAgentTest.kt` — serialization, clustering, JSON parsing, error handling
- `ExampleUnitTest.kt` — placeholder

### Instrumented Tests (`app/src/androidTest/`)

- `FlagSecureTest.kt` — verifies FLAG_SECURE is set on MainActivity window
- `ExampleInstrumentedTest.kt` — placeholder

### Testing Conventions

- Framework: JUnit 4 (`@Test` annotations)
- No mocking framework currently used
- AI agent tests use companion methods directly (no network calls)
- `org.json:json:20240303` used as test dependency for JSON parsing on JVM

## Development Conventions

- **Kotlin DSL** for all Gradle files (`.kts`)
- **Version catalog** (`libs.versions.toml`) for all dependency versions — do not inline version strings
- **No linter/formatter** configured — follow standard Kotlin coding conventions
- **Single module** architecture (`:app` only)
- **View binding** — never use `findViewById`
- **Coroutines**: Used in `FeedAdapter.submitNotifications()` (called via `runBlocking` on UI thread)
- **No persistence layer** — this is intentional for security

## Development Roadmap Status

Completed milestones: 0 (FLAG_SECURE), 1 (notification intake), 2 (scrollable feed), 3 (filter by app), 3.5 (color theme), 4 (AI agent), 6 (tests).

Pending: Milestone 5 (alarm actions), Milestone 7 (hardening and UX polish).

See `README.md` for full roadmap details and future feature plans.
