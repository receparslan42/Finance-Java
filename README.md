# Finance (Java • Yahoo Finance API)

A simple Android app that displays real-time equity information from Yahoo Finance for a curated list of symbols. It reads tickers from `app/src/main/assets/Symbols.csv`, fetches quote data via Retrofit + RxJava, and presents it in a RecyclerView with clear market-open/closed indicators.

## Screenshots

| Home Page                                                              |
|------------------------------------------------------------------------|
| <img src="screenshots/home_screen.jpg" alt="Home Screen" width="300"/> |

## Features

- Fetches quote data from Yahoo Finance endpoints
- Displays symbol, name, price, and last update time
- Highlights market status with color-coded chips, based on the regular trading session
- Efficient list rendering with RecyclerView and ViewBinding
- Checks network connectivity while the screen is visible and shows a dialog when offline

## Tech Stack

- Android SDK: compile/target SDK 37, min SDK 28
- Language: Java 11
- UI: AppCompat, Material Components, ConstraintLayout, RecyclerView
- Networking: Retrofit, OkHttp, Gson converter
- Reactive: RxJava3, RxAndroid
- CSV parsing: OpenCSV

## Project Structure

- `app/src/main/java/com/receparslan/finance/view` — activities (entry: `MainActivity`)
- `app/src/main/java/com/receparslan/finance/adapter` — RecyclerView adapter
- `app/src/main/java/com/receparslan/finance/model` — data models (`Equity` maps Yahoo response)
- `app/src/main/java/com/receparslan/finance/service` — API interface (`YahooFinanceAPI`)
- `app/src/main/assets/Symbols.csv` — list of symbols fetched at runtime

## Requirements

- Android Studio (latest stable)
- Android SDK Platform 37 installed
- JDK 17 or newer to run Gradle (the app code targets Java 11)

## Build & Run

Android Studio
- Open the project folder and let Gradle sync.
- Select a device/emulator (API 28+), then Run.

Command line (Windows PowerShell)
```pwsh
# Build debug APK
.\gradlew assembleDebug

# Install to a connected device
.\gradlew installDebug
```

The debug APK is output to `app/build/outputs/apk/debug/`.

## Configuration

- Symbols list: edit `app/src/main/assets/Symbols.csv` (one symbol per line). The app sorts symbols alphabetically at startup.
- Permissions: Internet access is required and already declared in `AndroidManifest.xml`.

## Dependencies

Version references from `gradle/libs.versions.toml`:
- AppCompat `1.8.0`, Material `1.14.0`, Activity `1.13.1`, ConstraintLayout `2.2.2`
- RecyclerView `1.4.0`
- Retrofit `3.0.0`, Gson Converter `3.0.0`, RxJava3 Adapter `3.0.0`
- OkHttp `5.5.1`
- RxJava `3.1.12`, RxAndroid `3.0.2`
- OpenCSV `5.12.0`
- Testing: JUnit `4.13.2`, AndroidX Test JUnit `1.3.0`, Espresso `3.7.0`

## Data Source & Notice

- Data is retrieved from Yahoo Finance endpoints (`https://query1.finance.yahoo.com`).
- This project is for educational/demo purposes. Respect Yahoo Finance terms of use for production.

## License

This project is licensed under the MIT License — see [`LICENSE`](LICENSE) for details.