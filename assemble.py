#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""把 aapt2 产出的 resources.apk 与 d8 产出的 classes.dex 合成一个未签名 APK。
resources.arsc 与 classes.dex 一律 store（不压缩），让签名器去对齐。"""
import os
import sys
import zipfile

BASE = os.path.dirname(os.path.abspath(__file__))


def main():
    res_apk = os.path.join(BASE, "out", "resources.apk")
    dex = os.path.join(BASE, "out", "dex", "classes.dex")
    out = os.path.join(BASE, "out", "unsigned.apk")

    if not os.path.exists(res_apk):
        print("缺少 resources.apk")
        return 2
    if not os.path.exists(dex):
        print("缺少 classes.dex")
        return 2

    with zipfile.ZipFile(res_apk) as zin:
        names = zin.namelist()
        with zipfile.ZipFile(out, "w") as zout:
            for info in zin.infolist():
                data = zin.read(info.filename)
                store = info.filename == "resources.arsc"
                zi = zipfile.ZipInfo(info.filename, date_time=(2024, 1, 1, 0, 0, 0))
                zi.compress_type = zipfile.ZIP_STORED if store else zipfile.ZIP_DEFLATED
                zi.external_attr = 0o644 << 16
                zout.writestr(zi, data)
            zi = zipfile.ZipInfo("classes.dex", date_time=(2024, 1, 1, 0, 0, 0))
            zi.compress_type = zipfile.ZIP_STORED
            zi.external_attr = 0o644 << 16
            zout.writestr(zi, open(dex, "rb").read())

    size = os.path.getsize(out)
    print("ok  unsigned.apk  %.1f KB  entries=%d" % (size / 1024.0, len(names) + 1))
    return 0


if __name__ == "__main__":
    sys.exit(main())