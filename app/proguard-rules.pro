# Add project specific ProGuard rules here.
# Keep Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Keep data classes for Room
-keepclassmembers class * {
    @androidx.room.* <fields>;
}

# Keep Kotlin metadata
-keep class kotlin.Metadata { *; }

# Navigation
-keepnames class androidx.navigation.fragment.NavHostFragment

# Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Material Design
-keep class com.google.android.material.** { *; }
-dontwarn com.google.android.material.**
