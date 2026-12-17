"""The ground of the README's promo images, in the suite's README style: a deep tone with film
grain, faint concentric arcs rising from below, the name as a ribbon along the top and bottom
edges, and Oikos scalloped shapes, solid ones behind the phones and frosted-glass ones beside them,
never over a screen. Needs Pillow.
"""
import math

from PIL import Image, ImageChops, ImageDraw, ImageFilter, ImageFont

W, H = 1600, 1000
FONT = "app/src/main/res/font/google_sans_flex.ttf"

# base: the ground; glow: a soft light in its upper right; light: arcs, ribbon and shapes.
TONES = {
    "gold": dict(base=(110, 72, 12), glow=(158, 110, 28), light=(242, 198, 110)),
    "violet": dict(base=(60, 36, 118), glow=(94, 64, 168), light=(192, 164, 255)),
}


def ground(tone):
    canvas = Image.new("RGBA", (W, H), tone["base"] + (255,))
    glow = Image.new("RGBA", (W // 4, H // 4), (0, 0, 0, 0))
    box = (W // 4 * 0.45, -H // 4 * 0.5, W // 4 * 1.3, H // 4 * 0.75)
    ImageDraw.Draw(glow).ellipse(box, fill=tone["glow"] + (200,))
    canvas.alpha_composite(glow.filter(ImageFilter.GaussianBlur(40)).resize((W, H), Image.BICUBIC))
    return canvas


def arcs(canvas, tone):
    """Rings every 72 px around a point below the bottom edge, spreading upwards."""
    layer = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    draw = ImageDraw.Draw(layer)
    cx, cy = W * 0.5, H * 1.3
    for r in range(380, 2000, 72):
        draw.ellipse((cx - r, cy - r, cx + r, cy + r), outline=tone["light"] + (60,), width=3)
    canvas.alpha_composite(layer.filter(ImageFilter.GaussianBlur(1.0)))


def ribbon(canvas, tone, word):
    """The name in spaced capitals along the top and bottom edges, the bottom row offset."""
    layer = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    draw = ImageDraw.Draw(layer)
    font = ImageFont.truetype(FONT, 19)
    font.set_variation_by_axes([650, 65])
    text = f"{word.upper()}   •   " * 40
    for y, x in ((20, -60), (H - 42, -160)):
        for char in text:
            draw.text((x, y), char, font=font, fill=tone["light"] + (88,))
            x += font.getlength(char) + 3
            if x > W:
                break
    canvas.alpha_composite(layer)


def scallop(size, lobes, depth, turn):
    """An Oikos scalloped shape as a mask: a circle whose edge swells into `lobes` soft bumps."""
    big = size * 4
    mask = Image.new("L", (big, big), 0)
    points = []
    for i in range(720):
        t = 2 * math.pi * i / 720
        r = big / 2 * (1 - depth) * (1 + depth * math.cos(lobes * (t + turn)))
        points.append((big / 2 + r * math.cos(t), big / 2 + r * math.sin(t)))
    ImageDraw.Draw(mask).polygon(points, fill=255)
    return mask.resize((size, size), Image.LANCZOS)


def shape(canvas, tone, box, rng):
    """A solid shape in the light tone, set behind the phones. It may run off the canvas."""
    x, y, size = box
    mask = scallop(size, rng.choice((6, 8, 9, 10)), rng.uniform(0.07, 0.12), rng.random())
    full = Image.new("L", (W, H), 0)
    full.paste(mask.point(lambda v: v * 150 // 255).filter(ImageFilter.GaussianBlur(2)), (x, y))
    layer = Image.new("RGBA", (W, H), tone["light"] + (0,))
    layer.putalpha(full)
    canvas.alpha_composite(layer)


def glass(canvas, tone, box, rng):
    """A frosted-glass shape over the ground: blurred, tinted, with a faint bright rim."""
    x, y, size = box
    mask = Image.new("L", (W, H), 0)
    mask.paste(scallop(size, rng.choice((9, 12)), rng.uniform(0.05, 0.08), rng.random()), (x, y))
    frosted = canvas.resize((W // 2, H // 2)).filter(ImageFilter.GaussianBlur(8)).resize((W, H))
    frosted.alpha_composite(Image.new("RGBA", (W, H), tone["light"] + (90,)))
    frosted.putalpha(mask.filter(ImageFilter.GaussianBlur(1.2)))
    canvas.alpha_composite(frosted)
    edge = ImageChops.subtract(mask, mask.filter(ImageFilter.MinFilter(5)))
    rim = Image.new("RGBA", (W, H), (255, 255, 255, 0))
    rim.putalpha(edge.point(lambda v: v * 70 // 255))
    canvas.alpha_composite(rim)


def overlaps(box, rects, margin):
    x, y, size = box
    return any(x < r[2] + margin and x + size > r[0] - margin and y < r[3] + margin and y + size > r[1] - margin
               for r in rects)


def free(box, rects):
    """How much of a shape's square is on the canvas and not behind a phone, from 0 to 1."""
    x, y, size = box
    points = [(x + size * (i + 0.5) / 12, y + size * (j + 0.5) / 12) for i in range(12) for j in range(12)]
    seen = [(px, py) for px, py in points if 0 <= px < W and 0 <= py < H
            and not any(r[0] <= px < r[2] and r[1] <= py < r[3] for r in rects)]
    return len(seen) / len(points)


def square(box):
    return box[0], box[1], box[0] + box[2], box[1] + box[2]


def random_box(rng, low, high):
    size = rng.randint(low, high)
    return rng.randint(-size // 3, W - size * 2 // 3), rng.randint(-size // 3, H - size * 2 // 3), size


def layout(rng, phones):
    """Two solid shapes, one on each half, and two glass shapes clear of every phone.

    A solid shape may hide partly behind a phone but stays mostly in view; a glass one sits only on
    the ground, so it never covers a screen, and tries to overlap a solid one, where the frost shows.
    """
    solid = []
    for half in (0, 1):
        for _ in range(4000):
            box = random_box(rng, 200, 320)
            if (box[0] + box[2] / 2 < W / 2) == (half == 0) and free(box, phones) >= 0.5:
                solid.append(box)
                break
    clear = []
    for attempt in range(6000):
        if len(clear) == 2:
            break
        box = random_box(rng, 120, 190)
        if overlaps(box, phones, 16) or free(box, []) < 0.55 or overlaps(box, [square(c) for c in clear], 40):
            continue
        if attempt < 3000 and not overlaps(box, [square(b) for b in solid], -40):
            continue
        clear.append(box)
    return solid, clear


def grain(canvas, sigma=11):
    """Film grain: grey noise added around zero to every channel."""
    noise = Image.effect_noise((W, H), sigma)
    grey = Image.merge("RGB", (noise, noise, noise))
    return ImageChops.add(canvas.convert("RGB"), grey, 1.0, -128).convert("RGBA")
