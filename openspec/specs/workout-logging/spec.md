# Workout Logging Specification

## Purpose

Defines the core workout session flow: selecting a routine, recording weight per exercise, and completing the session. This is the primary user interaction in the gym.

## Requirements

### Requirement: Start a Workout Session

The user MUST be able to select any routine template and begin a workout session. The session SHALL display every exercise from the routine with its target (sets×reps) and a weight input field.

#### Scenario: User starts a workout from a routine

- GIVEN the user is viewing D1 Pierna details
- WHEN the user taps "Iniciar entrenamiento" (Start workout)
- THEN a new workout session is created with status IN_PROGRESS
- AND the session shows all 6 exercises in order with target sets×reps
- AND each exercise has a kg weight input field pre-filled as empty

#### Scenario: User starts a workout from the calendar (quick-start)

- GIVEN the weekly calendar shows today as an empty day
- WHEN the user taps today's day cell and selects D1 Pierna
- THEN a new workout session is created for D1 with status IN_PROGRESS
- AND the exercise list is displayed immediately

### Requirement: Record Weight Per Exercise

During an active session, the user MUST be able to record weight (kg) for each exercise. The system SHALL accept positive decimal values up to 999.9 kg.

#### Scenario: User records weight for an exercise

- GIVEN a workout session for D1 Pierna is IN_PROGRESS
- AND the user is viewing exercise "Sentadilla libre" with target 4×8-12
- WHEN the user enters "80" in the weight field and confirms
- THEN the weight is recorded as 80.0 kg for that exercise
- AND the system navigates to the next exercise

#### Scenario: User leaves weight blank and moves to next exercise

- GIVEN a workout session is IN_PROGRESS
- WHEN the user navigates to the next exercise without entering a weight
- THEN the current exercise weight remains unrecorded (null)
- AND the session remains IN_PROGRESS

#### Scenario: Invalid weight input

- GIVEN the weight input field is active
- WHEN the user enters a negative value or "abc"
- THEN the system MUST reject the input and show a validation error
- AND the weight field resets to its previous valid value

### Requirement: Complete a Workout Session

The user SHALL be able to complete a session once at least one exercise has a recorded weight. On completion, the system MUST persist the session with date, routine FK, and each exercise's weight_kg.

#### Scenario: User completes a full workout

- GIVEN all 6 exercises in D1 have weights recorded
- WHEN the user taps "Finalizar entrenamiento" (Finish workout)
- THEN the session status changes to COMPLETED
- AND a summary screen shows each exercise name and recorded weight
- AND the session is persisted with date, routine_id, and all weight values

#### Scenario: User completes with partial weights

- GIVEN only 3 of 6 exercises have weights recorded
- WHEN the user taps "Finalizar entrenamiento"
- THEN the session status changes to COMPLETED
- AND exercises without weights are saved with weight=null
- AND the summary shows recorded weights and marks unrecorded exercises as "Sin registro"

#### Scenario: User exits app mid-session (interruption)

- GIVEN a workout session is IN_PROGRESS with weights recorded for 2 exercises
- WHEN the app goes to the background (user presses home or switches apps)
- THEN the session persists as IN_PROGRESS (draft)
- AND when the user returns to the app, the session is available to resume from the last exercise
- AND the user MAY also discard the draft from the session list

#### Scenario: User discards an incomplete session

- GIVEN an IN_PROGRESS session exists with 2 recorded exercises
- WHEN the user taps "Descartar" (Discard) and confirms
- THEN the session and all recorded weights are deleted permanently

### Requirement: View Session History

Past completed sessions MUST be accessible. Each entry SHALL show date, routine name, and per-exercise weights recorded.

#### Scenario: User views past sessions

- GIVEN 3 completed sessions exist from previous days
- WHEN the user navigates to the history list
- THEN all 3 sessions are displayed with date and routine name
- AND tapping a session reveals each exercise with its recorded weight
