# AssistVol

Offline Android volume controls for Android 10 and later. Install **AssistVol.apk** from [Releases](https://github.com/Batmancpu/AssistVol/releases/latest) or add this repository to Obtainium. The package is `com.mangoloads.assistvol`.

1. Enable Floating Button and grant Display over other apps.
2. Select **Add tiles** and add **AssistVol**. If the button disappears, tap the tile once. It never toggles the overlay off or opens an activity.
3. Optionally add **Volume Panel** for direct access to Android volume controls.

The menu controls boot restoration and language. A manual force stop or an OEM background restriction may require reopening the app. Android can hide overlays on secure screens.

The app uses local preferences, no network permissions and no cloud backup. It does not need root or Accessibility Service access.

## Development

Use JDK 21 and Android SDK 37.2. Run `./gradlew assembleDebug`. The release pipeline verifies the merged manifest, signing certificate and recovery behaviour. Keep the private signing key outside source control.

## License

Modified from DhwaniControl, copyright 2026 Rajnish Kumar, under [Apache 2.0](LICENSE). Changes include a distinct application identity, original vector artwork, offline help, removal of external integrations, a recovery tile and service lifecycle changes.
