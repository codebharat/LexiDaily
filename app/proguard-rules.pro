# Keep kotlinx.serialization serializers for release builds
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.lexidaily.app.**$$serializer { *; }
-keepclassmembers class com.lexidaily.app.** {
    *** Companion;
}
-keepclasseswithmembers class com.lexidaily.app.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep Glance ActionCallback implementations (instantiated via reflection)
-keep class com.lexidaily.app.widget.** {
    public <init>();
    public *;
}

# Keep WorkManager workers (instantiated via reflection)
-keep class com.lexidaily.app.worker.** {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# Keep Room entities and database metadata
-keep class com.lexidaily.app.data.local.WordEntity { *; }

