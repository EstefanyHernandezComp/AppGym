# Routine Templates Specification

## Purpose

Defines the 4 fixed-day split routine templates — the preset training plans available to the user. These are hardcoded and read-only in v1.

## Requirements

### Requirement: Display Four Fixed Routines

The system MUST display exactly 4 routine templates: D1 (Pierna), D2 (Pecho/Hombro/Tríceps), D3 (Espalda/Bíceps), and D4 (Glúteos). Each routine SHALL list its exercises in the predefined order with target sets and reps.

**D1 — Pierna** (6 exercises):
| Order | Exercise | Muscle Group | Target |
|-------|----------|--------------|--------|
| 1 | Sentadilla libre | Pierna | 4×8-12 |
| 2 | Prensa inclinada | Pierna | 3×10-12 |
| 3 | Peso muerto rumano | Pierna | 3×10-12 |
| 4 | Extensión de cuádriceps | Pierna | 3×12-15 |
| 5 | Curl femoral tumbado | Pierna | 3×12-15 |
| 6 | Gemelos en máquina | Pierna | 4×15-20 |

**D2 — Pecho/Hombro/Tríceps** (6 exercises):
| Order | Exercise | Muscle Group | Target |
|-------|----------|--------------|--------|
| 1 | Press banca plano | Pecho | 4×8-12 |
| 2 | Press inclinado mancuernas | Pecho | 3×10-12 |
| 3 | Cruces en polea alta | Pecho | 3×12-15 |
| 4 | Press militar barra | Hombro | 3×8-12 |
| 5 | Elevaciones laterales | Hombro | 3×12-15 |
| 6 | Extensión de tríceps en polea | Tríceps | 3×12-15 |

**D3 — Espalda/Bíceps** (6 exercises):
| Order | Exercise | Muscle Group | Target |
|-------|----------|--------------|--------|
| 1 | Jalón al pecho | Espalda | 4×8-12 |
| 2 | Remo en barra T | Espalda | 3×10-12 |
| 3 | Remo sentado en polea | Espalda | 3×10-12 |
| 4 | Pull-over en polea | Espalda | 3×12-15 |
| 5 | Curl barra recta | Bíceps | 3×10-12 |
| 6 | Curl martillo mancuernas | Bíceps | 3×12-15 |

**D4 — Glúteos** (6 exercises):
| Order | Exercise | Muscle Group | Target |
|-------|----------|--------------|--------|
| 1 | Hip thrust barra | Glúteo | 4×8-12 |
| 2 | Sentadilla búlgara | Glúteo | 3×10-12 |
| 3 | Patada de glúteo en polea | Glúteo | 3×12-15 |
| 4 | Abducción en máquina | Glúteo | 3×12-15 |
| 5 | Puente de glúteo | Glúteo | 3×15-20 |
| 6 | Peso muerto sumo | Glúteo | 3×10-12 |

#### Scenario: User opens app and browses routines

- GIVEN the app is opened for the first time
- WHEN the user navigates to the routines list
- THEN exactly 4 routines are displayed: D1 Pierna, D2 Pecho/Hombro/Tríceps, D3 Espalda/Bíceps, D4 Glúteos
- AND each routine shows its exercise count and target muscle groups

#### Scenario: User taps a routine to see its exercises

- GIVEN the routines list is displayed
- WHEN the user taps "D1 Pierna"
- THEN 6 exercises are displayed in the exact order defined above
- AND each exercise shows its target (sets×reps) and muscle group

#### Scenario: Routine with zero exercises (edge case)

- GIVEN the hardcoded data defines a routine with an empty exercise list
- WHEN the application renders that routine
- THEN the routine card SHOULD display "Sin ejercicios" (no exercises)
- AND it MUST NOT crash or hang
- NOTE: this SHOULD NOT occur in v1 since data is hardcoded at compile time

### Requirement: Read-Only Templates

The routine templates and their exercises MUST be read-only in v1. The user SHALL NOT add, remove, reorder, or edit exercises within a template.

#### Scenario: User cannot modify a routine template

- GIVEN the user is viewing D2 Pecho/Hombro/Tríceps
- THEN no edit, add, delete, or reorder controls are visible for the exercises
