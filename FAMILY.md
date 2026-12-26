# Jellyfin Family 0.2.0

Unofficial Android TV fork based on Jellyfin Android TV v0.20.2. The original license and notices remain in this repository. No server plugin required.

Sign in as a server administrator. Open Settings → Playback → Advanced → Family Controls, select a profile and enable the seeking restriction. Start a new playback session after changing the setting. Use the existing language selector for Slovenian or English. Sign out of the admin account after setup and avoid automatic admin sign-in.

Restrictions are off by default and stored per server and user on this device. The switch is hidden from regular users. The server verifies admin status before a write. If verification fails, saved restrictions stay in place. This only affects built-in playback. Clearing app data, another app or an external player can bypass it. This is a convenience feature, not a security boundary.

## Build and update

The Family APK workflow builds an unsigned release with application ID org.jellyfin.androidtv.family. Install a locally signed build only. This package coexists with upstream and the original debug prototype. Configure profiles once in the new installation. Future releases must retain the application ID and signing key and increment versionCode.

On Debian install gh, openjdk-21-jre-headless and apksigner. After CI passes, run bash family-sign.sh from the matching checkout. Store the key and its password separately in secure backups. Verify the signing fingerprint before distributing updates.

## TV checks before release

1. Confirm a non-admin cannot open Family Controls. Test admin login, user selection, Back, logout, and switching between servers.
2. Enable one profile only. Try left/right, holds, chapters, segment skips, pause, restart from beginning, resume, and next episode. Repeat after restarting the app and check an unrestricted profile.
3. Revoke admin rights or disconnect the server before toggling. Check that the setting is unchanged. Check English and Slovenian.
4. Verify the launcher icon and banner and that the previous two apps still open independently.

## Release and upstream

After testing, create a draft GitHub Release from the exact tested commit, include the signed APK and checksum, and keep the corresponding source available. For upstream review port only playback, settings and translations to the current upstream base. Exclude fork branding, packaging, signing and workflow changes.
