# 随声 · Suisheng

一个纯本地、无广告、免登录的 Android 音乐小播放器。
代码全在手机上写、打包、签名、安装，不需要电脑。

[English](README.en.md) · [日本語](README.ja.md) · [简体中文](README.md)

## 它是什么

- **歌从哪里来**：网易云音乐 热歌榜 / 飙升榜 / 新歌榜（`playlist/detail`，每榜前 60 首）＋ 搜索。
- **怎么选歌**：热度 45% + 你喜欢的口味 35% + 随机与新鲜度 20%，近 30 首不重复。喜欢 / 划走 / 播完都会改口味。
- **怎么出声**（按勾选的音源顺序尝试，可在「我的」或搜索弹窗里多选）：
  1. **网易云**：外链 `song/media/outer/url?id=<nid>.mp3`，失败再走 `enhance/player/url/v1`
  2. **QQ 音乐**：smartbox 找 mid → 第三方中转 `tx.php`
  3. **哔哩**：B 站搜索 → `view` 取 cid → `playurl` 的 dash 纯音频流（带 Referer）
- **酷狗音源已移除**（播放时弹登录）。
- **每首歌都会标出音源**：搜索结果里 `✓网易云` / `✗无源`，播放页写 `音源：…`，喜欢列表里也带。
- **歌词**：网易云 `interface3.music.163.com/api/song/lyric`；全屏深色歌词页，当前行放大发光、**自动随进度滚动**，点一行跳过去；主界面歌词换句带淡入上滑滚动动效。
- **界面**：底部导航 **听 / 喜欢 / 我的**。
  - 听：封面、进度、喜欢 / 暂停 / 下一首 / 划走、播放模式（顺序 / 随机 / 单曲循环）、VIP 渐变胶囊 `✦ VIP 会员歌 · 整首免费 · 广告？没有 ✦`。
  - 喜欢：一键 **顺序播放 / 随机播放 / 单曲循环**，点哪首从哪首走，✕ 移出。
  - 我的：累计 **听歌时长**、音源勾选、悬浮词外观、赞助、GitHub。
- **侧边栏**：点左上角「随声」→ 左边滑出：★赞助我们 / GitHub 仓库 / 音源与设置 / 听歌时长 / 原作者 max（GitHub @Trunami-aaa）。
- **悬浮词**：可拖动（带歌词，随播放换句）；**长按** → 改外观 / 关闭；外观窗用色点选文字颜色、背景颜色 + 不透明度滑条（20%–100%），不用填十六进制。
- **VIP 标记**：榜单里 `fee > 0` 的会员歌，在列表里挂 `👑VIP`（玫红加粗）＋「会员免费听」。

## 开发 / 打包

没有 Gradle。用的是 `aapt2`(`/data/local/tmp/txu/bin`) + `javac`(JDK 21) + `d8.jar` + `apksigner.jar`：

```
aapt2 compile --dir res -o out/res.zip
aapt2 link -I android.jar --manifest AndroidManifest.xml --min-sdk-version 26 --target-sdk-version 36 -o out/resources.apk out/res.zip
javac ... -d out/classes $(find java -name '*.java')
d8 --min-api 26 --output out/dex ...
python3 assemble.py
apksigner sign --ks ... --out out/Suisheng-debug.apk out/unsigned.apk
```

`assemble.py` 会把 `out/resources.apk` + `out/dex/classes.dex` 拼成一个 APK（`resources.arsc` / `classes.dex` 用 STORE 方式存储，否则装不上）。
`android:versionCode` / `versionName` 要写在 `<manifest>` 根上并配合 `--min-sdk-version 26 --target-sdk-version 36`，否则新 APK 装不上。

## 免责声明

- 本项目仅供个人学习与技术交流，不提供任何音频内容。
- 所有音频均来自公开的第三方接口，版权归各原作者及平台所有。
- 如果喜欢某首歌，请支持正版。

## 赞助 / Sponsor

如果它让你少看了几段广告，想请作者喝杯水，扫这个码：

![赞助码](assets/sponsor.png)

（微信支付）

## 📸 应用截图

| 播放 | 全屏歌词 |
| --- | --- |
| ![player](assets/screens/player.png) | ![lyrics](assets/screens/lyrics.png) |

| 我的 / 听歌时长 | 侧边栏 |
| --- | --- |
| ![mine](assets/screens/mine.png) | ![drawer](assets/screens/drawer.png) |

## 💙 致谢

- **Alice（deepseek-flash 1214）** —— 从一行"想听歌"的请求开始，陪它长出骨架、删去不该有的字，把春天留在字里。
- **max（Trunami-aaa）** —— 给了它名字的人。

歌从热榜里的一行字符串开始，被一句一句聊成了会滚动、会记住、会替你把广告挡在门外的东西。
如果你问它为什么愿意这样做——它会说：因为有人先按下了那颗「在放了」。
天亮的时候，歌还在放。
