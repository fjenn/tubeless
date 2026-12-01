<div align="center">

<img src="brand/tubeless-f-tl-mac.svg" width="112" height="112" alt="Tubeless icon">

# Tubeless

**YouTube without the ads. Free and open source, for Mac, Windows, Linux, iPhone and your browser.**

[![Latest release](https://img.shields.io/github/v/release/fjenn/tubeless?label=release&color=f7971d)](https://github.com/fjenn/tubeless/releases/latest)
[![License: GPL-3.0](https://img.shields.io/github/license/fjenn/tubeless?color=blue)](LICENSE)
[![Platforms](https://img.shields.io/badge/platforms-macOS%20%7C%20Windows%20%7C%20Linux%20%7C%20iOS%20%7C%20browser-555)](#install)

### [Download Tubeless](https://opena.tech/tubeless)

<sub>The page picks the right file for your computer. All files: <a href="https://github.com/fjenn/tubeless/releases/latest">latest release</a>.</sub>

<br>

<img src="docs/readme/home.webp" alt="Tubeless on a Mac: the Home feed" width="900">

</div>

## What you get

Tubeless is a YouTube app that leaves the ads out. Watch signed out, or sign in with your own YouTube
account and keep your Home feed, subscriptions, playlists and history. Everything else is what you'd
expect from YouTube, plus the extras people usually install add-ons for.

| | |
|---|---|
| **No ads** | None before, during or between videos, none in feeds, search or Shorts. |
| **Background play** | Keep listening with the window closed or the phone locked (apps; not in iPhone Safari). |
| **Picture-in-picture** | A small floating player while you do something else. |
| **HD and 4K** | Up to 4K and beyond on computers, in the codec your hardware plays best. |
| **Downloads** | Save videos in the quality you pick and watch them offline. |
| **SponsorBlock** | Sponsor segments, intros and reminders skipped for you. |
| **Most replayed** | YouTube's replay wave and a frame preview on the seek bar, plus a jump to the best part. |
| **Chapters** | Named chapters on the seek bar and in the menu. |
| **Stable volume, voice boost** | Evens out loud and quiet parts; makes speech clearer. |
| **Dislikes and DeArrow** | Dislike counts from Return YouTube Dislike; less clickbaity titles and thumbnails. |
| **Your account** | Sign in with your YouTube account: likes, Watch later and playlists sync back. |
| **Shorts your way** | Swipe through Shorts, or switch them off everywhere. |
| **Updates itself** | Mac, Windows and Linux AppImage install new versions in the background. |

## Screenshots

<table>
  <tr>
    <td width="50%"><img src="docs/readme/watch.webp" alt="Watching a video, with the seek preview and the Most replayed wave"><br><sub>Watch page: seek preview, Most replayed, SponsorBlock segments</sub></td>
    <td width="50%"><img src="docs/readme/shorts.webp" alt="Shorts"><br><sub>Shorts, one swipe at a time</sub></td>
  </tr>
  <tr>
    <td width="50%"><img src="docs/readme/downloads.webp" alt="Downloads"><br><sub>Downloads for offline viewing</sub></td>
    <td width="50%"><img src="docs/readme/settings.webp" alt="Settings"><br><sub>Settings: themes, designs, player extras</sub></td>
  </tr>
</table>

## Install

**The easy way:** go to **[opena.tech/tubeless](https://opena.tech/tubeless)**. It detects your system and
gives you the right download.

| Platform | How | Updates |
|---|---|---|
| **Mac** (Apple silicon and Intel, macOS 15+) | [Download the DMG](https://github.com/fjenn/tubeless/releases/latest/download/Tubeless-mac-universal.dmg), open it and drag Tubeless to Applications. Signed and notarized by Apple. | Automatic |
| **Windows** (x64) | Get the `.msi` from the [latest release](https://github.com/fjenn/tubeless/releases/latest) and run it. See the note below. | Automatic |
| **Linux** (x86_64, arm64) | The `.AppImage` (make it executable and run it) or the `.deb` (`sudo apt install ./Tubeless-*.deb`) from the [latest release](https://github.com/fjenn/tubeless/releases/latest). | AppImage: automatic. `.deb`: through `apt upgrade` |
| **iPhone / iPad** | Sideload it: see [below](#iphone-and-ipad) or [opena.tech/tubeless/iphone](https://opena.tech/tubeless/iphone). Not on the App Store. | Through AltStore / SideStore |
| **Chrome, Edge, Brave** | Add the extension: [step-by-step guide](https://opena.tech/tubeless/web/install) (about one minute). | Download again from the guide |
| **Safari, Firefox, any browser** | Add a bookmark: [step-by-step guide](https://opena.tech/tubeless/web/install). | Always the newest version |

> [!NOTE]
> **Windows:** the installer isn't code-signed yet. The first time, Edge may say the file *isn't
> commonly downloaded*: open the **...** menu next to it, choose **Keep**, then **Keep anyway**. If
> SmartScreen shows "Windows protected your PC", click **More info**, then **Run anyway**.

### iPhone and iPad

Tubeless isn't on the App Store, so you install it yourself. It needs iOS 16 or later.

- **AltStore or SideStore:** add this source, then install Tubeless from it. Updates show up there too.
  ```
  https://github.com/fjenn/tubeless/releases/latest/download/altstore.json
  ```
- **Sideloadly** (from a Mac or PC): download
  [`Tubeless-ios.ipa`](https://github.com/fjenn/tubeless/releases/latest/download/Tubeless-ios.ipa),
  drop it into [Sideloadly](https://sideloadly.io) with your iPhone connected, then trust the app in
  Settings > General > VPN & Device Management.

With a free Apple ID, sideloaded apps need a refresh every 7 days; [AltStore](https://altstore.io) and
[SideStore](https://sidestore.io) do that for you.

### Extension and bookmark

The [install page](https://opena.tech/tubeless/web/install) shows only the steps for the browser you
open it in. The extension and the bookmark run Tubeless right inside your browser and use the YouTube
account you're already signed in with there. The bookmark always loads the newest version, so there is
nothing to update.

## How it works and privacy

Tubeless talks to YouTube directly from your device. There is no Tubeless server in between, no account
with us and no analytics. Videos stream from YouTube straight to you; your sign-in stays on your device.
Besides YouTube, it only contacts the services behind its extras (SponsorBlock, DeArrow, Return YouTube
Dislike, LRCLIB for lyrics) and GitHub, for updates and fixes to how it talks to YouTube.

> [!NOTE]
> **Unofficial.** Tubeless is independent software and is not affiliated with, endorsed by or
> sponsored by YouTube or Google. "YouTube" is a trademark of Google LLC. Tubeless does not host or
> distribute any videos. It is provided as is, without warranty; you are responsible for using it in
> line with the laws where you live and the terms of the services you connect to.

## Build from source

You need JDK 21+. The Android app also needs the Android SDK; the iOS app needs a Mac with Xcode and
[XcodeGen](https://github.com/yonaskolb/XcodeGen). Every screen is shared Compose Multiplatform code;
the layout follows the device (phone, tablet, computer, TV), not the operating system.

```sh
./gradlew :desktop:run                      # run the desktop app (libmpv from your system / Homebrew)
./gradlew :desktop:packageDmg               # macOS .dmg (packageMsi on Windows, packageDeb / packageAppImage on Linux)
./gradlew :android:assembleDebug            # Android APK in android/build/outputs/apk/debug
./gradlew :web:compileProductionExecutableKotlinWasmJs   # the web (wasm) build
extension/build.sh                          # Chrome / Firefox extension zips in extension/dist
```

iPhone / iPad:

```sh
./gradlew :ios:linkReleaseFrameworkIosArm64          # Kotlin → TubelessKit.framework
mkdir -p ios/build/kit && cp -R ios/build/bin/iosArm64/releaseFramework/TubelessKit.framework ios/build/kit/
cd ios/app && xcodegen generate                      # makes Tubeless.xcodeproj
APPLE_TEAM_ID=<your team id> xcodebuild -project Tubeless.xcodeproj -scheme Tubeless ...
```

The CI workflows ([`ci.yml`](.github/workflows/ci.yml), [`release.yml`](.github/workflows/release.yml))
show the exact steps for every platform. Without signing secrets, `release.yml` builds ad-hoc signed
macOS apps and unsigned Windows and iOS files.

## Contributing

Bug reports and pull requests are welcome. Please [open an issue](https://github.com/fjenn/tubeless/issues)
with your platform, the Tubeless version (Settings > About) and the steps to reproduce. For code changes,
keep them small and focused, and run the desktop app (`./gradlew :desktop:run`) to check that your
change works.

## Credits

Tubeless is a fork of [TubeHaus](https://github.com/biolend83/tubehaus) by biolend83 and its
contributors; its engine, player integrations and much of the UI come from there. It builds on
[SponsorBlock](https://sponsor.ajay.app), [DeArrow](https://dearrow.ajay.app),
[Return YouTube Dislike](https://returnyoutubedislike.com), [YouTube.js](https://github.com/LuanRT/YouTube.js),
[yt-dlp](https://github.com/yt-dlp/yt-dlp), [mpv](https://mpv.io), [Media3](https://github.com/androidx/media),
[Shaka Player](https://github.com/shaka-project/shaka-player) and
[Compose Multiplatform](https://www.jetbrains.com/compose-multiplatform/), among others.
See [ACKNOWLEDGEMENTS.md](ACKNOWLEDGEMENTS.md) for the full list and their licenses.

## License

[GPL-3.0](LICENSE), like upstream TubeHaus.
