# Exercise Catalog Specification

## Purpose

Defines the hardcoded exercise catalog — a read-only list of ~35 exercises available for v1. Each exercise has a name and a primary muscle group.

## Requirements

### Requirement: Exercise Data Structure

Each exercise in the catalog MUST have a unique name and exactly one muscle group. Valid muscle groups are: Pecho, Espalda, Hombro, Pierna, Bíceps, Tríceps, Glúteo. The catalog SHALL be hardcoded and read-only in v1.

#### Scenario: Query exercise by name

- GIVEN the exercise "Sentadilla libre" exists in the catalog
- WHEN the system looks up "Sentadilla libre"
- THEN it returns { name: "Sentadilla libre", muscle_group: "Pierna" }

#### Scenario: Query exercises by muscle group

- GIVEN the catalog is loaded
- WHEN the system queries all exercises where muscle_group = "Espalda"
- THEN it returns all exercises assigned to Espalda: Jalón al pecho, Remo en barra T, Remo sentado en polea, Pull-over en polea, Dominadas, Remo con barra, Peso muerto convencional

### Requirement: Complete Exercise Catalog (v1)

The system MUST include the following exercises hardcoded. Each exercise listed below SHALL appear in the catalog with the specified muscle group.

**Routine exercises** (24 — used in D1–D4 templates):

| Exercise | Muscle Group |
|----------|-------------|
| Sentadilla libre | Pierna |
| Prensa inclinada | Pierna |
| Peso muerto rumano | Pierna |
| Extensión de cuádriceps | Pierna |
| Curl femoral tumbado | Pierna |
| Gemelos en máquina | Pierna |
| Press banca plano | Pecho |
| Press inclinado mancuernas | Pecho |
| Cruces en polea alta | Pecho |
| Press militar barra | Hombro |
| Elevaciones laterales | Hombro |
| Extensión de tríceps en polea | Tríceps |
| Jalón al pecho | Espalda |
| Remo en barra T | Espalda |
| Remo sentado en polea | Espalda |
| Pull-over en polea | Espalda |
| Curl barra recta | Bíceps |
| Curl martillo mancuernas | Bíceps |
| Hip thrust barra | Glúteo |
| Sentadilla búlgara | Glúteo |
| Patada de glúteo en polea | Glúteo |
| Abducción en máquina | Glúteo |
| Puente de glúteo | Glúteo |
| Peso muerto sumo | Glúteo |

**Additional exercises** (13 — basic compounds not in routines, available for future use or reference):

| Exercise | Muscle Group |
|----------|-------------|
| Peso muerto convencional | Espalda |
| Dominadas | Espalda |
| Remo con barra | Espalda |
| Fondos en paralelas | Pecho |
| Press banca declinado | Pecho |
| Face pull | Hombro |
| Pájaro mancuernas | Hombro |
| Curl predicador | Bíceps |
| Patada de tríceps mancuerna | Tríceps |
| Zancadas mancuernas | Pierna |
| Gemelos sentado | Pierna |
| Encogimientos barra | Hombro |
| Press Arnold | Hombro |

#### Scenario: Catalog contains all required exercises

- GIVEN the application starts
- WHEN the exercise catalog is seeded
- THEN exactly 37 exercises are available
- AND all exercises have a non-empty name and a valid muscle_group from the allowed set

#### Scenario: Muscle group constraint

- GIVEN an exercise seed with muscle_group = "Abdominales" or any value outside the allowed set
- WHEN the catalog is loaded
- THEN the application MUST reject or fail fast at startup (compile-time safety preferred)

### Requirement: Read-Only Catalog (v1)

The exercise catalog MUST be read-only. No CRUD operations exist for exercises in v1.

#### Scenario: No exercise CRUD UI or API exists

- GIVEN the app is running v1
- THEN no screen, button, or endpoint allows creating, editing, or deleting exercises

### Requirement: v2 Extensibility (Design Constraint)

If a future v2 adds user-created exercises, the exercise entity SHOULD include a `source` column distinguishing seeds from user-added entries. Seeds MUST NOT be editable or deletable by the user. The catalog query MUST be able to filter by source.

#### Scenario: v2 migration readiness

- GIVEN a v2 requirement to support user-created exercises
- THEN the data model allows adding a `source` column with values 'seed' or 'user'
- AND seed exercises remain immutable
- AND user exercises support CRUD independently
