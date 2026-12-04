# NFC Serial Trigger

A minimal Tasker / Locale event plugin that fires when you tap an NFC card with a specific
serial number (UID). Made for amiibo cards, but works with any NTAG / MIFARE Ultralight tag.

Works as a trigger in **MacroDroid** (Triggers > Tasker/Locale Plugin) and in **Tasker**
(Profile > Event > Plugin).

amiibo cards are locked and cannot be written, so they cannot be used with MacroDroid's own
NFC Tag trigger. This plugin only reads the card's serial, so the card is never modified.

## Background

I used to do this with Locale NFC Plugin, but it is no longer distributed and did not work on
recent Android versions, so I made this plugin as a replacement.

## Download

Download the APK from [Releases](../../releases). It is a debug build, so Android may warn
you when installing it.

## Usage

1. In MacroDroid, add the trigger **Tasker/Locale Plugin** and choose **NFC Serial Trigger**.
2. Hold the card to the phone. Its serial is filled in. Tap **Save**.
   Leave the serial empty to trigger on any card.
3. Tap the card to the phone (screen on and unlocked) to fire the macro.

The serial is available as the plugin variable `%nfc_serial`.

Opening the app from the launcher shows the serial of any card you hold to the phone.

## Xiaomi / HyperOS

On HyperOS the system shows an "NFC service" notification instead of opening the app
directly, and the trigger only fires after you tap **Open** in that notification.
This cannot be avoided for amiibo cards, because they cannot be written.

To automate it in MacroDroid, use a **Notification Received** trigger for the NFC service
notification and a **UI Interaction** action that clicks **Open**.

## Notes

- If another installed app also handles this type of tag (e.g. NFC Tools), Android asks which app to use every time.There is no "Always" option for NFC, so disable or uninstall the other app if you want the trigger to fire directly.
- The serial is the tag's UID. It identifies the card, but it is not a security feature:
  UIDs can be copied to special cards.
- Requires Android 8.0 or later with NFC.

## Build

Open the project in Android Studio and build the debug APK (Build > Build App Bundle(s) / APK(s) > Build APK(s)).
The APK attached to each release is this debug build.
