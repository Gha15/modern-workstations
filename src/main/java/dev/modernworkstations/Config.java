package dev.modernworkstations;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;

/** Everything the player can change in the Modern UI settings screen. Saved as config/modern_workstations.json. */
public final class Config {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("modern_workstations.json");
	private static Config instance;

	/** Master switch: off means everything looks exactly like vanilla. */
	public boolean enabled = true;

	// ---- what gets restyled ----
	public boolean workstations = true;
	public boolean storage = true;
	public boolean inventory = true;
	public boolean recipeBook = true;
	public boolean brewingGuide = true;
	public boolean pauseMenu = true;
	public boolean titleMenu = true;
	public boolean optionsMenus = true;

	// ---- look ----
	public Theme theme = Theme.SLATE;
	public Accent accent = Accent.PER_SCREEN;
	public int opacity = 100;

	// ---- motion ----
	public Highlight highlight = Highlight.GLOW;
	public boolean accentSweep = true;
	public boolean pulsingResults = true;
	public boolean smoothProgress = true;

	public static Config get() {
		if (instance == null) {
			instance = load();
		}
		return instance;
	}

	/** Re-reads the file (used by the visual test to check that settings survive a restart). */
	public static Config reload() {
		instance = load();
		return instance;
	}

	private static Config load() {
		if (Files.exists(FILE)) {
			try (Reader reader = Files.newBufferedReader(FILE)) {
				Config config = GSON.fromJson(reader, Config.class);
				if (config != null) {
					return config.sanitized();
				}
			} catch (Exception e) {
				// unreadable file: fall back to defaults (it is rewritten on the next save)
			}
		}
		return new Config();
	}

	private Config sanitized() {
		if (this.theme == null) this.theme = Theme.SLATE;
		if (this.accent == null) this.accent = Accent.PER_SCREEN;
		if (this.highlight == null) this.highlight = Highlight.GLOW;
		this.opacity = Math.clamp(this.opacity, 50, 100);
		return this;
	}

	public void save() {
		try {
			Files.createDirectories(FILE.getParent());
			try (Writer writer = Files.newBufferedWriter(FILE)) {
				GSON.toJson(this, writer);
			}
		} catch (Exception ignored) {
			// settings still apply for this session
		}
	}

	/** Panel colours: body top, body bottom, inventory tray, slot well. */
	public enum Theme {
		SLATE(0x2A303A, 0x1D2128, 0x20252D, 0x101217),
		MIDNIGHT(0x1E2640, 0x121729, 0x182036, 0x0A0D18),
		CHARCOAL(0x2D2D2D, 0x1E1E1E, 0x242424, 0x111111),
		AMETHYST(0x2E2540, 0x1D1729, 0x251E34, 0x110C19),
		FOREST(0x223128, 0x16201A, 0x1B2820, 0x0B120E),
		CRIMSON(0x3A2226, 0x241417, 0x2E1B1F, 0x140A0C);

		public final int top;
		public final int bottom;
		public final int tray;
		public final int well;

		Theme(int top, int bottom, int tray, int well) {
			this.top = top;
			this.bottom = bottom;
			this.tray = tray;
			this.well = well;
		}

		public Component label() {
			return Component.translatable("modern_workstations.theme." + this.name().toLowerCase(java.util.Locale.ROOT));
		}
	}

	/** Accent colour: each screen's own, or one colour everywhere. */
	public enum Accent {
		PER_SCREEN(-1),
		TEAL(0x4FD1C5),
		SKY(0x5CC8FF),
		PURPLE(0xB48CFF),
		PINK(0xF28FB1),
		ORANGE(0xFF8A3D),
		RED(0xFF5D5D),
		GREEN(0x9BD47A),
		GOLD(0xE8C872),
		WHITE(0xE6EBF2);

		public final int rgb;

		Accent(int rgb) {
			this.rgb = rgb;
		}

		public Component label() {
			return Component.translatable("modern_workstations.accent." + this.name().toLowerCase(java.util.Locale.ROOT));
		}
	}

	public enum Highlight {
		GLOW,
		OUTLINE,
		OFF;

		public Component label() {
			return Component.translatable("modern_workstations.highlight." + this.name().toLowerCase(java.util.Locale.ROOT));
		}
	}
}
