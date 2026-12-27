# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.northfield.quarterset.**$$serializer { *; }
-keepclassmembers class com.northfield.quarterset.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.quarterset.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room Database
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Google Play Billing Library v8
-keep class com.android.billingclient.api.** { *; }

# Credential Manager & Google Identity
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn com.google.android.gms.**

# Firebase AI Logic & Auth & Firestore
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# Jetpack Glance
-keep class androidx.glance.** { *; }
