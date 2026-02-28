# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in the Android SDK's proguard-android-optimize.txt file.

# SmartMoney Lite does not use reflection or obfuscation issues
# No special ProGuard rules needed for this simple app

# Keep the Expense model class (used with JSON)
-keep class com.smartmoney.lite.model.Expense { *; }
