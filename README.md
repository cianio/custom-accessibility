# Custom Menu — v0.1

Native Kotlin Android proof of concept for replacing the stock Accessibility Menu with a user-selected service. Uses Android's own accessibility shortcut and a `TYPE_ACCESSIBILITY_OVERLAY`. No network permission, screen content retrieval, input recording or automated gestures. No third-party libraries. Android 9+; the accessibility shortcut's behavior depends on the device.

## Build

Android Studio: open this directory as a project, use JDK 17 and Gradle 8.9, install Android SDK 35. This starter does not include the Gradle wrapper; use an installed Gradle 8.9 to run `gradle wrapper --gradle-version 8.9`, then build normally, or run `gradle :app:assembleDebug` directly. Alternatively, push the directory contents (including `.github`) to a GitHub repository and run the included Build debug APK workflow. Download its artifact from the Actions tab. APK is debug-signed, intended for testing only.

## Test on phone

1. Install the debug APK and open Custom Menu.
2. Open Accessibility settings, find Custom Menu under installed/downloaded services, and enable it after reviewing the Android warning. On some Android 13+ devices, sideloaded apps require App info > menu > Allow restricted settings before Android will permit this. Do not enable unfamiliar services.
3. Tap Test menu. Confirm the nine controls and dismissal work.
4. In Android Accessibility settings, enable the accessibility button shortcut for Custom Menu. Disable only the stock Accessibility Menu shortcut if you want Custom Menu as the sole target; leave any other required services enabled.
5. Go to another app. Tap the system accessibility button; the overlay should appear. Tap outside or the panel title to close. Verify back, home, notifications, volume, screenshot and lock separately. If Android shows a chooser, review the enabled shortcut targets. System/OEM restrictions may affect whether the button is delivered to the service.

## Scope

Fixed nine tiles for proof of concept; no editing, app launchers, Automate integration, or saved layouts yet. Text/icon styling and application name are placeholders. Next milestone: configuration model and editable tile grid, then optional app and automation actions. No APK was compiled or device-tested in the environment where this starter was generated.
