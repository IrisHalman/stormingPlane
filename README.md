# StormingPlane – Android Game

An Android arcade game built in Kotlin where you pilot a plane across 5 lanes, dodging incoming storm clouds and collecting coins. High scores are saved locally along with the GPS coordinates where they were achieved and can be explored on an interactive Google Map.

## Features

- **Two Control Modes**
  - **Button Mode:** On-screen controls to move the plane left and right between lanes.
  - **Sensor Mode:** Tilt the device left or right using the gravity sensor (with an accelerometer fallback) to steer.
- **5-Lane Arcade Gameplay**
  - You start with **3 lives**.
  - **Storm Cloud collision:** `-50` points and `-1` life.
  - **Coin collection:** `+20` points.
  - **Surviving / avoiding:** `+10` points.
  - Lose all 3 lives to end the run as a loss, or survive to the end to win.
- **Settings / Opening Screen**
  - Quick navigation buttons for **Button Mode**, **Sensor Mode**, and **High Scores**.
  - Welcome screen displaying the result of your last run (Win/Lose and final score).
- **High Scores & Map Screen**
  - Split into two fragments:
    - **Top 5 Scores List:** Displays the highest saved scores with a location button next to each entry.
    - **Google Map View:** Clicking a score's location button places a marker and zooms the camera to where that score was achieved.
  - Includes a menu button to return to the opening screen.
- **Location-Aware Persistence**
  - High scores and coordinates are stored locally using **DataStore**.
  - Uses **FusedLocationProviderClient** with runtime location permissions (gracefully handles denied permissions by saving scores without location data).

## Project Information

- **Presenter:** Iris Halman
- **Course:** User Interface Development
- **Lecturer:** Tom Cohen

## Tech Stack

- **Language:** Kotlin
- **Platform:** Android SDK
- **Persistence:** Jetpack DataStore
- **Location:** Google Play Services (`FusedLocationProviderClient`)
- **Maps:** Google Maps SDK for Android (`SupportMapFragment`)
- **Sensors:** Android `SensorManager` (`TYPE_GRAVITY` with `TYPE_ACCELEROMETER` fallback)
