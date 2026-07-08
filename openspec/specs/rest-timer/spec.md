# Rest Timer Specification

## Purpose

Defines the manual rest timer between exercises. The user starts it manually, it counts down from 90 seconds, and alerts when time is up.

## Requirements

### Requirement: Start Rest Timer

During an active workout session, the user MUST be able to start a rest timer manually. The default duration SHALL be 90 seconds. The timer SHALL display remaining time in MM:SS format.

#### Scenario: User starts timer between exercises

- GIVEN a workout session is IN_PROGRESS and the user just recorded weight for exercise 1
- WHEN the user taps the timer button
- THEN a 90-second countdown starts
- AND the display shows "01:30" and immediately begins decrementing

#### Scenario: Timer reaches zero

- GIVEN the timer is running with 1 second remaining
- WHEN the countdown reaches 00:00
- THEN an audio alert plays once
- AND the display shows "00:00" until dismissed or a new timer starts

### Requirement: Cancel Timer

The user MUST be able to cancel the timer at any point during the countdown. Cancelation SHALL stop the alert if it is currently playing.

#### Scenario: User cancels timer mid-countdown

- GIVEN the timer is running with "00:45" remaining
- WHEN the user taps the cancel/stop button
- THEN the timer stops immediately
- AND the display returns to the resting state (showing "01:30" ready for next use)

#### Scenario: User cancels during audio alert

- GIVEN the timer reached zero and the audio alert is playing
- WHEN the user taps the cancel button or the notification dismiss action
- THEN the audio alert stops immediately
- AND the timer resets to "01:30"

### Requirement: Timer in Background

If the user leaves the app while the timer is running, the timer SHALL continue in the background via an Android foreground notification. The notification MUST display remaining time and provide a cancel action. The audio alert SHALL fire even if the app is in the background.

#### Scenario: User switches apps during timer

- GIVEN the timer is running with "00:30" remaining
- WHEN the user presses home (app goes to background)
- THEN a persistent notification appears showing "Rest timer: 00:29...00:00"
- AND the notification includes a "Cancelar" (Cancel) action
- AND the countdown continues in the background

#### Scenario: Timer expires while app is in background

- GIVEN the timer is running in the background with "00:03" remaining
- WHEN the countdown reaches 00:00 while the app is backgrounded
- THEN the audio alert plays through the device speaker
- AND the notification updates to "Time's up" or dismisses after the alert

#### Scenario: User returns to app during background timer

- GIVEN the timer is running in the background via notification
- WHEN the user returns to the app (foreground)
- THEN the timer display resumes showing the accurate remaining time
- AND the notification is dismissed or updated

### Requirement: Restart Timer

The user MAY restart the timer from zero (after expiry) or from any paused state. Restarting SHALL reset the countdown to the default 90 seconds.

#### Scenario: User restarts timer after expiry

- GIVEN the timer reached 00:00 and the audio alert finished
- WHEN the user taps "Iniciar descanso" (Start rest) again
- THEN the timer resets to "01:30" and begins counting down

### Requirement: Notification Channel

Android 8.0+ requires a notification channel. The app MUST create a "Rest Timer" notification channel with importance HIGH to ensure the foreground notification is visible and the audio alert fires reliably.

#### Scenario: First timer use on Android 8+ device

- GIVEN the app is running on Android 8.0 or higher
- WHEN the user starts the rest timer for the first time
- THEN a "Rest Timer" notification channel is created with importance HIGH
- AND the foreground notification appears in the system notification shade
