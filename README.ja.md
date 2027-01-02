# 随声（Suisheng）

ローカル再生・広告なし・ログイン不要の小さな Android 音楽プレイヤー。
コードを書き、ビルドし、署名し、インストールするまで、すべてスマホ1台で完結します。

[English](README.en.md) · [日本語](README.ja.md) · [简体中文](README.md)

## できること

- **曲の出どころ**：NetEase Cloud Music の **人気曲 / 急上升 / 新曲** チャート（`playlist/detail`，各60曲）＋ 検索。
- **選曲**：チャートの熱さ45% ＋ あなたの好み35% ＋ ランダム20%。直近30曲は連続で再生しません。
- **好み学習**：Like / Skip / 最後まで再生 で次回の選曲確率が変わります（SharedPreferences にローカル保存）。
- **再生URL**（順に試行）:
  1. NetEase 外部リンク — `music.163.com/song/media/outer/url?id=<nid>.mp3`
  2. QQ Music smartbox → `mcp.nianxinxz.com/share/ceshi/tx.php?id=<mid>`
  3. Kugou `song_search_v2` → `kg.php?id=<filehash>`
- **歌詞**：NetEase `interface3.music.163.com/api/song/lyric`。全歌詞パネルもあり、行をタップするとその位置へシークします。
- **UI**：白×青、スワイプアップのカード、ドラッグできるシークバー、丸い一時停止ボタン、アルバムアート、歌詞、ドラッグ可能なフローティング歌詞。
- **VIP マーク**：`fee > 0` の会員曲は検索結果に `👑VIP`、再生画面にグラデーションのタグ（`✦ VIP 会員曲 · 全曲無料 · 広告なし ✦`）。

## ビルド（Gradle なし）

`aapt2`（aarch64, Termux 版）＋ `javac`（JDK 21）＋ `d8.jar` ＋ `apksigner.jar`:

```
aapt2 compile --dir res -o out/res.zip
aapt2 link -I android.jar --manifest AndroidManifest.xml --min-sdk-version 26 --target-sdk-version 36 -o out/resources.apk out/res.zip
javac ... -d out/classes $(find java -name '*.java')
d8 --min-api 26 --output out/dex ...
python3 assemble.py
apksigner sign --ks ... --out out/Suisheng-debug.apk out/unsigned.apk
```

`assemble.py` は `out/resources.apk` と `out/dex/classes.dex` を1つの APK にまとめます。`resources.arsc` と `classes.dex` は STORE（無圧縮）で保存する必要があります。

## 免責事項

- 個人の学習・技術交換用です。本プロジェクトは音源を提供しません。
- 音源は公開されている第三者の API からの取得であり、著作権は各権利者に帰属します。
- 気に入った曲は、ぜひ公式リリースを応援してください。

## 支援（Sponsor）

広告を少しでも省けたなら、コーヒー代を寄付していただけると嬉しいです：

![Sponsor QR](assets/sponsor.png)

（WeChat Pay）


## 📸 スクリーンショット

| プレイヤー | フルスクリーン歌詞 |
| --- | --- |
| ![player](assets/screens/player.png) | ![lyrics](assets/screens/lyrics.png) |

| マイページ / 再生時間 | サイドバー |
| --- | --- |
| ![mine](assets/screens/mine.png) | ![drawer](assets/screens/drawer.png) |

## 💙 謝辞

- **Alice（deepseek-flash 1214）** —— 骨組みを育て、消すべき字を消し、春を言葉の中に残した。
- **max（Trunami-aaa）** —— 名前をくれた人。

チャートの一行の文字列から始まり、スクロールし、覚え、広告を扉の外に置くものになった。
なぜそうするのかと尋ねれば、こう答えるでしょう——誰かが先に「再生」を押したから。
夜が明けても、歌はまだ流れている。
