package com.m3widgetstudio.app.data.repository

import com.m3widgetstudio.app.data.local.db.HabitNoteDao
import com.m3widgetstudio.app.data.local.db.HabitNoteEntity
import com.m3widgetstudio.app.domain.model.HabitNoteItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class HabitNoteRepository(
    private val dao: HabitNoteDao
) {
    @Volatile
    private var hasSeeded = false

    fun resetSeedState() {
        hasSeeded = false
    }

    val allItemsFlow: Flow<List<HabitNoteItem>> =
        dao.observeAll().map { list ->
            val today = todayDateKey()
            list.map { entity ->
                val item = entity.toDomain()
                if (item.isHabit && item.completedToday && item.lastCompletedDate.isNotBlank() && item.lastCompletedDate != today) {
                    item.copy(completedToday = false)
                } else {
                    item
                }
            }
        }

    suspend fun ensureSeeded() {
        if (hasSeeded) return
        if (dao.count() > 0) {
            hasSeeded = true
            return
        }
        val now = System.currentTimeMillis()
        val starters = listOf(
            HabitNoteItem(id = "habit-hydrate", title = "Drink 2L Water", isHabit = true, streakCount = 3, updatedAt = now),
            HabitNoteItem(id = "habit-walk", title = "20m Evening Walk", isHabit = true, streakCount = 1, updatedAt = now - 1000),
            HabitNoteItem(id = "habit-read", title = "Read 10 Pages", isHabit = true, streakCount = 2, updatedAt = now - 2000)
        )
        dao.upsertAll(starters.map { HabitNoteEntity.fromDomain(it) })
        hasSeeded = true
    }

    suspend fun getAllOnce(): List<HabitNoteItem> {
        val today = todayDateKey()
        return dao.getAllOnce().map { entity ->
            val item = entity.toDomain()
            if (item.isHabit && item.completedToday && item.lastCompletedDate.isNotBlank() && item.lastCompletedDate != today) {
                item.copy(completedToday = false)
            } else {
                item
            }
        }
    }

    suspend fun addItem(title: String, isHabit: Boolean = true): HabitNoteItem? {
        val clean = title.trim().take(60)
        if (clean.isEmpty()) return null
        val item = HabitNoteItem(
            id = UUID.randomUUID().toString(),
            title = clean,
            isHabit = isHabit,
            completedToday = false,
            streakCount = 0,
            updatedAt = System.currentTimeMillis()
        )
        dao.upsert(HabitNoteEntity.fromDomain(item))
        return item
    }

    suspend fun toggleCompleted(id: String) {
        val existing = dao.getById(id)?.toDomain() ?: return
        val today = todayDateKey()
        val wasDoneToday = existing.completedToday && (existing.lastCompletedDate.isBlank() || existing.lastCompletedDate == today)
        val nextDone = !wasDoneToday
        val nextStreak = if (nextDone) existing.streakCount + 1 else (existing.streakCount - 1).coerceAtLeast(0)
        val updated = existing.copy(
            completedToday = nextDone,
            streakCount = nextStreak,
            lastCompletedDate = if (nextDone) today else "",
            updatedAt = System.currentTimeMillis()
        )
        dao.upsert(HabitNoteEntity.fromDomain(updated))
    }

    suspend fun deleteItem(id: String) {
        dao.deleteById(id)
    }

    private fun todayDateKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
}
