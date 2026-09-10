# ProGuard / R8 Rules for Release & CafeBazaar Readiness

# Keep Room database and DAOs
-keep class androidx.room.RoomDatabase { *; }
-dontwarn androidx.room.paging.**
-keep class com.example.data.local.entities.** { *; }
-keep class com.example.data.local.dao.** { *; }

# Keep Moshi serialization and models
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod
-keep class com.squareup.moshi.** { *; }
-keep @com.squareup.moshi.JsonQualifier interface *
-keep class com.example.data.model.** { *; }

# Keep Glance AppWidgets
-keep class com.example.widget.** { *; }
-keep class androidx.glance.** { *; }

# Keep WorkManager workers
-keep class androidx.work.** { *; }

# Keep Biometric prompt
-keep class androidx.biometric.** { *; }

