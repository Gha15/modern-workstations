package dev.modernworkstations;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.Identifier;

/**
 * The mod's own sprite art lives in the modern_workstations namespace and is swapped in for the
 * matching vanilla sprite only while that part of the UI is enabled. Turning a part off in the
 * settings gives you the untouched vanilla sprite back, and resource packs are never overridden.
 */
public final class SpriteSwap {
	private SpriteSwap() {
	}

	private static final Set<String> PATHS = Set.of(
		"container/anvil/text_field",
		"container/anvil/text_field_disabled",
		"container/creative_inventory/scroller",
		"container/creative_inventory/scroller_disabled",
		"container/creative_inventory/tab_bottom_selected_1",
		"container/creative_inventory/tab_bottom_selected_2",
		"container/creative_inventory/tab_bottom_selected_3",
		"container/creative_inventory/tab_bottom_selected_4",
		"container/creative_inventory/tab_bottom_selected_5",
		"container/creative_inventory/tab_bottom_selected_6",
		"container/creative_inventory/tab_bottom_selected_7",
		"container/creative_inventory/tab_bottom_unselected_1",
		"container/creative_inventory/tab_bottom_unselected_2",
		"container/creative_inventory/tab_bottom_unselected_3",
		"container/creative_inventory/tab_bottom_unselected_4",
		"container/creative_inventory/tab_bottom_unselected_5",
		"container/creative_inventory/tab_bottom_unselected_6",
		"container/creative_inventory/tab_bottom_unselected_7",
		"container/creative_inventory/tab_top_selected_1",
		"container/creative_inventory/tab_top_selected_2",
		"container/creative_inventory/tab_top_selected_3",
		"container/creative_inventory/tab_top_selected_4",
		"container/creative_inventory/tab_top_selected_5",
		"container/creative_inventory/tab_top_selected_6",
		"container/creative_inventory/tab_top_selected_7",
		"container/creative_inventory/tab_top_unselected_1",
		"container/creative_inventory/tab_top_unselected_2",
		"container/creative_inventory/tab_top_unselected_3",
		"container/creative_inventory/tab_top_unselected_4",
		"container/creative_inventory/tab_top_unselected_5",
		"container/creative_inventory/tab_top_unselected_6",
		"container/creative_inventory/tab_top_unselected_7",
		"container/enchanting_table/enchantment_slot",
		"container/enchanting_table/enchantment_slot_disabled",
		"container/enchanting_table/enchantment_slot_highlighted",
		"container/loom/pattern",
		"container/loom/pattern_highlighted",
		"container/loom/pattern_selected",
		"container/loom/scroller",
		"container/loom/scroller_disabled",
		"container/stonecutter/recipe",
		"container/stonecutter/recipe_highlighted",
		"container/stonecutter/recipe_selected",
		"container/stonecutter/scroller",
		"container/stonecutter/scroller_disabled",
		"recipe_book/overlay_recipe",
		"recipe_book/slot_craftable",
		"recipe_book/slot_many_craftable",
		"recipe_book/slot_many_uncraftable",
		"recipe_book/slot_uncraftable",
		"recipe_book/tab",
		"recipe_book/tab_selected",
		"icon/settings",
		"widget/scroller",
		"widget/scroller_background"
	);

	private static final Map<Identifier, Identifier> CACHE = new HashMap<>();

	/** Tint that moves the mod's slate-coloured sprite art to the chosen theme (white for Slate). */
	public static int themeTint() {
		Config.Theme theme = Config.get().theme;
		int base = Config.Theme.SLATE.top;
		int r = channel(theme.top >> 16, base >> 16);
		int g = channel(theme.top >> 8, base >> 8);
		int b = channel(theme.top, base);
		return 0xFF000000 | (r << 16) | (g << 8) | b;
	}

	private static int channel(int value, int base) {
		value &= 0xFF;
		base &= 0xFF;
		return Math.min(255, Math.round(255.0F * value / Math.max(1, base)));
	}

	public static Identifier swap(Identifier id) {
		if (!"minecraft".equals(id.getNamespace())) {
			return id;
		}
		String path = id.getPath();
		if (!PATHS.contains(path) || !enabled(path)) {
			return id;
		}
		return CACHE.computeIfAbsent(id, i -> Identifier.fromNamespaceAndPath("modern_workstations", i.getPath()));
	}

	private static boolean enabled(String path) {
		Config config = Config.get();
		if (!config.enabled) {
			return false;
		}
		if (path.startsWith("container/creative_inventory/")) {
			return config.inventory;
		}
		if (path.startsWith("widget/")) {
			return MenuStyle.currentIsStyledOptionsScreen();
		}
		if (path.startsWith("recipe_book/")) {
			return config.recipeBook && ModernGui.isCurrentScreenStyled();
		}
		return config.workstations;
	}
}
