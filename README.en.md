# Suisheng

A tiny, local, ad-free, no-login Android music player.
Written, built, signed and installed entirely on a phone — no PC needed.

[English](README.en.md) · [日本語](README.ja.md) · [简体中文](README.md)

## What it does

- **Song pool**: NetEase Cloud Music **Hot / Rising / New** charts (`playlist/detail`, top 60 each) plus search.
- **Picking**: 45% chart heat + 35% your taste + 20% random/freshness; the last 30 tracks are never repeated.
- **Taste**: Like / Skip / Finish adjust future picks; stored locally in SharedPreferences.
- **Play URL** (tried in order):
  1. NetEase outer link — `music.163.com/song/media/outer/url?id=<nid>.mp3`
  2. QQ Music smartbox → `mcp.nianxinxz.com/share/ceshi/tx.php?id=<mid>`
  3. Kugou `song_search_v2` → `kg.php?id=<filehash>`
- **Lyrics**: NetEase `interface3.music.163.com/api/song/lyric`, plus a full-lyrics sheet — tap any line to seek there.
- **UI**: white & blue, swipe-up card, draggable progress bar, round pause button, album cover, lyrics, draggable floating lyric window.
- **VIP badge**: tracks with `fee > 0` get a `👑VIP` marker in results and a gradient pill on the player page (`✦ VIP song · full length, free · no ads ✦`).

## Build (no Gradle)

`aapt2` (aarch64, Termux build) + `javac` (JDK 21) + `d8.jar` + `apksigner.jar`:

```
aapt2 compile --dir res -o out/res.zip
aapt2 link -I android.jar --manifest AndroidManifest.xml --min-sdk-version 26 --target-sdk-version 36 -o out/resources.apk out/res.zip
javac ... -d out/classes $(find java -name '*.java')
d8 --min-api 26 --output out/dex ...
python3 assemble.py
apksigner sign --ks ... --out out/Suisheng-debug.apk out/unsigned.apk
```

`assemble.py` merges `out/resources.apk` + `out/dex/classes.dex` into one APK. `resources.arsc` and `classes.dex` must be STORED (uncompressed), otherwise the install fails.

## Disclaimer

- For personal study and technical exchange only. This project hosts no audio.
- All audio comes from public third-party endpoints; copyrights belong to their owners.
- If you like a song, please support the official release.

## Sponsor

If this saved you a few ads, feel free to buy the author a coffee:

![Sponsor QR](assets/sponsor.png)

(WeChat Pay)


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
