# Keep Kotlinx Serialization and Supabase DTOs intact in R8/ProGuard builds
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class id.ac.ub.preluv.core.model.**$$serializer { *; }
-keepclassmembers class id.ac.ub.preluv.core.model.** { *** Companion; }
