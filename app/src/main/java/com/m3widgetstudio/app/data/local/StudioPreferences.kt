package com.m3widgetstudio.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.m3widgetstudio.app.domain.model.AppLanguageOption
import com.m3widgetstudio.app.domain.model.AppThemeMode
import com.m3widgetstudio.app.domain.model.DailyForecastItem
import com.m3widgetstudio.app.domain.model.FeedbackCategory
import com.m3widgetstudio.app.domain.model.FocusSessionState
import com.m3widgetstudio.app.domain.model.HourlyForecastItem
import com.m3widgetstudio.app.domain.model.SearchProvider
import com.m3widgetstudio.app.domain.model.TicTacToeState
import com.m3widgetstudio.app.domain.model.WeatherSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private val Context.studioDataStore: DataStore<Preferences> by preferencesDataStore(name = "m3_widget_studio_prefs")

data class StudioSettings(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val dynamicColorEnabled: Boolean = true,
    val languageOption: AppLanguageOption = AppLanguageOption.SYSTEM,
    val defaultUse24Hour: Boolean = false,
    val defaultUseCelsius: Boolean = true,
    val selectedWallpaperPaletteId: String = "m3_lavender",
    val weatherCity: String = "",
    val weatherUseGps: Boolean = true,
    val quoteIndex: Int = 0,
    val calendarMonthOffset: Int = 0,
    val reducedMotion: Boolean = false,
    val onboardingDismissed: Boolean = false,
    val stackPageIndex: Int = 0,
    val countdownIndex: Int = 0,
    val searchHistoryEnabled: Boolean = false,
    val defaultSearchProvider: SearchProvider = SearchProvider.GOOGLE
)

data class FeedbackRecord(
    val id: String,
    val category: FeedbackCategory,
    val summary: String,
    val deliveryMethod: String,
    val createdAt: Long
)

class StudioPreferences(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val LANGUAGE = stringPreferencesKey("language")
        val DEFAULT_24H = booleanPreferencesKey("default_24h")
        val DEFAULT_CELSIUS = booleanPreferencesKey("default_celsius")
        val WALLPAPER_PALETTE_ID = stringPreferencesKey("wallpaper_palette_id")
        val WEATHER_CITY = stringPreferencesKey("weather_city")
        val WEATHER_USE_GPS = booleanPreferencesKey("weather_use_gps")
        val QUOTE_INDEX = intPreferencesKey("quote_index")
        val CALENDAR_OFFSET = intPreferencesKey("calendar_offset")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val ONBOARDING_DISMISSED = booleanPreferencesKey("onboarding_dismissed")
        val STACK_PAGE_INDEX = intPreferencesKey("stack_page_index")
        val COUNTDOWN_INDEX = intPreferencesKey("countdown_index")
        val FOCUS_JSON = stringPreferencesKey("focus_json")

        // Cached Weather
        val W_LOC = stringPreferencesKey("w_loc")
        val W_TEMP = doublePreferencesKey("w_temp")
        val W_FEELS = doublePreferencesKey("w_feels")
        val W_COND = stringPreferencesKey("w_cond")
        val W_CODE = intPreferencesKey("w_code")
        val W_HUMID = intPreferencesKey("w_humid")
        val W_WIND = doublePreferencesKey("w_wind")
        val W_FORECAST = stringPreferencesKey("w_forecast")
        val W_UPDATED = longPreferencesKey("w_updated")
        val W_KEYED_MAP = stringPreferencesKey("w_keyed_map")

        // Tic-Tac-Toe Home Game Widget State
        val TTT_BOARD = stringPreferencesKey("ttt_board")
        val TTT_TURN = stringPreferencesKey("ttt_turn")
        val TTT_WINNER = stringPreferencesKey("ttt_winner")

        // Feedback Local Log
        val FEEDBACK_JSON = stringPreferencesKey("feedback_json")

        // Search History & Provider (Consent-gated)
        val SEARCH_HISTORY_ENABLED = booleanPreferencesKey("search_history_enabled")
        val SEARCH_HISTORY_JSON = stringPreferencesKey("search_history_json")
        val DEFAULT_SEARCH_PROVIDER = stringPreferencesKey("default_search_provider")
    }

    val settingsFlow: Flow<StudioSettings> = context.studioDataStore.data.map { prefs ->
        StudioSettings(
            themeMode = prefs[Keys.THEME_MODE]?.let {
                runCatching { AppThemeMode.valueOf(it) }.getOrNull()
            } ?: AppThemeMode.SYSTEM,
            dynamicColorEnabled = prefs[Keys.DYNAMIC_COLOR] ?: true,
            languageOption = prefs[Keys.LANGUAGE]?.let {
                runCatching { AppLanguageOption.valueOf(it) }.getOrNull()
            } ?: AppLanguageOption.SYSTEM,
            defaultUse24Hour = prefs[Keys.DEFAULT_24H] ?: false,
            defaultUseCelsius = prefs[Keys.DEFAULT_CELSIUS] ?: true,
            selectedWallpaperPaletteId = prefs[Keys.WALLPAPER_PALETTE_ID] ?: "m3_lavender",
            weatherCity = prefs[Keys.WEATHER_CITY] ?: "",
            weatherUseGps = prefs[Keys.WEATHER_USE_GPS] ?: true,
            quoteIndex = prefs[Keys.QUOTE_INDEX] ?: 0,
            calendarMonthOffset = prefs[Keys.CALENDAR_OFFSET] ?: 0,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            onboardingDismissed = prefs[Keys.ONBOARDING_DISMISSED] ?: false,
            stackPageIndex = prefs[Keys.STACK_PAGE_INDEX] ?: 0,
            countdownIndex = prefs[Keys.COUNTDOWN_INDEX] ?: 0,
            searchHistoryEnabled = prefs[Keys.SEARCH_HISTORY_ENABLED] ?: false,
            defaultSearchProvider = SearchProvider.fromName(prefs[Keys.DEFAULT_SEARCH_PROVIDER] ?: SearchProvider.GOOGLE.name)
        )
    }

    val cachedWeatherFlow: Flow<WeatherSnapshot> = context.studioDataStore.data.map { prefs ->
        val loc = prefs[Keys.W_LOC]
        val updated = prefs[Keys.W_UPDATED] ?: 0L
        if (loc.isNullOrBlank() || updated == 0L) {
            WeatherSnapshot.Unconfigured
        } else {
            WeatherSnapshot.Ready(
                locationName = loc,
                tempCelsius = prefs[Keys.W_TEMP] ?: 0.0,
                feelsLikeCelsius = prefs[Keys.W_FEELS] ?: 0.0,
                conditionLabel = prefs[Keys.W_COND] ?: "Clear",
                weatherCode = prefs[Keys.W_CODE] ?: 0,
                humidityPercent = prefs[Keys.W_HUMID] ?: 0,
                windKmh = prefs[Keys.W_WIND] ?: 0.0,
                dailyForecast = decodeForecast(prefs[Keys.W_FORECAST]),
                updatedAtMillis = updated
            )
        }
    }

    val ticTacToeFlow: Flow<TicTacToeState> = context.studioDataStore.data.map { prefs ->
        val board = (prefs[Keys.TTT_BOARD] ?: "         ").padEnd(9, ' ').take(9)
        val turn = prefs[Keys.TTT_TURN]?.firstOrNull() ?: 'X'
        val winner = prefs[Keys.TTT_WINNER] ?: ""
        TicTacToeState(board = board, nextTurn = turn, winner = winner)
    }

    val focusSessionFlow: Flow<FocusSessionState> = context.studioDataStore.data.map { prefs ->
        decodeFocus(prefs[Keys.FOCUS_JSON])
    }

    val feedbackHistoryFlow: Flow<List<FeedbackRecord>> = context.studioDataStore.data.map { prefs ->
        decodeFeedback(prefs[Keys.FEEDBACK_JSON])
    }

    val searchHistoryFlow: Flow<List<String>> = context.studioDataStore.data.map { prefs ->
        if (prefs[Keys.SEARCH_HISTORY_ENABLED] == true) decodeSearchHistory(prefs[Keys.SEARCH_HISTORY_JSON])
        else emptyList()
    }

    suspend fun setSearchHistoryEnabled(enabled: Boolean) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.SEARCH_HISTORY_ENABLED] = enabled
            if (!enabled) prefs.remove(Keys.SEARCH_HISTORY_JSON)
        }
    }

    suspend fun setDefaultSearchProvider(provider: SearchProvider) {
        context.studioDataStore.edit { it[Keys.DEFAULT_SEARCH_PROVIDER] = provider.name }
    }

    suspend fun recordSearchQueryIfConsented(query: String) {
        val clean = query.trim().take(120)
        if (clean.isBlank()) return
        context.studioDataStore.edit { prefs ->
            if (prefs[Keys.SEARCH_HISTORY_ENABLED] != true) return@edit
            val current = decodeSearchHistory(prefs[Keys.SEARCH_HISTORY_JSON])
            val next = (listOf(clean) + current.filterNot { it.equals(clean, ignoreCase = true) }).take(25)
            prefs[Keys.SEARCH_HISTORY_JSON] = encodeSearchHistory(next)
        }
    }

    suspend fun removeSearchHistoryItem(query: String) {
        context.studioDataStore.edit { prefs ->
            val current = decodeSearchHistory(prefs[Keys.SEARCH_HISTORY_JSON])
            prefs[Keys.SEARCH_HISTORY_JSON] = encodeSearchHistory(current.filterNot { it == query })
        }
    }

    suspend fun clearSearchHistory() {
        context.studioDataStore.edit { it.remove(Keys.SEARCH_HISTORY_JSON) }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.studioDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setDynamicColorEnabled(enabled: Boolean) {
        context.studioDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun setLanguageOption(option: AppLanguageOption) {
        context.studioDataStore.edit { it[Keys.LANGUAGE] = option.name }
    }

    suspend fun setDefaultUse24Hour(use24h: Boolean) {
        context.studioDataStore.edit { it[Keys.DEFAULT_24H] = use24h }
    }

    suspend fun setDefaultUseCelsius(celsius: Boolean) {
        context.studioDataStore.edit { it[Keys.DEFAULT_CELSIUS] = celsius }
    }

    suspend fun setWallpaperPaletteId(id: String) {
        context.studioDataStore.edit { it[Keys.WALLPAPER_PALETTE_ID] = id }
    }

    suspend fun setWeatherConfig(city: String, useGps: Boolean) {
        context.studioDataStore.edit {
            it[Keys.WEATHER_CITY] = city.trim().take(80)
            it[Keys.WEATHER_USE_GPS] = useGps
        }
    }

    suspend fun incrementQuoteIndex(total: Int) {
        context.studioDataStore.edit {
            val current = it[Keys.QUOTE_INDEX] ?: 0
            it[Keys.QUOTE_INDEX] = (current + 1) % total.coerceAtLeast(1)
        }
    }

    suspend fun shiftCalendarMonth(delta: Int, reset: Boolean = false) {
        context.studioDataStore.edit {
            val current = it[Keys.CALENDAR_OFFSET] ?: 0
            it[Keys.CALENDAR_OFFSET] = if (reset) 0 else (current + delta).coerceIn(-24, 24)
        }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.studioDataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    suspend fun setOnboardingDismissed(dismissed: Boolean) {
        context.studioDataStore.edit { it[Keys.ONBOARDING_DISMISSED] = dismissed }
    }

    suspend fun shiftCountdownIndex(delta: Int, total: Int) {
        val safeTotal = total.coerceAtLeast(1)
        context.studioDataStore.edit { prefs ->
            val cur = prefs[Keys.COUNTDOWN_INDEX] ?: 0
            prefs[Keys.COUNTDOWN_INDEX] = ((cur + delta) % safeTotal + safeTotal) % safeTotal
        }
    }

    suspend fun toggleFocusRunning() {
        val now = System.currentTimeMillis()
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(now))
        context.studioDataStore.edit { prefs ->
            val cur = decodeFocus(prefs[Keys.FOCUS_JSON])
            val normalized = if (cur.statsDateKey == today) cur else cur.copy(completedSessionsToday = 0, focusMinutesToday = 0, statsDateKey = today)
            val next = if (normalized.isRunning) {
                val rem = normalized.currentRemainingSeconds(now)
                normalized.copy(isRunning = false, remainingSeconds = rem, endEpochMillis = 0L)
            } else {
                val rem = normalized.remainingSeconds.takeIf { it > 0 } ?: (if (normalized.isBreakMode) normalized.breakMinutes else normalized.durationMinutes) * 60
                normalized.copy(isRunning = true, remainingSeconds = rem, endEpochMillis = now + rem * 1000L)
            }
            prefs[Keys.FOCUS_JSON] = encodeFocus(next)
        }
    }

    suspend fun completeOrSwitchFocusMode() {
        val now = System.currentTimeMillis()
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(now))
        context.studioDataStore.edit { prefs ->
            val cur = decodeFocus(prefs[Keys.FOCUS_JSON])
            val normalized = if (cur.statsDateKey == today) cur else cur.copy(completedSessionsToday = 0, focusMinutesToday = 0, statsDateKey = today)
            val rem = normalized.currentRemainingSeconds(now)
            val finishedFocus = !normalized.isBreakMode && rem <= 0
            val nextModeBreak = !normalized.isBreakMode
            val nextMins = if (nextModeBreak) normalized.breakMinutes else normalized.durationMinutes
            val next = normalized.copy(
                isRunning = false,
                isBreakMode = nextModeBreak,
                remainingSeconds = nextMins * 60,
                endEpochMillis = 0L,
                completedSessionsToday = if (finishedFocus) normalized.completedSessionsToday + 1 else normalized.completedSessionsToday,
                focusMinutesToday = if (finishedFocus) normalized.focusMinutesToday + normalized.durationMinutes else normalized.focusMinutesToday
            )
            prefs[Keys.FOCUS_JSON] = encodeFocus(next)
        }
    }

    suspend fun resetFocusTimer(focusMinutes: Int? = null, breakMinutes: Int? = null) {
        context.studioDataStore.edit { prefs ->
            val cur = decodeFocus(prefs[Keys.FOCUS_JSON])
            val fMin = (focusMinutes ?: cur.durationMinutes).coerceIn(5, 90)
            val bMin = (breakMinutes ?: cur.breakMinutes).coerceIn(1, 30)
            val secs = (if (cur.isBreakMode) bMin else fMin) * 60
            prefs[Keys.FOCUS_JSON] = encodeFocus(
                cur.copy(durationMinutes = fMin, breakMinutes = bMin, isRunning = false, remainingSeconds = secs, endEpochMillis = 0L)
            )
        }
    }

    private fun encodeFocus(f: FocusSessionState): String = JSONObject().apply {
        put("durationMinutes", f.durationMinutes)
        put("breakMinutes", f.breakMinutes)
        put("remainingSeconds", f.remainingSeconds)
        put("isRunning", f.isRunning)
        put("isBreakMode", f.isBreakMode)
        put("endEpochMillis", f.endEpochMillis)
        put("completedSessionsToday", f.completedSessionsToday)
        put("focusMinutesToday", f.focusMinutesToday)
        put("statsDateKey", f.statsDateKey)
    }.toString()

    private fun decodeFocus(raw: String?): FocusSessionState {
        if (raw.isNullOrBlank()) return FocusSessionState()
        return runCatching {
            val o = JSONObject(raw)
            FocusSessionState(
                durationMinutes = o.optInt("durationMinutes", 25).coerceIn(5, 90),
                breakMinutes = o.optInt("breakMinutes", 5).coerceIn(1, 30),
                remainingSeconds = o.optInt("remainingSeconds", 25 * 60).coerceAtLeast(0),
                isRunning = o.optBoolean("isRunning", false),
                isBreakMode = o.optBoolean("isBreakMode", false),
                endEpochMillis = o.optLong("endEpochMillis", 0L),
                completedSessionsToday = o.optInt("completedSessionsToday", 0).coerceAtLeast(0),
                focusMinutesToday = o.optInt("focusMinutesToday", 0).coerceAtLeast(0),
                statsDateKey = o.optString("statsDateKey", "")
            )
        }.getOrDefault(FocusSessionState())
    }

    suspend fun shiftStackPage(delta: Int, pageCount: Int) {
        val count = pageCount.coerceAtLeast(1)
        context.studioDataStore.edit {
            val current = it[Keys.STACK_PAGE_INDEX] ?: 0
            it[Keys.STACK_PAGE_INDEX] = Math.floorMod(current + delta, count)
        }
    }

    suspend fun saveWeather(ready: WeatherSnapshot.Ready, cityKey: String? = null) {
        val normKey = weatherCacheKey(cityKey, useGps = false)
        context.studioDataStore.edit {
            it[Keys.W_LOC] = ready.locationName
            it[Keys.W_TEMP] = ready.tempCelsius
            it[Keys.W_FEELS] = ready.feelsLikeCelsius
            it[Keys.W_COND] = ready.conditionLabel
            it[Keys.W_CODE] = ready.weatherCode
            it[Keys.W_HUMID] = ready.humidityPercent
            it[Keys.W_WIND] = ready.windKmh
            it[Keys.W_FORECAST] = encodeForecast(ready.dailyForecast)
            it[Keys.W_UPDATED] = ready.updatedAtMillis

            val mapObj = runCatching { JSONObject(it[Keys.W_KEYED_MAP] ?: "{}") }.getOrDefault(JSONObject())
            mapObj.put(normKey, encodeWeatherEntry(ready))
            // Keep keyed weather cache bounded to at most 12 entries
            while (mapObj.length() > 12) {
                val first = mapObj.keys().takeIf { k -> k.hasNext() }?.next() ?: break
                mapObj.remove(first)
            }
            it[Keys.W_KEYED_MAP] = mapObj.toString()
        }
    }

    fun cachedWeatherForFlow(city: String, useGps: Boolean): Flow<WeatherSnapshot> {
        val normKey = weatherCacheKey(city, useGps)
        return context.studioDataStore.data.map { prefs ->
            val rawMap = prefs[Keys.W_KEYED_MAP]
            val keyed = if (!rawMap.isNullOrBlank()) {
                runCatching {
                    val mapObj = JSONObject(rawMap)
                    if (mapObj.has(normKey)) decodeWeatherEntry(mapObj.getJSONObject(normKey)) else null
                }.getOrNull()
            } else null

            keyed ?: run {
                val loc = prefs[Keys.W_LOC]
                val updated = prefs[Keys.W_UPDATED] ?: 0L
                if (loc.isNullOrBlank() || updated == 0L) {
                    WeatherSnapshot.Unconfigured
                } else {
                    WeatherSnapshot.Ready(
                        locationName = loc,
                        tempCelsius = prefs[Keys.W_TEMP] ?: 0.0,
                        feelsLikeCelsius = prefs[Keys.W_FEELS] ?: 0.0,
                        conditionLabel = prefs[Keys.W_COND] ?: "Clear",
                        weatherCode = prefs[Keys.W_CODE] ?: 0,
                        humidityPercent = prefs[Keys.W_HUMID] ?: 0,
                        windKmh = prefs[Keys.W_WIND] ?: 0.0,
                        dailyForecast = decodeForecast(prefs[Keys.W_FORECAST]),
                        updatedAtMillis = updated
                    )
                }
            }
        }
    }

    private fun weatherCacheKey(city: String?, useGps: Boolean): String {
        val cleaned = city?.trim()?.lowercase().orEmpty()
        return when {
            cleaned.isNotEmpty() -> cleaned
            useGps -> "__gps__"
            else -> "__default__"
        }
    }

    private fun encodeWeatherEntry(r: WeatherSnapshot.Ready): JSONObject = JSONObject().apply {
        put("locationName", r.locationName)
        put("tempCelsius", r.tempCelsius)
        put("feelsLikeCelsius", r.feelsLikeCelsius)
        put("conditionLabel", r.conditionLabel)
        put("weatherCode", r.weatherCode)
        put("humidityPercent", r.humidityPercent)
        put("windKmh", r.windKmh)
        put("dailyForecast", JSONArray(encodeForecast(r.dailyForecast)))
        put("hourlyForecast", JSONArray().apply {
            r.hourlyForecast.forEach { h ->
                put(JSONObject().apply {
                    put("hourLabel", h.hourLabel)
                    put("weatherCode", h.weatherCode)
                    put("tempCelsius", h.tempCelsius)
                })
            }
        })
        if (r.aqiUs != null) put("aqiUs", r.aqiUs)
        if (r.sunriseLabel.isNotBlank()) put("sunriseLabel", r.sunriseLabel)
        if (r.sunsetLabel.isNotBlank()) put("sunsetLabel", r.sunsetLabel)
        put("updatedAtMillis", r.updatedAtMillis)
    }

    private fun decodeWeatherEntry(o: JSONObject): WeatherSnapshot.Ready? {
        val loc = o.optString("locationName", "")
        val upd = o.optLong("updatedAtMillis", 0L)
        if (loc.isBlank() || upd == 0L) return null
        val hourly = o.optJSONArray("hourlyForecast")?.let { arr ->
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(HourlyForecastItem(obj.optString("hourLabel", ""), obj.optInt("weatherCode", 0), obj.optDouble("tempCelsius", 0.0)))
                }
            }
        } ?: emptyList()
        val aqi = if (o.has("aqiUs")) o.optInt("aqiUs") else null
        return WeatherSnapshot.Ready(
            locationName = loc,
            tempCelsius = o.optDouble("tempCelsius", 0.0),
            feelsLikeCelsius = o.optDouble("feelsLikeCelsius", 0.0),
            conditionLabel = o.optString("conditionLabel", "Clear"),
            weatherCode = o.optInt("weatherCode", 0),
            humidityPercent = o.optInt("humidityPercent", 0),
            windKmh = o.optDouble("windKmh", 0.0),
            dailyForecast = decodeForecast(o.optJSONArray("dailyForecast")?.toString()),
            hourlyForecast = hourly,
            aqiUs = aqi,
            sunriseLabel = o.optString("sunriseLabel", ""),
            sunsetLabel = o.optString("sunsetLabel", ""),
            updatedAtMillis = upd
        )
    }

    suspend fun updateTicTacToe(state: TicTacToeState) {
        context.studioDataStore.edit {
            it[Keys.TTT_BOARD] = state.board
            it[Keys.TTT_TURN] = state.nextTurn.toString()
            it[Keys.TTT_WINNER] = state.winner
        }
    }

    suspend fun recordFeedback(category: FeedbackCategory, summary: String, deliveryMethod: String) {
        context.studioDataStore.edit { prefs ->
            val current = decodeFeedback(prefs[Keys.FEEDBACK_JSON])
            val next = listOf(
                FeedbackRecord(
                    id = UUID.randomUUID().toString(),
                    category = category,
                    summary = summary.trim().take(80),
                    deliveryMethod = deliveryMethod.take(40),
                    createdAt = System.currentTimeMillis()
                )
            ) + current.take(4)
            prefs[Keys.FEEDBACK_JSON] = encodeFeedback(next)
        }
    }

    suspend fun restoreSettings(restored: StudioSettings) {
        context.studioDataStore.edit {
            it[Keys.THEME_MODE] = restored.themeMode.name
            it[Keys.DYNAMIC_COLOR] = restored.dynamicColorEnabled
            it[Keys.DEFAULT_24H] = restored.defaultUse24Hour
            it[Keys.DEFAULT_CELSIUS] = restored.defaultUseCelsius
            it[Keys.WALLPAPER_PALETTE_ID] = restored.selectedWallpaperPaletteId
            it[Keys.WEATHER_CITY] = restored.weatherCity.trim().take(80)
            it[Keys.WEATHER_USE_GPS] = restored.weatherUseGps
            it[Keys.REDUCED_MOTION] = restored.reducedMotion
        }
    }

    suspend fun clearAll() {
        context.studioDataStore.edit { it.clear() }
    }

    private fun encodeForecast(list: List<DailyForecastItem>): String {
        val arr = JSONArray()
        list.forEach { d ->
            arr.put(
                JSONObject().apply {
                    put("dayLabel", d.dayLabel)
                    put("weatherCode", d.weatherCode)
                    put("highCelsius", d.highCelsius)
                    put("lowCelsius", d.lowCelsius)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeForecast(raw: String?): List<DailyForecastItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        DailyForecastItem(
                            dayLabel = o.optString("dayLabel", ""),
                            weatherCode = o.optInt("weatherCode", 0),
                            highCelsius = o.optDouble("highCelsius", 0.0),
                            lowCelsius = o.optDouble("lowCelsius", 0.0)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeFeedback(list: List<FeedbackRecord>): String {
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("category", item.category.name)
                    put("summary", item.summary)
                    put("deliveryMethod", item.deliveryMethod)
                    put("createdAt", item.createdAt)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeFeedback(raw: String?): List<FeedbackRecord> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val cat = runCatching {
                        FeedbackCategory.valueOf(o.optString("category", FeedbackCategory.GENERAL.name))
                    }.getOrDefault(FeedbackCategory.GENERAL)
                    add(
                        FeedbackRecord(
                            id = o.optString("id", UUID.randomUUID().toString()),
                            category = cat,
                            summary = o.optString("summary", ""),
                            deliveryMethod = o.optString("deliveryMethod", "Saved"),
                            createdAt = o.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeSearchHistory(list: List<String>): String =
        JSONArray().apply { list.take(25).forEach { put(it) } }.toString()

    private fun decodeSearchHistory(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until minOf(arr.length(), 25)) {
                    val q = arr.optString(i, "").trim().take(120)
                    if (q.isNotBlank()) add(q)
                }
            }
        }.getOrDefault(emptyList())
    }
}
