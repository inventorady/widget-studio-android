# Keep Room entities/DAOs and Glance AppWidget receivers
-keepclassmembers class * extends androidx.room.RoomDatabase { *; }
-keep public class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver
-keep public class * extends androidx.work.CoroutineWorker
-dontwarn kotlinx.coroutines.**
