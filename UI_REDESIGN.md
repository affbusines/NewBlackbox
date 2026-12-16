# BlackBox — dark UI redesign

This branch/source tree is the open-source BlackBox Virtual Engine (Apache-2.0)
with a redesigned, original dark UI. It keeps every existing BlackBox feature and
adds no paid tier of any kind: no wallet, no balance, no "premium"/"VIP" gates,
no deposit screens. The engine options are the same ones BlackBox already had.

## What changed

### Look & feel
* New dark palette (`res/values/colors.xml`): deep navy background, dark-red brand
  header, teal accents, red switches.
* New theme (`res/values/themes.xml`): `Theme.MaterialComponents.NoActionBar` based,
  dark status/navigation bars, dark dialogs, restyled switches.
* New vector icon set in `res/drawable/` (home, settings, tools, profile, bell,
  shield, cpu, globe, location, send, info, copy, phone, android …).
* New backgrounds: `bg_header`, `bg_card`, `bg_card_light`, `bg_bottom_nav`,
  `bg_sheet`, `bg_icon_tile`, `bg_app_tile`, `bg_fab`, `bg_avatar`.

### Screens
* **Home** (`activity_main.xml`, `MainActivity.kt`)
  * red gradient header with avatar, space name (tap to rename) and a bell button,
  * light "Cloned Apps" counter card with an `+ Add App` pill,
  * per-space app grid (`ViewPager2`, one page per BlackBox user, dots indicator),
  * bottom navigation: `Home · Settings · [+] · Tools · Profile`,
  * `+` opens the installed-app picker (`ListActivity`).
* **Settings** (`fragment_setting.xml`, `SettingFragment.kt`)
  * card-based screen: `Add App` and `Fake Location` big cards,
  * rows for GMS Manager, Hide Root, Daemon, VPN Network, Disable Flag Secure,
    Send Logs and Open Source. Same preferences/keys as before, only the UI changed.
* **Profile** (`activity_profile.xml`, `ProfileActivity.kt`)
  * avatar header, local space name, device info card (model, Android version, ABI,
    device ID with copy button, app version) and an Open Source row.
* **Tools sheet** (`sheet_tools.xml`)
  * Fake Location, GMS Manager, Installed apps, GitHub and Telegram.
* **Empty states** (`view_empty.xml`) — dark illustration + hint.
* `ListActivity` app rows and the GMS/fake-location rows were restyled to match.

Nothing is copied from any commercial app: all strings, icons and colors are
original for this project, and no paywall/premium logic exists anywhere.

## Building

Desktop / CI (Android Studio, SDK 35+, NDK 29):

```bash
./gradlew assembleDebug
```

On this phone (arm64 Ubuntu chroot) the stock x86_64 build-tools cannot run, so
the build uses:

* `compileSdk 36`, `buildToolsVersion '37.0.0'` (see `app/build.gradle`,
  `Bcore/build.gradle`),
* an arm64 `aapt2`/`aidl`/`zipalign` (from `lzhiyong/android-sdk-tools`)
  installed into `$ANDROID_HOME/build-tools/37.0.0`,
* `-Pandroid.aapt2FromMavenOverride=$ANDROID_HOME/build-tools/37.0.0/aapt2`
  because Debian's `/usr/bin/aapt2` (2.19) cannot read modern `android.jar` files,
* `build/tools/ndk_bin_common.sh` patched to map `aarch64` to the NDK's
  `linux-x86_64` host tag (the NDK here is rebuilt against Ubuntu's arm64 LLVM).

```bash
./gradlew :app:assembleDebug \
  -Pandroid.aapt2FromMavenOverride=$ANDROID_HOME/build-tools/37.0.0/aapt2
```
