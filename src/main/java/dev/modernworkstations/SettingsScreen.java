package dev.modernworkstations;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/**
 * Modern UI settings. Open it with its key (default K, rebindable under Controls &gt; Key Binds)
 * or the gear button on the pause and main menus. Changes apply live and are saved on close.
 */
public final class SettingsScreen extends Screen {
	private static final int COLUMN_W = 150;
	private static final int ROW = 21;
	private static final int TOP = 42;

	private final @Nullable Screen parent;
	private final List<net.minecraft.client.gui.components.AbstractWidget> options = new java.util.ArrayList<>();

	public SettingsScreen(@Nullable Screen parent) {
		super(Component.translatable("modern_workstations.settings.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		this.options.clear();
		Config c = Config.get();
		int leftX = this.width / 2 - COLUMN_W - 5;
		int rightX = this.width / 2 + 5;

		// left column: what gets restyled
		int y = TOP;
		y = this.toggle(leftX, y, "workstations", c.workstations, v -> c.workstations = v);
		y = this.toggle(leftX, y, "storage", c.storage, v -> c.storage = v);
		y = this.toggle(leftX, y, "inventory", c.inventory, v -> c.inventory = v);
		y = this.toggle(leftX, y, "recipe_book", c.recipeBook, v -> c.recipeBook = v);
		y = this.toggle(leftX, y, "brewing_guide", c.brewingGuide, v -> c.brewingGuide = v);
		y = this.toggle(leftX, y, "pause_menu", c.pauseMenu, v -> c.pauseMenu = v);
		y = this.toggle(leftX, y, "title_menu", c.titleMenu, v -> c.titleMenu = v);
		this.toggle(leftX, y, "options_menus", c.optionsMenus, v -> c.optionsMenus = v);

		// right column: look and motion
		y = TOP;
		y = this.cycle(rightX, y, "theme", List.of(Config.Theme.values()), c.theme, Config.Theme::label, v -> c.theme = v);
		y = this.cycle(rightX, y, "accent", List.of(Config.Accent.values()), c.accent, Config.Accent::label, v -> c.accent = v);
		y = this.cycle(rightX, y, "opacity", List.of(50, 60, 70, 80, 90, 100), c.opacity, v -> Component.literal(v + "%"), v -> c.opacity = v);
		y = this.cycle(rightX, y, "highlight", List.of(Config.Highlight.values()), c.highlight, Config.Highlight::label, v -> c.highlight = v);
		y = this.toggle(rightX, y, "accent_sweep", c.accentSweep, v -> c.accentSweep = v);
		y = this.toggle(rightX, y, "pulsing_results", c.pulsingResults, v -> c.pulsingResults = v);
		this.toggle(rightX, y, "smooth_progress", c.smoothProgress, v -> c.smoothProgress = v);

		// bottom row: master switch, reset, done
		int buttonsY = Math.min(this.height - 28, TOP + 8 * ROW + 6);
		int third = (COLUMN_W * 2 + 10 - 10) / 3;
		CycleButton<Boolean> master = CycleButton.onOffBuilder(c.enabled)
			.create(leftX, buttonsY, third, 20, Component.translatable("modern_workstations.settings.enabled"), (b, v) -> {
				c.enabled = v;
				this.updateActive();
			});
		master.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.translatable("modern_workstations.settings.enabled.tooltip")));
		this.addRenderableWidget(master);
		this.addRenderableWidget(Button.builder(Component.translatable("modern_workstations.settings.reset"), b -> {
			Config fresh = new Config();
			copy(fresh, Config.get());
			this.rebuildWidgets();
		}).bounds(leftX + third + 5, buttonsY, third, 20).build());
		this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose()).bounds(leftX + (third + 5) * 2, buttonsY, third, 20).build());
		this.updateActive();
	}

	/** With the master switch off, every other option is greyed out. */
	private void updateActive() {
		boolean on = Config.get().enabled;
		for (var widget : this.options) {
			widget.active = on;
		}
	}

	private static void copy(Config from, Config to) {
		to.workstations = from.workstations;
		to.storage = from.storage;
		to.inventory = from.inventory;
		to.recipeBook = from.recipeBook;
		to.brewingGuide = from.brewingGuide;
		to.pauseMenu = from.pauseMenu;
		to.titleMenu = from.titleMenu;
		to.enabled = from.enabled;
		to.optionsMenus = from.optionsMenus;
		to.theme = from.theme;
		to.accent = from.accent;
		to.opacity = from.opacity;
		to.highlight = from.highlight;
		to.accentSweep = from.accentSweep;
		to.pulsingResults = from.pulsingResults;
		to.smoothProgress = from.smoothProgress;
	}

	private int toggle(int x, int y, String key, boolean value, Consumer<Boolean> setter) {
		CycleButton<Boolean> button = CycleButton.onOffBuilder(value)
			.create(x, y, COLUMN_W, 20, Component.translatable("modern_workstations.settings." + key), (b, v) -> setter.accept(v));
		button.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.translatable("modern_workstations.settings." + key + ".tooltip")));
		this.addRenderableWidget(button);
		this.options.add(button);
		return y + ROW;
	}

	private <T> int cycle(int x, int y, String key, List<T> values, T value, Function<T, Component> label, Consumer<T> setter) {
		CycleButton<T> button = CycleButton.builder(label, value)
			.withValues(values)
			.create(x, y, COLUMN_W, 20, Component.translatable("modern_workstations.settings." + key), (b, v) -> setter.accept(v));
		button.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.translatable("modern_workstations.settings." + key + ".tooltip")));
		this.addRenderableWidget(button);
		this.options.add(button);
		return y + ROW;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		int leftX = this.width / 2 - COLUMN_W - 5;
		int panelW = COLUMN_W * 2 + 10 + 20;
		int panelTop = 8;
		int panelBottom = Math.min(this.height - 28, TOP + 8 * ROW + 6) + 30;
		ModernGui.drawFrame(graphics, leftX - 10, panelTop, panelW, panelBottom - panelTop, MenuStyle.accent());
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		graphics.centeredText(this.font, this.title, this.width / 2, 15, 0xFFFFFFFF);
		int leftX = this.width / 2 - COLUMN_W - 5;
		int rightX = this.width / 2 + 5;
		graphics.text(this.font, Component.translatable("modern_workstations.settings.section.restyle"), leftX + 2, TOP - 11, 0xFF8E9AAB, false);
		graphics.text(this.font, Component.translatable("modern_workstations.settings.section.look"), rightX + 2, TOP - 11, 0xFF8E9AAB, false);
	}

	@Override
	public void onClose() {
		Config.get().save();
		this.minecraft.gui.setScreen(this.parent);
	}
}
