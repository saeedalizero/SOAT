# SOAT — SAZ Office Attendance Tracker

A native Android attendance tracker built entirely in **Kotlin** with **Jetpack Compose** and **Material 3 Expressive**.

## Features

- Single-page attendance dashboard (no bottom navigation)
- Check In / Check Out with saved times
- Office, Home, Leave and Holiday statuses
- Monthly calendar with selectable dates and attendance colors
- Monthly office-day target and animated wavy progress
- Home, Leave, Holiday and Office-hours summaries
- Configurable office days per week (1–5)
- Light and dark theme switch
- Material 3 Expressive 1.5.0 connected, morphing status and schedule toggles
- Emphasized typography for key dashboard figures and headings
- Compose-native vibrant time picker
- Accessible single-select toggle groups
- Calm spatial motion tuned for a frequently used productivity tool
- Local persistence with Android SharedPreferences; no account or network required

## Technology

- Kotlin 2.5.0 (no Java source files)
- Jetpack Compose 1.13
- Material 3 Expressive 1.5.0
- Android Gradle Plugin 9.4.0 / Gradle 9.6.0
- JDK 17
- Compile SDK 37.1; minimum SDK 24 (Android 7.0)

## Build

GitHub Actions builds debug and unsigned release APKs on every push to `main`.
The workflow uploads APKs as artifacts and publishes the **SOAT v0.5** GitHub Release.

## Storage

Attendance and theme settings are stored locally on the device using SharedPreferences.
