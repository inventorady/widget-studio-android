# Database Schema (Room v4) — `M3Database`

Database file: `m3_widget_studio.db` (`version = 4`, `exportSchema = false`).

## Tables

1. **`saved_widgets`** (`SavedWidgetEntity`)
   - Stores user widget presets and independent instance configurations across 34 `WidgetCategory` values.
   - Columns added in Phase 9C (`MIGRATION_3_4`):
     - `borderWidthDp REAL NOT NULL DEFAULT 0.0`
     - `borderColorHex TEXT NOT NULL DEFAULT ''`
     - `backgroundStyle TEXT NOT NULL DEFAULT 'SOLID'`
     - `activeTodoListId TEXT NOT NULL DEFAULT ''`

2. **`widget_bindings`** (`WidgetBindingEntity`)
   - Maps `appWidgetId` (PK) to `savedWidgetId`, `providerKey`, `configSnapshotJson`, and `updatedAt`.
   - Retains an inline JSON snapshot so deleting a saved design in My Widgets never breaks placed home-screen widgets.

3. **`custom_folders`** (`CustomFolderEntity`)
   - Stores Phase 9A/9B interactive app folders, shapes (closed & opened morph), rotation/animation styles, app package lists (`appsCsv`), and custom palette styling.

4. **`habit_notes`** (`HabitNoteEntity`)
   - Daily habits and quick notes (`title`, `isHabit`, `completedToday`, `streakCount`, `lastCompletedDate`, `updatedAt`).

5. **`todo_lists`** (`TodoListEntity` — added in Room v4)
   - `id` (TEXT PK), `name` (TEXT), `sortOrder` (INTEGER), `createdAt` (INTEGER).

6. **`todo_tasks`** (`TodoTaskEntity` — added in Room v4)
   - `id` (TEXT PK), `listId` (TEXT), `title` (TEXT), `isCompleted` (INTEGER/BOOLEAN), `sortOrder` (INTEGER), `updatedAt` (INTEGER).

7. **`water_intake`** (`WaterIntakeEntity` — added in Room v4)
   - `dateKey` (TEXT PK, `yyyy-MM-dd`), `consumedMl` (INTEGER), `goalMl` (INTEGER), `unit` (TEXT: `"ml"` | `"oz"`), `updatedAt` (INTEGER).

8. **`countdown_events`** (`CountdownEntity` — added in Room v4)
   - `id` (TEXT PK), `title` (TEXT), `targetEpochMillis` (INTEGER), `accentHex` (TEXT), `createdAt` (INTEGER).

9. **`custom_templates`** (`CustomTemplateEntity` — added in Room v4)
   - `id` (TEXT PK), `name` (TEXT), `description` (TEXT), `category` (TEXT `TemplateCategory`), `isBuiltIn` (INTEGER/BOOLEAN), `isFavorite` (INTEGER/BOOLEAN), `configSnapshotJson` (TEXT), `createdAt` (INTEGER).
