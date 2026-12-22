<div align="center">
  <img src="assets/Auric-new.png" alt="Auric Music Logo" width="120"/>

  <h1>Auric Music</h1>

  <p><b>A modern Android music app with ad-free streaming, synced lyrics, offline playback, and an intuitive user experience.</b></p>
  
  <table style="margin: 0 auto; border-collapse: collapse; border: none;">
    <tr>
      <td align="center" style="padding: 15px; border: none;">
        <a href="https://auricmusic.tndev.in" style="text-decoration:none;"><img src="assets/download.png" alt="Download" width="150" style="border-radius: 12px; box-shadow: 0 8px 16px rgba(0,0,0,0.2);"/></a>
      </td>
    </tr>
  </table>
</div>

## Forked From Echo Music by iad1tya
---

## Overview

Auric Music delivers a seamless, premium listening experience by leveraging YouTube Music's vast library — without the ads. It adds powerful extras including offline downloads, real-time synchronized lyrics, and environment-aware music recognition.

> **Update Schedule (Effective Sept 1, 2026):** Auric Music receives weekly updates! New releases roll out every Monday or Tuesday (IST), featuring the previous week's improvements. This new schedule helps us push crucial updates faster and keep a proper track of development. You can also track upcoming changes directly in the app by going to **Settings > System Update > Upcoming Update**.

Join our community to get support, share feedback, and stay updated on the latest development!
- **Discord**: [Join the Auric Music Discord server](https://discord.gg/BRmuQrxXMy)

---

## Table of Contents

- [Overview](#overview)
- [Screenshots](#screenshots)
- [Features](#features)
- [Installation & Setup](#installation--setup)
- [Translations](#translations)
- [Community & Support](#community--support)
- [Support the Project](#support-the-project)
- [Contributors](#contributors)
- [Special Thanks](#special-thanks)

---

## Screenshots

<div align="center">
  <table style="margin: 0 auto; border-collapse: collapse;">
    <tr>
      <td align="center" style="padding: 15px; border: none;">
        <b>Home Screen</b><br><br>
        <img src="Screenshots/sc_1.png" alt="Home Screen" width="220" style="border-radius: 12px; box-shadow: 0 8px 16px rgba(0,0,0,0.2);"/>
      </td>
      <td align="center" style="padding: 15px; border: none;">
        <b>Music Player</b><br><br>
        <img src="Screenshots/sc_2.png" alt="Music Player" width="220" style="border-radius: 12px; box-shadow: 0 8px 16px rgba(0,0,0,0.2);"/>
      </td>
      <td align="center" style="padding: 15px; border: none;">
        <b>Synchronized Lyrics</b><br><br>
        <img src="Screenshots/sc_3.png" alt="Synchronized Lyrics" width="220" style="border-radius: 12px; box-shadow: 0 8px 16px rgba(0,0,0,0.2);"/>
      </td>
    </tr>
    <tr>
      <td align="center" style="padding: 15px; border: none;">
        <b>Search & Explore</b><br><br>
        <img src="Screenshots/sc_4.png" alt="Search & Explore" width="220" style="border-radius: 12px; box-shadow: 0 8px 16px rgba(0,0,0,0.2);"/>
      </td>
      <td align="center" style="padding: 15px; border: none;">
        <b>Music Library</b><br><br>
        <img src="Screenshots/sc_5.png" alt="Music Library" width="220" style="border-radius: 12px; box-shadow: 0 8px 16px rgba(0,0,0,0.2);"/>
      </td>
      <td align="center" style="padding: 15px; border: none;">
        <b>Auric Find (Recognition)</b><br><br>
        <img src="Screenshots/sc_6.png" alt="Auric Find" width="220" style="border-radius: 12px; box-shadow: 0 8px 16px rgba(0,0,0,0.2);"/>
      </td>
    </tr>
  </table>
</div>

---

## Features

### Playback

- **YouTube Music** — Search, browse, and play the YouTube Music catalog.
- **JioSaavn** — Alternate catalog when YouTube playback is unavailable.
- **Gapless playback and crossfade** — Crossfade from 1–12 seconds, with a gapless option for albums.
- **Automix** — DJ-style transitions with beat matching.
- **Offline downloads** — Save tracks with artwork and metadata.
- **Local music library** — Play files stored on the device.
- **Background playback** — Foreground media session keeps audio going with the screen off.

### Connectivity & Accounts

- **Google sign-in** — Personalized YouTube Music home, library, and history.
- **Spotify import** — Bring playlists and liked songs into Auric.
- **Discord Rich Presence** — Live track, artist, album, and progress.
- **Scrobbling** — Last.fm and ListenBrainz.
- **Listen Together** — Sync playback with someone else.

### Experience

- **Album canvas** — Motion artwork on the now-playing screen.
- **Word-synced lyrics** — Word and syllable highlighting, with several lyrics providers.
- **Artwork-driven theme** — Material colors taken from the album art.
- **Frosted-glass UI** — Translucent bars and a floating navigation bar.

### Controls & Tweaks

- **Per-network audio quality** — Separate High, Medium, and Low ceilings for Wi-Fi and mobile data.
- **Playback speed and skip silence** — From the player menu.
- **Sleep timer** — Presets, or stop after the current track.
- **System equalizer** — Opens the device equalizer.
- **Stats on now playing** — Codec, bitrate, and sample rate. Toggle it in Appearance settings.

---

## Installation & Setup

### Android Installation

Download the latest pre-compiled APK from the [Releases Page](https://github.com/NirmaLKumar26/Auric-Music/releases/latest).

<details>
<summary><b>Building from Source</b></summary>
<br>

1. **Clone the Repository**
   ```bash
   git clone https://github.com/NirmaLKumar26/Auric-Music.git
   cd Auric-Music
   ```

2. **Configure Android SDK**
   Create a `local.properties` file:
   ```bash
   echo "sdk.dir=/path/to/your/android/sdk" > local.properties
   ```
   *(For detailed paths on Windows/macOS/Linux, refer to [SETUP.md](SETUP.md))*

3. **Firebase Configuration (Optional)**
   Firebase is required for analytics and crash reporting. See the instructions in [SETUP.md](SETUP.md#3-configure-firebase-optional) for adding your `google-services.json`.

4. **Build the Application**
   Auric Music has two build variants: **FOSS** (without Google Play Services / Cast) and **GMS** (with Cast support).
   
   - To build the **FOSS** Universal Debug variant:
     ```bash
     ./gradlew assembleUniversalFossDebug
     ```
   - To build the **GMS** Universal Debug variant:
     ```bash
     ./gradlew assembleUniversalGmsDebug
     ```
   *(For optimized ARM64 builds, release builds, or other options, refer to [SETUP.md](SETUP.md))*

</details>

---

## Support the Project

If Auric Music has been useful to you, consider supporting its development via UPI.

<div align="center">
  <a href="https://intradeus.github.io/http-protocol-redirector/?r=upi://pay?pa=nirmalkumar.palanisamy@ptyes&amp;pn=Nirmal&amp;am=&amp;tn=Thank%20You%20so%20much%20for%20this%20support" style="text-decoration:none;"><img src="assets/upi.svg" alt="UPI Logo" width="100" style="border-radius: 12px; box-shadow: 0 8px 16px rgba(0,0,0,0.2);"/></a>
  <p><code>nirmalkumar.palanisamy@ptyes</code></p>
</div>

---

## Contributors

Without the support of this incredible open-source community, none of this would be possible. Thank you to everyone who has contributed to Auric Music!

<a href="https://github.com/NirmaLKumar26/Auric-Music/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=NirmaLKumar26/Auric-Music" />
</a>

---

## Special Thanks

Auric Music stands on the shoulders of several excellent open-source projects. Sincere thanks to:

| Project | Description |
| :--- | :--- |
| **[Metrolist](https://github.com/MetrolistGroup/Metrolist)** & **[Vivi Music](https://github.com/vivizzz007/vivi-music)** | Foundational inspiration and architecture reference |
| **[ArchiveTune](https://github.com/koiverse/ArchiveTune)** | Material You UI inspiration |
| **[Better Lyrics](https://better-lyrics.boidu.dev/)** | Lyrics enhancement and synchronization |
| **[SimpMusic](https://github.com/maxrave-dev/SimpMusic)** | Lyrics implementation reference |
| **[Music Recognizer](https://github.com/aleksey-saenko/MusicRecognizer)** | Audio recognition (Auric Find) |
| **[BravePipe](https://github.com/bravepipeproject/BravePipe)** | Decryption handling and backup playback engine |

---

## Legal Disclaimer & Terms of Use

### 1. 100% Free, Open-Source & Strictly Non-Commercial
Auric Music is a fully open-source project (FOSS) created purely for educational purposes and personal use. We do not sell this application, nor do we monetize it in any way. There are no advertisements, no premium features, no subscriptions, and no hidden fees within the app. This project has absolutely no commercial value or financial intent.

### 2. A Custom Browser with Content Filtering
Auric Music acts strictly as a specialized, third-party web browser and client. It simply parses the publicly available website content and APIs of YouTube and YouTube Music, rendering them in a custom user interface. The ad-free experience it provides is fundamentally no different from using a standard web browser (like Chrome, Firefox, or Brave) equipped with a common ad-blocking extension (such as uBlock Origin).

### 3. Support Content Creators
We deeply respect the hard work of artists, musicians, and content creators. We strongly encourage all users to subscribe to [YouTube Premium](https://www.youtube.com/premium). Purchasing a Premium subscription is the best way to financially support the creators you listen to and ensure the continued growth of the platform. Auric Music is built as a proof-of-concept for developers and enthusiasts, not to harm creators' revenues.

### 4. No Hosting of Copyrighted Material
We do not host, upload, distribute, or store any audio, video, or copyrighted media files on our own servers. All content accessed through this application is stored entirely on Google's/YouTube's servers and remains the property of their respective copyright owners. The app merely acts as a conduit to stream publicly accessible links.

### 5. User Responsibility & Legal Contact
The software is provided "AS IS", without warranty of any kind. The developers of Auric Music do not encourage or condone piracy. Users are solely responsible for ensuring their usage of this app complies with their local copyright laws and the Terms of Service of the platforms they access.

Because we do not host any media files, we cannot process DMCA takedown requests for audio or video content. However, if you represent a copyright holder or have legal concerns regarding the open-source code itself, please contact us via email at: [hello@auricmusic.tndev.in](mailto:hello@auricmusic.tndev.in)

---

<div align="center">
  <p>Licensed under <a href="LICENSE">GPL-3.0</a></p>
</div>
