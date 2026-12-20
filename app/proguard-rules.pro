# --- General Android & Java 21 ---
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod, Exceptions
-dontpreverify

# --- AssistVol Specific Rules ---
# Keep all activity, service and receiver classes to ensure entry points are not stripped
-keep class com.mangoloads.assistvol.** extends android.app.Activity { *; }
-keep class com.mangoloads.assistvol.** extends android.app.Service { *; }
-keep class com.mangoloads.assistvol.** extends android.content.BroadcastReceiver { *; }

# Keep ViewBinding classes
-keep class com.mangoloads.assistvol.databinding.** { *; }

# Keep Feature and UI models
-keep class com.mangoloads.assistvol.core.feature.** { *; }
-keep class com.mangoloads.assistvol.home.FeatureCardUiModel { *; }

# --- Kotlin Specifics ---
-keep class kotlin.Metadata { *; }
-keepclassmembers class ** {
    @kotlin.jvm.JvmField <fields>;
}

# --- AndroidX & Material Design ---
-keep class androidx.appcompat.** { *; }
-keep class com.google.android.material.** { *; }
-dontwarn androidx.**
-dontwarn com.google.android.material.**

# --- Coroutines ---
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepnames class kotlinx.coroutines.android.AndroidExceptionPreHandler {}
-keepnames class kotlinx.coroutines.android.AndroidDispatcherFactory {}
-keep class kotlinx.coroutines.ServiceLoaderCapability { *; }
-keep class kotlinx.coroutines.android.AndroidExceptionPreHandler { *; }
-keep class kotlinx.coroutines.android.AndroidDispatcherFactory { *; }
-dontwarn kotlinx.coroutines.**
