# TimeMate AI Development Roadmap

TimeMate AI is a portfolio-quality Android application focused on offline-first time and task planning. The app should feel polished, fast on low-end Android devices, and professionally organized from the first usable release.

This roadmap is the source of truth for what should be built, when it should be built, and what should remain as a placeholder until explicitly requested.

## Current Audit

The repository already contains:

- Kotlin Android app module.
- Jetpack Compose UI with Material 3 theme.
- Hilt application setup.
- Room database setup.
- Navigation Compose app shell.
- Feature folders for Home, Tasks, Calendar, Statistics, Settings, and AI.
- Task CRUD foundation through Room, repository, and ViewModel layers.
- Domain model and repository pattern for tasks.

Build verification is currently blocked on the local machine because Gradle, a Gradle wrapper, and the Android SDK are not available in the workspace.

## Product Boundaries

Build now:

- Offline-first task planning.
- Local task storage.
- Task CRUD data foundation only.
- Material 3 UI.
- Smooth, lightweight Compose interactions.
- Clean architecture and MVVM.

Create placeholders only:

- AI planner.
- Voice input.
- Cloud sync.
- Login.
- Team or collaboration flows.
- Google ADK integration.
- Widget.
- Notifications.
- Statistics calculations.

Do not implement until requested:

- Google ADK.
- Real AI inference or API calls.
- Voice recording or speech recognition.
- Remote backend.
- Authentication.
- Shared/team workspaces.
- Widgets.
- Notifications.
- Statistics calculations.

## Architecture

The project follows Clean Architecture with MVVM.

### UI Layer

Location:

- `app/src/main/java/com/timemate/ai/feature/*`
- `app/src/main/java/com/timemate/ai/ui/*`
- `app/src/main/java/com/timemate/ai/core/designsystem/*`

Responsibilities:

- Render Compose screens.
- Collect `StateFlow` from ViewModels.
- Send user events to ViewModels.
- Own temporary form state.
- Avoid direct database or repository access.

### ViewModel Layer

Location:

- `feature/<feature-name>/*ViewModel.kt`
- `feature/<feature-name>/*UiState.kt`

Responsibilities:

- Convert repository streams into immutable UI state.
- Handle user actions.
- Launch write operations in `viewModelScope`.
- Keep UI business decisions out of composables.

### Domain Layer

Location:

- `domain/model`
- `domain/repository`
- `domain/usecase`

Responsibilities:

- Own app-level models such as `Task`.
- Define repository contracts.
- Add use cases when business logic grows beyond simple ViewModel orchestration.

### Data Layer

Location:

- `data/local`
- `data/repository`

Responsibilities:

- Persist and observe local task data through Room.
- Map database entities to domain models.
- Remain offline-first by default.
- Hide Room implementation details behind repositories.

### Dependency Injection

Location:

- `di`

Responsibilities:

- Provide singleton database and DAO instances.
- Bind repository interfaces to implementations.
- Keep constructors injectable and testable.

## Folder Structure

```text
app/src/main/java/com/timemate/ai/
  core/
    designsystem/
      theme/
  data/
    local/
      dao/
      entity/
    repository/
  di/
  domain/
    model/
    repository/
    usecase/
  feature/
    ai/
    home/
    calendar/
    settings/
    statistics/
    tasks/
  navigation/
  ui/
    components/
```

Folder rules:

- `feature` contains screen-level UI and ViewModels.
- `domain` contains business models and contracts.
- `data` contains persistence and implementation details.
- `di` wires dependencies only.
- `core/designsystem` contains reusable styling and design primitives.

## Database Schema

Room database:

- Name: `timemate.db`
- Class: `TimeMateDatabase`
- Current version: `1`
- Migration: none required yet

### `tasks` table

| Column | Type | Required | Purpose |
| --- | --- | --- | --- |
| `id` | `TEXT` | Yes | Stable primary key. |
| `title` | `TEXT` | Yes | Main task label. |
| `description` | `TEXT` | Yes | Optional detail stored as empty string when blank. |
| `category` | `TEXT` | Yes | Task category. |
| `priority` | `INTEGER` | Yes | `1` low, `2` medium, `3` high. |
| `focusTask` | `INTEGER` | Yes | Boolean focus-task marker. |
| `dueDate` | `TEXT` | No | Optional date string for local queries. |
| `dueTime` | `TEXT` | No | Optional time string for local queries. |
| `estimatedDuration` | `INTEGER` | Yes | Estimated duration in minutes. |
| `repeatType` | `TEXT` | Yes | Repeat type placeholder value. |
| `trackStreak` | `INTEGER` | Yes | Boolean streak tracking marker. |
| `completed` | `INTEGER` | Yes | Boolean completion state. |
| `createdAt` | `INTEGER` | Yes | Creation timestamp. |

Sort behavior:

- `getAllTasks`.
- `getTodaysTasks`.
- `getFocusTask`.
- `getTasksByPriority`.

Future schema rules:

- Every schema change must bump the database version.
- Every non-trivial schema change must include a migration.
- Widget queries should read from the same local database.

## Navigation

Navigation Compose owns app routing.

Top-level bottom navigation routes:

- `home`
- `tasks`
- `calendar`
- `statistics`
- `settings`
- `ai`

Task feature routes:

- `tasks`
- All Phase 1 routes are top-level placeholder screens.

Future route rules:

- Keep top-level destinations stable.
- Use route objects/constants instead of raw string duplication.
- Keep feature-owned routes inside the feature package unless navigation becomes large enough for a dedicated graph package.

## Dependencies

Core Android:

- Android Gradle Plugin.
- Kotlin Android plugin.
- Kotlin Compose compiler plugin.
- KSP.

UI:

- Jetpack Compose.
- Compose BOM.
- Material 3.
- Compose Material Icons.
- Activity Compose.
- Navigation Compose.
- Lifecycle Runtime Compose.
- Lifecycle ViewModel Compose.

Persistence:

- Room Runtime.
- Room KTX.
- Room Compiler through KSP.
- Room Gradle plugin for schema export.

Dependency injection:

- Hilt Android.
- Hilt compiler through KSP.
- AndroidX Hilt ViewModel Compose integration.

Concurrency:

- Kotlin coroutines Android.

Dependency rules:

- Do not add networking until a future sync phase.
- Do not add AI dependencies until the AI phase is explicitly approved.
- Do not add authentication dependencies until login is explicitly approved.
- Prefer AndroidX and first-party Jetpack libraries.
- Avoid heavy UI libraries that increase startup cost or memory pressure.

## Performance Direction

Target device class:

- Low-end Android devices with around 3 GB RAM.

Rules:

- Keep screens lazy and state-driven.
- Avoid long-running work in composables.
- Keep Room queries simple and indexed when data grows.
- Prefer immutable UI state.
- Avoid unnecessary background services.
- Use release shrinking and resource shrinking.
- Add animations only when they improve clarity and remain lightweight.

## Development Phases

### Phase 1: Project Foundation

Goal:

- Establish the complete app foundation.

Deliverables:

- Android project structure.
- Gradle configuration.
- Hilt setup.
- Room setup.
- Navigation Compose setup.
- Material 3 light and dark theme.
- Bottom navigation.
- Placeholder screens for Home, Tasks, Calendar, Statistics, Settings, and AI.
- Navigation graph.
- Task entity, DAO, database, repository interface, repository implementation, ViewModels, and UI states.
- Reusable Material 3 components.

Acceptance criteria:

- Project compiles when Gradle and Android SDK are available.
- No AI, widget, notifications, or statistics calculations are implemented.
- All screens use placeholder UI.

### Phase 2: Task CRUD UI

Goal:

- Build the user-facing task workflows on top of the Phase 1 CRUD foundation.

Deliverables:

- Build verification once Android SDK and Gradle are available.
- Form validation polish.
- Delete confirmation.
- Empty, loading, and error states.
- Basic UI previews where useful.
- Repository and ViewModel tests.
- Room migration test if test tooling is available.

Connects from Phase 1:

- Uses the documented task schema and repository boundaries.
- Keeps all task behavior inside the existing Tasks feature.

### Phase 3: Task Planning UX

Goal:

- Improve the daily planning experience without adding AI.

Deliverables:

- Today view.
- Upcoming task grouping.
- Overdue indicator.
- Search and filters.
- Lightweight animations for completion, sorting, and screen transitions.
- Accessibility pass for labels, contrast, and touch targets.

Connects from Phase 2:

- Builds on stable task CRUD and local data streams.

### Phase 4: Calendar and Planning UX

Goal:

- Turn placeholder calendar and planning surfaces into useful local-first views.

Deliverables:

- Read upcoming tasks from Room.
- Support empty state.
- Keep rendering lightweight.

Connects from Phase 3:

- Reuses due date and upcoming-task logic from the planning UX.

### Phase 5: Offline-First Reliability

Goal:

- Make local data behavior resilient and portfolio-ready.

Deliverables:

- Database indexes as needed.
- Data backup strategy review.
- Import/export placeholder decision.
- Error handling patterns.
- App startup performance pass.

Connects from Phase 4:

- Ensures all planning surfaces depend on reliable local data.

### Phase 6: Future Expansion Placeholders

Goal:

- Prepare visible app areas for future AI, voice, and sync without implementing them.

Deliverables:

- AI placeholder refined as a static future screen.
- Settings placeholders for future preferences.
- Sync/login/team placeholders remain non-functional.

Connects from Phase 5:

- Adds future-facing UI only after the offline core is reliable.

### Phase 7: Portfolio Polish and Release Prep

Goal:

- Make the app presentable as a portfolio project.

Deliverables:

- Consistent visual system.
- Smooth but restrained animations.
- App icon polish.
- Screenshots.
- Release build configuration review.
- README showcase section.
- Known limitations section.

Connects from Phase 6:

- Polishes the full app experience while keeping future features clearly scoped.

## Phase Gate Rule

Only work on the active phase. Do not move to the next phase until explicitly requested.

Current active phase:

- Phase 1: Foundation and Architecture Baseline.

Phase 1 status:

- Implemented in this repository as documentation and status correction only.
