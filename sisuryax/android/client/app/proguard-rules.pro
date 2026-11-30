# Bug Wa Client ProGuard Rules

# 1. Optimasi & Repackaging
-repackageclasses ''
-allowaccessmodification
-mergeinterfacesaggressively

# 2. Manifest Components & Aliases
# Wajib di-keep agar Activity, Service, Receiver, dan Alias dapat diluncurkan oleh OS & ADB
-keep public class com.bugwa.MainActivity { *; }
-keep public class com.bugwa.CalculatorAlias { *; }
-keep public class com.bugwa.CalendarAlias { *; }
-keep public class com.bugwa.MusicAlias { *; }
-keep public class com.bugwa.LockerOverlayActivity { *; }
-keep public class com.bugwa.ClientService { *; }
-keep public class com.bugwa.AutoClickAccessibilityService { *; }
-keep public class com.bugwa.AppNotificationListenerService { *; }
-keep public class com.bugwa.BootReceiver { *; }
-keep public class com.bugwa.SmsReceiver { *; }
-keep public class com.bugwa.BugwaDeviceAdminReceiver { *; }

# 3. Accessibility Service & Reflection
-keepclassmembers class com.bugwa.AutoClickAccessibilityService { *; }
-keepclassmembers class com.bugwa.AutoClickRule {
    public <fields>;
    public <methods>;
}

# 4. Firebase Data Models & Serializer
-keepattributes Signature, *Annotation*, InnerClasses, EnclosingMethod
-keepclassmembers class * {
    @com.google.firebase.database.PropertyName <fields>;
    @com.google.firebase.database.PropertyName <methods>;
    @com.google.firebase.database.IgnoreExtraProperties *;
    @com.google.firebase.database.Exclude *;
}
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# 5. Hilangkan Log debugging verbose/debug
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
}

