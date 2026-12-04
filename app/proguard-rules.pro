# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

-keep class com.Jagdish.Loader.** { *; }
-keep class com.Jagdish.Loader.floating.** { *; }
-keep class com.Jagdish.Loader.floating.Floating { *; }
-keep class com.Jagdish.Loader.floating.Overlay { *; }
-keep class com.Jagdish.Loader.floating.ESPView { *; }
-keep class com.vbox.core.system.api.MetaActivationManager { *; }
-keep class com.vbox.** {*; }
-keep class top.niunaijun.jnihook.** {*; }
-keep class black.** {*; }
-keep class android.** {*; }
-keep class com.android.** {*; }

# Keep the VBoxCore class and all its methods
-keep class com.vbox.VBoxCore {
    *;
}

# Keep native methods so they aren't removed or renamed
-keepclassmembers class com.vbox.VBoxCore {
    public native *;
}

# Prevent BthreadMain and other sensitive methods from being renamed
-if class org.lsposed.hiddenapibypass.HiddenApiBypass
-keepclassmembers class org.lsposed.hiddenapibypass.Helper$* { *; }


-dontwarn okhttp3.**
-dontwarn okio.**
-keep class okhttp3.** { *; }
-keep class okio.** { *; }

