# Weekly Calendar Specification

## Purpose

Defines the week-view calendar that guarantees the user completes all 4 routines within a calendar week (Monday–Sunday). This is the user's accountability view.

## Requirements

### Requirement: Display Current Week

The system MUST display a horizontal strip showing Monday through Sunday for the current week. The current day SHALL be visually highlighted. The week definition is Monday–Sunday (ISO 8601), resetting every Monday.

#### Scenario: User opens app on Wednesday

- GIVEN today is Wednesday, July 8, 2026
- WHEN the user opens the app to the home screen
- THEN the week strip shows "L M X J V S D" (Mon Tue Wed Thu Fri Sat Sun)
- AND Wednesday is highlighted as the current day
- AND Monday through Tuesday show past day styling
- AND Thursday through Sunday show future day styling

#### Scenario: User opens app on Monday (week reset)

- GIVEN today is Monday and the previous week had 3 completed workouts
- WHEN the user opens the app
- THEN the progress counter shows "0/4"
- AND all day cells are empty (no dots)
- AND the previous week's data is preserved in session history

#### Scenario: Week boundary crossing

- GIVEN today is Sunday and 3 workouts were completed this week (Mon–Sun)
- WHEN the clock passes midnight to Monday
- THEN the calendar now displays the new week starting Monday
- AND the progress counter resets to "0/4"
- AND the previous week's 3/4 is preserved in history

### Requirement: Show Daily Completion Status

Completed workout days MUST display a filled dot (●) on the calendar. Incomplete days SHALL show empty dots (○) or no dot. Days in the future SHALL show no indicator until reached.

#### Scenario: User completes a workout

- GIVEN the calendar shows 0/4 and today (Wednesday) is empty
- WHEN the user completes a D1 Pierna workout session
- THEN today's day cell shows a filled dot (●)
- AND the progress counter updates to "1/4"

#### Scenario: All four workouts completed

- GIVEN the progress counter shows "3/4"
- WHEN the user completes the final workout for the week
- THEN the progress counter shows "4/4"
- AND all 4 days with workouts show filled dots (●)

### Requirement: Two Workouts in One Day

If the user completes two workout sessions on the same day, the day SHALL show as completed (●) after the first session. The progress counter MUST count unique days, not workouts — so a second session on the same day does not increment the counter. Both sessions remain visible in session history.

#### Scenario: User does two workouts on the same day

- GIVEN the user completed D1 Pierna this morning (counter: 1/4)
- WHEN the user completes D2 Pecho/Hombro/Tríceps the same evening
- THEN the day cell still shows ● (already marked)
- AND the progress counter remains "1/4" (unique days)
- AND both sessions appear in history for that date

### Requirement: Free Day Selection

The user MAY choose any routine on any day — there is no fixed assignment. The calendar tracks only that a day was completed, not which routine was done.

#### Scenario: User skips a day and does two routines another day

- GIVEN the user skipped Tuesday (no workout)
- WHEN the user completes D3 Espalda/Bíceps on Wednesday
- THEN Wednesday shows ● and counter increments by 1
- AND Tuesday remains empty (○ or no indicator)

#### Scenario: User completes routines out of order

- GIVEN a fresh week (0/4)
- WHEN the user completes D4 Glúteos on Monday
- THEN Monday shows ● and counter shows "1/4"
- WHEN the user completes D1 Pierna on Wednesday
- THEN Wednesday shows ● and counter shows "2/4"
- AND the calendar does not enforce routine-to-day mapping
