# Keep Gson model fields (used via reflection by Gson)
-keep class com.foodis.recipies.data.model.** { *; }

# Gson
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.google.gson.** { *; }

# Retrofit
-keepattributes Exceptions
-keep,allowobfuscation interface * { @retrofit2.http.* <methods>; }
