# SOAT — SAZ Office Attendance Tracker

An SAZ Office Attendance Tracker for Android 6.0+ (API 23+).

## Version
0.1

## Features
- Today overview with office-day progress and workdays remaining
- Office, Home, Leave and Holiday attendance statuses
- Monthly calendar with saved attendance indicators
- Office-days-per-week setting
- Monthly attendance summary and office-hours total
- Local persistence with Android SharedPreferences; no account or network required

## Build
GitHub Actions builds the debug and release APKs on every push to `main`.
The workflow publishes the installable APKs as the **SOAT v0.1** GitHub Release.

## Compatibility
- Minimum SDK: 23 (Android 6.0 Marshmallow)
- Target SDK: 35
- Java 17 / Gradle 8.9

The app is implemented natively in Java and uses platform UI components to keep the minimum Android version low.
