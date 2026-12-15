package com.m3widgetstudio.app.widget

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Build
import android.util.TypedValue
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.AndroidRemoteViews
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.m3widgetstudio.app.M3WidgetStudioApp
import com.m3widgetstudio.app.MainActivity
import com.m3widgetstudio.app.R
import com.m3widgetstudio.app.data.system.AdaptiveRoutineEngine
import com.m3widgetstudio.app.data.system.QuotesAndGameEngine
import com.m3widgetstudio.app.data.system.ToggleType
import com.m3widgetstudio.app.domain.model.BatterySnapshot
import com.m3widgetstudio.app.domain.model.BluetoothBatterySnapshot
import com.m3widgetstudio.app.domain.model.CalendarSnapshot
import com.m3widgetstudio.app.domain.model.CompassSnapshot
import com.m3widgetstudio.app.domain.model.CountdownItem
import com.m3widgetstudio.app.domain.model.DeviceTelemetrySnapshot
import com.m3widgetstudio.app.domain.model.FocusSessionState
import com.m3widgetstudio.app.domain.model.HabitNoteItem
import com.m3widgetstudio.app.domain.model.LiveSystemSnapshot
import com.m3widgetstudio.app.domain.model.LocationSnapshot
import com.m3widgetstudio.app.domain.model.MediaSnapshot
import com.m3widgetstudio.app.domain.model.NetworkSnapshot
import com.m3widgetstudio.app.domain.model.PedometerSnapshot
import com.m3widgetstudio.app.domain.model.QuoteFactItem
import com.m3widgetstudio.app.domain.model.ScreenTimeSnapshot
import com.m3widgetstudio.app.domain.model.SearchConfigCodec
import com.m3widgetstudio.app.domain.model.SearchDesignPreset
import com.m3widgetstudio.app.domain.model.SearchIconPosition
import com.m3widgetstudio.app.domain.model.SearchShortcutType
import com.m3widgetstudio.app.domain.model.TicTacToeState
import com.m3widgetstudio.app.domain.model.TodoList
import com.m3widgetstudio.app.domain.model.TodoTask
import com.m3widgetstudio.app.domain.model.WaterIntakeEntry
import com.m3widgetstudio.app.domain.model.WeatherSnapshot
import com.m3widgetstudio.app.domain.model.WidgetAlignment
import com.m3widgetstudio.app.domain.model.WidgetAnimationStyle
import com.m3widgetstudio.app.domain.model.WidgetCategory
import com.m3widgetstudio.app.domain.model.WidgetConfig
import com.m3widgetstudio.app.domain.model.WidgetFontFamilyOption
import com.m3widgetstudio.app.domain.model.WidgetFontWeightOption
import com.m3widgetstudio.app.domain.model.WidgetIconStyle
import com.m3widgetstudio.app.domain.model.WidgetLayoutMode
import com.m3widgetstudio.app.domain.model.WorldClockCatalog
import com.m3widgetstudio.app.ui.screens.search.SearchOverlayActivity
import com.m3widgetstudio.app.ui.theme.ResolvedWidgetColors
import com.m3widgetstudio.app.ui.theme.parseHexColor
import com.m3widgetstudio.app.ui.theme.parseHexColorInt
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

class BaseM3GlanceWidget(
    private val defaultCategory: WidgetCategory
) : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(
            DpSize(110.dp, 110.dp),
            DpSize(180.dp, 110.dp),
            DpSize(250.dp, 110.dp),
            DpSize(250.dp, 180.dp),
            DpSize(250.dp, 250.dp)
        )
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as M3WidgetStudioApp
        val c = app.container
        c.widgetRepository.ensureSeeded()

        val appWidgetId = runCatching { GlanceAppWidgetManager(context).getAppWidgetId(id) }.getOrDefault(-1)
        val config = c.widgetRepository.resolveInstance(appWidgetId)
            ?: c.widgetRepository.getAllOnce().firstOrNull { it.category == defaultCategory }
            ?: WidgetConfig(category = defaultCategory)

        val cat = config.category
        val isStack = cat == WidgetCategory.SMART_STACK
        val isAdaptive = cat == WidgetCategory.ADAPTIVE_ROUTINE
        val colors = WidgetBitmapFactory.resolveColors(context, config)
        val battery = if (cat == WidgetCategory.BATTERY_RING || cat == WidgetCategory.BATTERY_PILL ||
            cat == WidgetCategory.BATTERY_ROTATING_DIAL ||
            cat == WidgetCategory.BLUETOOTH_BATTERY || cat == WidgetCategory.NETWORK_DASHBOARD || isStack || isAdaptive
        ) {
            c.batteryProvider.getCurrent()
        } else BatterySnapshot()
        val bluetoothBattery = if (cat == WidgetCategory.BLUETOOTH_BATTERY || isStack) {
            c.bluetoothBatteryProvider.captureSnapshot()
        } else BluetoothBatterySnapshot()
        val weather = if (cat == WidgetCategory.WEATHER_COMPACT || cat == WidgetCategory.WEATHER_FORECAST ||
            cat == WidgetCategory.WEATHER_DIAL || isStack || isAdaptive
        ) {
            c.preferences.cachedWeatherForFlow(config.weatherCity, config.weatherUseGps).first()
        } else WeatherSnapshot.Unconfigured
        val cal = if (cat == WidgetCategory.CALENDAR_AGENDA || cat == WidgetCategory.CALENDAR_MONTH || isStack || isAdaptive) {
            c.calendarProvider.getUpcomingEvents(limit = 3)
        } else CalendarSnapshot()
        val media = if (cat == WidgetCategory.MUSIC_PLAYER || isStack) {
            c.mediaProvider.getCurrentMedia()
        } else MediaSnapshot()
        val device = if (cat == WidgetCategory.SYSTEM_STORAGE_RAM || cat == WidgetCategory.NETWORK_DASHBOARD || isStack || isAdaptive) {
            c.deviceProvider.getTelemetry()
        } else DeviceTelemetrySnapshot()
        val screenTime = if (cat == WidgetCategory.SYSTEM_SCREEN_TIME || isStack) c.screenTimeProvider.getToday() else ScreenTimeSnapshot()
        val steps = if (cat == WidgetCategory.PEDOMETER || isStack) c.pedometerProvider.readCurrentSteps() else PedometerSnapshot()
        val compass = if (cat == WidgetCategory.COMPASS || cat == WidgetCategory.COMPASS_MINIMAL || cat == WidgetCategory.COMPASS_DIGITAL) {
            c.compassProvider.sampleOnce()
        } else CompassSnapshot()
        val shortcutPkgs = if (cat == WidgetCategory.APP_SHORTCUTS) {
            val selected = config.shortcutPackagesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.take(4)
            selected.ifEmpty {
                c.installedAppsProvider.getLaunchableApps().take(4).map { it.packageName }
            }
        } else emptyList()
        val location = if (cat == WidgetCategory.LOCATION_STATUS) c.locationProvider.getCurrent() else LocationSnapshot()
        val network = if (cat == WidgetCategory.NETWORK_DASHBOARD || isStack || isAdaptive) c.networkProvider.getCurrent() else NetworkSnapshot()
        val habitNotes = if (cat == WidgetCategory.HABIT_NOTE || isStack || isAdaptive) {
            c.habitNoteRepository.ensureSeeded()
            c.habitNoteRepository.getAllOnce()
        } else emptyList()
        val todoLists = if (cat == WidgetCategory.TODO_LIST || isStack) {
            c.todoRepository.ensureSeeded()
            c.todoRepository.getListsOnce()
        } else emptyList()
        val todoTasks = if (cat == WidgetCategory.TODO_LIST || isStack) {
            c.todoRepository.getAllTasksOnce()
        } else emptyList()
        val waterEntry = if (cat == WidgetCategory.WATER_TRACKER || isStack) {
            c.waterRepository.getTodayOnce()
        } else WaterIntakeEntry(dateKey = "")
        val focusSession = if (cat == WidgetCategory.FOCUS_TIMER || isStack) {
            c.preferences.focusSessionFlow.first()
        } else FocusSessionState()
        val countdowns = if (cat == WidgetCategory.COUNTDOWN || isStack) {
            c.countdownRepository.ensureSeeded()
            c.countdownRepository.getAllOnce()
        } else emptyList()
        val ttt = if (cat == WidgetCategory.MINI_GAME_TTT) c.preferences.ticTacToeFlow.first() else TicTacToeState()
        val settingsSnap = if (cat == WidgetCategory.CALENDAR_MONTH || cat == WidgetCategory.QUOTES_FACTS ||
            cat == WidgetCategory.COUNTDOWN || isStack
        ) {
            c.preferences.settingsFlow.first()
        } else null
        val calOffset = settingsSnap?.calendarMonthOffset ?: 0
        val stackPageIdx = settingsSnap?.stackPageIndex ?: 0
        val countdownIdx = settingsSnap?.countdownIndex ?: 0
        val quote = if (cat == WidgetCategory.QUOTES_FACTS || isStack) {
            QuotesAndGameEngine.quotes[Math.floorMod(settingsSnap?.quoteIndex ?: 0, QuotesAndGameEngine.quotes.size)]
        } else {
            QuotesAndGameEngine.quotes.first()
        }
        val liveSnapshot = LiveSystemSnapshot(
            battery = battery,
            bluetoothBattery = bluetoothBattery,
            weather = weather,
            calendar = cal,
            media = media,
            device = device,
            screenTime = screenTime,
            pedometer = steps,
            compass = compass,
            location = location,
            network = network,
            habitNotes = habitNotes,
            todoLists = todoLists,
            todoTasks = todoTasks,
            waterIntake = waterEntry,
            countdowns = countdowns,
            focusSession = focusSession,
            stackPageIndex = stackPageIdx,
            quote = quote,
            ticTacToe = ttt
        )

        provideContent {
            val size = LocalSize.current
            val bgW = (size.width.value * 2f).toInt().coerceIn(200, 560)
            val bgH = (size.height.value * 2f).toInt().coerceIn(160, 560)
            val bgBmp = WidgetBitmapFactory.createBackground(config, colors, bgW, bgH)

            val txtCol = ColorProvider(parseHexColor(colors.textHex, Color.White))
            val subCol = ColorProvider(parseHexColor(colors.textHex, Color.White).copy(alpha = 0.72f))
            val accCol = ColorProvider(parseHexColor(colors.accentHex, Color(0xFFD0BCFF)))

            val openFlipOverlay = config.animationsEnabled && (
                config.animationStyle == WidgetAnimationStyle.CARD_FLIP_3D ||
                    config.animationStyle == WidgetAnimationStyle.HORIZONTAL_SPIN ||
                    config.animationStyle == WidgetAnimationStyle.VERTICAL_FLIP ||
                    config.animationStyle == WidgetAnimationStyle.EXPAND_COLLAPSE ||
                    config.category == WidgetCategory.ANALOG_3D ||
                    config.category == WidgetCategory.CUSTOM_TEXT
                )
            val openIntent = if (openFlipOverlay) {
                Intent(context, WidgetCardFlipActivity::class.java).apply {
                    action = "com.m3widgetstudio.FLIP_INSTANCE_$appWidgetId"
                    putExtra(WidgetCardFlipActivity.EXTRA_WIDGET_ID, config.id)
                    putExtra(WidgetCardFlipActivity.EXTRA_APP_WIDGET_ID, appWidgetId)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
            } else {
                Intent(context, MainActivity::class.java).apply {
                    action = "com.m3widgetstudio.EDIT_INSTANCE_$appWidgetId"
                    putExtra(MainActivity.EXTRA_WIDGET_ID, config.id)
                    putExtra(MainActivity.EXTRA_APP_WIDGET_ID, appWidgetId)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
            }

            Box(
                modifier = GlanceModifier.fillMaxSize().clickable(actionStartActivity(openIntent)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    provider = ImageProvider(bgBmp),
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = GlanceModifier.fillMaxSize()
                )
                Box(
                    modifier = GlanceModifier.fillMaxSize().padding(config.internalPaddingDp.coerceIn(8f, 26f).dp),
                    contentAlignment = Alignment.Center
                ) {
                    when (config.category) {
                        WidgetCategory.DIGITAL_MINIMAL -> GlanceDigitalClock(context, config, colors, txtCol, accCol, split = false)
                        WidgetCategory.DIGITAL_EXPRESSIVE -> GlanceDigitalClock(context, config, colors, txtCol, accCol, split = true)
                        WidgetCategory.DIGITAL_STACKED -> GlanceStackedClock(context, config, colors, accCol)
                        WidgetCategory.ANALOG_PIXEL -> GlanceAnalogClock(context, config, colors, petal = false, dotMatrix = false)
                        WidgetCategory.ANALOG_PETAL -> GlanceAnalogClock(context, config, colors, petal = true, dotMatrix = false)
                        WidgetCategory.ANALOG_DOT_MATRIX -> GlanceAnalogClock(context, config, colors, petal = false, dotMatrix = true)
                        WidgetCategory.DATE_PILL -> GlanceDatePill(config, txtCol, accCol)
                        WidgetCategory.CALENDAR_AGENDA -> GlanceCalendarAgenda(config, cal, txtCol, subCol, accCol)
                        WidgetCategory.CALENDAR_MONTH -> GlanceCalendarMonth(size.height < 175.dp, calOffset, cal, config, colors, txtCol, subCol, accCol)
                        WidgetCategory.WEATHER_COMPACT -> GlanceWeather(appWidgetId, config, colors, weather, wide = false, txtCol, subCol, accCol)
                        WidgetCategory.WEATHER_FORECAST -> GlanceWeather(appWidgetId, config, colors, weather, wide = true, txtCol, subCol, accCol)
                        WidgetCategory.BATTERY_RING -> GlanceBattery(config, colors, battery, ring = true, txtCol, subCol, accCol)
                        WidgetCategory.BATTERY_PILL -> GlanceBattery(config, colors, battery, ring = false, txtCol, subCol, accCol)
                        WidgetCategory.SYSTEM_STORAGE_RAM -> GlanceSystemTelemetry(config, colors, device, txtCol, subCol, accCol)
                        WidgetCategory.SYSTEM_SCREEN_TIME -> GlanceScreenTime(config, colors, screenTime, txtCol, subCol, accCol)
                        WidgetCategory.SEARCH_BAR -> GlanceSearchBar(context, appWidgetId, config, colors, txtCol, subCol, accCol)
                        WidgetCategory.MUSIC_PLAYER -> GlanceMusic(config, colors, media, txtCol, subCol, accCol)
                        WidgetCategory.QUICK_SETTINGS -> GlanceQuickToggles(config, colors, txtCol, accCol)
                        WidgetCategory.CONTACT_SHORTCUT -> GlanceContact(config, colors, txtCol, subCol, accCol)
                        WidgetCategory.PHOTO_FRAME -> GlancePhoto(context, config, subCol)
                        WidgetCategory.PEDOMETER -> GlancePedometer(config, colors, steps, txtCol, subCol, accCol)
                        WidgetCategory.COMPASS -> GlanceCompass(config, colors, compass, txtCol, accCol)
                        WidgetCategory.LOCATION_STATUS -> GlanceLocation(config, colors, location, txtCol, subCol, accCol)
                        WidgetCategory.QUOTES_FACTS -> GlanceQuotes(config, colors, quote, txtCol, subCol, accCol)
                        WidgetCategory.MINI_GAME_TTT -> GlanceTicTacToe(config, ttt, colors, txtCol, accCol)
                        WidgetCategory.ADAPTIVE_ROUTINE -> GlanceAdaptiveRoutine(config, colors, liveSnapshot, txtCol, subCol, accCol)
                        WidgetCategory.SMART_STACK -> GlanceSmartStack(context, appWidgetId, config, colors, liveSnapshot, calOffset, countdownIdx, txtCol, subCol, accCol)
                        WidgetCategory.NETWORK_DASHBOARD -> GlanceNetworkDashboard(config, colors, network, battery, device, txtCol, subCol, accCol)
                        WidgetCategory.HABIT_NOTE -> GlanceHabitNote(config, colors, habitNotes, txtCol, subCol, accCol)
                        WidgetCategory.TODO_LIST -> GlanceTodoList(appWidgetId, config, colors, todoLists, todoTasks, txtCol, subCol, accCol)
                        WidgetCategory.WATER_TRACKER -> GlanceWaterTracker(config, colors, waterEntry, txtCol, subCol, accCol)
                        WidgetCategory.BLUETOOTH_BATTERY -> GlanceBluetoothBattery(config, colors, battery, bluetoothBattery, txtCol, subCol, accCol)
                        WidgetCategory.FOCUS_TIMER -> GlanceFocusTimer(config, colors, focusSession, txtCol, subCol, accCol)
                        WidgetCategory.COUNTDOWN -> GlanceCountdown(config, colors, countdowns, countdownIdx, txtCol, subCol, accCol)
                        WidgetCategory.ANALOG_3D -> GlanceAnalog3DClock(config, colors)
                        WidgetCategory.DIGITAL_FLIP -> GlanceFlipClock(config, colors, txtCol, subCol)
                        WidgetCategory.WORLD_CLOCK -> GlanceWorldClock(config, colors, txtCol, subCol, accCol)
                        WidgetCategory.WEATHER_DIAL -> GlanceWeatherDial(appWidgetId, config, colors, weather, txtCol, subCol, accCol)
                        WidgetCategory.COMPASS_MINIMAL -> GlanceMinimalCompass(config, colors, compass, txtCol, accCol)
                        WidgetCategory.COMPASS_DIGITAL -> GlanceDigitalCompass(config, colors, compass, txtCol, subCol, accCol)
                        WidgetCategory.BATTERY_ROTATING_DIAL -> GlanceRotatingBatteryDial(config, colors, battery, txtCol, accCol)
                        WidgetCategory.CUSTOM_TEXT -> GlanceCustomText(config, colors, txtCol, subCol, accCol)
                        WidgetCategory.APP_SHORTCUTS -> GlanceAppShortcuts(context, config, colors, shortcutPkgs, txtCol, subCol)
                    }
                }
            }
        }
    }
}

object M3CompactWidget : GlanceAppWidget() {
    private val d = BaseM3GlanceWidget(WidgetCategory.BATTERY_RING)
    override val sizeMode: SizeMode = d.sizeMode
    override suspend fun provideGlance(context: Context, id: GlanceId) = d.provideGlance(context, id)
}

object M3WideWidget : GlanceAppWidget() {
    private val d = BaseM3GlanceWidget(WidgetCategory.DIGITAL_EXPRESSIVE)
    override val sizeMode: SizeMode = d.sizeMode
    override suspend fun provideGlance(context: Context, id: GlanceId) = d.provideGlance(context, id)
}

object M3LargeWidget : GlanceAppWidget() {
    private val d = BaseM3GlanceWidget(WidgetCategory.CALENDAR_MONTH)
    override val sizeMode: SizeMode = d.sizeMode
    override suspend fun provideGlance(context: Context, id: GlanceId) = d.provideGlance(context, id)
}

object M3UniversalWidget : GlanceAppWidget() {
    private val d = BaseM3GlanceWidget(WidgetCategory.DIGITAL_MINIMAL)
    override val sizeMode: SizeMode = d.sizeMode
    override suspend fun provideGlance(context: Context, id: GlanceId) = d.provideGlance(context, id)
}

private fun WidgetConfig.glanceFont(): FontFamily = when (fontFamily) {
    WidgetFontFamilyOption.SERIF -> FontFamily.Serif
    WidgetFontFamilyOption.MONO -> FontFamily.Monospace
    else -> FontFamily.SansSerif
}

private fun WidgetConfig.glanceWeight(): FontWeight = when (fontWeight) {
    WidgetFontWeightOption.LIGHT, WidgetFontWeightOption.REGULAR -> FontWeight.Normal
    WidgetFontWeightOption.MEDIUM -> FontWeight.Medium
    WidgetFontWeightOption.BOLD -> FontWeight.Bold
}

private fun buildTextClockRv(
    context: Context,
    config: WidgetConfig,
    colorHex: String,
    spSize: Float,
    fmt12: String? = null,
    fmt24: String? = null
): RemoteViews {
    val layout = when (config.fontFamily) {
        WidgetFontFamilyOption.SERIF -> R.layout.widget_text_clock_serif
        WidgetFontFamilyOption.MONO -> R.layout.widget_text_clock_mono
        else -> R.layout.widget_text_clock_sans
    }
    return RemoteViews(context.packageName, layout).apply {
        setTextColor(R.id.m3_widget_clock_text, parseHexColorInt(colorHex, android.graphics.Color.WHITE))
        setTextViewTextSize(R.id.m3_widget_clock_text, TypedValue.COMPLEX_UNIT_SP, spSize * config.fontSizeScale)
        val f12 = fmt12 ?: if (config.showSeconds) "hh:mm:ss a" else "hh:mm a"
        val f24 = fmt24 ?: if (config.showSeconds) "HH:mm:ss" else "HH:mm"
        setCharSequence(R.id.m3_widget_clock_text, "setFormat12Hour", if (config.use24Hour) f24 else f12)
        setCharSequence(R.id.m3_widget_clock_text, "setFormat24Hour", if (config.use24Hour) f24 else f12)
    }
}

private fun WidgetConfig.glanceAlignment(): Alignment.Horizontal = when (alignment) {
    WidgetAlignment.CENTER -> Alignment.Horizontal.CenterHorizontally
    WidgetAlignment.END -> Alignment.Horizontal.End
    else -> Alignment.Horizontal.Start
}

@Composable
private fun GlanceDigitalClock(context: Context, cfg: WidgetConfig, cols: ResolvedWidgetColors, txt: ColorProvider, acc: ColorProvider, split: Boolean) {
    val hAlign = cfg.glanceAlignment()
    val dateStr = SimpleDateFormat(cfg.dateFormat.pattern, Locale.getDefault()).format(Date())
    val useSplit = split || cfg.layoutMode == WidgetLayoutMode.SPLIT
    if (cfg.layoutMode == WidgetLayoutMode.COMPACT && !split) {
        Row(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            AndroidRemoteViews(buildTextClockRv(context, cfg, cols.textHex, 24f))
            Spacer(GlanceModifier.width(8.dp))
            Text(
                dateStr,
                style = TextStyle(color = acc, fontSize = (11.5f * cfg.fontSizeScale).sp, fontFamily = cfg.glanceFont(), fontWeight = cfg.glanceWeight()),
                maxLines = 1
            )
        }
    } else {
        Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically, horizontalAlignment = hAlign) {
            if (useSplit) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AndroidRemoteViews(buildTextClockRv(context, cfg, cols.textHex, 34f, "hh", "HH"))
                    Text(":", style = TextStyle(color = acc, fontSize = (30f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight()))
                    AndroidRemoteViews(buildTextClockRv(context, cfg, cols.accentHex, 34f, "mm", "mm"))
                }
            } else {
                val baseSp = if (cfg.layoutMode == WidgetLayoutMode.EXPRESSIVE) 34f else 28f
                AndroidRemoteViews(buildTextClockRv(context, cfg, cols.textHex, baseSp))
            }
            Spacer(GlanceModifier.height(4.dp))
            Text(
                dateStr,
                style = TextStyle(
                    color = if (useSplit) txt else acc,
                    fontSize = (12f * cfg.fontSizeScale).sp,
                    fontFamily = cfg.glanceFont(),
                    fontWeight = cfg.glanceWeight()
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun GlanceStackedClock(context: Context, cfg: WidgetConfig, cols: ResolvedWidgetColors, acc: ColorProvider) {
    Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically, horizontalAlignment = cfg.glanceAlignment()) {
        AndroidRemoteViews(buildTextClockRv(context, cfg, cols.textHex, 29f, "hh", "HH"))
        AndroidRemoteViews(buildTextClockRv(context, cfg, cols.accentHex, 29f, "mm", "mm"))
    }
}

@Composable
private fun GlanceAnalogClock(context: Context, cfg: WidgetConfig, cols: ResolvedWidgetColors, petal: Boolean, dotMatrix: Boolean) {
    if (!petal && !dotMatrix && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val secTint = if (cfg.showSeconds) parseHexColorInt(cols.accentHex) else android.graphics.Color.TRANSPARENT
        val rv = RemoteViews(context.packageName, R.layout.widget_analog_clock).apply {
            setColorStateList(R.id.m3_widget_analog_clock, "setDialTintList", ColorStateList.valueOf(parseHexColorInt(cols.accentHex)))
            setColorStateList(R.id.m3_widget_analog_clock, "setHourHandTintList", ColorStateList.valueOf(parseHexColorInt(cols.textHex)))
            setColorStateList(R.id.m3_widget_analog_clock, "setMinuteHandTintList", ColorStateList.valueOf(parseHexColorInt(cols.accentHex)))
            setColorStateList(R.id.m3_widget_analog_clock, "setSecondHandTintList", ColorStateList.valueOf(secTint))
        }
        AndroidRemoteViews(rv, modifier = GlanceModifier.fillMaxSize())
    } else {
        val bmp = WidgetBitmapFactory.createAnalogDial(cfg, cols, isPetal = petal, isDotMatrix = dotMatrix)
        Image(ImageProvider(bmp), contentDescription = cfg.name, modifier = GlanceModifier.fillMaxSize())
    }
}

@Composable
private fun GlanceDatePill(cfg: WidgetConfig, txt: ColorProvider, acc: ColorProvider) {
    val now = Date()
    Row(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = GlanceModifier.defaultWeight(), horizontalAlignment = cfg.glanceAlignment()) {
            Text(SimpleDateFormat("EEEE", Locale.getDefault()).format(now).uppercase(), style = TextStyle(color = acc, fontSize = (11f * cfg.fontSizeScale).sp, fontWeight = FontWeight.Bold, fontFamily = cfg.glanceFont()))
            Text(SimpleDateFormat(cfg.dateFormat.pattern, Locale.getDefault()).format(now), style = TextStyle(color = txt, fontSize = (18f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()), maxLines = 1)
        }
        if (cfg.layoutMode != WidgetLayoutMode.COMPACT) {
            Text(SimpleDateFormat("dd", Locale.getDefault()).format(now), style = TextStyle(color = acc, fontSize = (28f * cfg.fontSizeScale).sp, fontWeight = FontWeight.Bold, fontFamily = cfg.glanceFont()))
        }
    }
}

@Composable
private fun GlanceCalendarAgenda(cfg: WidgetConfig, cal: CalendarSnapshot, txt: ColorProvider, sub: ColorProvider, acc: ColorProvider) {
    val timeFmt = if (cfg.use24Hour) "EEE HH:mm" else "EEE h:mm a"
    Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically, horizontalAlignment = cfg.glanceAlignment()) {
        Text(SimpleDateFormat(cfg.dateFormat.pattern, Locale.getDefault()).format(Date()), style = TextStyle(color = acc, fontSize = (13f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()), maxLines = 1)
        Spacer(GlanceModifier.height(4.dp))
        when {
            !cal.hasPermission -> Text("Grant Calendar access in Settings", style = TextStyle(color = sub, fontSize = (11.5f * cfg.fontSizeScale).sp, fontFamily = cfg.glanceFont()))
            cal.events.isEmpty() -> Text("No upcoming events", style = TextStyle(color = sub, fontSize = (12f * cfg.fontSizeScale).sp, fontFamily = cfg.glanceFont()), modifier = GlanceModifier.clickable(actionRunCallback<OpenCalendarAction>()))
            else -> cal.events.take(2).forEach { ev ->
                val formatted = if (ev.isAllDay) ev.timeLabel else SimpleDateFormat(timeFmt, Locale.getDefault()).format(Date(ev.beginMillis))
                Text("• ${ev.title} ($formatted)", style = TextStyle(color = txt, fontSize = (11.5f * cfg.fontSizeScale).sp, fontFamily = cfg.glanceFont()), maxLines = 1, modifier = GlanceModifier.clickable(actionRunCallback<OpenCalendarAction>()))
            }
        }
    }
}

@Composable
private fun GlanceCalendarMonth(compact: Boolean, monthOffset: Int, cal: CalendarSnapshot, cfg: WidgetConfig, cols: ResolvedWidgetColors, txt: ColorProvider, sub: ColorProvider, acc: ColorProvider) {
    if (compact) {
        GlanceCalendarAgenda(cfg, cal, txt, sub, acc)
        return
    }
    val realNow = Calendar.getInstance()
    val nowCal = (realNow.clone() as Calendar).apply { add(Calendar.MONTH, monthOffset) }
    val isCurrentMonth = monthOffset == 0
    val today = if (isCurrentMonth) realNow.get(Calendar.DAY_OF_MONTH) else -1
    val days = nowCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val lead = ((nowCal.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, 1) }.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)
    Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
        Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "‹",
                style = TextStyle(color = acc, fontSize = 18.sp, fontWeight = FontWeight.Bold),
                modifier = GlanceModifier.padding(horizontal = 6.dp).clickable(actionRunCallback<CalendarMonthNavAction>(actionParametersOf(WidgetActionKeys.CalendarNav to "prev")))
            )
            Text(
                SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(nowCal.time),
                style = TextStyle(color = txt, fontSize = (13.5f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()),
                modifier = GlanceModifier.defaultWeight().clickable(actionRunCallback<CalendarMonthNavAction>(actionParametersOf(WidgetActionKeys.CalendarNav to "reset")))
            )
            Text(
                "›",
                style = TextStyle(color = acc, fontSize = 18.sp, fontWeight = FontWeight.Bold),
                modifier = GlanceModifier.padding(horizontal = 6.dp).clickable(actionRunCallback<CalendarMonthNavAction>(actionParametersOf(WidgetActionKeys.CalendarNav to "next")))
            )
        }
        Spacer(GlanceModifier.height(3.dp))
        Row(modifier = GlanceModifier.fillMaxWidth()) {
            listOf("S", "M", "T", "W", "T", "F", "S").forEach { wd ->
                Box(modifier = GlanceModifier.defaultWeight(), contentAlignment = Alignment.Center) {
                    Text(wd, style = TextStyle(color = sub, fontSize = 9.5.sp, fontWeight = FontWeight.Bold))
                }
            }
        }
        val rows = ((lead + days + 6) / 7).coerceAtMost(6)
        for (r in 0 until rows) {
            Row(modifier = GlanceModifier.fillMaxWidth()) {
                for (c in 0 until 7) {
                    val d = r * 7 + c - lead + 1
                    val valid = d in 1..days
                    val isToday = valid && d == today
                    Box(
                        modifier = GlanceModifier.defaultWeight().padding(vertical = 2.dp).then(
                            if (isToday) GlanceModifier.background(parseHexColor(cols.accentHex).copy(alpha = 0.28f)).cornerRadius(8.dp) else GlanceModifier
                        ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (valid) "$d" else " ", style = TextStyle(color = if (isToday) acc else txt, fontSize = 10.5.sp, fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal))
                    }
                }
            }
        }
        if (cal.hasPermission && cal.events.isNotEmpty()) {
            Spacer(GlanceModifier.height(3.dp))
            Text(
                "Next: ${cal.events.first().title}",
                style = TextStyle(color = acc, fontSize = 10.5.sp, fontFamily = cfg.glanceFont()),
                maxLines = 1,
                modifier = GlanceModifier.clickable(actionRunCallback<OpenCalendarAction>())
            )
        }
    }
}

@Composable
private fun GlanceWeather(appWidgetId: Int, cfg: WidgetConfig, cols: ResolvedWidgetColors, w: WeatherSnapshot, wide: Boolean, txt: ColorProvider, sub: ColorProvider, acc: ColorProvider) {
    val refresh = actionRunCallback<WeatherRefreshAction>(
        actionParametersOf(
            WidgetActionKeys.WidgetAppId to appWidgetId,
            WidgetActionKeys.WeatherCity to cfg.weatherCity,
            WidgetActionKeys.WeatherGps to cfg.weatherUseGps
        )
    )
    if (w is WeatherSnapshot.Ready) {
        val unit = if (cfg.weatherUseCelsius) "°C" else "°F"
        val temp = if (cfg.weatherUseCelsius) w.tempCelsius.roundToInt() else ((w.tempCelsius * 9 / 5) + 32).roundToInt()
        val iconBmp = WidgetBitmapFactory.createStyledIconBitmap(
            colors = cols,
            icon = if (w.weatherCode <= 1) GlanceBadgeIcon.WEATHER_SUN else GlanceBadgeIcon.WEATHER_CLOUD,
            iconStyle = cfg.iconStyle
        )
        Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically, horizontalAlignment = cfg.glanceAlignment()) {
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Image(ImageProvider(iconBmp), contentDescription = null, modifier = GlanceModifier.size(30.dp))
                Spacer(GlanceModifier.width(8.dp))
                Column(modifier = GlanceModifier.defaultWeight(), horizontalAlignment = cfg.glanceAlignment()) {
                    Text(w.locationName, style = TextStyle(color = sub, fontSize = (11f * cfg.fontSizeScale).sp, fontFamily = cfg.glanceFont()), maxLines = 1)
                    Text("$temp$unit", style = TextStyle(color = txt, fontSize = (24f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()))
                    val aqiPart = if (w.aqiUs != null) " • AQI ${w.aqiUs}" else ""
                    Text("${w.conditionLabel} • ${w.humidityPercent}%$aqiPart", style = TextStyle(color = acc, fontSize = (10.5f * cfg.fontSizeScale).sp, fontFamily = cfg.glanceFont()), maxLines = 1)
                }
                Text("↻", style = TextStyle(color = acc, fontSize = 20.sp, fontWeight = FontWeight.Bold), modifier = GlanceModifier.padding(8.dp).clickable(refresh))
            }
            if (wide && cfg.layoutMode != WidgetLayoutMode.COMPACT) {
                if (w.hourlyForecast.isNotEmpty()) {
                    Spacer(GlanceModifier.height(3.dp))
                    Row(modifier = GlanceModifier.fillMaxWidth()) {
                        w.hourlyForecast.take(4).forEach { h ->
                            val ht = if (cfg.weatherUseCelsius) h.tempCelsius.roundToInt() else ((h.tempCelsius * 9 / 5) + 32).roundToInt()
                            Text("${h.hourLabel} $ht°", style = TextStyle(color = sub, fontSize = (9.5f * cfg.fontSizeScale).sp, fontFamily = cfg.glanceFont()), modifier = GlanceModifier.defaultWeight(), maxLines = 1)
                        }
                    }
                }
                if (w.dailyForecast.isNotEmpty()) {
                    Spacer(GlanceModifier.height(3.dp))
                    Row(modifier = GlanceModifier.fillMaxWidth()) {
                        w.dailyForecast.take(4).forEach { d ->
                            val hi = if (cfg.weatherUseCelsius) d.highCelsius.roundToInt() else ((d.highCelsius * 9 / 5) + 32).roundToInt()
                            Text("${d.dayLabel} $hi°", style = TextStyle(color = txt, fontSize = (10f * cfg.fontSizeScale).sp, fontFamily = cfg.glanceFont()), modifier = GlanceModifier.defaultWeight(), maxLines = 1)
                        }
                    }
                }
                if (w.sunriseLabel.isNotBlank() && w.sunsetLabel.isNotBlank()) {
                    Spacer(GlanceModifier.height(2.dp))
                    Text(
                        "Sunrise ${w.sunriseLabel}  •  Sunset ${w.sunsetLabel}",
                        style = TextStyle(color = sub, fontSize = (9.5f * cfg.fontSizeScale).sp, fontFamily = cfg.glanceFont()),
                        maxLines = 1
                    )
                }
            }
        }
    } else {
        Row(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text("Weather", style = TextStyle(color = txt, fontSize = (15f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()))
                Text("Set city or GPS in Studio", style = TextStyle(color = sub, fontSize = (11f * cfg.fontSizeScale).sp, fontFamily = cfg.glanceFont()))
            }
            Text("↻", style = TextStyle(color = acc, fontSize = 20.sp), modifier = GlanceModifier.padding(8.dp).clickable(refresh))
        }
    }
}

@Composable
private fun GlanceBattery(cfg: WidgetConfig, cols: ResolvedWidgetColors, b: BatterySnapshot, ring: Boolean, txt: ColorProvider, sub: ColorProvider, acc: ColorProvider) {
    if (ring) {
        val bmp = WidgetBitmapFactory.createBatteryRing(cols, b)
        Box(modifier = GlanceModifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Image(ImageProvider(bmp), contentDescription = "Battery", modifier = GlanceModifier.fillMaxSize())
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("${b.percentage}%", style = TextStyle(color = txt, fontSize = (18f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()))
                Text(if (b.isCharging) "Charging" else "${b.temperatureC}°C", style = TextStyle(color = acc, fontSize = (10f * cfg.fontSizeScale).sp, fontFamily = cfg.glanceFont()))
            }
        }
    } else {
        val badgeBmp = WidgetBitmapFactory.createStyledIconBitmap(cols, GlanceBadgeIcon.BATTERY, cfg.iconStyle)
        Row(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Image(ImageProvider(badgeBmp), contentDescription = null, modifier = GlanceModifier.size(28.dp))
            Spacer(GlanceModifier.width(8.dp))
            Text("${b.percentage}%", style = TextStyle(color = acc, fontSize = (24f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()))
            Spacer(GlanceModifier.width(10.dp))
            Column(modifier = GlanceModifier.defaultWeight(), horizontalAlignment = cfg.glanceAlignment()) {
                Text(b.chargingSource, style = TextStyle(color = txt, fontSize = (13.5f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()))
                Text("${b.temperatureC}°C • ${b.healthLabel}", style = TextStyle(color = sub, fontSize = (11f * cfg.fontSizeScale).sp, fontFamily = cfg.glanceFont()))
            }
            Text("↻", style = TextStyle(color = acc, fontSize = 16.sp, fontWeight = FontWeight.Bold), modifier = GlanceModifier.padding(6.dp).clickable(actionRunCallback<RefreshAllAction>()))
        }
    }
}

@Composable
private fun GlanceSystemTelemetry(cfg: WidgetConfig, cols: ResolvedWidgetColors, d: DeviceTelemetrySnapshot, txt: ColorProvider, sub: ColorProvider, acc: ColorProvider) {
    val badgeBmp = WidgetBitmapFactory.createStyledIconBitmap(cols, GlanceBadgeIcon.MEMORY, cfg.iconStyle)
    if (cfg.layoutMode == WidgetLayoutMode.COMPACT) {
        Row(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Image(ImageProvider(badgeBmp), contentDescription = null, modifier = GlanceModifier.size(26.dp))
            Spacer(GlanceModifier.width(8.dp))
            Text(
                "${d.usedRamMb}/${d.totalRamMb}MB • ${String.format(Locale.US, "%.1fGB free", d.freeStorageGb)}",
                style = TextStyle(color = txt, fontSize = (12f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()),
                maxLines = 1
            )
        }
    } else {
        Row(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Image(ImageProvider(badgeBmp), contentDescription = null, modifier = GlanceModifier.size(28.dp))
            Spacer(GlanceModifier.width(10.dp))
            Column(modifier = GlanceModifier.defaultWeight(), verticalAlignment = Alignment.CenterVertically) {
                Text(d.deviceModel, style = TextStyle(color = acc, fontSize = (13f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()), maxLines = 1)
                Spacer(GlanceModifier.height(3.dp))
                Text("RAM: ${d.usedRamMb} / ${d.totalRamMb} MB", style = TextStyle(color = txt, fontSize = (11.5f * cfg.fontSizeScale).sp, fontFamily = cfg.glanceFont()))
                Text(String.format(Locale.US, "Storage Free: %.1f / %.1f GB", d.freeStorageGb, d.totalStorageGb), style = TextStyle(color = sub, fontSize = (11f * cfg.fontSizeScale).sp, fontFamily = cfg.glanceFont()))
            }
            Text("↻", style = TextStyle(color = acc, fontSize = 16.sp, fontWeight = FontWeight.Bold), modifier = GlanceModifier.padding(6.dp).clickable(actionRunCallback<RefreshAllAction>()))
        }
    }
}

@Composable
private fun GlanceScreenTime(cfg: WidgetConfig, cols: ResolvedWidgetColors, s: ScreenTimeSnapshot, txt: ColorProvider, sub: ColorProvider, acc: ColorProvider) {
    val badgeBmp = WidgetBitmapFactory.createStyledIconBitmap(cols, GlanceBadgeIcon.SCREEN_TIME, cfg.iconStyle)
    Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically, horizontalAlignment = cfg.glanceAlignment()) {
        Image(ImageProvider(badgeBmp), contentDescription = null, modifier = GlanceModifier.size(24.dp))
        Spacer(GlanceModifier.height(4.dp))
        if (!s.hasPermission) {
            Column(modifier = GlanceModifier.clickable(actionRunCallback<OpenUsageAccessAction>()), horizontalAlignment = cfg.glanceAlignment()) {
                Text("Usage Access", style = TextStyle(color = txt, fontSize = (12.5f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()))
                Text("Tap to enable ↗", style = TextStyle(color = acc, fontSize = (10f * cfg.fontSizeScale).sp, fontFamily = cfg.glanceFont()))
            }
        } else {
            Text("${s.totalMinutesToday / 60}h ${s.totalMinutesToday % 60}m", style = TextStyle(color = txt, fontSize = (19f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()))
            if (s.topAppName.isNotBlank()) Text(s.topAppName, style = TextStyle(color = acc, fontSize = (10.5f * cfg.fontSizeScale).sp, fontFamily = cfg.glanceFont()), maxLines = 1)
        }
    }
}

@Composable
private fun GlanceSearchBar(context: Context, appWidgetId: Int, cfg: WidgetConfig, cols: ResolvedWidgetColors, txt: ColorProvider, sub: ColorProvider, acc: ColorProvider) {
    val sc = SearchConfigCodec.decode(cfg.searchConfigJson, cfg)
    val preset = sc.designPreset
    val searchIntent = Intent(context, SearchOverlayActivity::class.java).apply {
        action = "com.m3widgetstudio.SEARCH_BAR_$appWidgetId"
        putExtra(SearchOverlayActivity.EXTRA_VOICE, false)
        putExtra(SearchOverlayActivity.EXTRA_WIDGET_ID, cfg.id)
        putExtra(SearchOverlayActivity.EXTRA_APP_WIDGET_ID, appWidgetId)
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val voiceIntent = Intent(context, SearchOverlayActivity::class.java).apply {
        action = "com.m3widgetstudio.SEARCH_VOICE_$appWidgetId"
        putExtra(SearchOverlayActivity.EXTRA_VOICE, true)
        putExtra(SearchOverlayActivity.EXTRA_WIDGET_ID, cfg.id)
        putExtra(SearchOverlayActivity.EXTRA_APP_WIDGET_ID, appWidgetId)
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val brandBmp = WidgetBitmapFactory.createSearchGlyphBitmap(
        kind = "BRAND",
        tintHex = sc.brandBadgeColorHex,
        provider = sc.searchProvider,
        chromaticG = (preset == SearchDesignPreset.CLASSIC_G || preset == SearchDesignPreset.SPECTRUM_SEARCH)
    )
    val searchBmp = WidgetBitmapFactory.createSearchGlyphBitmap(
        kind = if (preset == SearchDesignPreset.FUTURISTIC_AI) "AI" else "SEARCH",
        tintHex = sc.searchIconColorHex,
        provider = sc.searchProvider
    )
    val micBmp = WidgetBitmapFactory.createSearchGlyphBitmap("MIC", sc.micColorHex, sc.searchProvider)
    val lensBmp = WidgetBitmapFactory.createSearchGlyphBitmap("LENS", sc.lensColorHex, sc.searchProvider)
    val textCol = ColorProvider(parseHexColor(sc.placeholderColorHex, Color.White))
    val fontFam = when (preset) {
        SearchDesignPreset.NEON_CYBER, SearchDesignPreset.RETRO_SEARCH -> FontFamily.Monospace
        SearchDesignPreset.LUXURY_GOLD -> FontFamily.Serif
        else -> cfg.glanceFont()
    }

    val isDeck = preset == SearchDesignPreset.LARGE_SHORTCUTS_DECK
    Column(modifier = GlanceModifier.fillMaxSize().clickable(actionStartActivity(searchIntent)), verticalAlignment = Alignment.CenterVertically) {
        Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight(), verticalAlignment = Alignment.CenterVertically) {
            if (sc.showBrandBadge) {
                Image(ImageProvider(brandBmp), contentDescription = sc.searchProvider.displayName, modifier = GlanceModifier.size(26.dp))
                Spacer(GlanceModifier.width(8.dp))
            }
            if (sc.searchIconPosition == SearchIconPosition.START) {
                Image(ImageProvider(searchBmp), contentDescription = "Search", modifier = GlanceModifier.size(22.dp))
                Spacer(GlanceModifier.width(8.dp))
            }
            Text(
                text = sc.placeholderText,
                style = TextStyle(
                    color = textCol,
                    fontSize = (13.5f * cfg.fontSizeScale).sp,
                    fontFamily = fontFam,
                    fontWeight = cfg.glanceWeight()
                ),
                modifier = GlanceModifier.defaultWeight(),
                maxLines = 1
            )
            if (sc.searchIconPosition == SearchIconPosition.END) {
                Spacer(GlanceModifier.width(6.dp))
                Image(ImageProvider(searchBmp), contentDescription = "Search", modifier = GlanceModifier.size(22.dp))
            }
            if (sc.showMic) {
                Spacer(GlanceModifier.width(6.dp))
                Image(ImageProvider(micBmp), contentDescription = "Voice Search", modifier = GlanceModifier.size(24.dp).clickable(actionStartActivity(voiceIntent)))
            }
            if (sc.showLens) {
                Spacer(GlanceModifier.width(6.dp))
                Image(
                    ImageProvider(lensBmp),
                    contentDescription = "Lens Search",
                    modifier = GlanceModifier.size(23.dp).clickable(
                        actionRunCallback<OpenSearchShortcutAction>(
                            actionParametersOf(
                                WidgetActionKeys.SearchShortcut to SearchShortcutType.LENS.name,
                                WidgetActionKeys.SearchProviderName to sc.searchProvider.name
                            )
                        )
                    )
                )
            }
        }
        if (isDeck) {
            val chips = sc.enabledShortcuts.ifEmpty {
                listOf(SearchShortcutType.VOICE, SearchShortcutType.LENS, SearchShortcutType.IMAGES, SearchShortcutType.TRANSLATE)
            }.take(4)
            Spacer(GlanceModifier.height(6.dp))
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                chips.forEachIndexed { idx, s ->
                    if (idx > 0) Spacer(GlanceModifier.width(6.dp))
                    val action = if (s == SearchShortcutType.VOICE) {
                        actionStartActivity(voiceIntent)
                    } else {
                        actionRunCallback<OpenSearchShortcutAction>(
                            actionParametersOf(
                                WidgetActionKeys.SearchShortcut to s.name,
                                WidgetActionKeys.SearchProviderName to sc.searchProvider.name
                            )
                        )
                    }
                    Box(
                        modifier = GlanceModifier
                            .defaultWeight()
                            .background(parseHexColor(sc.searchIconColorHex, Color(0xFF4F378B)).copy(alpha = 0.22f))
                            .cornerRadius(12.dp)
                            .padding(vertical = 5.dp, horizontal = 4.dp)
                            .clickable(action),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = s.shortLabel,
                            style = TextStyle(color = textCol, fontSize = 11.sp, fontWeight = FontWeight.Medium, fontFamily = fontFam),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlanceMusic(cfg: WidgetConfig, cols: ResolvedWidgetColors, m: MediaSnapshot, txt: ColorProvider, sub: ColorProvider, acc: ColorProvider) {
    val musicBmp = WidgetBitmapFactory.createStyledIconBitmap(cols, GlanceBadgeIcon.MUSIC, cfg.iconStyle)
    val trackHeaderMod = if (m.packageName.isNotBlank()) {
        GlanceModifier.fillMaxWidth().clickable(
            actionRunCallback<OpenMediaAppAction>(actionParametersOf(WidgetActionKeys.MediaPkg to m.packageName))
        )
    } else {
        GlanceModifier.fillMaxWidth()
    }
    Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
        Row(modifier = trackHeaderMod, verticalAlignment = Alignment.CenterVertically) {
            Image(ImageProvider(musicBmp), contentDescription = null, modifier = GlanceModifier.size(26.dp))
            Spacer(GlanceModifier.width(8.dp))
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(m.title, style = TextStyle(color = txt, fontSize = (13.5f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()), maxLines = 1)
                if (cfg.layoutMode != WidgetLayoutMode.COMPACT) {
                    Text(m.artist, style = TextStyle(color = sub, fontSize = (11f * cfg.fontSizeScale).sp, fontFamily = cfg.glanceFont()), maxLines = 1)
                }
            }
        }
        Spacer(GlanceModifier.height(4.dp))
        Row(modifier = GlanceModifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalAlignment = Alignment.CenterVertically) {
            Text("⏮", style = TextStyle(color = txt, fontSize = 20.sp), modifier = GlanceModifier.padding(10.dp).clickable(actionRunCallback<MediaControlAction>(actionParametersOf(WidgetActionKeys.MediaCmd to "prev"))))
            Text(if (m.isPlaying) "⏸" else "▶", style = TextStyle(color = acc, fontSize = 22.sp, fontWeight = FontWeight.Bold), modifier = GlanceModifier.padding(12.dp).clickable(actionRunCallback<MediaControlAction>(actionParametersOf(WidgetActionKeys.MediaCmd to "toggle"))))
            Text("⏭", style = TextStyle(color = txt, fontSize = 20.sp), modifier = GlanceModifier.padding(10.dp).clickable(actionRunCallback<MediaControlAction>(actionParametersOf(WidgetActionKeys.MediaCmd to "next"))))
        }
    }
}

@Composable
private fun GlanceQuickToggles(cfg: WidgetConfig, cols: ResolvedWidgetColors, txt: ColorProvider, acc: ColorProvider) {
    val tileColor = when (cfg.iconStyle) {
        WidgetIconStyle.FILLED -> parseHexColor(cols.accentHex)
        WidgetIconStyle.TONAL_BADGE -> parseHexColor(cols.accentHex).copy(alpha = 0.2f)
        WidgetIconStyle.OUTLINED -> parseHexColor(cols.textHex).copy(alpha = 0.1f)
    }
    val tileTextColor = if (cfg.iconStyle == WidgetIconStyle.FILLED) ColorProvider(Color(0xFF121216)) else txt
    Row(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
        ToggleType.entries.forEach { t ->
            Box(
                modifier = GlanceModifier.defaultWeight().padding(horizontal = 3.dp, vertical = 8.dp)
                    .background(tileColor).cornerRadius(12.dp)
                    .clickable(actionRunCallback<QuickToggleAction>(actionParametersOf(WidgetActionKeys.ToggleName to t.name))),
                contentAlignment = Alignment.Center
            ) {
                Text(t.label, style = TextStyle(color = tileTextColor, fontSize = (11f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()))
            }
        }
    }
}

@Composable
private fun GlanceContact(cfg: WidgetConfig, cols: ResolvedWidgetColors, txt: ColorProvider, sub: ColorProvider, acc: ColorProvider) {
    val hasContact = cfg.contactUri.isNotBlank() || cfg.contactPhone.isNotBlank()
    val contactAction = actionRunCallback<ContactShortcutAction>(
        actionParametersOf(WidgetActionKeys.ContactUri to cfg.contactUri, WidgetActionKeys.ContactPhone to cfg.contactPhone)
    )
    val mod = if (hasContact) GlanceModifier.fillMaxSize().clickable(contactAction) else GlanceModifier.fillMaxSize()
    val avatarBg = when (cfg.iconStyle) {
        WidgetIconStyle.FILLED -> parseHexColor(cols.accentHex)
        WidgetIconStyle.TONAL_BADGE -> parseHexColor(cols.accentHex).copy(alpha = 0.22f)
        WidgetIconStyle.OUTLINED -> parseHexColor(cols.textHex).copy(alpha = 0.12f)
    }
    val glyphColor = if (cfg.iconStyle == WidgetIconStyle.FILLED) ColorProvider(Color(0xFF121216)) else acc
    Column(modifier = mod, verticalAlignment = Alignment.CenterVertically, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = GlanceModifier.size(38.dp).background(avatarBg).cornerRadius(19.dp), contentAlignment = Alignment.Center) {
            Text(cfg.contactName.take(1).uppercase().ifBlank { "★" }, style = TextStyle(color = glyphColor, fontSize = 18.sp, fontWeight = FontWeight.Bold))
        }
        Spacer(GlanceModifier.height(4.dp))
        Text(cfg.contactName.ifBlank { "Pick Contact" }, style = TextStyle(color = txt, fontSize = (12f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()), maxLines = 1)
        Text(cfg.contactPhone.ifBlank { if (hasContact) "Tap to call" else "Tap to choose" }, style = TextStyle(color = sub, fontSize = 10.sp), maxLines = 1)
    }
}

@Composable
private fun GlancePhoto(context: Context, cfg: WidgetConfig, sub: ColorProvider) {
    val bmp = WidgetBitmapFactory.loadShapedPhoto(context, cfg)
    if (bmp != null) {
        Image(ImageProvider(bmp), contentDescription = cfg.name, contentScale = ContentScale.Crop, modifier = GlanceModifier.fillMaxSize())
    } else {
        Text("Tap to pick photo", style = TextStyle(color = sub, fontSize = 12.sp))
    }
}

@Composable
private fun GlancePedometer(cfg: WidgetConfig, cols: ResolvedWidgetColors, p: PedometerSnapshot, txt: ColorProvider, sub: ColorProvider, acc: ColorProvider) {
    val badgeBmp = WidgetBitmapFactory.createStyledIconBitmap(cols, GlanceBadgeIcon.STEPS, cfg.iconStyle)
    Column(modifier = GlanceModifier.fillMaxSize().clickable(actionRunCallback<RefreshAllAction>()), verticalAlignment = Alignment.CenterVertically, horizontalAlignment = cfg.glanceAlignment()) {
        Image(ImageProvider(badgeBmp), contentDescription = null, modifier = GlanceModifier.size(24.dp))
        Spacer(GlanceModifier.height(3.dp))
        when {
            !p.sensorAvailable -> Text("No Step Sensor", style = TextStyle(color = sub, fontSize = (11.5f * cfg.fontSizeScale).sp, fontFamily = cfg.glanceFont()))
            !p.hasPermission -> Text("Grant Activity", style = TextStyle(color = txt, fontSize = (12f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()))
            else -> {
                Text("${p.steps}", style = TextStyle(color = txt, fontSize = (22f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()))
                Text("/ ${p.goalSteps} ↻", style = TextStyle(color = sub, fontSize = (10.5f * cfg.fontSizeScale).sp, fontFamily = cfg.glanceFont()))
            }
        }
    }
}

@Composable
private fun GlanceCompass(cfg: WidgetConfig, cols: ResolvedWidgetColors, c: CompassSnapshot, txt: ColorProvider, acc: ColorProvider) {
    val bmp = WidgetBitmapFactory.createCompassBitmap(cols, c)
    Box(modifier = GlanceModifier.fillMaxSize().clickable(actionRunCallback<RefreshCompassWidgetAction>()), contentAlignment = Alignment.Center) {
        Image(ImageProvider(bmp), contentDescription = "Compass", modifier = GlanceModifier.fillMaxSize())
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(if (c.sensorAvailable) "${c.azimuthDegrees.roundToInt()}°" else "N/A", style = TextStyle(color = txt, fontSize = (15f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()))
            if (cfg.layoutMode != WidgetLayoutMode.COMPACT) {
                Text(c.cardinal, style = TextStyle(color = acc, fontSize = (11f * cfg.fontSizeScale).sp, fontWeight = FontWeight.Bold, fontFamily = cfg.glanceFont()))
            }
        }
    }
}

@Composable
private fun GlanceLocation(cfg: WidgetConfig, cols: ResolvedWidgetColors, l: LocationSnapshot, txt: ColorProvider, sub: ColorProvider, acc: ColorProvider) {
    val badgeBmp = WidgetBitmapFactory.createStyledIconBitmap(cols, GlanceBadgeIcon.LOCATION, cfg.iconStyle)
    Column(modifier = GlanceModifier.fillMaxSize().clickable(actionRunCallback<RefreshAllAction>()), verticalAlignment = Alignment.CenterVertically, horizontalAlignment = cfg.glanceAlignment()) {
        Image(ImageProvider(badgeBmp), contentDescription = null, modifier = GlanceModifier.size(24.dp))
        Spacer(GlanceModifier.height(4.dp))
        Text(l.locality, style = TextStyle(color = txt, fontSize = (13.5f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()), maxLines = 1)
        if (l.coordinatesLabel.isNotBlank()) Text("${l.coordinatesLabel} ↻", style = TextStyle(color = sub, fontSize = (10.5f * cfg.fontSizeScale).sp, fontFamily = cfg.glanceFont()))
    }
}

@Composable
private fun GlanceQuotes(cfg: WidgetConfig, cols: ResolvedWidgetColors, q: QuoteFactItem, txt: ColorProvider, sub: ColorProvider, acc: ColorProvider) {
    val badgeBmp = WidgetBitmapFactory.createStyledIconBitmap(cols, GlanceBadgeIcon.QUOTE, cfg.iconStyle)
    Column(modifier = GlanceModifier.fillMaxSize().clickable(actionRunCallback<NextQuoteAction>()), verticalAlignment = Alignment.CenterVertically, horizontalAlignment = cfg.glanceAlignment()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(ImageProvider(badgeBmp), contentDescription = null, modifier = GlanceModifier.size(20.dp))
            Spacer(GlanceModifier.width(6.dp))
            Text(q.kind.uppercase(), style = TextStyle(color = acc, fontSize = (10f * cfg.fontSizeScale).sp, fontWeight = FontWeight.Bold, fontFamily = cfg.glanceFont()))
        }
        Spacer(GlanceModifier.height(3.dp))
        Text("“${q.text}”", style = TextStyle(color = txt, fontSize = (12.5f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()), maxLines = 3)
        Spacer(GlanceModifier.height(3.dp))
        Text("— ${q.author} (tap next)", style = TextStyle(color = sub, fontSize = (10.5f * cfg.fontSizeScale).sp, fontFamily = cfg.glanceFont()), maxLines = 1)
    }
}

@Composable
private fun GlanceTicTacToe(cfg: WidgetConfig, g: TicTacToeState, cols: ResolvedWidgetColors, txt: ColorProvider, acc: ColorProvider) {
    val tileBg = parseHexColor(cols.accentHex).copy(alpha = 0.2f)
    Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
        Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = when (g.winner) { "" -> "Turn: ${g.nextTurn}"; "DRAW" -> "Draw!"; else -> "${g.winner} Wins!" },
                style = TextStyle(color = acc, fontSize = (12f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()),
                modifier = GlanceModifier.defaultWeight()
            )
            Text("↺", style = TextStyle(color = txt, fontSize = 15.sp), modifier = GlanceModifier.padding(4.dp).clickable(actionRunCallback<TicTacToeResetAction>()))
        }
        Spacer(GlanceModifier.height(4.dp))
        for (r in 0..2) {
            Row(modifier = GlanceModifier.fillMaxWidth().padding(vertical = 2.dp)) {
                for (c in 0..2) {
                    val idx = r * 3 + c
                    val ch = g.cellAt(idx)
                    Box(
                        modifier = GlanceModifier.defaultWeight().height(34.dp).padding(horizontal = 2.dp)
                            .background(tileBg).cornerRadius(8.dp)
                            .clickable(actionRunCallback<TicTacToeMoveAction>(actionParametersOf(WidgetActionKeys.TttCell to idx))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (ch == ' ') " " else ch.toString(), style = TextStyle(color = if (ch == 'X') acc else txt, fontSize = (15f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()))
                    }
                }
            }
        }
    }
}

@Composable
private fun GlanceAdaptiveRoutine(
    cfg: WidgetConfig,
    cols: ResolvedWidgetColors,
    live: LiveSystemSnapshot,
    txt: ColorProvider,
    sub: ColorProvider,
    acc: ColorProvider
) {
    val state = AdaptiveRoutineEngine.evaluate(cfg, live)
    val badgeBmp = WidgetBitmapFactory.createStyledIconBitmap(cols, GlanceBadgeIcon.ADAPTIVE, cfg.iconStyle)
    Row(modifier = GlanceModifier.fillMaxSize().clickable(actionRunCallback<RefreshAllAction>()), verticalAlignment = Alignment.CenterVertically) {
        Image(ImageProvider(badgeBmp), contentDescription = null, modifier = GlanceModifier.size(28.dp))
        Spacer(GlanceModifier.width(10.dp))
        Column(modifier = GlanceModifier.defaultWeight(), horizontalAlignment = cfg.glanceAlignment()) {
            Text(state.routineBadge, style = TextStyle(color = acc, fontSize = (10.5f * cfg.fontSizeScale).sp, fontWeight = FontWeight.Bold, fontFamily = cfg.glanceFont()), maxLines = 1)
            Text(state.headline, style = TextStyle(color = txt, fontSize = (16f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()), maxLines = 1)
            if (cfg.layoutMode != WidgetLayoutMode.COMPACT) {
                Text(state.detail, style = TextStyle(color = sub, fontSize = (11f * cfg.fontSizeScale).sp, fontFamily = cfg.glanceFont()), maxLines = 1)
            }
        }
        Text("↻", style = TextStyle(color = acc, fontSize = 16.sp, fontWeight = FontWeight.Bold), modifier = GlanceModifier.padding(6.dp))
    }
}

@Composable
private fun GlanceNetworkDashboard(
    cfg: WidgetConfig,
    cols: ResolvedWidgetColors,
    net: NetworkSnapshot,
    bat: BatterySnapshot,
    dev: DeviceTelemetrySnapshot,
    txt: ColorProvider,
    sub: ColorProvider,
    acc: ColorProvider
) {
    val badgeBmp = WidgetBitmapFactory.createStyledIconBitmap(cols, GlanceBadgeIcon.WIFI_NET, cfg.iconStyle)
    val statusText = when {
        !net.isConnected -> "Offline • Check Wi-Fi or SIM"
        net.isValidated -> "${net.transportLabel} • Online"
        else -> "${net.transportLabel} • Connected"
    }
    Row(modifier = GlanceModifier.fillMaxSize().clickable(actionRunCallback<RefreshAllAction>()), verticalAlignment = Alignment.CenterVertically) {
        Image(ImageProvider(badgeBmp), contentDescription = null, modifier = GlanceModifier.size(28.dp))
        Spacer(GlanceModifier.width(10.dp))
        Column(modifier = GlanceModifier.defaultWeight(), horizontalAlignment = cfg.glanceAlignment()) {
            Text(statusText, style = TextStyle(color = txt, fontSize = (14f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()), maxLines = 1)
            if (cfg.layoutMode != WidgetLayoutMode.COMPACT) {
                val speed = if (net.downstreamKbps > 0) "${net.downstreamKbps / 1000} Mbps" else if (net.isMetered) "Metered" else "Unmetered"
                Text(
                    "$speed • Bat ${bat.percentage}% • ${String.format(Locale.US, "%.1fGB", dev.freeStorageGb)} free",
                    style = TextStyle(color = sub, fontSize = (11f * cfg.fontSizeScale).sp, fontFamily = cfg.glanceFont()),
                    maxLines = 1
                )
            }
        }
        Text("↻", style = TextStyle(color = acc, fontSize = 16.sp), modifier = GlanceModifier.padding(6.dp))
    }
}

@Composable
private fun GlanceHabitNote(
    cfg: WidgetConfig,
    cols: ResolvedWidgetColors,
    items: List<HabitNoteItem>,
    txt: ColorProvider,
    sub: ColorProvider,
    acc: ColorProvider
) {
    val badgeBmp = WidgetBitmapFactory.createStyledIconBitmap(cols, GlanceBadgeIcon.HABIT, cfg.iconStyle)
    Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
        Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Image(ImageProvider(badgeBmp), contentDescription = null, modifier = GlanceModifier.size(20.dp))
            Spacer(GlanceModifier.width(6.dp))
            Text(cfg.name, style = TextStyle(color = acc, fontSize = (12f * cfg.fontSizeScale).sp, fontWeight = FontWeight.Bold, fontFamily = cfg.glanceFont()), modifier = GlanceModifier.defaultWeight(), maxLines = 1)
            val done = items.count { it.completedToday }
            Text("$done/${items.size}", style = TextStyle(color = sub, fontSize = 11.sp))
        }
        Spacer(GlanceModifier.height(4.dp))
        if (items.isEmpty()) {
            Text(cfg.noteBody.ifBlank { "Add habits or notes in Studio" }, style = TextStyle(color = txt, fontSize = (12f * cfg.fontSizeScale).sp, fontFamily = cfg.glanceFont()), maxLines = 2)
        } else {
            items.take(3).forEach { h ->
                val mark = if (h.completedToday) "☑" else "☐"
                Text(
                    "$mark ${h.title}${if (h.streakCount > 0) " (${h.streakCount}d)" else ""}",
                    style = TextStyle(
                        color = if (h.completedToday) acc else txt,
                        fontSize = (11.5f * cfg.fontSizeScale).sp,
                        fontFamily = cfg.glanceFont()
                    ),
                    maxLines = 1,
                    modifier = GlanceModifier.fillMaxWidth().padding(vertical = 2.dp).clickable(
                        actionRunCallback<ToggleHabitAction>(actionParametersOf(WidgetActionKeys.HabitId to h.id))
                    )
                )
            }
        }
    }
}

@Composable
private fun GlanceSmartStack(
    context: Context,
    appWidgetId: Int,
    cfg: WidgetConfig,
    cols: ResolvedWidgetColors,
    live: LiveSystemSnapshot,
    calOffset: Int,
    countdownIdx: Int,
    txt: ColorProvider,
    sub: ColorProvider,
    acc: ColorProvider
) {
    val pages = AdaptiveRoutineEngine.parseStackCategories(cfg.stackCategoriesCsv)
    val idx = Math.floorMod(live.stackPageIndex, pages.size)
    val activeCat = pages[idx]
    val prevAction = actionRunCallback<StackPageNavAction>(
        actionParametersOf(WidgetActionKeys.StackDelta to -1, WidgetActionKeys.StackCount to pages.size)
    )
    val nextAction = actionRunCallback<StackPageNavAction>(
        actionParametersOf(WidgetActionKeys.StackDelta to 1, WidgetActionKeys.StackCount to pages.size)
    )

    Column(modifier = GlanceModifier.fillMaxSize()) {
        Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("‹", style = TextStyle(color = acc, fontSize = 18.sp, fontWeight = FontWeight.Bold), modifier = GlanceModifier.padding(horizontal = 6.dp).clickable(prevAction))
            Text(
                "${activeCat.displayName} (${idx + 1}/${pages.size})",
                style = TextStyle(color = sub, fontSize = 10.sp, fontFamily = cfg.glanceFont()),
                modifier = GlanceModifier.defaultWeight(),
                maxLines = 1
            )
            Text("›", style = TextStyle(color = acc, fontSize = 18.sp, fontWeight = FontWeight.Bold), modifier = GlanceModifier.padding(horizontal = 6.dp).clickable(nextAction))
        }
        Spacer(GlanceModifier.height(2.dp))
        Box(modifier = GlanceModifier.fillMaxWidth().defaultWeight(), contentAlignment = Alignment.Center) {
            when (activeCat) {
                WidgetCategory.DIGITAL_MINIMAL -> GlanceDigitalClock(context, cfg, cols, txt, acc, split = false)
                WidgetCategory.DIGITAL_EXPRESSIVE -> GlanceDigitalClock(context, cfg, cols, txt, acc, split = true)
                WidgetCategory.WEATHER_COMPACT -> GlanceWeather(appWidgetId, cfg, cols, live.weather, wide = false, txt, sub, acc)
                WidgetCategory.WEATHER_FORECAST -> GlanceWeather(appWidgetId, cfg, cols, live.weather, wide = true, txt, sub, acc)
                WidgetCategory.BATTERY_RING -> GlanceBattery(cfg, cols, live.battery, ring = true, txt, sub, acc)
                WidgetCategory.BATTERY_PILL -> GlanceBattery(cfg, cols, live.battery, ring = false, txt, sub, acc)
                WidgetCategory.CALENDAR_AGENDA -> GlanceCalendarAgenda(cfg, live.calendar, txt, sub, acc)
                WidgetCategory.CALENDAR_MONTH -> GlanceCalendarMonth(compact = true, calOffset, live.calendar, cfg, cols, txt, sub, acc)
                WidgetCategory.MUSIC_PLAYER -> GlanceMusic(cfg, cols, live.media, txt, sub, acc)
                WidgetCategory.NETWORK_DASHBOARD -> GlanceNetworkDashboard(cfg, cols, live.network, live.battery, live.device, txt, sub, acc)
                WidgetCategory.ADAPTIVE_ROUTINE -> GlanceAdaptiveRoutine(cfg, cols, live, txt, sub, acc)
                WidgetCategory.HABIT_NOTE -> GlanceHabitNote(cfg, cols, live.habitNotes, txt, sub, acc)
                WidgetCategory.TODO_LIST -> GlanceTodoList(appWidgetId, cfg, cols, live.todoLists, live.todoTasks, txt, sub, acc)
                WidgetCategory.WATER_TRACKER -> GlanceWaterTracker(cfg, cols, live.waterIntake, txt, sub, acc)
                WidgetCategory.BLUETOOTH_BATTERY -> GlanceBluetoothBattery(cfg, cols, live.battery, live.bluetoothBattery, txt, sub, acc)
                WidgetCategory.FOCUS_TIMER -> GlanceFocusTimer(cfg, cols, live.focusSession, txt, sub, acc)
                WidgetCategory.COUNTDOWN -> GlanceCountdown(cfg, cols, live.countdowns, countdownIdx, txt, sub, acc)
                WidgetCategory.ANALOG_3D -> GlanceAnalog3DClock(cfg, cols)
                WidgetCategory.DIGITAL_FLIP -> GlanceFlipClock(cfg, cols, txt, sub)
                WidgetCategory.WORLD_CLOCK -> GlanceWorldClock(cfg, cols, txt, sub, acc)
                WidgetCategory.WEATHER_DIAL -> GlanceWeatherDial(appWidgetId, cfg, cols, live.weather, txt, sub, acc)
                WidgetCategory.COMPASS_MINIMAL -> GlanceMinimalCompass(cfg, cols, live.compass, txt, acc)
                WidgetCategory.COMPASS_DIGITAL -> GlanceDigitalCompass(cfg, cols, live.compass, txt, sub, acc)
                WidgetCategory.BATTERY_ROTATING_DIAL -> GlanceRotatingBatteryDial(cfg, cols, live.battery, txt, acc)
                WidgetCategory.CUSTOM_TEXT -> GlanceCustomText(cfg, cols, txt, sub, acc)
                else -> GlanceQuotes(cfg, cols, live.quote, txt, sub, acc)
            }
        }
    }
}

@Composable
private fun GlanceTodoList(
    appWidgetId: Int,
    cfg: WidgetConfig,
    cols: ResolvedWidgetColors,
    lists: List<TodoList>,
    allTasks: List<TodoTask>,
    txt: ColorProvider,
    sub: ColorProvider,
    acc: ColorProvider
) {
    val activeList = lists.firstOrNull { it.id == cfg.activeTodoListId } ?: lists.firstOrNull()
    val tasks = if (activeList != null) allTasks.filter { it.listId == activeList.id } else allTasks
    val doneCount = tasks.count { it.isCompleted }
    val badgeBmp = WidgetBitmapFactory.createStyledIconBitmap(cols, GlanceBadgeIcon.TODO, cfg.iconStyle)

    Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
        Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Image(ImageProvider(badgeBmp), contentDescription = null, modifier = GlanceModifier.size(20.dp))
            Spacer(GlanceModifier.width(6.dp))
            Text(
                text = activeList?.name ?: "Tasks",
                style = TextStyle(color = acc, fontSize = (12.5f * cfg.fontSizeScale).sp, fontWeight = FontWeight.Bold, fontFamily = cfg.glanceFont()),
                modifier = GlanceModifier.defaultWeight().clickable(
                    actionRunCallback<CycleTodoListAction>(actionParametersOf(WidgetActionKeys.WidgetAppId to appWidgetId))
                ),
                maxLines = 1
            )
            Text("$doneCount/${tasks.size}", style = TextStyle(color = sub, fontSize = 11.sp))
        }
        Spacer(GlanceModifier.height(4.dp))
        if (tasks.isEmpty()) {
            Text("Add tasks in Studio", style = TextStyle(color = sub, fontSize = (11.5f * cfg.fontSizeScale).sp))
        } else {
            val ordered = tasks.sortedBy { it.isCompleted }
            ordered.take(4).forEach { task ->
                val mark = if (task.isCompleted) "☑" else "☐"
                Text(
                    "$mark ${task.title}",
                    style = TextStyle(
                        color = if (task.isCompleted) sub else txt,
                        fontSize = (11.5f * cfg.fontSizeScale).sp,
                        fontFamily = cfg.glanceFont()
                    ),
                    maxLines = 1,
                    modifier = GlanceModifier.fillMaxWidth().padding(vertical = 2.dp).clickable(
                        actionRunCallback<ToggleTodoTaskAction>(actionParametersOf(WidgetActionKeys.TaskId to task.id))
                    )
                )
            }
        }
    }
}

@Composable
private fun GlanceWaterTracker(
    cfg: WidgetConfig,
    cols: ResolvedWidgetColors,
    entry: WaterIntakeEntry,
    txt: ColorProvider,
    sub: ColorProvider,
    acc: ColorProvider
) {
    val badgeBmp = WidgetBitmapFactory.createStyledIconBitmap(cols, GlanceBadgeIcon.WATER, cfg.iconStyle)
    val pct = ((entry.totalMl.toFloat() / entry.goalMl.coerceAtLeast(250).toFloat()) * 100f).roundToInt().coerceIn(0, 100)
    val displayConsumed = if (entry.unit.equals("oz", ignoreCase = true)) {
        "${(entry.totalMl / 29.5735).roundToInt()} / ${(entry.goalMl / 29.5735).roundToInt()} oz"
    } else {
        "${entry.totalMl} / ${entry.goalMl} ml"
    }
    val pillBg = parseHexColor(cols.accentHex).copy(alpha = 0.22f)

    Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
        Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Image(ImageProvider(badgeBmp), contentDescription = null, modifier = GlanceModifier.size(22.dp))
            Spacer(GlanceModifier.width(6.dp))
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text("Hydration ($pct%)", style = TextStyle(color = acc, fontSize = (11.5f * cfg.fontSizeScale).sp, fontWeight = FontWeight.Bold, fontFamily = cfg.glanceFont()))
                Text(displayConsumed, style = TextStyle(color = txt, fontSize = (13.5f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()), maxLines = 1)
            }
        }
        Spacer(GlanceModifier.height(6.dp))
        Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = GlanceModifier.defaultWeight().background(pillBg).cornerRadius(12.dp).padding(vertical = 5.dp)
                    .clickable(actionRunCallback<AddWaterAction>(actionParametersOf(WidgetActionKeys.WaterDeltaMl to 250))),
                contentAlignment = Alignment.Center
            ) {
                Text("+250ml", style = TextStyle(color = acc, fontSize = 11.sp, fontWeight = FontWeight.Bold))
            }
            Spacer(GlanceModifier.width(6.dp))
            Box(
                modifier = GlanceModifier.defaultWeight().background(pillBg).cornerRadius(12.dp).padding(vertical = 5.dp)
                    .clickable(actionRunCallback<AddWaterAction>(actionParametersOf(WidgetActionKeys.WaterDeltaMl to 500))),
                contentAlignment = Alignment.Center
            ) {
                Text("+500ml", style = TextStyle(color = txt, fontSize = 11.sp, fontWeight = FontWeight.Bold))
            }
            Spacer(GlanceModifier.width(6.dp))
            Text(
                "↺",
                style = TextStyle(color = sub, fontSize = 14.sp, fontWeight = FontWeight.Bold),
                modifier = GlanceModifier.padding(horizontal = 6.dp, vertical = 4.dp)
                    .clickable(actionRunCallback<AddWaterAction>(actionParametersOf(WidgetActionKeys.WaterAction to "reset")))
            )
        }
    }
}

@Composable
private fun GlanceBluetoothBattery(
    cfg: WidgetConfig,
    cols: ResolvedWidgetColors,
    phoneBat: BatterySnapshot,
    bt: BluetoothBatterySnapshot,
    txt: ColorProvider,
    sub: ColorProvider,
    acc: ColorProvider
) {
    val badgeBmp = WidgetBitmapFactory.createStyledIconBitmap(cols, GlanceBadgeIcon.BLUETOOTH, cfg.iconStyle)
    Column(modifier = GlanceModifier.fillMaxSize().clickable(actionRunCallback<RefreshAllAction>()), verticalAlignment = Alignment.CenterVertically) {
        Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Image(ImageProvider(badgeBmp), contentDescription = null, modifier = GlanceModifier.size(20.dp))
            Spacer(GlanceModifier.width(6.dp))
            Text("Phone ${phoneBat.percentage}%${if (phoneBat.isCharging) " ⚡" else ""}", style = TextStyle(color = txt, fontSize = (13f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()), modifier = GlanceModifier.defaultWeight(), maxLines = 1)
            Text("↻", style = TextStyle(color = acc, fontSize = 14.sp))
        }
        Spacer(GlanceModifier.height(4.dp))
        when {
            !bt.hasPermission -> Text("Grant Bluetooth permission in Settings", style = TextStyle(color = sub, fontSize = (11f * cfg.fontSizeScale).sp), maxLines = 2)
            !bt.bluetoothEnabled -> Text("Bluetooth is Off", style = TextStyle(color = sub, fontSize = (11f * cfg.fontSizeScale).sp))
            bt.devices.isEmpty() -> Text("No connected audio or watch", style = TextStyle(color = sub, fontSize = (11f * cfg.fontSizeScale).sp))
            else -> bt.devices.take(2).forEach { dev ->
                val lvl = dev.batteryPercent?.let { "$it%" } ?: "Unavailable"
                Text("${dev.name} • $lvl", style = TextStyle(color = acc, fontSize = (11.5f * cfg.fontSizeScale).sp, fontFamily = cfg.glanceFont()), maxLines = 1)
            }
        }
    }
}

@Composable
private fun GlanceFocusTimer(
    cfg: WidgetConfig,
    cols: ResolvedWidgetColors,
    focus: FocusSessionState,
    txt: ColorProvider,
    sub: ColorProvider,
    acc: ColorProvider
) {
    val badgeBmp = WidgetBitmapFactory.createStyledIconBitmap(cols, GlanceBadgeIcon.TIMER, cfg.iconStyle)
    val rem = focus.currentRemainingSeconds(System.currentTimeMillis())
    val mins = rem / 60
    val secs = rem % 60
    val modeLabel = if (focus.isBreakMode) "Break" else "Focus"
    val pillBg = parseHexColor(cols.accentHex).copy(alpha = 0.22f)

    Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
        Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Image(ImageProvider(badgeBmp), contentDescription = null, modifier = GlanceModifier.size(20.dp))
            Spacer(GlanceModifier.width(6.dp))
            Text("$modeLabel • ${focus.completedSessionsToday} today", style = TextStyle(color = sub, fontSize = (11f * cfg.fontSizeScale).sp), modifier = GlanceModifier.defaultWeight(), maxLines = 1)
        }
        Spacer(GlanceModifier.height(3.dp))
        Text(
            String.format(Locale.US, "%02d:%02d", mins, secs),
            style = TextStyle(color = txt, fontSize = (24f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont())
        )
        Spacer(GlanceModifier.height(4.dp))
        Row(modifier = GlanceModifier.fillMaxWidth()) {
            Box(
                modifier = GlanceModifier.defaultWeight().background(pillBg).cornerRadius(12.dp).padding(vertical = 4.dp)
                    .clickable(actionRunCallback<FocusTimerAction>(actionParametersOf(WidgetActionKeys.FocusCmd to "toggle"))),
                contentAlignment = Alignment.Center
            ) {
                Text(if (focus.isRunning) "Pause" else "Start", style = TextStyle(color = acc, fontSize = 11.sp, fontWeight = FontWeight.Bold))
            }
            Spacer(GlanceModifier.width(6.dp))
            Box(
                modifier = GlanceModifier.defaultWeight().background(pillBg).cornerRadius(12.dp).padding(vertical = 4.dp)
                    .clickable(actionRunCallback<FocusTimerAction>(actionParametersOf(WidgetActionKeys.FocusCmd to "switch"))),
                contentAlignment = Alignment.Center
            ) {
                Text(if (focus.isBreakMode) "Work" else "Break", style = TextStyle(color = txt, fontSize = 11.sp, fontWeight = FontWeight.Bold))
            }
            Spacer(GlanceModifier.width(4.dp))
            Text("↺", style = TextStyle(color = sub, fontSize = 14.sp), modifier = GlanceModifier.padding(4.dp).clickable(actionRunCallback<FocusTimerAction>(actionParametersOf(WidgetActionKeys.FocusCmd to "reset"))))
        }
    }
}

@Composable
private fun GlanceCountdown(
    cfg: WidgetConfig,
    cols: ResolvedWidgetColors,
    items: List<CountdownItem>,
    index: Int,
    txt: ColorProvider,
    sub: ColorProvider,
    acc: ColorProvider
) {
    val badgeBmp = WidgetBitmapFactory.createStyledIconBitmap(cols, GlanceBadgeIcon.COUNTDOWN, cfg.iconStyle)
    if (items.isEmpty()) {
        Row(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Image(ImageProvider(badgeBmp), contentDescription = null, modifier = GlanceModifier.size(24.dp))
            Spacer(GlanceModifier.width(8.dp))
            Text("Add Countdown in Studio", style = TextStyle(color = sub, fontSize = 12.sp))
        }
        return
    }
    val safeIdx = Math.floorMod(index, items.size)
    val item = items[safeIdx]
    val daysLeft = ((item.targetMillis - System.currentTimeMillis()) / 86_400_000L).toInt()
    val counterLabel = when {
        daysLeft > 0 -> "$daysLeft days left"
        daysLeft == 0 -> "Today!"
        else -> "${-daysLeft}d ago"
    }

    Row(
        modifier = GlanceModifier.fillMaxSize().clickable(
            actionRunCallback<CycleCountdownAction>(actionParametersOf(WidgetActionKeys.StackDelta to 1))
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(ImageProvider(badgeBmp), contentDescription = null, modifier = GlanceModifier.size(28.dp))
        Spacer(GlanceModifier.width(8.dp))
        Column(modifier = GlanceModifier.defaultWeight(), horizontalAlignment = cfg.glanceAlignment()) {
            Text(item.title, style = TextStyle(color = sub, fontSize = (11.5f * cfg.fontSizeScale).sp, fontFamily = cfg.glanceFont()), maxLines = 1)
            Text(counterLabel, style = TextStyle(color = acc, fontSize = (20f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()), maxLines = 1)
        }
        if (items.size > 1) {
            Text("${safeIdx + 1}/${items.size} ›", style = TextStyle(color = sub, fontSize = 11.sp))
        }
    }
}

@Composable
private fun GlanceAnalog3DClock(cfg: WidgetConfig, cols: ResolvedWidgetColors) {
    val bmp = WidgetBitmapFactory.createAnalogDial3D(cfg, cols)
    Image(ImageProvider(bmp), contentDescription = "3D Analog Clock", modifier = GlanceModifier.fillMaxSize())
}

@Composable
private fun GlanceFlipClock(cfg: WidgetConfig, cols: ResolvedWidgetColors, txt: ColorProvider, sub: ColorProvider) {
    val bmp = WidgetBitmapFactory.createFlipClockBitmap(cfg, cols)
    Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically, horizontalAlignment = Alignment.CenterHorizontally) {
        Image(ImageProvider(bmp), contentDescription = "Flip Clock", modifier = GlanceModifier.fillMaxWidth().defaultWeight())
        if (cfg.layoutMode != WidgetLayoutMode.COMPACT) {
            Text(SimpleDateFormat(cfg.dateFormat.pattern, Locale.getDefault()).format(Date()), style = TextStyle(color = sub, fontSize = 10.5.sp, fontFamily = cfg.glanceFont()), maxLines = 1)
        }
    }
}

@Composable
private fun GlanceWorldClock(cfg: WidgetConfig, cols: ResolvedWidgetColors, txt: ColorProvider, sub: ColorProvider, acc: ColorProvider) {
    val entries = WorldClockCatalog.evaluateZones(cfg.worldClockZonesCsv, cfg.use24Hour)
    val badgeBmp = WidgetBitmapFactory.createStyledIconBitmap(cols, GlanceBadgeIcon.WORLD, cfg.iconStyle)
    Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
        Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Image(ImageProvider(badgeBmp), contentDescription = null, modifier = GlanceModifier.size(18.dp))
            Spacer(GlanceModifier.width(6.dp))
            Text("World Time", style = TextStyle(color = acc, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = cfg.glanceFont()))
        }
        Spacer(GlanceModifier.height(4.dp))
        entries.take(3).forEach { entry ->
            Row(modifier = GlanceModifier.fillMaxWidth().padding(vertical = 1.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("${entry.cityLabel} (${entry.dayOffsetLabel})", style = TextStyle(color = sub, fontSize = (11f * cfg.fontSizeScale).sp, fontFamily = cfg.glanceFont()), modifier = GlanceModifier.defaultWeight(), maxLines = 1)
                Text(entry.formattedTime, style = TextStyle(color = txt, fontSize = (12.5f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()), maxLines = 1)
            }
        }
    }
}

@Composable
private fun GlanceWeatherDial(appWidgetId: Int, cfg: WidgetConfig, cols: ResolvedWidgetColors, w: WeatherSnapshot, txt: ColorProvider, sub: ColorProvider, acc: ColorProvider) {
    val refresh = actionRunCallback<WeatherRefreshAction>(
        actionParametersOf(WidgetActionKeys.WidgetAppId to appWidgetId, WidgetActionKeys.WeatherCity to cfg.weatherCity, WidgetActionKeys.WeatherGps to cfg.weatherUseGps)
    )
    val dialBmp = WidgetBitmapFactory.createWeatherDialBitmap(cols, w)
    Box(modifier = GlanceModifier.fillMaxSize().clickable(refresh), contentAlignment = Alignment.Center) {
        Image(ImageProvider(dialBmp), contentDescription = null, modifier = GlanceModifier.fillMaxSize())
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (w is WeatherSnapshot.Ready) {
                val unit = if (cfg.weatherUseCelsius) "°C" else "°F"
                val temp = if (cfg.weatherUseCelsius) w.tempCelsius.roundToInt() else ((w.tempCelsius * 9 / 5) + 32).roundToInt()
                Text("$temp$unit", style = TextStyle(color = txt, fontSize = (18f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()))
                val sunTxt = if (w.sunriseLabel.isNotBlank()) "☀ ${w.sunriseLabel}" else w.conditionLabel
                Text(sunTxt, style = TextStyle(color = acc, fontSize = 9.5.sp, fontFamily = cfg.glanceFont()), maxLines = 1)
            } else {
                Text("Weather", style = TextStyle(color = txt, fontSize = 13.sp, fontWeight = FontWeight.Bold))
                Text("Tap ↻", style = TextStyle(color = sub, fontSize = 10.sp))
            }
        }
    }
}

@Composable
private fun GlanceMinimalCompass(cfg: WidgetConfig, cols: ResolvedWidgetColors, c: CompassSnapshot, txt: ColorProvider, acc: ColorProvider) {
    Column(modifier = GlanceModifier.fillMaxSize().clickable(actionRunCallback<RefreshCompassWidgetAction>()), verticalAlignment = Alignment.CenterVertically, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            if (c.sensorAvailable) "${c.azimuthDegrees.roundToInt()}°" else "N/A",
            style = TextStyle(color = txt, fontSize = (24f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont())
        )
        Text(
            if (c.sensorAvailable) c.cardinal else "No Sensor",
            style = TextStyle(color = acc, fontSize = (14f * cfg.fontSizeScale).sp, fontWeight = FontWeight.Bold, fontFamily = cfg.glanceFont())
        )
    }
}

@Composable
private fun GlanceDigitalCompass(cfg: WidgetConfig, cols: ResolvedWidgetColors, c: CompassSnapshot, txt: ColorProvider, sub: ColorProvider, acc: ColorProvider) {
    val bmp = WidgetBitmapFactory.createCompassBitmap(cols, c)
    Row(modifier = GlanceModifier.fillMaxSize().clickable(actionRunCallback<RefreshCompassWidgetAction>()), verticalAlignment = Alignment.CenterVertically) {
        Image(ImageProvider(bmp), contentDescription = "Compass Dial", modifier = GlanceModifier.size(64.dp))
        Spacer(GlanceModifier.width(10.dp))
        Column(modifier = GlanceModifier.defaultWeight(), horizontalAlignment = cfg.glanceAlignment()) {
            Text(
                if (c.sensorAvailable) "${c.azimuthDegrees.roundToInt()}° ${c.cardinal}" else "Sensor Unavailable",
                style = TextStyle(color = txt, fontSize = (17f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()),
                maxLines = 1
            )
            Text(
                if (c.sensorAvailable) "${c.accuracyLabel} • Tap ↻" else "Magnetometer missing",
                style = TextStyle(color = sub, fontSize = (11f * cfg.fontSizeScale).sp, fontFamily = cfg.glanceFont()),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun GlanceRotatingBatteryDial(cfg: WidgetConfig, cols: ResolvedWidgetColors, b: BatterySnapshot, txt: ColorProvider, acc: ColorProvider) {
    val bmp = WidgetBitmapFactory.createRotatingBatteryDial(cols, b)
    Box(modifier = GlanceModifier.fillMaxSize().clickable(actionRunCallback<RefreshAllAction>()), contentAlignment = Alignment.Center) {
        Image(ImageProvider(bmp), contentDescription = "Battery Dial", modifier = GlanceModifier.fillMaxSize())
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("${b.percentage}%", style = TextStyle(color = txt, fontSize = (18f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()))
            Text(if (b.isCharging) "⚡ Charging" else "${b.temperatureC}°C", style = TextStyle(color = acc, fontSize = 10.sp))
        }
    }
}

@Composable
private fun GlanceCustomText(cfg: WidgetConfig, cols: ResolvedWidgetColors, txt: ColorProvider, sub: ColorProvider, acc: ColorProvider) {
    val badgeBmp = WidgetBitmapFactory.createStyledIconBitmap(cols, GlanceBadgeIcon.CUSTOM_TEXT, cfg.iconStyle)
    Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically, horizontalAlignment = cfg.glanceAlignment()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(ImageProvider(badgeBmp), contentDescription = null, modifier = GlanceModifier.size(18.dp))
            Spacer(GlanceModifier.width(6.dp))
            Text(cfg.customTextHeadline.ifBlank { cfg.name }, style = TextStyle(color = acc, fontSize = (14.5f * cfg.fontSizeScale).sp, fontWeight = cfg.glanceWeight(), fontFamily = cfg.glanceFont()), maxLines = 1)
        }
        Spacer(GlanceModifier.height(4.dp))
        Text(cfg.noteBody, style = TextStyle(color = txt, fontSize = (12f * cfg.fontSizeScale).sp, fontFamily = cfg.glanceFont()), maxLines = 2)
    }
}

@Composable
private fun GlanceAppShortcuts(context: Context, cfg: WidgetConfig, cols: ResolvedWidgetColors, pkgs: List<String>, txt: ColorProvider, sub: ColorProvider) {
    val appContainer = (context.applicationContext as? M3WidgetStudioApp)?.container
    Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
        if (pkgs.isEmpty()) {
            Text("Pick Apps in Studio", style = TextStyle(color = sub, fontSize = 12.sp))
        } else {
            Row(modifier = GlanceModifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                pkgs.take(4).forEach { pkg ->
                    val info = appContainer?.installedAppsProvider?.resolvePackageInfo(pkg)
                    val iconBmp = appContainer?.installedAppsProvider?.loadAppIconBitmap(pkg, 96)
                    Column(
                        modifier = GlanceModifier.defaultWeight().padding(horizontal = 3.dp).clickable(
                            actionRunCallback<OpenMediaAppAction>(actionParametersOf(WidgetActionKeys.MediaPkg to pkg))
                        ),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (iconBmp != null) {
                            Image(ImageProvider(iconBmp), contentDescription = info?.label ?: pkg, modifier = GlanceModifier.size(34.dp))
                        } else {
                            val badge = WidgetBitmapFactory.createStyledIconBitmap(cols, GlanceBadgeIcon.APPS, cfg.iconStyle)
                            Image(ImageProvider(badge), contentDescription = pkg, modifier = GlanceModifier.size(34.dp))
                        }
                        if (cfg.layoutMode != WidgetLayoutMode.COMPACT) {
                            Spacer(GlanceModifier.height(2.dp))
                            Text(info?.label ?: "App", style = TextStyle(color = txt, fontSize = 9.5.sp, fontFamily = cfg.glanceFont()), maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
