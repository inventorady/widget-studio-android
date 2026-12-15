package com.m3widgetstudio.app.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedWidgetDao {
    @Query("SELECT * FROM saved_widgets ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<SavedWidgetEntity>>

    @Query("SELECT * FROM saved_widgets ORDER BY lastUsedAt DESC")
    fun observeRecent(): Flow<List<SavedWidgetEntity>>

    @Query("SELECT * FROM saved_widgets WHERE isFavorite = 1 ORDER BY updatedAt DESC")
    fun observeFavorites(): Flow<List<SavedWidgetEntity>>

    @Query("SELECT * FROM saved_widgets ORDER BY updatedAt DESC")
    suspend fun getAllOnce(): List<SavedWidgetEntity>

    @Query("SELECT * FROM saved_widgets WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): SavedWidgetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: SavedWidgetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<SavedWidgetEntity>)

    @Query("DELETE FROM saved_widgets WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT COUNT(*) FROM saved_widgets")
    suspend fun count(): Int
}

@Dao
interface WidgetBindingDao {
    @Query("SELECT * FROM widget_bindings")
    fun observeAll(): Flow<List<WidgetBindingEntity>>

    @Query("SELECT * FROM widget_bindings")
    suspend fun getAllOnce(): List<WidgetBindingEntity>

    @Query("SELECT * FROM widget_bindings WHERE appWidgetId = :appWidgetId LIMIT 1")
    suspend fun getByAppWidgetId(appWidgetId: Int): WidgetBindingEntity?

    @Query("SELECT * FROM widget_bindings WHERE savedWidgetId = :savedWidgetId")
    suspend fun getBySavedWidgetId(savedWidgetId: String): List<WidgetBindingEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(binding: WidgetBindingEntity)

    @Query("DELETE FROM widget_bindings WHERE appWidgetId = :appWidgetId")
    suspend fun deleteByAppWidgetId(appWidgetId: Int)
}

@Dao
interface FolderDao {
    @Query("SELECT * FROM app_folders ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<FolderEntity>>

    @Query("SELECT * FROM app_folders ORDER BY updatedAt DESC")
    suspend fun getAllOnce(): List<FolderEntity>

    @Query("SELECT * FROM app_folders WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): FolderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: FolderEntity)

    @Query("DELETE FROM app_folders WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT COUNT(*) FROM app_folders")
    suspend fun count(): Int
}

@Dao
interface HabitNoteDao {
    @Query("SELECT * FROM habit_notes ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<HabitNoteEntity>>

    @Query("SELECT * FROM habit_notes ORDER BY updatedAt DESC")
    suspend fun getAllOnce(): List<HabitNoteEntity>

    @Query("SELECT * FROM habit_notes WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): HabitNoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: HabitNoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<HabitNoteEntity>)

    @Query("DELETE FROM habit_notes WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT COUNT(*) FROM habit_notes")
    suspend fun count(): Int
}

@Dao
interface TodoDao {
    @Query("SELECT * FROM todo_lists ORDER BY createdAt ASC")
    fun observeLists(): Flow<List<TodoListEntity>>

    @Query("SELECT * FROM todo_lists ORDER BY createdAt ASC")
    suspend fun getListsOnce(): List<TodoListEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertList(entity: TodoListEntity)

    @Query("DELETE FROM todo_lists WHERE id = :listId")
    suspend fun deleteList(listId: String)

    @Query("SELECT * FROM todo_tasks ORDER BY isCompleted ASC, updatedAt DESC")
    fun observeAllTasks(): Flow<List<TodoTaskEntity>>

    @Query("SELECT * FROM todo_tasks ORDER BY isCompleted ASC, updatedAt DESC")
    suspend fun getAllTasksOnce(): List<TodoTaskEntity>

    @Query("SELECT * FROM todo_tasks WHERE id = :id LIMIT 1")
    suspend fun getTaskById(id: String): TodoTaskEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTask(entity: TodoTaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTasks(entities: List<TodoTaskEntity>)

    @Query("DELETE FROM todo_tasks WHERE id = :id")
    suspend fun deleteTask(id: String)

    @Query("DELETE FROM todo_tasks WHERE listId = :listId")
    suspend fun deleteTasksByList(listId: String)

    @Query("SELECT COUNT(*) FROM todo_lists")
    suspend fun listCount(): Int
}

@Dao
interface WaterIntakeDao {
    @Query("SELECT * FROM water_intake WHERE dateKey = :dateKey LIMIT 1")
    fun observeByDate(dateKey: String): Flow<WaterIntakeEntity?>

    @Query("SELECT * FROM water_intake ORDER BY dateKey DESC LIMIT 14")
    fun observeHistory(): Flow<List<WaterIntakeEntity>>

    @Query("SELECT * FROM water_intake WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getByDateOnce(dateKey: String): WaterIntakeEntity?

    @Query("SELECT * FROM water_intake ORDER BY dateKey DESC LIMIT 14")
    suspend fun getHistoryOnce(): List<WaterIntakeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: WaterIntakeEntity)
}

@Dao
interface CountdownDao {
    @Query("SELECT * FROM countdowns ORDER BY targetMillis ASC")
    fun observeAll(): Flow<List<CountdownEntity>>

    @Query("SELECT * FROM countdowns ORDER BY targetMillis ASC")
    suspend fun getAllOnce(): List<CountdownEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: CountdownEntity)

    @Query("DELETE FROM countdowns WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT COUNT(*) FROM countdowns")
    suspend fun count(): Int
}

@Dao
interface TemplateDao {
    @Query("SELECT * FROM custom_templates ORDER BY isFavorite DESC, isBuiltIn ASC, updatedAt DESC")
    fun observeAll(): Flow<List<CustomTemplateEntity>>

    @Query("SELECT * FROM custom_templates")
    suspend fun getAllOnce(): List<CustomTemplateEntity>

    @Query("SELECT * FROM custom_templates WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): CustomTemplateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: CustomTemplateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<CustomTemplateEntity>)

    @Query("DELETE FROM custom_templates WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT COUNT(*) FROM custom_templates")
    suspend fun count(): Int
}

@Dao
interface ColorThemeDao {
    @Query("SELECT * FROM custom_color_themes ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ColorThemeEntity>>

    @Query("SELECT * FROM custom_color_themes ORDER BY createdAt DESC")
    suspend fun getAllOnce(): List<ColorThemeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ColorThemeEntity)

    @Query("DELETE FROM custom_color_themes WHERE id = :id")
    suspend fun deleteById(id: String)
}
