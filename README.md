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

### Milestone 0: Baseline and Safety
- Enforce no screenshots when the app is visible (FLAG_SECURE).
- Do not declare any network permissions.
- Keep all data in-memory initially; no persistence outside app process.

### Milestone 1: Notification Intake (Read-Only)
- Implement a `NotificationListenerService` to receive new notifications (user will need to grant listener access in system settings).
- Extract minimal safe fields: app package, posted time, title, text snippet.
- Store entries in a thread-safe in-memory store exposed to UI as read-only stream.

### Milestone 2: Scrollable Unified Feed
- Update the main screen to show a scrollable list of sections per app with items underneath (initially: simple flat list with app headers inline; can iterate later).
- Tapping an item: no external navigation yet; only UI feedback.

### Milestone 3: Actions – Set Alarm (Local-Only)
- Provide a simple action button to set an alarm using `AlarmClock.ACTION_SET_ALARM` intent.
- No data leaves the device; action stays within system alarm app.

### Milestone 4: Tests
- Unit tests for the in-memory store (add/clear/order/group behavior).
- Instrumented test to verify `FLAG_SECURE` is enabled on `MainActivity` window.

### Milestone 5: Hardening and UX polish (Next)
- Sectioned list by application with headers.
- Settings screen to enable/disable categories.
- Optional persistence with encrypted storage (only if required and approved).
- Clear affordance to pause notification intake.

### Security Notes
- Avoid logging sensitive content in production builds.
- No network stack and no exporting of components (except required listener binding).
- Minimize data retained; keep in-memory only for v0.1.

### Done in this iteration
- Add `FLAG_SECURE` to prevent screenshots.
- Implement basic notification listener and in-memory store.
- Show a simple textual feed in the first fragment.
- Add a button to open the system alarm creation flow.
- Add unit/instrumented tests for store and security flag.