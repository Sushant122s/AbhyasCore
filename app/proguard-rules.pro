# AbhyasCore ProGuard / R8 keep rules
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keepclassmembers class kotlinx.serialization.json.** { *; }
-keep,includedescriptorclasses class in.abhyascore.**$$serializer { *; }
-keepclassmembers class in.abhyascore.** {
    *** Companion;
}
-keepclasseswithmembers class in.abhyascore.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
