# App-Scheduler
This app lets users schedule launch of target app with a title, and execution time.   Users can: - Create new schedules - Edit existing schedules - Cancel schedules - Search schedules by title, app name or state  The app ensures exact alarms with `AlarmManager.setExactAndAllowWhileIdle` and maintains schedule data persistently with Room DB.
