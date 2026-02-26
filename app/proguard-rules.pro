# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in /tools/proguard/proguard-android.txt if it exists.

-keep class com.example.hotelbookingapp.** { *; }
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**