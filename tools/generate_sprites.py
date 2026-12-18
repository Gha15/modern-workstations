"""Generates the mod's original sprite art (run from the project root: python3 tools/generate_sprites.py).

Every pixel is computed here; no existing texture is read or copied.
"""
import os
from PIL import Image, ImageDraw

ROOT = "src/main/resources/assets"
SPR = os.path.join(ROOT, "minecraft/textures/gui/sprites/container")


def rgba(h, a=255):
    return ((h >> 16) & 255, (h >> 8) & 255, h & 255, a)


def mix(a, b, t):
    return tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(4))


def tile(w, h, fill_top, fill_bottom, border, highlight=None, glow=None):
    im = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    px = im.load()
    for y in range(h):
        c = mix(rgba(fill_top), rgba(fill_bottom), y / max(1, h - 1))
        for x in range(w):
            px[x, y] = c
    d = ImageDraw.Draw(im)
    d.rectangle([0, 0, w - 1, h - 1], outline=rgba(border))
    for (x, y) in [(0, 0), (w - 1, 0), (0, h - 1), (w - 1, h - 1)]:
        px[x, y] = (0, 0, 0, 0)
    if highlight is not None:
        d.line([1, 1, w - 2, 1], fill=rgba(highlight, 70))
    if glow is not None:
        d.rectangle([1, 1, w - 2, h - 2], outline=rgba(glow, 110))
    return im


def save(im, *path):
    p = os.path.join(*path)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    im.save(p)


def scroller(fill, grip):
    im = tile(12, 15, fill, fill - 0x101010, 0x0B0D11, highlight=0xFFFFFF)
    d = ImageDraw.Draw(im)
    for y in (5, 7, 9):
        d.line([3, y, 8, y], fill=rgba(grip))
    return im


# stonecutter: recipe buttons + scroller
acc = 0x8EC5E8
save(tile(16, 18, 0x2A303A, 0x20242C, 0x3A4250, highlight=0xFFFFFF), SPR, "stonecutter/recipe.png")
save(tile(16, 18, 0x34404F, 0x2A333F, acc, highlight=0xFFFFFF), SPR, "stonecutter/recipe_highlighted.png")
save(tile(16, 18, 0x2E4B60, 0x243B4C, acc, highlight=0xFFFFFF, glow=acc), SPR, "stonecutter/recipe_selected.png")
save(scroller(0xA9B4C4, 0x5A6372), SPR, "stonecutter/scroller.png")
save(scroller(0x4A5260, 0x3A414D), SPR, "stonecutter/scroller_disabled.png")

# loom: pattern buttons + scroller
acc = 0xF28FB1
save(tile(14, 14, 0x2A303A, 0x20242C, 0x3A4250, highlight=0xFFFFFF), SPR, "loom/pattern.png")
save(tile(14, 14, 0x3C3440, 0x302932, acc, highlight=0xFFFFFF), SPR, "loom/pattern_highlighted.png")
save(tile(14, 14, 0x5A2E44, 0x472436, acc, highlight=0xFFFFFF, glow=acc), SPR, "loom/pattern_selected.png")
save(scroller(0xA9B4C4, 0x5A6372), SPR, "loom/scroller.png")
save(scroller(0x4A5260, 0x3A414D), SPR, "loom/scroller_disabled.png")

# enchanting table option rows (vanilla draws dark text on normal/disabled rows, yellow on highlighted)
acc = 0xC77DFF
save(tile(108, 19, 0xD9D0EA, 0xC2B6DA, 0x7E6AA8, highlight=0xFFFFFF), SPR, "enchanting_table/enchantment_slot.png")
save(tile(108, 19, 0x52337F, 0x3E2563, acc, highlight=0xFFFFFF, glow=acc), SPR, "enchanting_table/enchantment_slot_highlighted.png")
save(tile(108, 19, 0x6E667C, 0x5F586C, 0x3E3848), SPR, "enchanting_table/enchantment_slot_disabled.png")

# anvil rename field (vanilla draws light text on it)
save(tile(110, 16, 0x101318, 0x161A21, 0x5A6C8E), SPR, "anvil/text_field.png")
save(tile(110, 16, 0x181B21, 0x1B1F26, 0x2A303A), SPR, "anvil/text_field_disabled.png")

# recipe book: tabs, recipe slots and the recipe popup
RB = os.path.join(ROOT, "minecraft/textures/gui/sprites/recipe_book")


def tab(selected):
    w, h = 35, 27
    im = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    px = im.load()
    right = w if selected else 31
    top, bottom = (0x2A303A, 0x252A33) if selected else (0x1E2229, 0x1A1E24)
    for y in range(h):
        c = mix(rgba(top), rgba(bottom), y / (h - 1))
        for x in range(right):
            px[x, y] = c
    d = ImageDraw.Draw(im)
    edge = rgba(0x0B0D11)
    d.line([2, 0, right - 1, 0], fill=edge)
    d.line([2, h - 1, right - 1, h - 1], fill=edge)
    d.line([0, 2, 0, h - 3], fill=edge)
    px[1, 1] = edge
    px[1, h - 2] = edge
    px[0, 0] = px[1, 0] = px[0, 1] = (0, 0, 0, 0)
    px[0, h - 1] = px[1, h - 1] = px[0, h - 2] = (0, 0, 0, 0)
    if not selected:
        d.line([right - 1, 1, right - 1, h - 2], fill=edge)
    d.line([2, 1, right - 2, 1], fill=rgba(0xFFFFFF, 28))
    if selected:
        d.line([1, 3, 1, h - 4], fill=rgba(0x5CC8FF, 200))
    return im


save(tab(False), RB, "tab.png")
save(tab(True), RB, "tab_selected.png")


def recipe_slot(fill, border, many):
    im = tile(25, 25, fill, fill - 0x060606, border, highlight=0xFFFFFF)
    if many:
        d = ImageDraw.Draw(im)
        d.line([3, 22, 21, 22], fill=rgba(border, 150))
        d.line([21, 3, 21, 22], fill=rgba(border, 150))
    return im


save(recipe_slot(0x262B34, 0x4A5466, False), RB, "slot_craftable.png")
save(recipe_slot(0x262B34, 0x4A5466, True), RB, "slot_many_craftable.png")
save(recipe_slot(0x3A1E24, 0x9A3D45, False), RB, "slot_uncraftable.png")
save(recipe_slot(0x3A1E24, 0x9A3D45, True), RB, "slot_many_uncraftable.png")

overlay = tile(32, 32, 0x232831, 0x1C2027, 0x0B0D11, highlight=0xFFFFFF)
save(overlay, RB, "overlay_recipe.png")
with open(os.path.join(RB, "overlay_recipe.png.mcmeta"), "w") as f:
    f.write('{"gui": {"scaling": {"type": "nine_slice", "width": 32, "height": 32, "border": 4}}}\n')

# mod icon: dark rounded tile, 3x3 grid, arrow, accent rim
S = 128
icon = Image.new("RGBA", (S, S), (0, 0, 0, 0))
d = ImageDraw.Draw(icon)
d.rounded_rectangle([4, 4, S - 5, S - 5], radius=22, fill=rgba(0x232832), outline=rgba(0x4FD1C5), width=4)
for gy in range(3):
    for gx in range(3):
        x0, y0 = 20 + gx * 20, 34 + gy * 20
        d.rounded_rectangle([x0, y0, x0 + 17, y0 + 17], radius=3, fill=rgba(0x12151B), outline=rgba(0x3A4250))
d.polygon([(84, 56), (98, 56), (98, 48), (112, 64), (98, 80), (98, 72), (84, 72)], fill=rgba(0x4FD1C5))
d.rounded_rectangle([10, 10, S - 11, 16], radius=3, fill=rgba(0x4FD1C5, 90))
save(icon, ROOT, "modern_workstations/icon.png")
print("sprites written")
