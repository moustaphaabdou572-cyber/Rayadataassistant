# Raya Data Assistant

Android starter project written in Kotlin. A GitHub Actions workflow is included to build a debug APK in the cloud without installing Android Studio locally.

## Build APK without Android Studio
1. Create or sign in to a GitHub account.
2. Create a new repository (for example, `RayaDataAssistant`).
3. Upload the contents of this project ZIP to the repository. Make sure the `.github/workflows/build-apk.yml` file is included.
4. Open the repository's **Actions** tab.
5. Select **Build Raya Data Assistant APK**.
6. Select **Run workflow** and confirm.
7. When the run finishes successfully, open that run and find **Artifacts**.
8. Download `Raya-Data-Assistant-debug-apk.zip`, extract it, and install `app-debug.apk` on your Android phone.

The first cloud build needs internet access. You do not need Android Studio or the Android SDK on your HP laptop.

## App behavior
- Reads WhatsApp and WhatsApp Business notifications only after you enable Android Notification Access.
- Accepts text shared manually from WhatsApp through Android's Share menu.
- Extracts an 8-digit Niger phone number (optionally written with +227).
- Lets you select Airtel Niger or Moov Niger.
- Builds the supplied Moov code by inserting the detected number.
- Shows a confirmation dialog and opens the dialer. You must press Call yourself.

## USSD codes
Airtel: `*612*4*2#` exactly as supplied. This code contains no recipient-number slot, so the app does not insert a number. Confirm with Airtel whether this code buys data for another number.

Moov: `*888*1*2*2*NUMBER*2*2*1*1#` exactly as supplied, with NUMBER replaced by the detected 8-digit number.

Operator codes and menus can change. Verify the codes with the operators before making a purchase.

## Permissions and privacy
- No Contacts, SMS, call-log, or direct phone-call permission is requested.
- Automatic detection requires enabling the app under Android Settings > Notification access.
- Notification access may expose notification contents to the app. The listener filters for WhatsApp and WhatsApp Business and saves only the last detected number locally.
- Manual sharing is user-initiated.
- `ACTION_DIAL` is used instead of `ACTION_CALL`; the app cannot dial or submit USSD automatically.

## Limitations
- WhatsApp must include message text in its notification for automatic extraction to work. If previews are hidden or notifications are grouped, use Share.
- This starter version recognizes Niger's 8-digit local number format.
- Android manufacturers may manage notification access differently.

## Build details
The included workflow uses Java 17, Gradle 8.9, and Android Gradle Plugin 8.7.3. It produces a debug APK for testing, not a Play Store release.
