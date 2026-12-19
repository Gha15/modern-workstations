package dev.modernworkstations;

import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.client.gui.screens.inventory.BlastFurnaceScreen;
import net.minecraft.client.gui.screens.inventory.BrewingStandScreen;
import net.minecraft.client.gui.screens.inventory.CartographyTableScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.CrafterScreen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.client.gui.screens.inventory.DispenserScreen;
import net.minecraft.client.gui.screens.inventory.HopperScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.client.gui.screens.inventory.FurnaceScreen;
import net.minecraft.client.gui.screens.inventory.GrindstoneScreen;
import net.minecraft.client.gui.screens.inventory.LoomScreen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.gui.screens.inventory.SmithingScreen;
import net.minecraft.client.gui.screens.inventory.SmokerScreen;
import net.minecraft.client.gui.screens.inventory.StonecutterScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.Slot;

/**
 * Draws the restyled workstation screens. Only the background panel and the decorative
 * progress graphics are replaced; slots, buttons, recipes and every slot position come from
 * the unchanged vanilla screen and menu, so gameplay is untouched.
 */
public final class ModernGui {
	private ModernGui() {
	}

	// ---- palette --------------------------------------------------------------------

	public static final int LABEL = 0xFFD3DAE4;
	public static final int BREWING_ACCENT = 0x6FD3FF;
	private static final int SHADOW = 0x000000;
	private static final int EDGE = 0xFF0B0D11;
	// theme colours come from the settings (Config.Theme); these read them each frame
	private static int panelAlpha() {
		return Math.round(Config.get().opacity * 2.55F);
	}

	private static int bodyTop() {
		return (panelAlpha() << 24) | Config.get().theme.top;
	}

	private static int bodyBottom() {
		return (panelAlpha() << 24) | Config.get().theme.bottom;
	}

	private static int tray() {
		return (panelAlpha() << 24) | Config.get().theme.tray;
	}

	private static int wellColor() {
		return 0xFF000000 | Config.get().theme.well;
	}

	/** The accent to use: the screen's own, or the single colour chosen in the settings. */
	public static int accent(int stationAccent) {
		Config.Accent accent = Config.get().accent;
		return accent == Config.Accent.PER_SCREEN ? stationAccent : accent.rgb;
	}

	private static float pulse(double speed, float base, float amount) {
		return Config.get().pulsingResults ? base + amount * (float) Math.sin(seconds() * speed) : base;
	}
	private static final int TRAY_EDGE = 0xFF333A47;
	private static final int WELL_EDGE = 0xFF07080B;
	private static final int WELL_LIGHT = 0xFF465063;
	private static final int DECOR = 0xFF3A4250;

	/** The exact vanilla classes that are restyled; subclasses from other mods are left alone. */
	private static final Set<Class<?>> STYLED = Set.of(
		CraftingScreen.class,
		FurnaceScreen.class,
		BlastFurnaceScreen.class,
		SmokerScreen.class,
		AnvilScreen.class,
		SmithingScreen.class,
		GrindstoneScreen.class,
		StonecutterScreen.class,
		LoomScreen.class,
		CartographyTableScreen.class,
		EnchantmentScreen.class,
		BrewingStandScreen.class,
		InventoryScreen.class,
		ContainerScreen.class,
		ShulkerBoxScreen.class,
		HopperScreen.class,
		DispenserScreen.class,
		CrafterScreen.class,
		CreativeModeInventoryScreen.class
	);

	public static boolean isStyled(Object screen) {
		if (screen == null || !STYLED.contains(screen.getClass())) {
			return false;
		}
		Config config = Config.get();
		if (!config.enabled) {
			return false;
		}
		if (screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen) {
			return config.inventory;
		}
		if (screen instanceof ContainerScreen || screen instanceof ShulkerBoxScreen || screen instanceof HopperScreen
			|| screen instanceof DispenserScreen || screen instanceof CrafterScreen) {
			return config.storage;
		}
		return config.workstations;
	}

	public static boolean isCurrentScreenStyled() {
		return isStyled(Minecraft.getInstance().gui.screen());
	}

	// ---- per-screen styles ----------------------------------------------------------

	private enum Station {
		CRAFTING("crafting_table", 0x4FD1C5),
		FURNACE("furnace", 0xFF8A3D),
		BLAST_FURNACE("blast_furnace", 0xFF5D5D),
		SMOKER("smoker", 0xE0B36A),
		ANVIL("anvil", 0x8FB3FF),
		SMITHING("smithing", 0xB48CFF),
		GRINDSTONE("grindstone", 0x9BD47A),
		STONECUTTER("stonecutter", 0x8EC5E8),
		LOOM("loom", 0xF28FB1),
		CARTOGRAPHY("cartography_table", 0xE8C872),
		ENCHANTING("enchanting_table", 0xC77DFF),
		BREWING("brewing_stand", 0x6FD3FF),
		INVENTORY("inventory", 0x5CC8FF),
		CHEST("generic_54", 0xD9A45B),
		SHULKER("shulker_box", 0xB58BD9),
		HOPPER("hopper", 0x9AA6B8),
		DISPENSER("dispenser", 0xA9B4C4),
		CRAFTER("crafter", 0xE06B5C),
		CREATIVE_ITEMS("creative_inventory/tab_items", 0x5CC8FF),
		CREATIVE_SEARCH("creative_inventory/tab_item_search", 0x5CC8FF),
		CREATIVE_INVENTORY("creative_inventory/tab_inventory", 0x5CC8FF);

		final Identifier texture;
		final int accent;

		Station(String name, int accent) {
			this.texture = Identifier.withDefaultNamespace("textures/gui/container/" + name + ".png");
			this.accent = accent;
		}

		static Station byTexture(Identifier texture) {
			for (Station s : values()) {
				if (s.texture.equals(texture)) {
					return s;
				}
			}
			return null;
		}
	}

	// ---- smoothing state ------------------------------------------------------------

	/** Displayed (eased) progress values per open menu: [burn, lit, brew, fuel]. */
	private static final Map<AbstractContainerMenu, float[]> SMOOTH = new WeakHashMap<>();
	private static final Map<AbstractContainerMenu, long[]> SMOOTH_TIME = new WeakHashMap<>();
	/** Hover fade (0..1) per slot widget. */
	private static final Map<SlotWidget, float[]> HOVER = new WeakHashMap<>();

	private static float ease(AbstractContainerMenu menu, int channel, float target, boolean snapDown) {
		if (!Config.get().smoothProgress) {
			return target;
		}
		float[] values = SMOOTH.computeIfAbsent(menu, m -> new float[] {Float.NaN, Float.NaN, Float.NaN, Float.NaN});
		long[] times = SMOOTH_TIME.computeIfAbsent(menu, m -> new long[4]);
		long now = Util.getMillis();
		float current = values[channel];
		if (Float.isNaN(current) || (snapDown && target < current - 0.25F)) {
			current = target;
		} else {
			float dt = Math.min(250L, now - times[channel]);
			// time constant ~70 ms: hides the 20 Hz steps of server-synced progress
			float k = 1.0F - (float) Math.exp(-dt / 70.0F);
			current += (target - current) * k;
		}
		values[channel] = current;
		times[channel] = now;
		return current;
	}

	private static double seconds() {
		return (Util.getMillis() % 3_600_000L) / 1000.0;
	}

	// ---- background -----------------------------------------------------------------

	/**
	 * Called in place of the vanilla full-panel blit. Returns false if this texture is not one
	 * this mod restyles, in which case the caller draws the original.
	 */
	public static boolean drawPanel(Object screen, GuiGraphicsExtractor g, Identifier texture, int x, int y, int w, int h, float v) {
		if (!isStyled(screen) || !(screen instanceof MenuAccess<?> access)) {
			return false;
		}
		Station station = Station.byTexture(texture);
		if (station == null) {
			return false;
		}
		if (station == Station.CHEST && v != 0.0F) {
			// chests draw their background in two blits; the first one already drew the whole panel
			return true;
		}
		AbstractContainerMenu menu = access.getMenu();
		int accent = accent(station.accent);

		drawFrame(g, x, y, w, h, accent);
		drawInventoryTray(g, x, y, w, menu);
		drawDecor(station, g, x, y, menu, accent);
		drawSlotWells(station, g, x, y, menu, accent);
		drawProgress(station, g, x, y, menu, accent);
		return true;
	}

	public static void drawFrame(GuiGraphicsExtractor g, int x, int y, int w, int h, int accent) {
		// soft drop shadow and edge, drawn only around the panel so a see-through panel stays see-through
		Paint.roundOutline(g, x - 3, y - 2, w + 6, h + 7, Paint.argb(40, SHADOW));
		Paint.roundOutline(g, x - 2, y - 1, w + 4, h + 4, Paint.argb(70, SHADOW));
		Paint.roundOutline(g, x - 1, y - 1, w + 2, h + 2, EDGE);
		g.fillGradient(x, y + 2, x + w, y + h - 2, bodyTop(), bodyBottom());
		g.fill(x + 2, y, x + w - 2, y + 1, bodyTop());
		g.fill(x + 1, y + 1, x + w - 1, y + 2, bodyTop());
		g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, bodyBottom());
		g.fill(x + 2, y + h - 1, x + w - 2, y + h, bodyBottom());
		// inner top highlight
		g.fill(x + 2, y + 1, x + w - 2, y + 2, Paint.argb(28, 0xFFFFFF));
		// animated accent strip along the top edge
		double t = seconds();
		int stripW = w - 8;
		Paint.hGradient(g, x + 4, y, stripW, 1, Paint.withAlpha(accent, 0.15F), Paint.withAlpha(accent, 0.15F));
		int glowX = x + 4 + (int) (((t * 0.25) % 1.0) * (stripW + 40)) - 20;
		for (int i = Config.get().accentSweep ? -20 : 20; i < 20; i++) {
			int px = glowX + i;
			if (px >= x + 4 && px < x + 4 + stripW) {
				float a = 1.0F - Math.abs(i) / 20.0F;
				g.fill(px, y, px + 1, y + 1, Paint.withAlpha(Paint.lighten(accent, 0.3F * a), Math.max(0.15F, a)));
				g.fill(px, y + 1, px + 1, y + 2, Paint.withAlpha(accent, 0.45F * a));
			}
		}
		g.fill(x + 4, y + 1, x + w - 4, y + 2, Paint.withAlpha(accent, 0.10F));
		if (!Config.get().accentSweep) {
			g.fill(x + 4, y, x + w - 4, y + 1, Paint.withAlpha(accent, 0.55F));
		}
	}

	private static void drawInventoryTray(GuiGraphicsExtractor g, int x, int y, int w, AbstractContainerMenu menu) {
		int minY = Integer.MAX_VALUE;
		int maxY = Integer.MIN_VALUE;
		int otherBottom = Integer.MIN_VALUE;
		for (Slot slot : menu.slots) {
			Slot.Section section = slot.getSection();
			if (slot.x < 0 || slot.y < 0 || slot.x > 400 || slot.y > 400) {
				continue;
			}
			if (section == Slot.Section.INVENTORY || section == Slot.Section.HOTBAR) {
				minY = Math.min(minY, slot.y);
				maxY = Math.max(maxY, slot.y);
			} else if (section != Slot.Section.DESTROY_ITEM) {
				otherBottom = Math.max(otherBottom, slot.y + 17);
			}
		}
		if (minY == Integer.MAX_VALUE) {
			return;
		}
		// room for the "Inventory" label, but never over the station's own slots (e.g. armour)
		int topRel = Math.min(minY - 3, Math.max(minY - 14, otherBottom + 1));
		int top = y + topRel;
		int bottom = y + maxY + 20;
		Paint.roundRect(g, x + 4, top, w - 8, bottom - top, tray());
		Paint.roundOutline(g, x + 4, top, w - 8, bottom - top, TRAY_EDGE);
		g.fill(x + 5, bottom - 1, x + w - 5, bottom, Paint.argb(30, 0xFFFFFF));
	}

	// ---- wells ----------------------------------------------------------------------

	/** An inset well, the base look of every slot. */
	public static void well(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		Paint.roundRect(g, x, y, w, h, WELL_EDGE);
		g.fill(x + 1, y + 1, x + w - 1, y + h - 1, wellColor());
		g.fill(x + 1, y + 1, x + w - 1, y + 2, Paint.argb(90, 0x000000));
		g.fill(x + 1, y + h - 1, x + w - 1, y + h, WELL_LIGHT);
		g.fill(x + w - 1, y + 2, x + w, y + h - 1, Paint.argb(150, 0x465063));
		g.fill(x + 1, y + 2, x + 2, y + h - 1, Paint.argb(70, 0x000000));
	}

	/** A larger, accent-rimmed well used for result slots. */
	private static void bigWell(GuiGraphicsExtractor g, int x, int y, int w, int h, int accent) {
		float pulse = pulse(2.2, 0.45F, 0.35F);
		Paint.roundRect(g, x - 1, y - 1, w + 2, h + 2, Paint.withAlpha(accent, pulse * 0.35F));
		well(g, x, y, w, h);
		Paint.roundOutline(g, x, y, w, h, Paint.withAlpha(accent, pulse));
	}

	/** A plain recessed area (lists, previews, text boxes). */
	private static void area(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		Paint.roundRect(g, x, y, w, h, WELL_EDGE);
		g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF15181E);
		g.fill(x + 1, y + 1, x + w - 1, y + 2, Paint.argb(80, 0x000000));
		g.fill(x + 1, y + h - 1, x + w - 1, y + h, Paint.argb(70, 0x343C49));
	}

	/** Result-slot rectangles (relative to the panel) that get the large well. */
	private static int[][] bigWells(Station s) {
		return switch (s) {
			case CRAFTING -> new int[][] {{119, 30, 26, 26}};
			case CRAFTER -> new int[][] {{129, 30, 26, 26}};
			case FURNACE, BLAST_FURNACE, SMOKER -> new int[][] {{111, 30, 26, 26}};
			case STONECUTTER -> new int[][] {{138, 28, 26, 26}};
			case LOOM -> new int[][] {{138, 52, 26, 26}};
			case CARTOGRAPHY -> new int[][] {{140, 34, 26, 26}};
			default -> new int[0][];
		};
	}

	private static void drawSlotWells(Station s, GuiGraphicsExtractor g, int x, int y, AbstractContainerMenu menu, int accent) {
		int[][] bigs = bigWells(s);
		for (int[] b : bigs) {
			bigWell(g, x + b[0], y + b[1], b[2], b[3], accent);
		}
		for (Slot slot : menu.slots) {
			int sx = slot.x - 1;
			int sy = slot.y - 1;
			if (sx < 0 || sy < 0 || sx > 400 || sy > 400) {
				// creative mode parks unused slots far off-screen
				continue;
			}
			if (slot.getSection() == Slot.Section.DESTROY_ITEM) {
				trashWell(g, x + sx, y + sy);
				continue;
			}
			boolean insideBig = false;
			for (int[] b : bigs) {
				if (sx >= b[0] && sy >= b[1] && sx + 18 <= b[0] + b[2] && sy + 18 <= b[1] + b[3]) {
					insideBig = true;
					break;
				}
			}
			if (insideBig) {
				continue;
			}
			Slot.Section section = slot.getSection();
			if (section == Slot.Section.RESULT) {
				bigWellSmall(g, x + sx, y + sy, accent);
			} else {
				well(g, x + sx, y + sy, 18, 18);
			}
		}
	}

	/** The creative inventory's "destroy item" slot: a red well with an X. */
	private static void trashWell(GuiGraphicsExtractor g, int x, int y) {
		Paint.roundRect(g, x, y, 18, 18, WELL_EDGE);
		g.fill(x + 1, y + 1, x + 17, y + 17, 0xFF2A1418);
		Paint.roundOutline(g, x, y, 18, 18, 0xFF7A2E36);
		for (int i = 0; i < 8; i++) {
			g.fill(x + 5 + i, y + 5 + i, x + 6 + i, y + 6 + i, 0xFFE0606A);
			g.fill(x + 12 - i, y + 5 + i, x + 13 - i, y + 6 + i, 0xFFE0606A);
		}
	}

	private static void bigWellSmall(GuiGraphicsExtractor g, int x, int y, int accent) {
		well(g, x, y, 18, 18);
		float pulse = pulse(2.2, 0.45F, 0.35F);
		Paint.roundOutline(g, x, y, 18, 18, Paint.withAlpha(accent, pulse));
	}

	// ---- decor ----------------------------------------------------------------------

	private static void drawDecor(Station s, GuiGraphicsExtractor g, int x, int y, AbstractContainerMenu menu, int accent) {
		int arrowDim = DECOR;
		switch (s) {
			case CRAFTING -> {
				Paint.arrow(g, x + 90, y + 35, 22, 15, arrowDim, Float.MAX_VALUE);
				Paint.roundOutline(g, x + 27, y + 14, 58, 58, Paint.argb(40, 0xFFFFFF));
			}
			case FURNACE, BLAST_FURNACE, SMOKER -> {
				// arrow and flame are drawn by drawProgress
			}
			case ANVIL -> {
				Paint.hammer(g, x + 17, y + 6, 0xFF000000 | Paint.mix(0x9AA6B8, accent, 0.35F), 0xFF6B4A2E);
				Paint.plus(g, x + 53, y + 49, 13, arrowDim);
				Paint.arrow(g, x + 102, y + 48, 22, 15, arrowDim, Float.MAX_VALUE);
			}
			case SMITHING -> {
				Paint.hammer(g, x + 7, y + 7, 0xFF000000 | Paint.mix(0x2C2F38, accent, 0.45F), 0xFF4E3A2A);
				Paint.arrow(g, x + 68, y + 49, 22, 15, arrowDim, Float.MAX_VALUE);
			}
			case GRINDSTONE -> {
				Paint.roundRect(g, x + 30, y + 15, 54, 56, Paint.argb(55, 0x000000));
				Paint.roundOutline(g, x + 30, y + 15, 54, 56, Paint.withAlpha(accent, 0.25F));
				Paint.arrow(g, x + 95, y + 34, 22, 15, arrowDim, Float.MAX_VALUE);
			}
			case STONECUTTER -> {
				area(g, x + 51, y + 14, 66, 56);
				area(g, x + 118, y + 14, 14, 56);
				Paint.arrow(g, x + 39, y + 36, 10, 9, arrowDim, Float.MAX_VALUE);
			}
			case LOOM -> {
				Paint.roundRect(g, x + 6, y + 14, 50, 55, Paint.argb(55, 0x000000));
				Paint.roundOutline(g, x + 6, y + 14, 50, 55, Paint.withAlpha(accent, 0.25F));
				area(g, x + 59, y + 12, 58, 58);
				area(g, x + 118, y + 12, 14, 58);
				area(g, x + 140, y + 7, 22, 42);
			}
			case CARTOGRAPHY -> {
				Paint.plus(g, x + 16, y + 35, 13, arrowDim);
				Paint.arrow(g, x + 38, y + 34, 22, 15, arrowDim, Float.MAX_VALUE);
				area(g, x + 66, y + 12, 68, 68);
			}
			case ENCHANTING -> {
				// glowing pad behind the book
				double t = seconds();
				float glow = 0.18F + 0.08F * (float) Math.sin(t * 1.6);
				Paint.roundRect2(g, x + 12, y + 12, 42, 33, Paint.withAlpha(accent, glow));
				Paint.roundRect2(g, x + 15, y + 15, 36, 27, Paint.withAlpha(accent, glow * 0.6F));
				area(g, x + 59, y + 13, 110, 59);
			}
			case BREWING -> drawBrewingApparatus(g, x, y);
			case INVENTORY -> {
				// dark stage for the player model, which vanilla draws on top
				area(g, x + 25, y + 7, 51, 72);
				g.fillGradient(x + 26, y + 8, x + 75, y + 78, Paint.withAlpha(accent, 0.10F), Paint.argb(0, 0));
				Paint.arrow(g, x + 135, y + 29, 16, 13, arrowDim, Float.MAX_VALUE);
			}
			case CRAFTER -> Paint.roundOutline(g, x + 23, y + 14, 58, 58, Paint.argb(40, 0xFFFFFF));
			case DISPENSER -> Paint.roundOutline(g, x + 59, y + 14, 58, 58, Paint.argb(40, 0xFFFFFF));
			case CHEST, SHULKER, HOPPER -> {
			}
			case CREATIVE_ITEMS -> area(g, x + 174, y + 17, 14, 112);
			case CREATIVE_SEARCH -> {
				area(g, x + 174, y + 17, 14, 112);
				area(g, x + 80, y + 4, 90, 12);
			}
			case CREATIVE_INVENTORY -> {
				area(g, x + 72, y + 5, 34, 45);
				g.fillGradient(x + 73, y + 6, x + 105, y + 49, Paint.withAlpha(accent, 0.10F), Paint.argb(0, 0));
			}
		}
	}

	private static void drawBrewingApparatus(GuiGraphicsExtractor g, int x, int y) {
		int pipe = 0xFF3E4654;
		int pipeLight = 0xFF525C6D;
		// trunk from the ingredient slot down to the middle bottle
		g.fill(x + 86, y + 35, x + 89, y + 57, pipe);
		g.fill(x + 86, y + 35, x + 87, y + 57, pipeLight);
		// manifold to the side bottles
		g.fill(x + 64, y + 46, x + 112, y + 49, pipe);
		g.fill(x + 64, y + 46, x + 112, y + 47, pipeLight);
		g.fill(x + 63, y + 46, x + 66, y + 50, pipe);
		g.fill(x + 109, y + 46, x + 112, y + 50, pipe);
		// blaze fuel gauge under the fuel slot
		area(g, x + 15, y + 37, 20, 6);
		// progress track and bubble chamber
		Paint.downArrow(g, x + 97, y + 16, 9, 28, DECOR, Float.MAX_VALUE);
		area(g, x + 62, y + 14, 14, 30);
	}

	// ---- progress -------------------------------------------------------------------

	private static void drawProgress(Station s, GuiGraphicsExtractor g, int x, int y, AbstractContainerMenu menu, int accent) {
		double t = seconds();
		if (menu instanceof AbstractFurnaceMenu furnace) {
			float lit = ease(menu, 1, furnace.isLit() ? furnace.getLitProgress() : 0.0F, false);
			float burn = ease(menu, 0, furnace.getBurnProgress(), true);

			int hot = 0xFF000000 | Paint.lighten(accent, 0.55F);
			int cold = 0xFF000000 | Paint.darken(accent, 0.15F);
			Paint.flame(g, x + 56, y + 36, lit, hot, cold, DECOR, t);
			if (lit > 0.02F) {
				float glow = 0.10F + 0.06F * (float) Math.sin(t * 7.0);
				Paint.roundRect2(g, x + 53, y + 34, 20, 18, Paint.withAlpha(accent, glow * lit));
			}

			drawArrowProgress(g, x + 80, y + 35, 22, 15, burn, accent, t);
		} else if (menu instanceof BrewingStandMenu brewing) {
			int total = brewing.getTotalFuel();
			float fuelTarget = total > 0 ? Math.clamp((float) brewing.getFuel() / total, 0.0F, 1.0F) : 0.0F;
			float fuel = ease(menu, 3, fuelTarget, false);
			int fuelW = Math.round(18 * fuel);
			if (fuelW > 0) {
				Paint.hGradient(g, x + 16, y + 38, fuelW, 4, 0xFFFFB347, 0xFFFF7A1A);
				g.fill(x + 16, y + 38, x + 16 + fuelW, y + 39, Paint.argb(90, 0xFFFFFF));
			}

			int ticks = brewing.getBrewingTicks();
			int totalTicks = brewing.getTotalBrewingTicks();
			float brewTarget = ticks > 0 && totalTicks > 0 ? 1.0F - (float) ticks / totalTicks : 0.0F;
			float brew = ease(menu, 2, brewTarget, true);
			if (brew > 0.0F) {
				float clipY = y + 16 + 28 * brew;
				Paint.downArrow(g, x + 97, y + 16, 9, 28, 0xFF000000 | accent, clipY);
				// sheen sliding down the filled part
				int sheen = y + 16 + (int) (((t * 0.9) % 1.0) * 28);
				if (sheen < clipY) {
					Paint.downArrow(g, x + 97, y + 16, 9, 28, Paint.argb(120, 0xFFFFFF), sheen, Math.min(clipY, sheen + 2));
				}
				drawBubbles(g, x + 62, y + 14, 14, 30, accent, t);
			}
		}
	}

	/** A progress arrow: dim track, accent fill eased between ticks, and a travelling sheen. */
	private static void drawArrowProgress(GuiGraphicsExtractor g, int x, int y, int w, int h, float progress, int accent, double t) {
		Paint.arrow(g, x, y, w, h, DECOR, Float.MAX_VALUE);
		if (progress <= 0.001F) {
			return;
		}
		float clip = x + w * Math.clamp(progress, 0.0F, 1.0F);
		Paint.arrow(g, x, y, w, h, 0xFF000000 | accent, clip);
		// a bright band sweeping along the filled section
		float fillW = clip - x;
		int band = x + (int) (((t * 1.1) % 1.0) * (fillW + 6)) - 3;
		for (int i = 0; i < 3; i++) {
			int bx = band + i;
			if (bx >= x && bx < clip) {
				Paint.arrow(g, x, y, w, h, Paint.argb(i == 1 ? 140 : 70, 0xFFFFFF), bx, bx + 1);
			}
		}
		// gentle flash once the item is about to pop out
		if (progress >= 0.999F) {
			float flash = 0.25F + 0.25F * (float) Math.sin(t * 6.0);
			Paint.arrow(g, x, y, w, h, Paint.withAlpha(0xFFFFFF, flash * 0.4F), clip);
		}
	}

	private static void drawBubbles(GuiGraphicsExtractor g, int x, int y, int w, int h, int accent, double t) {
		for (int i = 0; i < 5; i++) {
			double phase = (t * (0.55 + i * 0.09) + i * 0.37) % 1.0;
			int by = y + h - 3 - (int) (phase * (h - 4));
			int bx = x + 2 + ((i * 5) % (w - 5)) + (int) Math.round(Math.sin(t * 3.0 + i) * 1.2);
			float alpha = (float) Math.min(1.0, (1.0 - phase) * 1.6);
			int size = i % 2 == 0 ? 2 : 3;
			g.fill(bx, by, bx + size, by + size, Paint.withAlpha(Paint.lighten(accent, 0.4F), alpha * 0.9F));
		}
	}

	// ---- recipe book -------------------------------------------------------------------

	/** Replaces the recipe book's background (147 x 166). */
	public static void drawRecipeBook(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		int accent = accentForCurrentScreen();
		drawFrame(g, x, y, w, h, accent);
		area(g, x + 7, y + 7, w - 14, h - 14);
		// magnifier next to the search box
		int mx = x + 10;
		int my = y + 13;
		Paint.roundOutline(g, mx, my, 7, 7, 0xFF9AA6B8);
		g.fill(mx + 1, my + 1, mx + 6, my + 6, Paint.withAlpha(accent, 0.35F));
		g.fill(mx + 6, my + 6, mx + 8, my + 8, 0xFF9AA6B8);
		g.fill(mx + 7, my + 7, mx + 10, my + 10, 0xFF9AA6B8);
	}

	// ---- slot hover -----------------------------------------------------------------

	/**
	 * Replaces the vanilla slot highlight. Called twice per slot per frame: the back pass
	 * (behind the item) and the front pass (over it).
	 */
	public static void drawSlotHighlight(SlotWidget widget, GuiGraphicsExtractor g, boolean active, boolean backPass) {
		float[] state = HOVER.computeIfAbsent(widget, w -> new float[] {0.0F, Float.NaN});
		long now = Util.getMillis();
		if (backPass) {
			float last = Float.isNaN(state[1]) ? now : state[1];
			float dt = Math.min(100.0F, now - last);
			float target = active ? 1.0F : 0.0F;
			// fast fade in (~60 ms), slower fade out (~140 ms)
			float tau = active ? 60.0F : 140.0F;
			state[0] += (target - state[0]) * (1.0F - (float) Math.exp(-dt / tau));
			state[1] = now;
		}
		float a = state[0];
		Config.Highlight style = Config.get().highlight;
		if (a < 0.01F || style == Config.Highlight.OFF) {
			return;
		}
		int accent = accentForCurrentScreen();
		int x = widget.getX();
		int y = widget.getY();
		if (backPass) {
			if (style == Config.Highlight.OUTLINE) {
				return;
			}
			g.fill(x + 1, y + 1, x + 17, y + 17, Paint.withAlpha(accent, 0.22F * a));
			g.fill(x + 1, y + 1, x + 17, y + 9, Paint.withAlpha(0xFFFFFF, 0.06F * a));
		} else {
			float pulse = pulse(5.0, 0.85F, 0.15F);
			Paint.roundOutline(g, x, y, 18, 18, Paint.withAlpha(Paint.lighten(accent, 0.25F), 0.95F * a * pulse));
			if (style == Config.Highlight.GLOW) {
				Paint.roundOutline(g, x - 1, y - 1, 20, 20, Paint.withAlpha(accent, 0.30F * a));
				g.fill(x + 1, y + 1, x + 17, y + 2, Paint.withAlpha(0xFFFFFF, 0.25F * a));
			}
		}
	}

	public static int accentForCurrentScreen() {
		return accent(stationAccentForCurrentScreen());
	}

	private static int stationAccentForCurrentScreen() {
		Object screen = Minecraft.getInstance().gui.screen();
		if (screen instanceof CraftingScreen) return Station.CRAFTING.accent;
		if (screen instanceof BlastFurnaceScreen) return Station.BLAST_FURNACE.accent;
		if (screen instanceof SmokerScreen) return Station.SMOKER.accent;
		if (screen instanceof FurnaceScreen) return Station.FURNACE.accent;
		if (screen instanceof AnvilScreen) return Station.ANVIL.accent;
		if (screen instanceof SmithingScreen) return Station.SMITHING.accent;
		if (screen instanceof GrindstoneScreen) return Station.GRINDSTONE.accent;
		if (screen instanceof StonecutterScreen) return Station.STONECUTTER.accent;
		if (screen instanceof LoomScreen) return Station.LOOM.accent;
		if (screen instanceof CartographyTableScreen) return Station.CARTOGRAPHY.accent;
		if (screen instanceof EnchantmentScreen) return Station.ENCHANTING.accent;
		if (screen instanceof BrewingStandScreen) return Station.BREWING.accent;
		if (screen instanceof InventoryScreen) return Station.INVENTORY.accent;
		if (screen instanceof CreativeModeInventoryScreen) return Station.CREATIVE_ITEMS.accent;
		if (screen instanceof ShulkerBoxScreen) return Station.SHULKER.accent;
		if (screen instanceof ContainerScreen) return Station.CHEST.accent;
		if (screen instanceof HopperScreen) return Station.HOPPER.accent;
		if (screen instanceof CrafterScreen) return Station.CRAFTER.accent;
		if (screen instanceof DispenserScreen) return Station.DISPENSER.accent;
		return Station.INVENTORY.accent;
	}
}
