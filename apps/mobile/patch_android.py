"""Adds camera (staff check-in) and Bluetooth printing permissions, Android TV launcher support, the native printer plugin and the build number."""
import re, sys, os, shutil
run = int(sys.argv[1]) if len(sys.argv) > 1 else 1
m = 'android/app/src/main/AndroidManifest.xml'
s = open(m).read()
perms = '''    <uses-permission android:name="android.permission.BLUETOOTH" android:maxSdkVersion="30" />
    <uses-permission android:name="android.permission.BLUETOOTH_ADMIN" android:maxSdkVersion="30" />
    <uses-permission android:name="android.permission.BLUETOOTH_CONNECT" />
    <uses-permission android:name="android.permission.BLUETOOTH_SCAN" android:usesPermissionFlags="neverForLocation" />
    <uses-feature android:name="android.hardware.bluetooth" android:required="false" />
    <uses-feature android:name="android.software.leanback" android:required="false" />
    <uses-feature android:name="android.hardware.touchscreen" android:required="false" />
'''
if 'BLUETOOTH_CONNECT' not in s:
    s = s.replace('<application', perms + '\n    <application', 1)
if 'android.permission.CAMERA' not in s:
    s = s.replace('<application', '''    <uses-permission android:name="android.permission.CAMERA" />
    <uses-feature android:name="android.hardware.camera" android:required="false" />
    <uses-feature android:name="android.hardware.camera.front" android:required="false" />

    <application''', 1)
if 'android:banner' not in s:
    s = s.replace('<application', '<application android:banner="@mipmap/ic_launcher"', 1)
if 'LEANBACK_LAUNCHER' not in s:
    s = s.replace('<category android:name="android.intent.category.LAUNCHER" />', '<category android:name="android.intent.category.LAUNCHER" />\n                <category android:name="android.intent.category.LEANBACK_LAUNCHER" />', 1)
open(m, 'w').write(s)
src = 'android/app/src/main/java/com/governlogic/smartouch/'
os.makedirs(src, exist_ok=True)
shutil.copy('MainActivity.java', src + 'MainActivity.java')
shutil.copy('StPrinterPlugin.java', src + 'StPrinterPlugin.java')
g = 'android/app/build.gradle'
t = open(g).read()
t = re.sub(r'versionCode \d+', 'versionCode %d' % run, t)
t = re.sub(r'versionName "[^"]*"', 'versionName "1.0.%d"' % run, t)
open(g, 'w').write(t)
print('patched', m, g)
