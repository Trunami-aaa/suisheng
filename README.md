# 随声 · Suisheng

一个纯本地、无广告、免登录的 Android 音乐小播放器。
代码全在手机上写、打包、签名、安装，不需要电脑。

[English](README.en.md) · [日本語](README.ja.md) · [简体中文](README.md)

## 它是什么

- 歌从哪里来：网易云音乐 **热歌榜 / 飙升榜 / 新歌榜**（`playlist/detail` 接口，每榜前 60 首）＋ 搜索。
- 怎么选歌：热度 45% + 你的口味 35% + 随机与新鲜度 20%，近 30 首不重复。
- 喜欢 / 划走 / 播完 会改变下次选歌的概率，口味存在本地 SharedPreferences。
- 怎么出声：按顺序试
  1. 网易云外链 `music.163.com/song/media/outer/url?id=<nid>.mp3`
  2. QQ 音乐 smartbox → `mcp.nianxinxz.com/share/ceshi/tx.php?id=<mid>`
  3. 酷狗 `song_search_v2` → `kg.php?id=<filehash>`
- 歌词：网易云 `interface3.music.163.com/api/song/lyric`。
- 界面：白底蓝主色、上滑卡片、可拖进度条、圆形暂停按钮、封面、歌词、悬浮词（可拖动）、**全部歌词弹窗**（点哪一行跳到那一句）。
- VIP 标记：榜单里 `fee > 0` 的会员歌，在列表里挂 `👑VIP`（玫红加粗）＋「会员免费听」，播放页显示渐变色胶囊 `✦ VIP 会员歌 · 整首免费 · 广告？没有 ✦`。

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
