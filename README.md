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