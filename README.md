# MedTrack Pro

An Android medication and symptom diary built independently for Monash University's FIT2081 Assignment 3.

Patients can manage medications, log symptoms and review medication records in a calendar. A clinician dashboard summarizes records stored on the device. The app also includes drug-label lookup through openFDA and a Gemini-powered MedCoach screen.

The Kotlin app uses Jetpack Compose for its screens, ViewModels and repositories for data access, Room for local storage, and Retrofit for openFDA requests.

## Run the demo

Open this folder in Android Studio, sync Gradle and run the app on an API 35 or newer emulator. The portfolio copy starts with empty data files. Create a fictional account and add sample records to explore the calendar. Use fictional data only.

To try the Gemini integration, configure the `GEMINI_API_KEY` environment variable for the Gradle build. The Android build embeds that value in the app, so use a disposable demo key when testing locally.
