package dev.modernworkstations;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import net.minecraft.util.Util;

/** Modern look for the pause menu, the main (title) menu and the settings screen. */
public final class MenuStyle {
	private MenuStyle() {
	}

	/** Default accent for menus when "per screen" accents are chosen. */
	public static final int MENU_ACCENT = 0x5CC8FF;

	private static final Map<AbstractButton, float[]> HOVER = new WeakHashMap<>();

	public static int accent() {
		return ModernGui.accent(MENU_ACCENT);
	}

	/** Whether buttons on the current screen get the modern look. */
	public static boolean styleButtonsOn(Screen screen) {
		Config config = Config.get();
		return screen instanceof SettingsScreen
			|| config.enabled && screen instanceof PauseScreen && config.pauseMenu
			|| config.enabled && screen instanceof TitleScreen && config.titleMenu
			|| isStyledOptionsScreen(screen);
	}

	/** The game's settings menus (Options and its sub-menus), unless Sodium owns the video settings. */
	public static boolean isStyledOptionsScreen(Screen screen) {
		Config config = Config.get();
		if (!config.enabled || !config.optionsMenus) {
			return false;
		}
		if (!(screen instanceof OptionsScreen) && !(screen instanceof OptionsSubScreen)) {
			return false;
		}
		return !(screen instanceof VideoSettingsScreen && Compat.sodium());
	}

	public static boolean currentIsStyledOptionsScreen() {
		return isStyledOptionsScreen(Minecraft.getInstance().gui.screen());
	}

	/** Slider track: dark well with the part left of the handle filled with the accent. */
	public static void drawSliderTrack(GuiGraphicsExtractor g, int x, int y, int w, int h, double value, float alpha) {
		Config.Theme theme = Config.get().theme;
		int a = Math.round(255 * alpha);
		Paint.roundRect2(g, x, y, w, h, Paint.argb(a, 0x0B0D11));
		g.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, Paint.argb(a, Paint.darken(theme.bottom, 0.25F) & 0xFFFFFF), Paint.argb(a, theme.well));
		int fill = (int) Math.round(Math.clamp(value, 0.0, 1.0) * (w - 8)) + 4;
		g.fillGradient(x + 1, y + 1, x + fill, y + h - 1, Paint.withAlpha(accent(), 0.35F * alpha), Paint.withAlpha(accent(), 0.18F * alpha));
	}

	/** Slider handle: a light rounded thumb, accent-rimmed when hovered or focused. */
	public static void drawSliderHandle(GuiGraphicsExtractor g, int x, int y, int w, int h, boolean highlighted, float alpha) {
		int a = Math.round(255 * alpha);
		Paint.roundRect2(g, x, y, w, h, Paint.argb(a, 0x0B0D11));
		g.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, Paint.argb(a, 0xC9D1DC), Paint.argb(a, 0x8E9AAB));
		if (highlighted) {
			Paint.roundOutline(g, x, y, w, h, Paint.withAlpha(accent(), alpha));
		}
	}

	public static boolean styleCurrentButtons() {
		return styleButtonsOn(Minecraft.getInstance().gui.screen());
	}

	/** A dark rounded button with a smooth accent glow on hover. */
	public static void drawButton(GuiGraphicsExtractor g, AbstractButton button) {
		int x = button.getX();
		int y = button.getY();
		int w = button.getWidth();
		int h = button.getHeight();
		float alpha = button.getAlpha();
		boolean active = button.isActive();
		boolean hot = active && button.isHighlighted();

		float[] state = HOVER.computeIfAbsent(button, b -> new float[] {0.0F, Float.NaN});
		long now = Util.getMillis();
		float dt = Float.isNaN(state[1]) ? 1000.0F : Math.min(100.0F, now - state[1]);
		state[0] += ((hot ? 1.0F : 0.0F) - state[0]) * (1.0F - (float) Math.exp(-dt / 70.0F));
		state[1] = now;
		float hover = state[0];

		Config.Theme theme = Config.get().theme;
		int accent = accent();
		int top = active ? Paint.lighten(theme.top, 0.06F) : Paint.darken(theme.top, 0.55F);
		int bottom = active ? theme.bottom : Paint.darken(theme.bottom, 0.55F);
		if (!active) {
			// disabled: flat, dim and translucent so it clearly reads as greyed out
			alpha *= 0.55F;
		}
		top = Paint.mix(top & 0xFFFFFF, accent, 0.22F * hover);
		bottom = Paint.mix(bottom & 0xFFFFFF, accent, 0.12F * hover);

		int a = Math.round(255 * alpha);
		Paint.roundRect2(g, x, y, w, h, Paint.argb(a, 0x0B0D11));
		g.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, Paint.argb(a, top), Paint.argb(a, bottom));
		g.fill(x + 2, y + 1, x + w - 2, y + 2, Paint.argb(Math.round(a * 0.12F), 0xFFFFFF));
		if (hover > 0.01F) {
			Paint.roundOutline(g, x, y, w, h, Paint.withAlpha(accent, alpha * (0.35F + 0.6F * hover)));
			int barW = Math.round((w - 8) * hover);
			g.fill(x + (w - barW) / 2, y + h - 2, x + (w + barW) / 2, y + h - 1, Paint.withAlpha(accent, alpha * hover));
		}
	}

	/** A modern panel behind all visible widgets of a menu (the "Game Menu" title included). */
	public static void drawMenuPanel(GuiGraphicsExtractor g, Screen screen, int padding) {
		int left = Integer.MAX_VALUE;
		int top = Integer.MAX_VALUE;
		int right = Integer.MIN_VALUE;
		int bottom = Integer.MIN_VALUE;
		for (GuiEventListener child : screen.children()) {
			if (!(child instanceof AbstractWidget widget) || !widget.isVisible() || widget.getWidth() <= 0) {
				continue;
			}
			// skip the corner bits: settings gear, copyright line, version text
			if (widget.getY() > screen.height - 22 || widget.getY() < 8 && widget.getWidth() <= 24) {
				continue;
			}
			left = Math.min(left, widget.getX());
			top = Math.min(top, widget.getY());
			right = Math.max(right, widget.getRight());
			bottom = Math.max(bottom, widget.getBottom());
		}
		if (left == Integer.MAX_VALUE) {
			return;
		}
		ModernGui.drawFrame(g, left - padding, top - padding, right - left + padding * 2, bottom - top + padding * 2, accent());
	}
}
