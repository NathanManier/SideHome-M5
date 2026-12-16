# SideHome M5

An independent fork of [SideHome](https://github.com/side-suite/SideHome) for the TIQ Mini M5. The launcher is an Android app. It leaves calling, mobile data, app stores and firmware updates to the operating system. You can use it with the factory Android 13 software. No root or bootloader changes are required.

[Releases](https://github.com/NathanManier/SideHome-M5/releases) · [Build status](https://github.com/NathanManier/SideHome-M5/actions/workflows/m5.yml) · [Android 13 emulator checks](https://github.com/NathanManier/SideHome-M5/actions/workflows/m5-emulator.yml)

## Install and get updates

1. Check for a signed APK in **Releases**. If there is none, the first release is pending. The unsigned build artifact cannot be installed.
2. Install [Obtainium](https://github.com/ImranR98/Obtainium/releases/latest) on the phone. Use [Add SideHome M5 to Obtainium](https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22fi.palonkorpi.sidehome.m5%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2FNathanManier%2FSideHome-M5%22%2C%22author%22%3A%22NathanManier%22%2C%22name%22%3A%22SideHome%20M5%22%7D) or paste `https://github.com/NathanManier/SideHome-M5` into **Add App**.
3. Install the first M5 release **through Obtainium**. Android will ask you to allow installs from this source. Confirm the package is `fi.palonkorpi.sidehome.m5`. Keep the original launcher installed.
4. Press Home and select **SideHome M5**. If no chooser appears, go to **Settings → Apps → Default apps → Home app**. Try the keypad before making it permanent. The same menu switches back.
5. In Obtainium, set the background check interval and turn on **Enable background silent installs**. Keep updates enabled for this app. Android 12+ can install eligible updates automatically when Obtainium installed the previous version. Background restrictions can delay downloads, and you may still see a confirmation. See [Obtainium’s update rules](https://wiki.obtainium.imranr.dev/app_tracking/).

Do not point Obtainium at the upstream SideHome release. Its package and signature are different. The M5 build installs alongside it.

## Keypad and screen

| Press | Result |
| --- | --- |
| D-pad and center/Enter | Move and select |
| Left soft key, Menu or 0 | Open or close the app drawer |
| Right soft key or Back | Back out of the current view |
| 1–9 | Activate the matching numbered item where available |
| Star and pound | Back and select outside text entry |

The app leaves digits, star, pound and horizontal cursor keys to the active keyboard in text fields. Call, End, volume and media transport remain with Android. Some firmware intercepts the soft keys. Try 0 or swipe upward if Menu does nothing.

The compact layout adapts to window size, system bars and font scale. A real M5 may report different key codes or inset sizes. Before relying on it, try opening the drawer, searching with the keypad, selecting a favorite, receiving a call and returning Home, and playing music with the screen locked. No test with a physical M5 has been confirmed.

## How releases work

- Every six hours, GitHub Actions checks the latest stable release of `side-suite/SideHome`. Unreleased commits and prereleases stay out. If nothing changed, the scheduled run stops before building.
- A clean merge is prepared on top of this fork. A conflict, a release outside upstream master, or changes to automation and Git controls require review. Resolve conflicts on the fork and run **M5 updates** again. Do not discard the M5 changes using a force sync.
- A read-only job runs unit tests and builds an unsigned APK. A separate job verifies the source tree, application ID and version. Only this final job has access to the signing identity. It advances master after tests pass. Only signed releases are published, with a SHA-256 checksum.
- The fork uses its own increasing version numbers. Release notes identify the upstream tag. GitHub can [pause scheduled workflows after 60 days of inactivity](https://docs.github.com/en/actions/reference/workflows-and-actions/events-that-trigger-workflows#schedule). If that happens, enable **M5 updates** in Actions and run it manually.
- Manual checks are available through **Actions → M5 updates → Run workflow** on `master`. The separate **M5 Android 13 smoke test** starts the debug launcher on a fresh API 33 emulator, sends hardware key events and saves UI snapshots.

## Development

Use JDK 21, SDK platform 36 and build tools 36.0.0. From `android/`, run `./gradlew :app:testDebugUnitTest :app:assembleDebug`. Debug builds use `fi.palonkorpi.sidehome.m5.debug`, which does not replace the release. The source is GPL-3.0. The project retains SideHome's original license and credits.

The release workflow expects a private repository Actions secret named `M5_SIGNING_PEM` containing the matching unencrypted PKCS#8 private key and X.509 certificate in PEM format. Keep this identity private and stable. Replacing the certificate breaks in-place updates. Never commit a signing key or put it in build logs.

For a fresh fork with no signing identity or previous releases, the owner can run `bash m5/setup-signing.sh` on a trusted machine with OpenSSL and GitHub CLI authenticated. It creates a local identity, saves it outside the repository, uploads it as the private Actions secret, and starts a build. It refuses to replace an existing GitHub secret. If the key is already configured, just use **Run workflow**.
