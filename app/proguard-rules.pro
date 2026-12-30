# Keep Android TV launcher entry points and BroadcastReceivers
-keep public class com.gyanbrowser.baaztv.MainActivity { *; }
-keep public class com.gyanbrowser.baaztv.DisplayCalibratorActivity { *; }
-keep public class com.gyanbrowser.baaztv.BootReceiver { *; }

# Keep custom View inflated from XML
-keep public class com.gyanbrowser.baaztv.CalibratorView {
    public <init>(android.content.Context);
    public <init>(android.content.Context, android.util.AttributeSet);
}

# Keep RecyclerView ViewHolders
-keepclassmembers class * extends androidx.recyclerview.widget.RecyclerView$ViewHolder {
    <init>(android.view.View);
}

# Keep line numbers for stack traces if needed
-keepattributes SourceFile,LineNumberTable
