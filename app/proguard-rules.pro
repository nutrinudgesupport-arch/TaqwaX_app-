# ============================================================
# TaqwaX ProGuard / R8 Rules
# ============================================================

# Keep application class
-keep class com.taqwax.app.TaqwaXApp { *; }

# ---- Compose ----
-dontwarn androidx.compose.**
-keep class androidx.compose.** { *; }

# ---- Hilt ----
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper { *; }

# ---- Room ----
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }

# ---- Firebase ----
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# ---- Google Play Billing ----
-keep class com.android.vending.billing.** { *; }

# ---- TensorFlow Lite ----
-keep class org.tensorflow.lite.** { *; }
-dontwarn org.tensorflow.lite.**

# ---- Gson ----
-keep class com.google.gson.** { *; }
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer
-keepattributes Signature
-keepattributes *Annotation*

# ---- Data Models (keep for serialization) ----
-keep class com.taqwax.app.domain.model.** { *; }
-keep class com.taqwax.app.data.local.entity.** { *; }
-keep class com.taqwax.app.data.remote.dto.** { *; }

# ---- VPN Service ----
-keep class com.taqwax.app.service.vpn.** { *; }

# ---- Accessibility Service ----
-keep class com.taqwax.app.service.accessibility.** { *; }

# ---- Device Admin Receiver ----
-keep class com.taqwax.app.receiver.** { *; }

# ---- Workers ----
-keep class com.taqwax.app.worker.** { *; }

# ---- General ----
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations
