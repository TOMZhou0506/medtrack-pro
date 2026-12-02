# MedTrack Pro

An Android diary for medications and symptoms. Mark a medication as taken on the **Today** screen and the calendar updates with it. Log a symptom with its severity and a note to keep a history you can revisit.

**MedCoach** looks up drug labels by brand name using openFDA. It also integrates with Gemini to generate a short tip about keeping up with a medication routine.

Built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Room** and **Retrofit**.

## App tour

<table>
  <tr>
    <td width="230"><img src="docs/screenshots/today.png" width="210" alt="Today schedule with three medications, one marked as taken and another expanded to show details"></td>
    <td valign="top"><h3>Today</h3><p>Medications appear in scheduled time order. In this example, Metformin has been marked as taken and the count reads <b>1 of 3</b>. Tap <b>Undo</b> to reverse the entry, or expand a medication to see its frequency, type and notes.</p></td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/calendar.png" width="210" alt="December 2 selected in the calendar with the same one-of-three daily count"></td>
    <td valign="top"><h3>Calendar</h3><p>Select December 2 and the same <b>1 of 3</b> appears in the daily summary. Dots identify days with records. The monthly summary counts complete, partial and zero-marked days for the month on screen.</p></td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/symptoms.png" width="210" alt="Symptom entry form above a saved headache entry with severity five out of ten and a timestamp"></td>
    <td valign="top"><h3>Symptoms</h3><p>Choose a category, set the severity and add a note. The history keeps the timestamp alongside the patient's own words, such as the headache entry shown here.</p></td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/medcoach.png" width="210" alt="MedCoach showing an openFDA label result for Metformin with dosage and administration text"></td>
    <td valign="top"><h3>MedCoach</h3><p>Choose a medication from the schedule or enter a name to search openFDA. In this result, the label includes dosage and administration text. The purpose and warnings fields display <b>Not available</b>.</p><p>A separate action uses Gemini to generate a short adherence tip from the medication list and recent symptom history. Generated tips are saved locally for later review.</p></td>
  </tr>
</table>

A clinician dashboard also summarises records stored on the device.

## How it works

In the original coursework version, marking a medication updated the schedule, and a separate save button copied the counts to the calendar. Leaving the screen between those actions could leave the calendar out of date.

The portfolio version saves both changes in [one Room transaction](app/src/main/java/com/xiaoyu/s35484632/medtrack/data/repository/MedicationRepository.kt). Marking or undoing an entry updates the medication, recounts the patient's marked items for today and writes the daily summary. Historical entries store the day's counts. A saved day with zero marked items remains distinguishable from a day with no record.

An [Android instrumentation test](app/src/androidTest/java/com/xiaoyu/s35484632/medtrack/DailySummaryTest.kt) marks one medication, adds a second, undoes the first mark and reopens the database. It checks that the calendar retains a single record with zero of two marked.

## Run the demo

1. Open the repository in Android Studio, sync Gradle and run the app on an Android API 35 or newer emulator or device.
2. On the login screen, select **Create new account**. Use fictional details and note the **Patient ID** shown after registration. A fresh install starts with an empty dataset.
3. Sign in with that ID and your password. Add two medications with different scheduled times, mark one as taken and open **Calendar**. Today's summary should show one of two.
4. Return to **Today**, tap **Undo** and reopen the calendar to see the count change to zero of two.

Drug-label lookup requires internet access. To try Gemini tips, set the `GEMINI_API_KEY` environment variable for the Gradle build and rebuild the app. The key is embedded in that local build. Use a disposable demo key and fictional entries, as generating a tip sends medication and symptom information to Gemini.

## Background

I built MedTrack Pro as my individual **FIT2081 Mobile Application Development** assignment at Monash University. When I revisited it for my portfolio, I redesigned the patient home screen around the day's schedule, connected the calendar directly to tracking actions and added a persistence test for the revised workflow.
