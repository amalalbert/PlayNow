# ProGuard and R8 Keep Rules for PlayNow Google Play Store Release

# Preserve essential annotations and reflection attributes
-keepattributes *Annotation*, ElementValuePairs, Signature, InnerClasses, EnclosingMethod

# 1. Kotlinx Serialization DTOs & Models
-keepclassmembers class * {
    @kotlinx.serialization.Serializable *;
}
-keep,allowobfuscation,allowshrinking @kotlinx.serialization.Serializable class *
-keepclassmembers class * {
    *** Companion;
    *** Serializer;
}
-keepclassmembers class * {
    @kotlinx.serialization.SerialName *;
}
-keep class com.aac.playnow.data.model.** { *; }

# 2. Room Database Entities, DAOs, & Generated Implementations
-keepclassmembers class * {
    @androidx.room.Entity *;
    @androidx.room.Dao *;
    @androidx.room.Database *;
}
-keep @androidx.room.Entity class *
-keep class * extends androidx.room.RoomDatabase { *; }
-keep class * extends androidx.room.Entity { *; }
-keep class *_Impl { *; }
-keep class com.aac.playnow.data.datasource.local.** { *; }

# 3. Domain & UI State Models
-keep class com.aac.playnow.domain.model.** { *; }
-keep class com.aac.playnow.presentation.**UiState { *; }

# 4. Retrofit API & Remote Data Sources
-keep class com.aac.playnow.data.datasource.remote.MovieApi { *; }
-keepclassmembers interface com.aac.playnow.data.datasource.remote.** { *; }
-keepclassmembers,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-dontwarn retrofit2.**
-dontwarn okhttp3.**
-dontwarn okio.**

# 5. Dependency Injection (Hilt & Dagger)
-keep class com.aac.playnow.di.** { *; }
-keep class * extends com.google.dagger.hilt.** { *; }
-keep class * extends androidx.lifecycle.ViewModel
-dontwarn dagger.hilt.**

# 6. Coil Image Loader
-keep class coil.** { *; }
-dontwarn coil.**

# 7. Media3 / ExoPlayer (HLS, DASH, Video Decoders)
-keep class androidx.media3.exoplayer.** { *; }
-keep class androidx.media3.extractor.** { *; }
-keep class androidx.media3.datasource.** { *; }
-keep class androidx.media3.common.** { *; }
-dontwarn androidx.media3.**
