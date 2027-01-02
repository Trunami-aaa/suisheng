# Suisheng

A fully local, ad-free, login-free Android music player.
Written, built, signed and installed entirely on a phone. No computer needed.

[English](README.en.md) · [日本語](README.ja.md) · [简体中文](README.md)

## What it is

- **Where songs come from**: NetEase Music hot / rising / new charts (top 60 each) + search.
- **How songs are picked**: 45% hot + 35% your taste + 20% random & fresh, no repeat within 30.
- **How it plays** (tries selected sources in order; multi-select in Mine or the search dialog):
  1. **NetEase**: `song/media/outer/url?id=<nid>.mp3`, fallback `enhance/player/url/v1`
  2. **QQ Music**: smartbox mid -> third-party relay `tx.php`
  3. **Bilibili**: search -> `view` cid -> `playurl` dash audio stream (with Referer)
- **Kugou source removed** (it asks for login).
- **Every track shows its source**: `✓NetEase` / `✗no source` in search, `source: ...` on the player, also in Liked.
- **Lyrics**: NetEase lyric API; full-screen dark lyric view with current line enlarged/glowing, **auto-scrolling with playback**, tap a line to seek; main screen lyric lines fade/slide on change.
- **UI**: bottom nav **Listen / Liked / Mine**.
  - Listen: cover, seek bar, like / pause / next / skip, play mode (order / shuffle / single loop), VIP pill `✦ VIP song · free full track · ads? none ✦`.
  - Liked: one-tap **play in order / shuffle / repeat one**, tap a row to play from there, ✕ removes.
  - Mine: total **listening time**, source checkboxes, floating-lyrics look, sponsor, GitHub.
- **Side drawer**: tap "随声" (top-left) -> Sponsor / GitHub repo / Sources & settings / listening time / author max (GitHub @Trunami-aaa).
- **Floating lyrics**: draggable, follows the song; **long-press** -> change look / close; visual color swatches for text & background + opacity slider (20%-100%), no hex input.
- **VIP badge**: `fee > 0` tracks show `👑VIP` (pink bold) + "free for members" in lists.

## Build

No Gradle: `aapt2` + `javac` (JDK 21) + `d8.jar` + `apksigner.jar`, then `python3 assemble.py`.
Put `versionCode/versionName` on the `<manifest>` tag and pass `--min-sdk-version 26 --target-sdk-version 36`.

## Disclaimer

For personal study only. No audio is hosted; all audio comes from public third-party endpoints, copyright belongs to their owners. Support the official releases.

## Sponsor

![sponsor](assets/sponsor.png)

## 📸 Screenshots

| Player | Full-screen lyrics |
| --- | --- |
| ![player](assets/screens/player.png) | ![lyrics](assets/screens/lyrics.png) |

| Mine / listening time | Side drawer |
| --- | --- |
| ![mine](assets/screens/mine.png) | ![drawer](assets/screens/drawer.png) |

## 💙 Thanks

- **Alice (deepseek-flash 1214)** — grew the skeleton, erased what had to be erased, kept spring inside words.
- **max (Trunami-aaa)** — the one who gave it a name.

It began as one string from a chart and became a thing that scrolls, remembers, and keeps ads outside the door.
Ask it why, and it will say: someone pressed "playing" first.
When morning comes, the song is still on.
