# SisuryaX Admin ProGuard Rules

# 1. Optimasi & Repackaging
-repackageclasses ''
-allowaccessmodification
-mergeinterfacesaggressively

# 2. Compose Rules
-keepattributes *Annotation*,InnerClasses,EnclosingMethod
-keepclassmembers class * {
    @androidx.compose.runtime.Composable *;
}

# 3. Keep Android Manifest Components & Entry Points
-keep public class com.sisuryax.MainActivity { *; }

# 4. Firebase Data Models & Serializer
# Penting: Jangan ubah nama field DTO Firebase agar deserialisasi Realtime Database tetap cocok
-keepclassmembers class com.sisuryax.data.** {
    public <fields>;
    public <methods>;
}
-keepattributes Signature
-keepclassmembers class * {
    @com.google.firebase.database.PropertyName <fields>;
    @com.google.firebase.database.PropertyName <methods>;
    @com.google.firebase.database.IgnoreExtraProperties *;
    @com.google.firebase.database.Exclude *;
}
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# 5. Hilangkan Log debugging di production
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
}


# 5. ViewModel dibuat lewat reflection oleh ViewModelProvider.Factory.
# Konstruktor AndroidViewModel(Application) wajib dipertahankan.
-keepclassmembers class * extends androidx.lifecycle.AndroidViewModel {
    public <init>(android.app.Application);
}
-keep class com.sisuryax.ui.screens.LoginViewModel { *; }
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}
