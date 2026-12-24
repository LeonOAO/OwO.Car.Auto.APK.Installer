# OwO Car Auto APK Installer (prototype)

Independent, offline Android 8+ APK transformer/installer. Does not reuse AAAD or KingInstaller code. No Root, Shizuku, network permission, telemetry, APK downloads, installer-source spoofing, or system settings writes.

1. Select a single APK through the Android document picker.
2. Set a new package name, e.g. `tw.owo.carstream.test`.
3. Explicitly confirm the local binary manifest rewrite (ARSCLib) and APK v1/v2/v3 re-sign (apksig). A private RSA signing key is generated and kept in AndroidKeyStore on this device.
4. Review the output hash and explicitly open Android's normal package installer. Android requires user approval.

**Important:** Changing the manifest package attribute does NOT reliably relocate Java class names, provider authorities, app links, signature checks, embedded configuration or Google sign-in credentials. Many apps will fail to install or run. Do not overwrite working installations. A new signature cannot update the original app; uninstalling loses data. It does not make an arbitrary app compatible with Android Auto. It does not guarantee a car launcher icon. Use only when parked.

**Security:** No INTERNET permission. Only app-private storage for inputs/outputs and a content provider restricted to `ready.apk`. AndroidKeyStore private key is not exported. No remote data transfer or root/shell commands. Android OS and the installed target APK have independent behaviors and network permissions.

**Build:** Put this project at the root of a GitHub repository and run Actions > Build Car Auto APK Installer > Run workflow. It builds a debug APK. This environment has no Android SDK or Gradle, so compilation and runtime behavior are **not verified**. If the dependency versions or AndroidKeyStore signer integration fail, use the GitHub Actions error to diagnose. Do not use the result on your main phone without testing on a spare Android 13 device.

Dependencies: Android Gradle Plugin 8.7.3; ARSCLib 1.3.8 (Apache-2.0); Google apksig 8.7.3.

## Installation source comparison (v1.0.0)
- Original APK installation (no rewriting) or transformed APK installation via the Android system installer.
- Optional `Intent.EXTRA_INSTALLER_PACKAGE_NAME` hint requests `com.android.vending`. Android 13 and vendor package installers may ignore or reject it; this does not create a real Google Play install and does not grant privileged permissions.
- Read-only post-install source inspection: `getInstallSourceInfo()` shows initiating, installing and originating package names when visible to this app. No system settings, packages.xml or root access are modified.
- Car launcher visibility depends on the target app's Android Auto support and Android Auto policy; this installer does not guarantee visibility.
- No runtime Android SDK build or device test has been performed.


### Google Play 安裝來源模擬（v1.0.0）

勾選「模擬 Google Play 安裝來源」後，安裝 Intent 同時傳遞 `EXTRA_INSTALLER_PACKAGE_NAME=com.android.vending` 與 `EXTRA_NOT_UNKNOWN_SOURCE=true`。仍透過 Android 系統安裝器取得使用者確認。完成後按「檢查已安裝來源」讀取 `getInstallSourceInfo()`。Android 版本及廠商安裝器可能忽略或拒絕這些提示；此功能不會產生 Google Play 伺服器端下載歷史，也不保證 Android Auto 顯示。

此版未整合 Root 或 Shizuku，未修改 CarStream 或 AAAD。尚未執行 Android SDK 編譯或實機驗證。

### 安裝後檢查與重新安裝
安裝器返回前景後，最多重試 6 次查詢系統的安裝來源紀錄，顯示 Installing/Initiating/Originating。來源不符或檢查失敗時，提供手動檢查及重新開啟系統安裝器。沒有 Root 或 Shizuku 時，不執行無權限的安裝後來源改寫。

### 隱私與安全邊界
OwO Car Auto APK Installer Manifest 不宣告 INTERNET 權限；程式不包含網路請求、遠端上傳、挖礦或常駐背景服務。這只適用於本工具本身，不代表由它安裝的第三方 APK 安全。第三方 APK 擁有各自的權限、網路行為與程式碼，安裝前仍需獨立檢查。
