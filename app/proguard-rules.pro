# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in the SDK tools.

# Preserve accessibility related classes
-keep class androidx.appcompat.widget.** { *; }
-keep class com.google.android.material.** { *; }

# Keep your model classes if used with reflection
-keep class id.kamilia_hoyi.projekakhir.models.** { *; }

# Remove logging in release
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
}