#!/usr/bin/env python3
"""Patch BASE_URL string inside an APK's classes.dex without rebuilding."""

from __future__ import annotations

import shutil
import struct
import sys
import zipfile
from pathlib import Path

OLD_URL = b"http://10.0.2.2:8000/"
NEW_URL = b"http://192.168.0.15:8000/"


def uleb128_encode(value: int) -> bytes:
    out = bytearray()
    while True:
        byte = value & 0x7F
        value >>= 7
        if value:
            byte |= 0x80
        out.append(byte)
        if not value:
            break
    return bytes(out)


def patch_dex(data: bytearray) -> bytearray:
    if len(OLD_URL) != 21 or len(NEW_URL) != 25:
        raise ValueError("Unexpected URL lengths for this patch script")

    needle = uleb128_encode(len(OLD_URL)) + OLD_URL + b"\x00"
    start = data.find(needle)
    if start < 0:
        raise RuntimeError("Old BASE_URL string not found in classes.dex")

    replacement = uleb128_encode(len(NEW_URL)) + NEW_URL + b"\x00"
    delta = len(replacement) - len(needle)
    end = start + len(needle)

    patched = bytearray(data[:start] + replacement + data[end:])
    if delta == 0:
        return patched

    change_point = start

    def fix_offset(offset: int) -> int:
        return offset + delta if offset >= change_point else offset

    # Header fields that store offsets/sizes.
    patched[0x20:0x24] = struct.pack("<I", struct.unpack("<I", patched[0x20:0x24])[0] + delta)
    patched[0x24:0x28] = struct.pack("<I", struct.unpack("<I", patched[0x24:0x28])[0] + delta)

    offset_fields = [
        0x3C,  # string_ids_off
        0x44,  # type_ids_off
        0x4C,  # proto_ids_off
        0x54,  # field_ids_off
        0x5C,  # method_ids_off
        0x64,  # class_defs_off
        0x6C,  # data_off
    ]
    for pos in offset_fields:
        value = struct.unpack("<I", patched[pos : pos + 4])[0]
        patched[pos : pos + 4] = struct.pack("<I", fix_offset(value))

    string_ids_size = struct.unpack("<I", patched[0x38:0x3C])[0]
    string_ids_off = struct.unpack("<I", patched[0x3C:0x40])[0]
    for i in range(string_ids_size):
        pos = string_ids_off + i * 4
        string_data_off = struct.unpack("<I", patched[pos : pos + 4])[0]
        patched[pos : pos + 4] = struct.pack("<I", fix_offset(string_data_off))

    return patched


def patch_apk(src_apk: Path, dst_apk: Path) -> None:
    with zipfile.ZipFile(src_apk, "r") as zin:
        dex = bytearray(zin.read("classes.dex"))
        patched_dex = patch_dex(dex)

        with zipfile.ZipFile(dst_apk, "w") as zout:
            for item in zin.infolist():
                data = patched_dex if item.filename == "classes.dex" else zin.read(item.filename)
                zout.writestr(item, data)


def main() -> int:
    if len(sys.argv) != 3:
        print(f"Usage: {sys.argv[0]} <input.apk> <output.apk>")
        return 1

    src = Path(sys.argv[1])
    dst = Path(sys.argv[2])
    patch_apk(src, dst)
    print(f"Patched BASE_URL in {dst}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
