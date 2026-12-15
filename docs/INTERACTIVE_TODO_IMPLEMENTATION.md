# Interactive To-Do, Habit, Water & Focus Implementation

## Direct Home-Screen Execution (No Main App Launch Required)
All Phase 9C interactive productivity actions are implemented as Jetpack Glance `ActionCallback` classes in `app/src/main/java/com/m3widgetstudio/app/widget/WidgetActions.kt`, operating on Room/DataStore inside `M3WidgetStudioApp.container` and immediately calling `WidgetUpdateCoordinator.updateAll(context)`:

1. **Interactive Multi-List To-Do (`WidgetCategory.TODO_LIST`)**
   - `ToggleTodoTaskAction`: reads `WidgetActionKeys.TaskId`, flips `isCompleted` in `TodoRepository`, and refreshes the home widget.
   - `CycleTodoListAction`: reads `WidgetActionKeys.WidgetAppId`, cycles `activeTodoListId` on that specific widget instance (`saveForInstance`), allowing multiple home-screen To-Do widgets to track different lists independently.
   - Full list creation, task addition, completion toggling, list/task deletion, and filtering are available in `CustomizationStudioScreen` (`WidgetSourceKind.TODO_LIST`).

2. **Water Intake Tracker (`WidgetCategory.WATER_TRACKER`)**
   - `AddWaterAction`: supports `+250ml` / `+500ml` quick-add, `"unit"` toggle (`ml` / `oz`), and `"reset"` directly on the widget.
   - Backed by `WaterRepository` keyed by `yyyy-MM-dd` so daily progress resets automatically at date rollover while retaining daily history rows.

3. **Focus Timer (`WidgetCategory.FOCUS_TIMER`)**
   - `FocusTimerAction`: handles `"toggle"` (Start / Pause with timestamp-based `endEpochMillis` countdown), `"switch"` (Focus / Break switch incrementing daily completed count when a focus interval finishes), and `"reset"`.

4. **Habit Tracker (`WidgetCategory.HABIT_NOTE`) & Countdown (`WidgetCategory.COUNTDOWN`)**
   - `ToggleHabitAction` preserves existing streak tracking; `CycleCountdownAction` cycles saved events (`CountdownRepository`) right from the widget.
