# Jellyfin Family for Android TV

Keep a film or episode playing at normal speed when someone presses the remote's arrow keys. An administrator can turn off fast-forward and rewind for one profile on the living room TV while everyone else keeps their usual controls.

**[Download a signed APK from Releases](https://github.com/zdolher/Jellyfin-Family/releases)** · [Source for 0.2.0](https://github.com/zdolher/Jellyfin-Family/tree/6ffda447068b02ef74f7ab895641cbbd8c2c48e8) · [Build and signing](FAMILY.md)

Jellyfin Family is an independent fork of [Jellyfin for Android TV](https://github.com/jellyfin/jellyfin-androidtv), based on v0.20.2. It works with your existing server. No plugin or server configuration change is needed.

## What changes during playback?

| Action | Restricted profile | Other profiles |
| --- | --- | --- |
| Fast-forward, rewind or move the playhead | Blocked in the built-in player | Usual behavior |
| Change playback speed | Fixed at 1× | Usual behavior |
| Skip a segment through the player's seek function | Blocked, including automatic jumps | Usual behavior |
| Pause, continue or stop | Available | Available |
| Resume a saved position or play from the beginning | Available from the item page | Available |

Restrictions start **off**. Each setting belongs to one server, one profile and one TV. The new controls follow the app's language preference and include English and Slovenian.

## Install on your TV

1. Open [Releases](https://github.com/zdolher/Jellyfin-Family/releases). Under **Assets**, download **Jellyfin-Family-0.2.0.apk** and its matching **.sha256** file. If the release is still a draft, wait for the signed assets to appear. The source archives cannot be installed on a TV.
2. On a computer, check the download before transferring it. For 0.2.0 the SHA-256 digest is `c2c7411d372d5d53b600c1f1d6aa458e9b73fb867324ac9241f8145ff514ec23`. In PowerShell, run `Get-FileHash .\Jellyfin-Family-0.2.0.apk -Algorithm SHA256`. On Linux, run `sha256sum -c Jellyfin-Family-0.2.0.apk.sha256` in the download directory.
3. Copy the APK to a USB drive, connect it to the TV and open the APK with a file manager. If prompted, allow that file manager to install apps, then revoke the permission after installation. Alternatively, use the ADB instructions below.
4. Open **Jellyfin Family** and connect to your Jellyfin server. You can keep the official client installed. This separate app has its own sign-in and settings.

### Install or update with ADB

With Android Platform Tools installed and the TV already paired or authorized, run:

```sh
adb devices -l
adb -s SERIAL install -r Jellyfin-Family-0.2.0.apk
```

Replace `SERIAL` with the TV identifier listed as `device`. Disable debugging when finished. To retain settings, update the existing Family installation with a newer APK signed by the same key. The package ID is `org.jellyfin.androidtv.family`.

**Signing certificate SHA-256**
`d205f150af839489614237c18814aca6f50f9d8700bdb8f1bfcc19edb4332768`

## Set up Family Controls

1. Sign in with a Jellyfin server administrator account.
2. Open **Settings → Playback → Advanced → Family Controls**.
3. Select a profile and enable **Disable seeking for this profile on this TV**.
4. Sign out of the administrator account. Avoid automatic administrator sign-in on a shared TV.
5. Switch to the selected profile, start a new video and try the left and right buttons. Check a second profile for normal playback.

To restore seeking, return as an administrator and clear the same checkbox. Repeat setup separately on other TVs.

## Troubleshooting and limits

- **Family Controls is missing.** Check that you opened Jellyfin Family, signed in as a server administrator and can reach the server. Reopen Advanced after reconnecting.
- **A setting does not save.** The app checks administrator status again before writing. If verification fails, the previous setting remains in effect.
- **A skip button is visible.** Some controls can remain visible even when the player ignores the jump. Check the playback time.
- **Another app still allows seeking.** Only the built-in player in this installation is covered. An external player, another client, a different profile or clearing app data can bypass the setting. It does not restrict content or screen time.

Version 0.2.0 was tested on a Xiaomi TV running Android 10. Other devices and playback paths may behave differently.

## Credits and license

The original Android TV client is maintained by [Jellyfin contributors](https://github.com/jellyfin/jellyfin-androidtv/graphs/contributors). This community fork is independent of the Jellyfin project. The Family changes and documentation were developed primarily with ChatGPT, with hands-on testing by the fork maintainer. See the [GPL license](LICENSE) and [original project documentation](README.upstream.md).
