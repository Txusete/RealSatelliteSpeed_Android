# Add project specific ProGuard rules here.

# Preserve line numbers in stack traces for easier debugging
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# ── AppConfig (Application subclass, referenced by Manifest) ─────────────────
-keep class com.nenawapiswcorp.realsatellitespeed.Tools.AppConfig { *; }

# ── Google Mobile Ads / GMS ──────────────────────────────────────────────────
-keep public class com.google.android.gms.ads.** { public *; }
-keep public class com.google.ads.** { public *; }

# ── Firebase ─────────────────────────────────────────────────────────────────
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# ── RadioRealButton (JitPack) ─────────────────────────────────────────────────
-keep class com.sdsmdg.harjot.** { *; }
-dontwarn com.sdsmdg.harjot.**

# ── AndroidX / Material ───────────────────────────────────────────────────────
-keep class androidx.** { *; }
-dontwarn androidx.**

# ── Google UMP (User Messaging Platform / GDPR) ──────────────────────────────
-keep class com.google.android.ump.** { *; }
-dontwarn com.google.android.ump.**

# ── Suppress common warnings ─────────────────────────────────────────────────
-dontwarn org.xmlpull.**
#-renamesourcefileattribute SourceFile
