# Keep Room database classes and entities
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Google Play In-App Review
-keep class com.google.android.play.core.** { *; }
-dontwarn com.google.android.gms.common.annotation.NoNullnessRewrite
