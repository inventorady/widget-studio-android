package com.m3widgetstudio.app.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        SavedWidgetEntity::class,
        WidgetBindingEntity::class,
        FolderEntity::class,
        HabitNoteEntity::class,
        TodoListEntity::class,
        TodoTaskEntity::class,
        WaterIntakeEntity::class,
        CountdownEntity::class,
        CustomTemplateEntity::class,
        ColorThemeEntity::class
    ],
    version = 7,
    exportSchema = false
)
abstract class M3Database : RoomDatabase() {
    abstract fun savedWidgetDao(): SavedWidgetDao
    abstract fun widgetBindingDao(): WidgetBindingDao
    abstract fun folderDao(): FolderDao
    abstract fun habitNoteDao(): HabitNoteDao
    abstract fun todoDao(): TodoDao
    abstract fun waterIntakeDao(): WaterIntakeDao
    abstract fun countdownDao(): CountdownDao
    abstract fun templateDao(): TemplateDao
    abstract fun colorThemeDao(): ColorThemeDao

    companion object {
        @Volatile
        private var instance: M3Database? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE widget_bindings ADD COLUMN folderId TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS app_folders (
                        id TEXT NOT NULL PRIMARY KEY,
                        name TEXT NOT NULL,
                        packagesJson TEXT NOT NULL,
                        closedShapeName TEXT NOT NULL,
                        openedShapeName TEXT NOT NULL,
                        backgroundColorHex TEXT NOT NULL,
                        textColorHex TEXT NOT NULL,
                        accentColorHex TEXT NOT NULL,
                        useMaterialYouDynamic INTEGER NOT NULL,
                        wallpaperPaletteId TEXT NOT NULL,
                        transparency REAL NOT NULL,
                        iconSizeDp INTEGER NOT NULL,
                        iconSpacingDp INTEGER NOT NULL,
                        folderPaddingDp INTEGER NOT NULL,
                        cornerRadiusDp REAL NOT NULL,
                        animationStyleName TEXT NOT NULL,
                        rotationIntensity REAL NOT NULL,
                        animationSpeed REAL NOT NULL,
                        showTitleClosed INTEGER NOT NULL,
                        showTitleOpened INTEGER NOT NULL,
                        layoutStyleName TEXT NOT NULL,
                        columns INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN useTonalGradient INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN stackCategoriesCsv TEXT NOT NULL DEFAULT 'DIGITAL_MINIMAL,WEATHER_COMPACT,BATTERY_PILL,CALENDAR_AGENDA,QUOTES_FACTS'")
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN adaptiveLowBatteryThreshold INTEGER NOT NULL DEFAULT 20")
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN adaptiveShowCalendarEvent INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN adaptiveShowWeatherAlert INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN noteBody TEXT NOT NULL DEFAULT 'Stay focused today.'")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS habit_notes (
                        id TEXT NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        isHabit INTEGER NOT NULL,
                        completedToday INTEGER NOT NULL,
                        streakCount INTEGER NOT NULL,
                        lastCompletedDate TEXT NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN borderWidthDp REAL NOT NULL DEFAULT 1.0")
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN borderColorHex TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN backgroundStyleName TEXT NOT NULL DEFAULT 'SOLID'")
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN activeTodoListId TEXT NOT NULL DEFAULT 'list-default'")
                db.execSQL("CREATE TABLE IF NOT EXISTS todo_lists (id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, createdAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS todo_tasks (id TEXT NOT NULL PRIMARY KEY, listId TEXT NOT NULL, title TEXT NOT NULL, isCompleted INTEGER NOT NULL, createdAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS water_intake (dateKey TEXT NOT NULL PRIMARY KEY, totalMl INTEGER NOT NULL, goalMl INTEGER NOT NULL, unit TEXT NOT NULL, updatedAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS countdowns (id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, targetMillis INTEGER NOT NULL, accentHex TEXT NOT NULL, createdAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS custom_templates (id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, description TEXT NOT NULL, templateCategoryName TEXT NOT NULL, configJson TEXT NOT NULL, isFavorite INTEGER NOT NULL, isBuiltIn INTEGER NOT NULL, updatedAt INTEGER NOT NULL)")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN animationsEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN animationStyleName TEXT NOT NULL DEFAULT 'NONE'")
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN animationSpeed REAL NOT NULL DEFAULT 1.0")
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN animationIntensity REAL NOT NULL DEFAULT 0.6")
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN animationDirectionName TEXT NOT NULL DEFAULT 'CLOCKWISE'")
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN worldClockZonesCsv TEXT NOT NULL DEFAULT 'America/New_York,Europe/London,Asia/Tokyo'")
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN customTextHeadline TEXT NOT NULL DEFAULT 'Stay Creative'")
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN customTextBackNote TEXT NOT NULL DEFAULT 'Tap card to flip for quick notes'")
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN shortcutPackagesCsv TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN designStyleName TEXT NOT NULL DEFAULT 'MATERIAL_YOU'")
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN primaryColorHex TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN secondaryColorHex TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN iconColorHex TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN glowColorHex TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN gradientStartHex TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN gradientMidHex TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN gradientEndHex TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN shadowIntensity REAL NOT NULL DEFAULT 0.35")
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN animationRotationAngleDeg REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN animationDurationMs INTEGER NOT NULL DEFAULT 2400")
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN animationDelayMs INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN batteryFriendlyAnimation INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN animationTriggerModeName TEXT NOT NULL DEFAULT 'AUTOMATIC'")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS custom_color_themes (
                        id TEXT NOT NULL PRIMARY KEY,
                        name TEXT NOT NULL,
                        backgroundColorHex TEXT NOT NULL,
                        primaryColorHex TEXT NOT NULL,
                        secondaryColorHex TEXT NOT NULL,
                        accentColorHex TEXT NOT NULL,
                        textColorHex TEXT NOT NULL,
                        iconColorHex TEXT NOT NULL,
                        borderColorHex TEXT NOT NULL,
                        gradientStartHex TEXT NOT NULL,
                        gradientMidHex TEXT NOT NULL,
                        gradientEndHex TEXT NOT NULL,
                        glowColorHex TEXT NOT NULL,
                        opacity REAL NOT NULL,
                        shadowIntensity REAL NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE saved_widgets ADD COLUMN searchConfigJson TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): M3Database {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    M3Database::class.java,
                    "m3_widget_studio.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7).build().also { instance = it }
            }
        }
    }
}
