package dev.modernworkstations;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.predicates.PotionsPredicate;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.packs.PackType;
import net.minecraft.util.Util;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.BrewingRecipe;
import net.minecraft.world.item.crafting.PotionIngredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipePropertySet;
import org.jspecify.annotations.Nullable;

/**
 * A read-only potion recipe guide shown beside the brewing stand. It never sends anything to
 * the server: it only reads recipes (from the singleplayer server, or the game's built-in
 * vanilla data when on a server) and the items you can already see.
 */
public final class BrewingGuide {
	/** Remembered while the game runs, so the guide stays as the player left it. */
	public static boolean open = true;

	public static final int GAP = 4;
	public static final int MAX_WIDTH = 176;
	public static final int MIN_WIDTH = 104;
	private static final int HEADER = 28;
	private static final int ROW_H = 20;
	private static final int BUTTON = 12;

	private record Entry(BrewingRecipe recipe, ItemStack input, List<ItemStack> reagents, ItemStack output, boolean baseBottle, String badge) {
	}

	private enum Mode {
		BOTTLES("modern_workstations.guide.mode.bottles"),
		INGREDIENT("modern_workstations.guide.mode.ingredient"),
		ALL("modern_workstations.guide.mode.all");

		final String key;

		Mode(String key) {
			this.key = key;
		}
	}

	private static @Nullable List<Entry> cache;
	private static @Nullable Object cacheKey;

	private final BrewingStandMenu menu;
	private int x;
	private int y;
	private int w;
	private int h;
	private int buttonX;
	private int buttonY;
	private int scroll;
	private boolean visible;

	public BrewingGuide(BrewingStandMenu menu) {
		this.menu = menu;
	}

	// ---- layout -----------------------------------------------------------------------

	/** Width the guide gets on a screen this wide, or 0 if it does not fit. */
	public static int widthFor(int screenWidth, int imageWidth) {
		int room = screenWidth - imageWidth - GAP - 4;
		return room >= MIN_WIDTH ? Math.min(MAX_WIDTH, room) : 0;
	}

	public void layout(int leftPos, int topPos, int imageWidth, int imageHeight, int guideWidth) {
		this.visible = open && guideWidth > 0;
		this.x = leftPos + imageWidth + GAP;
		this.y = topPos;
		this.w = guideWidth;
		this.h = imageHeight;
		this.buttonX = leftPos + imageWidth - BUTTON - 4;
		this.buttonY = topPos + 4;
	}

	public boolean isOverButton(double mx, double my) {
		return mx >= this.buttonX && mx < this.buttonX + BUTTON && my >= this.buttonY && my < this.buttonY + BUTTON;
	}

	public boolean isOverGuide(double mx, double my) {
		return this.visible && mx >= this.x && mx < this.x + this.w && my >= this.y && my < this.y + this.h;
	}

	public boolean scroll(double scrollY) {
		this.scroll -= (int) Math.signum(scrollY);
		return true;
	}

	// ---- recipe loading ---------------------------------------------------------------

	private static List<Entry> entries() {
		Minecraft mc = Minecraft.getInstance();
		IntegratedServer server = mc.getSingleplayerServer();
		Object key = server != null ? server.getRecipeManager() : mc.level;
		if (cache == null || cacheKey != key) {
			cache = load(mc, server);
			cacheKey = key;
		}
		return cache;
	}

	/** Number of recipes the multiplayer fallback reads from the built-in vanilla data (used by the visual test). */
	public static int builtinRecipeCount() {
		return load(Minecraft.getInstance(), null).size();
	}

	private static List<Entry> load(Minecraft mc, @Nullable IntegratedServer server) {
		List<BrewingRecipe> recipes = new ArrayList<>();
		if (server != null) {
			// singleplayer: the real recipe list, including any datapack recipes
			for (RecipeHolder<?> holder : server.getRecipeManager().getRecipes()) {
				if (holder.value() instanceof BrewingRecipe recipe) {
					recipes.add(recipe);
				}
			}
		} else if (mc.level != null) {
			// multiplayer: servers don't send recipes, so use the game's built-in vanilla ones and
			// drop any whose reagent the server says isn't a brewing reagent
			RegistryOps<JsonElement> ops = mc.level.registryAccess().createSerializationContext(JsonOps.INSTANCE);
			RecipePropertySet reagents = mc.level.recipeAccess().propertySet(RecipePropertySet.BREWING_REAGENTS);
			mc.getVanillaPackResources().fullResources().listResources(PackType.SERVER_DATA, "minecraft", "recipe/brewing", (id, supplier) -> {
				try (InputStream in = supplier.get(); Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
					JsonElement json = JsonParser.parseReader(reader);
					BrewingRecipe.MAP_CODEC.codec().parse(ops, json).result().ifPresent(recipe -> {
						if (reagents.test(firstStack(recipe.getReagent()))) {
							recipes.add(recipe);
						}
					});
				} catch (Exception ignored) {
					// a broken file only hides that one recipe from the guide
				}
			});
		}

		List<Entry> out = new ArrayList<>();
		for (BrewingRecipe recipe : recipes) {
			ItemStack input = firstStack(recipe.getInput());
			List<ItemStack> reagentStacks = recipe.getReagent().ingredient().items().map(ItemStack::new).toList();
			ItemStack output = recipe.getOutput().create();
			if (input.isEmpty() || reagentStacks.isEmpty() || output.isEmpty()) {
				continue;
			}
			out.add(new Entry(recipe, input, reagentStacks, output, input.is(Items.POTION), badge(output)));
		}
		out.sort(Comparator.comparing((Entry e) -> e.output.getHoverName().getString()).thenComparing(e -> e.reagents.getFirst().getHoverName().getString()));
		return List.copyOf(out);
	}

	/** "+" for longer-lasting and "II" for stronger potions, since vanilla gives them the same name. */
	private static String badge(ItemStack stack) {
		PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
		if (contents == null) {
			return "";
		}
		String path = contents.potion().flatMap(Holder::unwrapKey).map(key -> key.identifier().getPath()).orElse("");
		if (path.startsWith("strong_")) {
			return "II";
		}
		return path.startsWith("long_") ? "+" : "";
	}

	/** A display stack for a potion ingredient: its first item, with its first potion if it has one. */
	private static ItemStack firstStack(PotionIngredient ingredient) {
		Optional<Holder<Item>> item = ingredient.ingredient().items().findFirst();
		if (item.isEmpty()) {
			return ItemStack.EMPTY;
		}
		Optional<Holder<Potion>> potion = ingredient.potions().flatMap(PotionsPredicate::potions).flatMap(BrewingGuide::first);
		return potion.map(p -> PotionContents.createItemStack(item.get().value(), p)).orElseGet(() -> new ItemStack(item.get()));
	}

	private static <T> Optional<Holder<T>> first(HolderSet<T> set) {
		return set.stream().findFirst();
	}

	// ---- filtering --------------------------------------------------------------------

	private record View(Mode mode, List<Entry> rows, boolean[] brewable) {
	}

	private View view() {
		List<ItemStack> bottles = new ArrayList<>();
		for (int i = 0; i < 3; i++) {
			ItemStack stack = this.menu.getSlot(i).getItem();
			if (!stack.isEmpty()) {
				bottles.add(stack);
			}
		}
		ItemStack ingredient = this.menu.getSlot(3).getItem();
		List<ItemStack> inventory = new ArrayList<>();
		for (Slot slot : this.menu.slots) {
			Slot.Section section = slot.getSection();
			if ((section == Slot.Section.INVENTORY || section == Slot.Section.HOTBAR) && slot.hasItem()) {
				inventory.add(slot.getItem());
			}
		}

		Mode mode;
		List<Entry> rows = new ArrayList<>();
		if (!bottles.isEmpty()) {
			mode = Mode.BOTTLES;
			for (Entry e : entries()) {
				if (anyMatch(e.recipe.getInput(), bottles)) {
					rows.add(e);
				}
			}
		} else if (!ingredient.isEmpty()) {
			mode = Mode.INGREDIENT;
			for (Entry e : entries()) {
				if (e.recipe.getReagent().test(ingredient)) {
					rows.add(e);
				}
			}
		} else {
			mode = Mode.ALL;
			for (Entry e : entries()) {
				if (e.baseBottle) {
					rows.add(e);
				}
			}
		}

		// brewable right now: an input bottle is in the stand (or, with an empty stand, in your
		// inventory) and the reagent is in the ingredient slot or your inventory
		List<ItemStack> inputSources = bottles.isEmpty() ? inventory : bottles;
		List<Entry> ready = new ArrayList<>();
		List<Entry> rest = new ArrayList<>();
		for (Entry e : rows) {
			boolean hasInput = anyMatch(e.recipe.getInput(), inputSources);
			boolean hasReagent = e.recipe.getReagent().test(ingredient) || anyMatch(e.recipe.getReagent(), inventory);
			(hasInput && hasReagent ? ready : rest).add(e);
		}
		List<Entry> sorted = new ArrayList<>(ready);
		sorted.addAll(rest);
		boolean[] brewable = new boolean[sorted.size()];
		for (int i = 0; i < ready.size(); i++) {
			brewable[i] = true;
		}
		return new View(mode, sorted, brewable);
	}

	private static boolean anyMatch(PotionIngredient ingredient, List<ItemStack> stacks) {
		for (ItemStack stack : stacks) {
			if (ingredient.test(stack)) {
				return true;
			}
		}
		return false;
	}

	// ---- rendering --------------------------------------------------------------------

	public void render(GuiGraphicsExtractor g, Font font, int accent) {
		int mx = g.mouseX();
		int my = g.mouseY();
		this.renderButton(g, accent, mx, my);
		if (!this.visible) {
			return;
		}

		View view = this.view();
		ModernGui.drawFrame(g, this.x, this.y, this.w, this.h, accent);

		g.text(font, Component.translatable("modern_workstations.guide.title"), this.x + 6, this.y + 6, ModernGui.LABEL, false);
		String count = String.valueOf(view.rows.size());
		g.text(font, count, this.x + this.w - 6 - font.width(count), this.y + 6, 0xFF7D8796, false);
		Component modeText = view.mode == Mode.INGREDIENT
			? Component.translatable(view.mode.key, this.menu.getSlot(3).getItem().getHoverName())
			: Component.translatable(view.mode.key);
		String modeString = ellipsize(font, modeText.getString(), this.w - 12);
		g.text(font, modeString, this.x + 6, this.y + 16, 0xFF8E9AAB, false);

		int listTop = this.y + HEADER;
		int listH = this.h - HEADER - 5;
		int visibleRows = Math.max(1, listH / ROW_H);
		int maxScroll = Math.max(0, view.rows.size() - visibleRows);
		this.scroll = Math.clamp(this.scroll, 0, maxScroll);

		if (view.rows.isEmpty()) {
			String none = Component.translatable("modern_workstations.guide.none").getString();
			g.text(font, none, this.x + (this.w - font.width(none)) / 2, listTop + 20, 0xFF7D8796, false);
			return;
		}

		int rowW = this.w - 10 - (maxScroll > 0 ? 4 : 0);
		long now = Util.getMillis();
		for (int i = 0; i < visibleRows && i + this.scroll < view.rows.size(); i++) {
			int index = i + this.scroll;
			Entry e = view.rows.get(index);
			boolean ready = view.brewable[index];
			int rx = this.x + 5;
			int ry = listTop + i * ROW_H;
			boolean hovered = mx >= rx && mx < rx + rowW && my >= ry && my < ry + ROW_H - 1;

			int bg = ready ? Paint.withAlpha(accent, hovered ? 0.30F : 0.18F) : Paint.argb(hovered ? 70 : (i % 2 == 0 ? 40 : 22), 0x000000);
			Paint.roundRect(g, rx, ry, rowW, ROW_H - 1, bg);
			if (ready) {
				g.fill(rx, ry + 2, rx + 2, ry + ROW_H - 3, 0xFF000000 | accent);
			}

			ItemStack reagent = e.reagents.get((int) ((now / 1000L) % e.reagents.size()));
			int ix = rx + 4;
			int iy = ry + 1;
			g.item(e.input, ix, iy);
			g.fill(ix + 17, iy + 7, ix + 22, iy + 8, 0xFF7D8796);
			g.fill(ix + 19, iy + 5, ix + 20, iy + 10, 0xFF7D8796);
			g.item(reagent, ix + 23, iy);
			Paint.arrow(g, ix + 40, iy + 4, 7, 7, ready ? 0xFF000000 | accent : 0xFF5A6372, Float.MAX_VALUE);
			g.item(e.output, ix + 48, iy);
			if (!e.badge.isEmpty()) {
				int bw = font.width(e.badge);
				g.text(font, e.badge, ix + 48 + 17 - bw, iy + 9, 0xFFFFD866, true);
			}

			int textX = ix + 67;
			int textW = rx + rowW - textX - 3;
			if (textW > 10) {
				int color = ready ? 0xFFFFFFFF : ModernGui.LABEL;
				String[] lines = wrap(font, e.output.getHoverName().getString(), textW);
				if (lines[1].isEmpty()) {
					g.text(font, lines[0], textX, ry + 6, color, false);
				} else {
					g.text(font, lines[0], textX, ry + 1, color, false);
					g.text(font, lines[1], textX, ry + 10, color, false);
				}
			}

			if (hovered) {
				ItemStack tip = mx < ix + 16 ? e.input : mx < ix + 40 ? reagent : e.output;
				g.setTooltipForNextFrame(font, tip, mx, my);
			}
		}

		if (maxScroll > 0) {
			int trackX = this.x + this.w - 7;
			int trackH = visibleRows * ROW_H - 1;
			Paint.roundRect(g, trackX, listTop, 3, trackH, Paint.argb(90, 0x000000));
			int thumbH = Math.max(8, trackH * visibleRows / view.rows.size());
			int thumbY = listTop + (trackH - thumbH) * this.scroll / maxScroll;
			Paint.roundRect(g, trackX, thumbY, 3, thumbH, Paint.withAlpha(accent, 0.8F));
		}
	}

	private void renderButton(GuiGraphicsExtractor g, int accent, int mx, int my) {
		boolean hovered = this.isOverButton(mx, my);
		int bx = this.buttonX;
		int by = this.buttonY;
		ModernGui.well(g, bx, by, BUTTON, BUTTON);
		if (hovered) {
			Paint.roundOutline(g, bx, by, BUTTON, BUTTON, Paint.withAlpha(accent, 0.9F));
		}
		// a tiny open book
		int page = open ? 0xFF000000 | accent : 0xFF7D8796;
		g.fill(bx + 2, by + 3, bx + 6, by + 9, page);
		g.fill(bx + 6, by + 3, bx + 10, by + 9, page);
		g.fill(bx + 5, by + 3, bx + 7, by + 9, Paint.darken(page & 0xFFFFFF, 0.45F));
		g.fill(bx + 3, by + 5, bx + 5, by + 6, Paint.argb(150, 0xFFFFFF));
		g.fill(bx + 7, by + 5, bx + 9, by + 6, Paint.argb(150, 0xFFFFFF));
		if (hovered) {
			g.setTooltipForNextFrame(
				Minecraft.getInstance().font,
				Component.translatable(open ? "modern_workstations.guide.hide" : "modern_workstations.guide.show"),
				mx,
				my
			);
		}
	}

	/** Greedy two-line word wrap; the second line is shortened with an ellipsis if needed. */
	private static String[] wrap(Font font, String text, int width) {
		if (font.width(text) <= width) {
			return new String[] {text, ""};
		}
		String[] words = text.split(" ");
		StringBuilder first = new StringBuilder();
		int i = 0;
		while (i < words.length) {
			String next = first.isEmpty() ? words[i] : first + " " + words[i];
			if (font.width(next) > width) {
				break;
			}
			first.setLength(0);
			first.append(next);
			i++;
		}
		if (first.isEmpty()) {
			return new String[] {ellipsize(font, text, width), ""};
		}
		String rest = String.join(" ", java.util.Arrays.copyOfRange(words, i, words.length));
		return new String[] {first.toString(), ellipsize(font, rest, width)};
	}

	private static String ellipsize(Font font, String text, int width) {
		if (font.width(text) <= width) {
			return text;
		}
		return font.plainSubstrByWidth(text, Math.max(0, width - font.width("…"))) + "…";
	}
}
