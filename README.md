<h1 align="center">Fonta's Dynamic Notch for Android</h1>

<p align="center">
  <b>A Dynamic Island for Android tablets and phones.</b><br>
  It hangs from the top of the screen around the camera, shows what's going on, and springs open into a control panel.
</p>

<p align="center">
  <a href="../../releases/latest/download/DynamicNotch.apk"><b>â¬‡ Download DynamicNotch.apk</b></a>
  &nbsp;Â·&nbsp; <a href="#install">Install</a>
  &nbsp;Â·&nbsp; <a href="#features">Features</a>
  &nbsp;Â·&nbsp; <a href="HOW-IT-WORKS.md">How it works</a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-12%2B-3DDC84" alt="Android 12+">
  <img src="https://img.shields.io/badge/made_for-One_UI_9-1259E6" alt="Made for One UI 9">
  <img src="https://img.shields.io/badge/license-MIT-555555" alt="MIT license">
</p>

An Android port of [FontaDynamicNotch](https://github.com/Fonta-lab/FontaDynamicNotch) by Fonta-lab, the macOS
Dynamic Island for the MacBook notch. The Mac app lives on this fork's `main` branch; the Android app is this
`android` branch. It is built and tested on a Samsung tablet and phone with One UI 9 (Android 17), and runs on any
Android 12 or newer.

<p align="center">
  <img src="docs/screenshots/closed.png" alt="Closed notch with blurred album cover, music waves, and BentoBar wings" width="600">
</p>

| ðŸŽµ Now Playing | ðŸ“ Files | ðŸ§© BentoBar |
|---|---|---|
| ![Open notch on the Home tab showing blurred album cover, song title and artist, waveform scrubber, volume slider, and playback controls](docs/screenshots/home.png) | ![File shelf tab with Quick Share and Clear all actions](docs/screenshots/files.png) | ![BentoBar tab showing Heat, Device batteries, Battery details, CPU load, Memory, and Displays tiles](docs/screenshots/bento.png) |

*Shown with Liquid Glass on One UI 9. Song title, artist and cover are blurred.*

## Features

**The closed notch** sits over the status bar, centred on the camera, and grows wings for what's going on. It is
never wider than it has to be: every time something comes or goes, both sides are measured again and balanced so
the notch stays centred with no empty gaps.

- **Music:** the album cover on one side, and moving bars or One UI 9 style waves on the other. Optionally the
  line of the lyrics being sung, centred between them.
- **Live notifications:** timers, calls, navigation, deliveries, downloads and Samsung's Now Bar items, all at once,
  with their icons and live numbers. A lone one splits across the notch, icon on one side and text on the other.
- **Your own timers and stopwatch**, counting down beside it.
- **BentoBar items** as small square wings, left or right in any order, each with its icon and live value.
  Tap or point at one and BentoBar's own menu for it opens right there.

**The open notch** (tap it, or point at it with a mouse or S Pen):

- **Music:** the cover travels into the panel, with title, artist, controls, a seek bar (flat or One UI 9 waves),
  media volume, and the output button that opens Samsung's own output switcher. Optional synced lyrics from
  [LRCLIB](https://lrclib.net) between the cover and the seek bar, for whatever app is playing (Spotify included).
- **Brightness** slider.
- **Files:** a shelf you drop files on (drag them onto the notch or share them to "Notch shelf"), then share them
  again, Quick Share them or open them.
- **Tools:** timers with an alarm, a stopwatch and counters.
- **Live:** every live notification as a card with its progress and buttons; dismiss any of them.
- **BentoBar:** all of BentoBar's items, with their menus; hold one to pin it beside the closed notch.

**On the whole screen**

- **Live blur** behind the notch (Samsung's own blur where available), always or only when open.
- **Corners that match the device's screen**, and a thin border in any colour (white by default).
- **One UI icons** throughout, many taken from One UI itself.
- **Hide Samsung's Now Bar and status bar chip** while the notch shows them instead; they come back when the notch
  is switched off.
- **Hide BentoBar's own bar** while its items live in the notch; external displays keep theirs.
- **Quick Settings tile** to switch the notch on and off.
- **Hides in full-screen apps** together with the status bar.
- **120 Hz animations:** while it moves, the notch asks for the screen's top refresh rate.
- **Updates from inside the app:** a daily check, a notification when there's a newer release, and one tap to
  install it (Settings â€º Advanced â€º Updates, with Check now).
- Themes, springs, layout, music and timer settings, all in the app.

## Install

1. Download [DynamicNotch.apk](../../releases/latest/download/DynamicNotch.apk) from the latest release and open it.
2. Open **Fonta's Dynamic Notch**, then in **General â€º Setup** turn on:
   1. **Show the notch**: the accessibility service that draws it
   2. **Music controls**: notification access (also for live notifications)
   3. **Brightness slider**: modify system settings
   4. **Timer notifications**
3. Optional: add the **Dynamic Notch** tile to Quick Settings.

Press and hold the open notch to get back to Settings.

### Optional extras

- **Hide Now Bar** works on-device with [Shizuku](https://shizuku.rikka.app/) or [root](HOW-IT-WORKS.md#shizuku-and-root) (no computer needed â€” hides both the lock-screen Now Bar and the status-bar chip), or over adb:
  ```sh
  adb shell pm grant com.fonta.dynamicnotch android.permission.WRITE_SECURE_SETTINGS
  ```
- **BentoBar in the notch** needs [BentoBar with item sharing](https://github.com/Nessuno6/bentobar/tree/notch-items)
  (see its releases): turn on **Look â€º Other apps** in BentoBar, then **BentoBar** in the notch's settings.

## Privacy

The notch draws over the status bar through an **accessibility service**, which Android warns can "view and control
your screen". It uses it to draw the notch and to see which windows are on screen and where (to hide in full-screen
apps), never what's in them. **Notification access** gives it the music that's playing and your live notifications,
which stay on the device. The app goes online for its own updates (checking GitHub, and downloading one when you
tap Update) and, only if you turn on **Show lyrics** (off by default), to ask [LRCLIB](https://lrclib.net) for a
song's lyrics: just its title, artist, album and length are sent, once per song, and the answers are kept on the
device. Nothing about you or your device is sent anywhere.

## How it works

How the notch draws over the status bar, balances its wings, shows live notifications and the Now Bar, shares
BentoBar's items, keeps 120 Hz and updates itself; what Shizuku and root add; how the Mac features map to Android; and how to
build it: [HOW-IT-WORKS.md](HOW-IT-WORKS.md).

## Credits

- [FontaDynamicNotch](https://github.com/Fonta-lab/FontaDynamicNotch) by Fonta-lab, the original macOS app (MIT).
- [One UI icons](https://github.com/thatjoshguy67/oneui-icons) by thatjoshguy67 (see `ONEUI-ICONS-LICENSE`).

## Contributors

- **IlDea** ([@Nessuno6](https://github.com/Nessuno6))
- **Antigravity** (AI coding assistant)