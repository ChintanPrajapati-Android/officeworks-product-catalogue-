# Keep Kotlinx Serialization DTOs and Retrofit service interfaces in release R8 builds
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keep,includedescriptorclasses class com.catalogue.network.dto.**$$serializer { *; }
-keepclassmembers class com.catalogue.network.dto.** {
    *** Companion;
}
-keepclasseswithmembers class com.catalogue.network.dto.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep interface com.catalogue.network.CatalogApiService { *; }
