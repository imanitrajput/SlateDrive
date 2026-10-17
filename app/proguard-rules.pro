# SlateDrive Proguard / R8 Keep Rules

# Keep Compose models & serialization
-keepclassmembers class * {
    @androidx.compose.runtime.Composable *;
}

# Keep Kotlinx Serialization
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-dontwarn kotlinx.serialization.**
