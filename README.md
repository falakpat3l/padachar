<p align="center"><img src="docs/logo.png" width="120" alt="padachar logo"></p>

# padachar

*padachar* means walking on foot. An offline step and food tracker for Android (formerly StrideLocal). No internet permission, no ads, no account. Your data stays on your phone.

| Home | Activity | Food | Settings |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/home.png" width="190" alt="Home"> | <img src="docs/screenshots/activity.png" width="190" alt="Activity"> | <img src="docs/screenshots/food.png" width="190" alt="Food"> | <img src="docs/screenshots/settings.png" width="190" alt="Settings"> |

<p align="center"><img src="docs/screenshots/widget.png" width="320" alt="Widget sizes"></p>

## Features

- Steps, distance and active calories from the phone's step sensor
- Walking vs running minutes
- A check mark and "Goal reached" when you hit your daily step goal, on Home and the widget
- Week, month and year charts with daily averages; days that reached the goal stand out
- Food log with common Indian dishes, one tap to add a food again, eaten vs burned, optional daily food goal
- Home screen widget (1x1 to 2x2): shows steps, distance or calorie deficit, your pick
- Optional move reminder, 7 am to 9 pm, and a once-a-day "Daily goal reached" notification
- Backup to a file, import from Google Fit (Health Connect)
- Black theme with your own accent colour
- Optional cycle tracking (off by default): log periods and symptoms, see the next period estimated, optional reminder
- Swipe between the tabs

## Install

1. Open [Releases](../../releases) on your phone.
2. Download the latest `Padachar-v...apk` and install it.
3. Set your profile and allow Physical activity.

If steps stop in the background, set the app's battery usage to Unrestricted.

## Build

Open in Android Studio and press Run, or `./gradlew assembleDebug`.

Kotlin, Jetpack Compose, Glance, Room, DataStore. Min Android 8, targets Android 16.

How the code is laid out: [HOW-IT-WORKS.md](HOW-IT-WORKS.md)
