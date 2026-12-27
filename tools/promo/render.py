#!/usr/bin/env python3
"""Renders the README's promo images in the suite's README style: three phones standing upright
side by side, the middle one raised, on the banner ground of banner.py. Each image has its own tone
and its own shapes, placed at random but the same every run for the same output name.

The screenshots in docs/assets/shots are the app's own screens on made-up chats, rendered by
ReadmeScreenshots (the Screenshots workflow publishes them as readme_*.png), so no real
conversation is ever shown. Robolectric draws no status bar, so render.py draws one over a strip
that carries each screen's top row upwards. Run from the repository root (needs Pillow):

    python3 tools/promo/render.py
"""
import random
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter, ImageFont

import banner

SHOTS = Path("docs/assets/shots")
OUT = Path("docs/assets/mockups")
PHONE_H, GAP = 780, 70
STATUS_BAR = 0.04  # of the screen's height, the room a phone's status bar takes
TOPS = (170, 110, 170)


def rounded(image, radius):
    mask = Image.new("L", image.size, 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, image.width - 1, image.height - 1), radius, fill=255)
    image = image.convert("RGBA")
    image.putalpha(mask)
    return image


def with_status_bar(shot):
    """The screen under a status bar like Android's: the screen's own top row carried up, so its glow
    runs on unbroken, with the time on the left, the camera hole in the middle and the wifi and
    battery on the right, in white."""
    bar = round(shot.height * STATUS_BAR)
    screen = Image.new("RGB", (shot.width, shot.height + bar))
    screen.paste(shot.crop((0, 0, shot.width, 1)).resize((shot.width, bar)), (0, 0))
    screen.paste(shot, (0, bar))
    draw = ImageDraw.Draw(screen)
    ink, mid, unit = (236, 236, 240), bar * 0.55, bar / 10
    font = ImageFont.truetype(banner.FONT, round(bar * 0.36))
    font.set_variation_by_axes([500, 100])
    draw.text((shot.width * 0.075, mid), "12:00", font=font, fill=ink, anchor="lm")
    hole = bar * 0.17
    draw.ellipse((shot.width / 2 - hole, mid - hole, shot.width / 2 + hole, mid + hole), fill=(6, 6, 8))
    # Battery: a rounded body, nearly full, with its cap.
    right = shot.width * 0.925
    body = (right - 5.4 * unit, mid - 1.25 * unit, right - 0.5 * unit, mid + 1.25 * unit)
    draw.rounded_rectangle(body, unit * 0.7, outline=ink, width=max(2, round(unit * 0.28)))
    draw.rounded_rectangle((body[0] + 0.5 * unit, body[1] + 0.5 * unit, body[2] - 1.2 * unit, body[3] - 0.5 * unit),
                           unit * 0.3, fill=ink)
    draw.rectangle((right - 0.4 * unit, mid - 0.55 * unit, right, mid + 0.55 * unit), fill=ink)
    # Wifi: a full fan, its point at the bottom.
    cx, base = right - 8 * unit, mid + 1.3 * unit
    draw.pieslice((cx - 2.6 * unit, base - 2.6 * unit, cx + 2.6 * unit, base + 2.6 * unit), 225, 315, fill=ink)
    return screen


def phone(shot):
    """The screenshot in a thin dark body with a faint light hairline, as a phone seen from the front."""
    screen = with_status_bar(Image.open(SHOTS / shot).convert("RGB"))
    screen = screen.resize((round(PHONE_H * screen.width / screen.height), PHONE_H), Image.LANCZOS)
    bezel, radius = 10, int(PHONE_H * 0.055)
    body = Image.new("RGBA", (screen.width + 2 * bezel, PHONE_H + 2 * bezel), (0, 0, 0, 0))
    draw = ImageDraw.Draw(body)
    draw.rounded_rectangle((0, 0, body.width - 1, body.height - 1), radius + bezel, fill=(18, 18, 22, 255))
    draw.rounded_rectangle((1, 1, body.width - 2, body.height - 2), radius + bezel - 1,
                           outline=(255, 255, 255, 90), width=2)
    body.alpha_composite(rounded(screen, radius), (bezel, bezel))
    return body


def place(canvas, body, x, y, tone):
    """Sets a phone down at (x, y) with a deep, soft shadow under it, blurred at quarter size."""
    pad = 84
    alpha = body.getchannel("A").point(lambda v: int(v * 0.4))
    spread = Image.new("L", (body.width + 2 * pad, body.height + 2 * pad), 0)
    spread.paste(alpha, (pad, pad))
    spread = spread.resize((spread.width // 4, spread.height // 4)).filter(ImageFilter.GaussianBlur(9))
    spread = spread.resize((body.width + 2 * pad, body.height + 2 * pad))
    dark = Image.new("RGBA", spread.size, tuple(c // 7 for c in tone["base"]) + (255,))
    dark.putalpha(spread)
    canvas.alpha_composite(dark, (x - pad, y - pad + 26))
    canvas.alpha_composite(body, (x, y))


def trio(tone_name, shots, name):
    tone = banner.TONES[tone_name]
    rng = random.Random(name)
    bodies = [phone(shot) for shot in shots]
    x = (banner.W - sum(b.width for b in bodies) - 2 * GAP) // 2
    spots = []
    for body, top in zip(bodies, TOPS):
        spots.append((x, top))
        x += body.width + GAP
    rects = [(x, y, x + b.width, y + b.height) for (x, y), b in zip(spots, bodies)]
    solid, clear = banner.layout(rng, rects)

    canvas = banner.ground(tone)
    banner.arcs(canvas, tone)
    banner.ribbon(canvas, tone, "Phalanx")
    for box in solid:
        banner.shape(canvas, tone, box, rng)
    canvas = banner.grain(canvas)
    for body, (x, y) in zip(bodies, spots):
        place(canvas, body, x, y, tone)
    for box in clear:
        banner.glass(canvas, tone, box, rng)
    canvas.convert("RGB").save(OUT / name, quality=90, optimize=True, progressive=True)
    print(OUT / name)


def render():
    OUT.mkdir(parents=True, exist_ok=True)
    # Messaging: a group chat, the chat list and a message's long-press menu.
    trio("gold", ("chat.jpg", "chats.jpg", "message-menu.jpg"), "conversations.jpg")
    # Privacy: the app lock, settings and the catch-up written on the phone.
    trio("violet", ("lock.jpg", "settings.jpg", "catch-up.jpg"), "private-by-design.jpg")


if __name__ == "__main__":
    render()
