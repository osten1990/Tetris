# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in C:\Users\osten\AppData\Local\Android\Sdk/tools/proguard/proguard-android.txt
# You can edit the include path and order by changing the proguardFiles
# directive in build.gradle.

# Protect custom views used in XML
-keep public class * extends android.view.View {
    public <init>(android.content.Context);
    public <init>(android.content.Context, android.util.AttributeSet);
    public <init>(android.content.Context, android.util.AttributeSet, int);
    public void set*(...);
}

# Keep the Game engines if you plan to use reflection or specific analysis,
# but for basic obfuscation we let R8 rename them.
# If you encounter issues with game loading, you might need to add:
# -keep class com.example.game.**Engine { *; }
