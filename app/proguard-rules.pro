# Kotlinx Serialization (R8 Full Mode)
-keepattributes *Annotation*,InnerClasses,Signature
-keepclassmembers class kotlinx.serialization.json.** { *; }
-keep,includedescriptorclasses class com.northfield.baitlog.**$$serializer { *; }
-keepclassmembers class com.northfield.baitlog.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.baitlog.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room Database & Entities (R8 Full Mode)
-keep class * extends androidx.room.RoomDatabase { *; }
-keepclassmembers class * extends androidx.room.RoomDatabase {
    <init>(...);
}
-keep class com.northfield.baitlog.data.local.** { *; }
-keepclassmembers class com.northfield.baitlog.data.local.** {
    <init>(...);
}

# Play Billing v8
-keep class com.android.billingclient.api.** { *; }

# Firebase AI, Auth, Firestore & Credential Manager
-keep class com.google.firebase.** { *; }
-keep class androidx.credentials.** { *; }

# Jetpack Glance AppWidget
-keep class com.northfield.baitlog.widget.** { *; }

# AndroidViewModel Constructors (R8 Full Mode)
-keepclassmembers class * extends androidx.lifecycle.AndroidViewModel {
    public <init>(android.app.Application);
    public <init>(android.app.Application, androidx.lifecycle.SavedStateHandle);
}
