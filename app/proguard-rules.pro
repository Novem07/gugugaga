# VitalPulse ProGuard / R8 Rules
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod
-keep class com.vitalpulse.app.data.remote.dto.** { *; }
-keep class com.vitalpulse.app.ui.navigation.** { *; }
