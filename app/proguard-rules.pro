-keep class com.echolens.app.data.local.db.entity.** { *; }
-keep class com.echolens.app.domain.model.** { *; }

# Hilt
-keepnames @dagger.hilt.android.lifecycle.HiltViewModel class * extends androidx.lifecycle.ViewModel

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao class *

# Navigation
-keepnames class androidx.navigation.fragment.NavHostFragment

# Gson
-keepattributes Signature
-keepattributes *Annotation*
-dontwarn sun.misc.**
-keep class com.google.gson.** { *; }

# CameraX
-keep class androidx.camera.** { *; }

# Google Play Services
-keep class com.google.android.gms.** { *; }
