# WaxMatrix R8 Full-Mode ProGuard Rules

# Keep Kotlin Serialization models & serializers
-keepattributes *Annotation*, InnerClasses, EnclosingMethod, Signature
-dontnote kotlinx.serialization.**
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.northfield.waxmatrix.**$$serializer { *; }
-keepclassmembers class com.northfield.waxmatrix.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.waxmatrix.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room Database & Entities
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keepclassmembers class * extends androidx.room.RoomDatabase {
    <init>(...);
}

# Google Play Billing Library v8
-keep class com.android.billingclient.api.** { *; }
-dontwarn com.android.billingclient.api.**

# Firebase AI Logic, Auth & Firestore
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.firebase.firestore.** { *; }

# Jetpack Glance Widgets
-keep class * extends androidx.glance.appwidget.GlanceAppWidget {
    <init>(...);
}
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver {
    <init>(...);
}

# Credential Manager & Google ID
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
