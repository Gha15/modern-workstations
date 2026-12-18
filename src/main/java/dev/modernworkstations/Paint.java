package dev.modernworkstations;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Small set of procedural drawing primitives. Everything the mod shows is drawn from
 * these fills at runtime; no texture from vanilla or any other mod is used.
 */
public final class Paint {
	private Paint() {
	}

	// ---- colour helpers -------------------------------------------------------------

	public static int argb(int alpha, int rgb) {
		return (Math.clamp(alpha, 0, 255) << 24) | (rgb & 0xFFFFFF);
	}

	public static int withAlpha(int rgb, float alpha) {
		return argb(Math.round(alpha * 255.0F), rgb);
	}

	/** Linear blend of two RGB colours (alpha of the result is opaque). */
	public static int mix(int a, int b, float t) {
		t = Math.clamp(t, 0.0F, 1.0F);
		int r = Math.round(((a >> 16) & 0xFF) + (((b >> 16) & 0xFF) - ((a >> 16) & 0xFF)) * t);
		int g = Math.round(((a >> 8) & 0xFF) + (((b >> 8) & 0xFF) - ((a >> 8) & 0xFF)) * t);
		int bl = Math.round((a & 0xFF) + ((b & 0xFF) - (a & 0xFF)) * t);
		return 0xFF000000 | (r << 16) | (g << 8) | bl;
	}

	public static int lighten(int rgb, float t) {
		return mix(rgb, 0xFFFFFF, t);
	}

	public static int darken(int rgb, float t) {
		return mix(rgb, 0x000000, t);
	}

	// ---- shapes ---------------------------------------------------------------------

	public static void rect(GuiGraphicsExtractor g, int x, int y, int w, int h, int argb) {
		if (w > 0 && h > 0) {
			g.fill(x, y, x + w, y + h, argb);
		}
	}

	/** Rectangle with its four corner pixels cut, which reads as a softly rounded box. */
	public static void roundRect(GuiGraphicsExtractor g, int x, int y, int w, int h, int argb) {
		if (w < 3 || h < 3) {
			rect(g, x, y, w, h, argb);
			return;
		}
		g.fill(x + 1, y, x + w - 1, y + 1, argb);
		g.fill(x, y + 1, x + w, y + h - 1, argb);
		g.fill(x + 1, y + h - 1, x + w - 1, y + h, argb);
	}

	/** Rounded box with a radius of two pixels. */
	public static void roundRect2(GuiGraphicsExtractor g, int x, int y, int w, int h, int argb) {
		if (w < 5 || h < 5) {
			roundRect(g, x, y, w, h, argb);
			return;
		}
		g.fill(x + 2, y, x + w - 2, y + 1, argb);
		g.fill(x + 1, y + 1, x + w - 1, y + 2, argb);
		g.fill(x, y + 2, x + w, y + h - 2, argb);
		g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, argb);
		g.fill(x + 2, y + h - 1, x + w - 2, y + h, argb);
	}

	public static void outline(GuiGraphicsExtractor g, int x, int y, int w, int h, int argb) {
		g.fill(x, y, x + w, y + 1, argb);
		g.fill(x, y + h - 1, x + w, y + h, argb);
		g.fill(x, y + 1, x + 1, y + h - 1, argb);
		g.fill(x + w - 1, y + 1, x + w, y + h - 1, argb);
	}

	/** Outline with cut corners, matching {@link #roundRect}. */
	public static void roundOutline(GuiGraphicsExtractor g, int x, int y, int w, int h, int argb) {
		g.fill(x + 1, y, x + w - 1, y + 1, argb);
		g.fill(x + 1, y + h - 1, x + w - 1, y + h, argb);
		g.fill(x, y + 1, x + 1, y + h - 1, argb);
		g.fill(x + w - 1, y + 1, x + w, y + h - 1, argb);
	}

	/** Horizontal gradient made of 1px columns (the built-in gradient is vertical). */
	public static void hGradient(GuiGraphicsExtractor g, int x, int y, int w, int h, int argbLeft, int argbRight) {
		for (int i = 0; i < w; i++) {
			float t = w <= 1 ? 0.0F : (float) i / (w - 1);
			g.fill(x + i, y, x + i + 1, y + h, lerpArgb(argbLeft, argbRight, t));
		}
	}

	public static int lerpArgb(int a, int b, float t) {
		int aa = (a >>> 24) & 0xFF;
		int ba = (b >>> 24) & 0xFF;
		int alpha = Math.round(aa + (ba - aa) * t);
		return (alpha << 24) | (mix(a, b, t) & 0xFFFFFF);
	}

	/**
	 * A right-pointing arrow inside a box of w x h (designed for 22 x 15). Only columns left of
	 * {@code clipX} are drawn, which is how progress fills are made.
	 */
	public static void arrow(GuiGraphicsExtractor g, int x, int y, int w, int h, int argb, float clipX) {
		arrow(g, x, y, w, h, argb, Float.NEGATIVE_INFINITY, clipX);
	}

	/** Like {@link #arrow(GuiGraphicsExtractor, int, int, int, int, int, float)} but only columns in [fromX, clipX). */
	public static void arrow(GuiGraphicsExtractor g, int x, int y, int w, int h, int argb, float fromX, float clipX) {
		int cy = y + h / 2;
		int headLen = Math.max(4, h / 2 + 1);
		int shaftEnd = x + w - headLen;
		int shaftHalf = Math.max(1, h / 6);
		int headHalf = h / 2;
		for (int cx = x; cx < x + w; cx++) {
			if (cx >= clipX) {
				break;
			}
			if (cx < fromX) {
				continue;
			}
			int half;
			if (cx < shaftEnd) {
				half = shaftHalf;
			} else {
				float t = (float) (cx - shaftEnd) / headLen;
				half = Math.round(headHalf * (1.0F - t));
			}
			g.fill(cx, cy - half, cx + 1, cy + half + 1, argb);
		}
	}

	/** A downward arrow inside a box of w x h (designed for 9 x 28); rows above clipY are drawn. */
	public static void downArrow(GuiGraphicsExtractor g, int x, int y, int w, int h, int argb, float clipY) {
		downArrow(g, x, y, w, h, argb, Float.NEGATIVE_INFINITY, clipY);
	}

	/** Downward arrow restricted to rows in [fromY, clipY). */
	public static void downArrow(GuiGraphicsExtractor g, int x, int y, int w, int h, int argb, float fromY, float clipY) {
		int cx = x + w / 2;
		int headLen = Math.max(4, w / 2 + 2);
		int shaftEnd = y + h - headLen;
		int shaftHalf = 1;
		int headHalf = w / 2;
		for (int ry = y; ry < y + h; ry++) {
			if (ry >= clipY) {
				break;
			}
			if (ry < fromY) {
				continue;
			}
			int half;
			if (ry < shaftEnd) {
				half = shaftHalf;
			} else {
				float t = (float) (ry - shaftEnd) / headLen;
				half = Math.round(headHalf * (1.0F - t));
			}
			g.fill(cx - half, ry, cx + half + 1, ry + 1, argb);
		}
	}

	public static void plus(GuiGraphicsExtractor g, int x, int y, int size, int argb) {
		int mid = x + size / 2;
		int midY = y + size / 2;
		g.fill(x, midY - 1, x + size, midY + 2, argb);
		g.fill(mid - 1, y, mid + 2, midY - 1, argb);
		g.fill(mid - 1, midY + 2, mid + 2, y + size, argb);
	}

	/** Half-width of the flame glyph for row r of 14 (pointed top, rounded bottom). */
	public static float flameHalfWidth(int row, int rows) {
		float t = (row + 0.5F) / rows;
		float hw;
		if (t < 0.7F) {
			hw = 6.2F * (float) Math.pow(t / 0.7F, 0.8);
		} else {
			float u = (t - 0.7F) / 0.32F;
			hw = 6.2F * (float) Math.sqrt(Math.max(0.0F, 1.0F - u * u * 0.85F));
		}
		return hw;
	}

	/**
	 * Flame glyph in a 14 x 14 box. {@code fill} is how much of it, from the bottom, burns
	 * (0..1); the rest is drawn as a dim silhouette. {@code time} drives a gentle flicker.
	 */
	public static void flame(GuiGraphicsExtractor g, int x, int y, float fill, int hot, int cold, int dim, double time) {
		int rows = 14;
		float cx = x + 7.0F;
		float burnTop = rows - fill * rows;
		for (int r = 0; r < rows; r++) {
			float hw = flameHalfWidth(r, rows);
			if (hw < 0.5F) {
				continue;
			}
			boolean lit = r + 1 > burnTop;
			float sway = lit ? (float) (Math.sin(time * 9.0 + r * 0.7) * 0.6 * (1.0 - r / (double) rows)) : 0.0F;
			int x0 = Math.round(cx - hw + sway);
			int x1 = Math.round(cx + hw + sway);
			if (!lit) {
				g.fill(x0, y + r, x1, y + r + 1, dim);
				continue;
			}
			float t = (float) r / (rows - 1);
			g.fill(x0, y + r, x1, y + r + 1, lerpArgb(hot, cold, 1.0F - t));
			float core = hw * 0.45F;
			if (core >= 0.75F && r > rows * 0.35F) {
				g.fill(Math.round(cx - core + sway), y + r, Math.round(cx + core + sway), y + r + 1, withAlpha(0xFFF6D8, 0.75F));
			}
		}
	}

	/** A small upright hammer glyph, used as the anvil and smithing table emblem. */
	public static void hammer(GuiGraphicsExtractor g, int x, int y, int head, int handle) {
		// handle
		rect(g, x + 13, y + 12, 4, 15, handle);
		rect(g, x + 13, y + 12, 1, 15, lighten(handle & 0xFFFFFF, 0.25F) | 0xFF000000);
		rect(g, x + 12, y + 25, 6, 3, darken(handle & 0xFFFFFF, 0.3F) | 0xFF000000);
		// head
		roundRect(g, x + 5, y + 4, 20, 9, head);
		rect(g, x + 6, y + 5, 18, 2, lighten(head & 0xFFFFFF, 0.35F) | 0xFF000000);
		rect(g, x + 5, y + 11, 20, 1, darken(head & 0xFFFFFF, 0.35F) | 0xFF000000);
		rect(g, x + 3, y + 6, 2, 5, darken(head & 0xFFFFFF, 0.15F) | 0xFF000000);
	}
}
