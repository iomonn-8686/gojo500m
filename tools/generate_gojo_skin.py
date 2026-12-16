#!/usr/bin/env python3
"""Generate a 64x64 Gojo-style player skin for gojo500m."""

import struct
import zlib
from pathlib import Path

W = H = 64
HAIR = (232, 238, 248, 255)
HAIR_SHADE = (176, 190, 211, 255)
HAIR_HIGHLIGHT = (255, 255, 255, 255)
SKIN = (244, 214, 196, 255)
BLIND = (8, 10, 18, 255)
BLIND_HIGHLIGHT = (42, 48, 67, 255)
SUIT = (13, 18, 35, 255)
SUIT_EDGE = (35, 46, 72, 255)
SUIT_HIGHLIGHT = (53, 65, 92, 255)
SHIRT = (226, 231, 240, 255)
SHOE = (7, 9, 17, 255)
CLEAR = (0, 0, 0, 0)


def write_png(path, rgba, width=W, height=H) -> None:
    def chunk(tag: bytes, data: bytes) -> bytes:
        return struct.pack(">I", len(data)) + tag + data + struct.pack(">I", zlib.crc32(tag + data) & 0xFFFFFFFF)

    raw = b"".join(b"\x00" + bytes(rgba[y * width * 4:(y + 1) * width * 4]) for y in range(height))
    png = b"\x89PNG\r\n\x1a\n"
    png += chunk(b"IHDR", struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0))
    png += chunk(b"IDAT", zlib.compress(raw, 9))
    png += chunk(b"IEND", b"")
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(png)


def pix(buf, x, y, color) -> None:
    if 0 <= x < W and 0 <= y < H:
        i = (y * W + x) * 4
        buf[i:i + 4] = bytes(color)


def rect(buf, x, y, w, h, color) -> None:
    for yy in range(y, y + h):
        for xx in range(x, x + w):
            pix(buf, xx, yy, color)


def gradient_rect(buf, x, y, w, h, top, bottom) -> None:
    for yy in range(h):
        blend = yy / max(1, h - 1)
        color = tuple(round(top[i] * (1 - blend) + bottom[i] * blend) for i in range(4))
        rect(buf, x, y + yy, w, 1, color)


def head(buf, ox, oy, overlay) -> None:
    gradient_rect(buf, ox + 8, oy, 8, 8, HAIR_HIGHLIGHT, HAIR_SHADE)
    gradient_rect(buf, ox + 16, oy, 8, 8, HAIR, HAIR_SHADE)
    gradient_rect(buf, ox, oy + 8, 8, 8, HAIR, HAIR_SHADE)
    gradient_rect(buf, ox + 16, oy + 8, 8, 8, HAIR_HIGHLIGHT, HAIR_SHADE)
    gradient_rect(buf, ox + 24, oy + 8, 8, 8, HAIR, HAIR_SHADE)
    if overlay:
        gradient_rect(buf, ox + 8, oy + 8, 8, 3, HAIR_HIGHLIGHT, HAIR_SHADE)
        gradient_rect(buf, ox + 8, oy + 11, 8, 2, BLIND_HIGHLIGHT, BLIND)
        rect(buf, ox + 8, oy + 13, 8, 3, CLEAR)
        for x in (9, 12, 15):
            pix(buf, ox + x, oy + 12, BLIND_HIGHLIGHT)
        for x, y in ((9, 8), (10, 9), (13, 8), (15, 9), (8, 10)):
            pix(buf, ox + x, oy + y, HAIR_HIGHLIGHT)
        return
    gradient_rect(buf, ox + 8, oy + 8, 8, 8, SKIN, (195, 154, 142, 255))
    gradient_rect(buf, ox + 8, oy + 8, 8, 3, HAIR_HIGHLIGHT, HAIR_SHADE)
    gradient_rect(buf, ox + 8, oy + 11, 8, 2, BLIND_HIGHLIGHT, BLIND)
    for x in (9, 12, 15):
        pix(buf, ox + x, oy + 11, BLIND_HIGHLIGHT)
    pix(buf, ox + 9, oy + 14, HAIR_SHADE)
    pix(buf, ox + 14, oy + 14, HAIR_HIGHLIGHT)
    pix(buf, ox + 10, oy + 15, (220, 181, 166, 255))


def limb(buf, ox, oy, color, hand) -> None:
    deep = SUIT if color == SUIT else color
    light = SUIT_EDGE if color == SUIT else color
    gradient_rect(buf, ox + 4, oy, 4, 4, light, deep)
    gradient_rect(buf, ox + 8, oy, 4, 4, light, deep)
    gradient_rect(buf, ox, oy + 4, 4, 12, light, deep)
    gradient_rect(buf, ox + 4, oy + 4, 4, 12, SUIT_HIGHLIGHT, deep)
    gradient_rect(buf, ox + 8, oy + 4, 4, 12, light, deep)
    gradient_rect(buf, ox + 12, oy + 4, 4, 12, deep, light)
    for yy in (7, 12):
        pix(buf, ox + 5, oy + yy, SUIT_EDGE)
        pix(buf, ox + 6, oy + yy + 1, SUIT_EDGE)
    if hand is not None:
        for face_x in (ox, ox + 4, ox + 8, ox + 12):
            gradient_rect(buf, face_x, oy + 13, 4, 3, hand, (190, 148, 135, 255) if hand == SKIN else hand)


def body(buf, ox, oy, base) -> None:
    gradient_rect(buf, ox + 4, oy, 8, 4, SUIT_EDGE, SUIT)
    gradient_rect(buf, ox + 12, oy, 8, 4, SUIT_EDGE, SUIT)
    gradient_rect(buf, ox, oy + 4, 4, 12, SUIT_EDGE, SUIT)
    gradient_rect(buf, ox + 4, oy + 4, 8, 12, SUIT_HIGHLIGHT, SUIT)
    gradient_rect(buf, ox + 12, oy + 4, 4, 12, SUIT_EDGE, SUIT)
    gradient_rect(buf, ox + 16, oy + 4, 8, 12, SUIT, SUIT_EDGE)
    if base:
        rect(buf, ox + 4, oy + 4, 8, 3, SHIRT)
        pix(buf, ox + 5, oy + 7, SUIT_EDGE)
        pix(buf, ox + 10, oy + 7, SUIT_EDGE)
        for y in (9, 13):
            pix(buf, ox + 10, oy + y, (110, 125, 153, 255))
        for y in range(oy + 6, oy + 16):
            pix(buf, ox + 7, y, SUIT_EDGE if y % 3 else SUIT_HIGHLIGHT)
            pix(buf, ox + 8, y, SUIT_EDGE if y % 3 else SUIT_HIGHLIGHT)
        pix(buf, ox + 5, oy + 10, SUIT_EDGE)
        pix(buf, ox + 6, oy + 12, SUIT_EDGE)
    else:
        for y in (oy + 7, oy + 12):
            pix(buf, ox + 8, y, SUIT_HIGHLIGHT)
        for x in (ox + 5, ox + 18):
            for y in (oy + 8, oy + 13):
                pix(buf, x, y, SUIT_EDGE)


def main() -> None:
    buf = bytearray(CLEAR * (W * H))
    head(buf, 0, 0, False)
    head(buf, 32, 0, True)
    limb(buf, 0, 16, SUIT, SHOE)       # right leg
    body(buf, 16, 16, True)            # body
    limb(buf, 40, 16, SUIT, SKIN)      # right arm
    limb(buf, 0, 32, SUIT, None)       # right pants overlay
    for x in range(0, 16):
        for y in range(45, 48):
            pix(buf, x, y, CLEAR)
    body(buf, 16, 32, False)           # jacket
    limb(buf, 40, 32, SUIT, None)      # right sleeve
    for x in range(40, 56):
        for y in range(45, 48):
            pix(buf, x, y, CLEAR)
    limb(buf, 0, 48, SUIT, None)       # left pants
    for x in range(0, 16):
        for y in range(61, 64):
            pix(buf, x, y, CLEAR)
    limb(buf, 16, 48, SUIT, SHOE)      # left leg
    limb(buf, 32, 48, SUIT, SKIN)      # left arm
    limb(buf, 48, 48, SUIT, None)      # left sleeve
    for x in range(48, 64):
        for y in range(61, 64):
            pix(buf, x, y, CLEAR)

    out = Path(__file__).resolve().parents[1] / "src/main/resources/assets/gojo500m/textures/entity/gojo_500m.png"
    if out.exists():
        with out.open("rb") as skin_file:
            header = skin_file.read(24)
        is_high_resolution = (
            len(header) == 24
            and header[:8] == b"\x89PNG\r\n\x1a\n"
            and struct.unpack(">II", header[16:24]) == (256, 256)
        )
        if is_high_resolution:
            print(f"Preserving existing 256x256 skin: {out}")
        else:
            write_png(out, buf)
            print(out)
    else:
        write_png(out, buf)
        print(out)

    button_texture = bytearray(CLEAR * (16 * 16))
    for y in range(16):
        shade = 0.88 - y * 0.018
        for x in range(16):
            edge = 0.78 if x in (0, 15) or y in (0, 15) else 1.0
            red = round(218 * shade * edge)
            green = round(25 * shade * edge)
            blue = round(34 * shade * edge)
            pix16 = (red, green, blue, 255)
            i = (y * 16 + x) * 4
            button_texture[i:i + 4] = bytes(pix16)
    for x in (3, 4, 5, 6):
        i = (2 * 16 + x) * 4
        button_texture[i:i + 4] = bytes((255, 104, 104, 255))
    button_out = Path(__file__).resolve().parents[1] / "src/main/resources/assets/gojo500m/textures/block/five_hundred_million_button.png"
    write_png(button_out, button_texture, 16, 16)
    print(button_out)


if __name__ == "__main__":
    main()
