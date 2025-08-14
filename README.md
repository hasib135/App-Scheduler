# App Scheduler

An Android app for creating, editing, and managing scheduled tasks with exact alarms, using AlarmManager and Room Database.

## Overview
This app lets users schedule launch of target app with a title, and execution time.  
Users can:
- Create new schedules
- Edit existing schedules
- Cancel schedules
- Search schedules by title, app name or state

The app ensures exact alarms with `AlarmManager.setExactAndAllowWhileIdle` and maintains schedule data persistently with Room DB.


## Features

- Create & Edit Schedules with title, app, and date/time
- Search by:
  - Title
  - App Name
  - Schedule State (e.g., Successful, Failed)
  - Scheduled Date & Time
- Cancel Schedules
- Persistent Storage using Room Database
- MVVM Architecture with LiveData & ViewModel
- Exact Alarms with Doze Mode handling


## Screenshots
...


## Tech Stack

- Language: Kotlin
- Architecture: MVVM
- Database: Room
- UI: XML layouts with Material Components
- Async: Kotlin Coroutines 
- Scheduling: AlarmManager
- Testing: JUnit4, MockK, Robolectric


### Prerequisites
- Android Studio Giraffe | 2022.3.1+
- JDK 11+
- Android SDK 28+

### Installation
1. Unzip the 'App Scheduler.zip' file
2. Open In Android Stuidio
3. Build & Run on a device/emulator (min SDK 26)
4. Permissions Required:
   - Exact alarm permission for Android 12+ (SCHEDULE_EXACT_ALARM)
   - Notification for Android 13+ 
   - Overlay over other apps
   - Disable battery optimization of the app or unrestrict app background usage for launching apps from background  
