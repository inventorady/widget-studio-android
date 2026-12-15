package com.m3widgetstudio.app.data.system

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import com.m3widgetstudio.app.domain.model.CalendarEventSummary
import com.m3widgetstudio.app.domain.model.CalendarSnapshot
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CalendarSystemProvider(private val context: Context) {

    fun hasCalendarPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED

    fun getUpcomingEvents(limit: Int = 3): CalendarSnapshot {
        if (!hasCalendarPermission()) return CalendarSnapshot(hasPermission = false)

        val now = System.currentTimeMillis()
        val end = now + 7L * 24L * 60L * 60L * 1000L
        val uriBuilder = CalendarContract.Instances.CONTENT_URI.buildUpon()
        ContentUris.appendId(uriBuilder, now)
        ContentUris.appendId(uriBuilder, end)

        val projection = arrayOf(
            CalendarContract.Instances.EVENT_ID,
            CalendarContract.Instances.TITLE,
            CalendarContract.Instances.BEGIN,
            CalendarContract.Instances.ALL_DAY
        )

        val events = mutableListOf<CalendarEventSummary>()
        val timeFmt = SimpleDateFormat("EEE h:mm a", Locale.getDefault())
        val allDayFmt = SimpleDateFormat("EEE • All Day", Locale.getDefault())

        runCatching {
            context.contentResolver.query(
                uriBuilder.build(),
                projection,
                null,
                null,
                "${CalendarContract.Instances.BEGIN} ASC"
            )?.use { c ->
                val idIdx = c.getColumnIndex(CalendarContract.Instances.EVENT_ID)
                val titleIdx = c.getColumnIndex(CalendarContract.Instances.TITLE)
                val beginIdx = c.getColumnIndex(CalendarContract.Instances.BEGIN)
                val allDayIdx = c.getColumnIndex(CalendarContract.Instances.ALL_DAY)
                while (c.moveToNext() && events.size < limit) {
                    val title = if (titleIdx >= 0) c.getString(titleIdx) else null
                    if (title.isNullOrBlank()) continue
                    val id = if (idIdx >= 0) c.getLong(idIdx) else events.size.toLong()
                    val begin = if (beginIdx >= 0) c.getLong(beginIdx) else now
                    val allDay = if (allDayIdx >= 0) c.getInt(allDayIdx) == 1 else false
                    val fmt = if (allDay) allDayFmt.format(Date(begin)) else timeFmt.format(Date(begin))
                    events.add(CalendarEventSummary(id, title, fmt, begin, isAllDay = allDay))
                }
            }
        }
        return CalendarSnapshot(hasPermission = true, events = events)
    }
}
