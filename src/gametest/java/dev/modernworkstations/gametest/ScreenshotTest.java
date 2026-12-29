package dev.modernworkstations.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.block.state.BlockState;

/** Opens each workstation on a real block in a test world and screenshots it. */
public class ScreenshotTest implements FabricClientGameTest {
	private static final String[][] STATIONS = {
		// name, block, setup commands (relative to the block position "P")
		{"crafting_table", "crafting_table"},
		{"furnace", "furnace", "item replace block P container.0 with raw_iron 16", "item replace block P container.1 with coal 8"},
		{"blast_furnace", "blast_furnace", "item replace block P container.0 with raw_gold 16", "item replace block P container.1 with coal 8"},
		{"smoker", "smoker", "item replace block P container.0 with beef 16", "item replace block P container.1 with coal 8"},
		{"anvil", "anvil"},
		{"smithing_table", "smithing_table"},
		{"grindstone", "grindstone"},
		{"stonecutter", "stonecutter"},
		{"loom", "loom"},
		{"cartography_table", "cartography_table"},
		{"enchanting_table", "enchanting_table"},
		{"chest", "chest", "item replace block P container.0 with oak_log 32", "item replace block P container.13 with diamond 3"},
		{"double_chest", "chest[type=left]", "setblock P2 chest[type=right]", "item replace block P container.4 with emerald 7"},
		{"shulker_box", "purple_shulker_box", "item replace block P container.2 with ender_pearl 16"},
		{"hopper", "hopper", "item replace block P container.1 with iron_ingot 5"},
		{"dispenser", "dispenser", "item replace block P container.4 with arrow 64"},
		{"crafter", "crafter", "item replace block P container.0 with oak_planks 1"},
		{"brewing_stand", "brewing_stand",
			"item replace block P container.0 with potion[potion_contents={potion:\"minecraft:water\"}]",
			"item replace block P container.1 with potion[potion_contents={potion:\"minecraft:water\"}]",
			"item replace block P container.2 with potion[potion_contents={potion:\"minecraft:water\"}]",
			"item replace block P container.3 with nether_wart 4",
			"item replace block P container.4 with blaze_powder 3"},
	};

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getServer().runCommand("gamemode creative @a");
			world.getServer().runCommand("time set noon");
			// some inventory content so the slot styling is visible with items
			world.getServer().runCommand("give @a diamond_sword");
			world.getServer().runCommand("give @a oak_planks 64");
			world.getServer().runCommand("give @a iron_ingot 23");
			world.getServer().runCommand("give @a lapis_lazuli 12");
			world.getServer().runCommand("give @a stone 64");
			world.getServer().runCommand("give @a white_banner 2");
			world.getServer().runCommand("give @a red_dye 5");
			world.getServer().runCommand("give @a map 3");
			world.getServer().runCommand("give @a enchanted_book");
			context.waitTicks(20);

			int i = 0;
			for (String[] station : STATIONS) {
				BlockPos pos = new BlockPos(2 + i * 2, 100, 2);
				i++;
				String p = pos.getX() + " " + pos.getY() + " " + pos.getZ();
				world.getServer().runCommand("tp @a " + pos.getX() + " " + (pos.getY() + 1) + " " + (pos.getZ() + 2));
				world.getServer().runCommand("fill " + (pos.getX() - 1) + " " + (pos.getY() - 1) + " " + (pos.getZ() - 1) + " " + (pos.getX() + 1) + " " + (pos.getY() - 1) + " " + (pos.getZ() + 3) + " stone");
				context.waitTicks(5);
				world.getServer().runCommand("setblock " + p + " " + station[1]);
				for (int c = 2; c < station.length; c++) {
					String p2 = (pos.getX() - 1) + " " + pos.getY() + " " + pos.getZ();
					world.getServer().runCommand(station[c].replace("P2", p2).replace("P", p));
				}
				world.getServer().runOnServer(server -> {
					ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
					ServerLevel level = (ServerLevel) player.level();
					BlockState state = level.getBlockState(pos);
					MenuProvider provider = state.getMenuProvider(level, pos);
					player.openMenu(provider);
					// put a few items into the first slots of the station so the screen has content
					if (station[0].equals("crafting_table")) {
						player.containerMenu.getSlot(1).set(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.OAK_PLANKS, 1));
						player.containerMenu.getSlot(4).set(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.OAK_PLANKS, 1));
						player.containerMenu.broadcastChanges();
					}
					if (station[0].equals("stonecutter") || station[0].equals("anvil") || station[0].equals("grindstone")) {
						net.minecraft.world.item.Item item = station[0].equals("stonecutter")
							? net.minecraft.world.item.Items.STONE : net.minecraft.world.item.Items.DIAMOND_SWORD;
						player.containerMenu.getSlot(0).set(new net.minecraft.world.item.ItemStack(item, station[0].equals("stonecutter") ? 12 : 1));
						player.containerMenu.slotsChanged(player.containerMenu.getSlot(0).container);
						player.containerMenu.broadcastChanges();
					}
					if (station[0].equals("loom")) {
						player.containerMenu.getSlot(0).set(new net.minecraft.world.item.ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.withDefaultNamespace("white_banner"))));
						player.containerMenu.getSlot(1).set(new net.minecraft.world.item.ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.withDefaultNamespace("red_dye"))));
						player.containerMenu.slotsChanged(player.containerMenu.getSlot(0).container);
						player.containerMenu.broadcastChanges();
					}
					if (station[0].equals("enchanting_table")) {
						player.containerMenu.getSlot(0).set(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_SWORD));
						player.containerMenu.getSlot(1).set(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.LAPIS_LAZULI, 3));
						player.containerMenu.slotsChanged(player.containerMenu.getSlot(0).container);
						player.containerMenu.broadcastChanges();
					}
				});
				context.waitFor(mc -> mc.gui.screen() instanceof AbstractContainerScreen<?>);
				context.waitTicks(station[0].contains("furnace") || station[0].equals("smoker") || station[0].equals("brewing_stand") ? 60 : 15);

				// hover the first player-inventory slot to show the highlight
				double[] cursor = context.computeOnClient(mc -> {
					AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) mc.gui.screen();
					int left = (screen.width - 176) / 2;
					int top = (screen.height - 166) / 2;
					Slot target = null;
					for (Slot s : screen.getMenu().slots) {
						if (s.getSection() == Slot.Section.INVENTORY) {
							target = s;
							break;
						}
					}
					double scale = mc.getWindow().getGuiScale();
					return new double[] {(left + target.x + 8) * scale, (top + target.y + 8) * scale};
				});
				context.getInput().setCursorPos(cursor[0], cursor[1]);
				context.waitTicks(5);
				context.takeScreenshot("mw_" + station[0]);
				context.runOnClient(mc -> mc.player.closeContainer());
				context.waitTicks(3);
			}

			// ---- brewing recipe guide ----
			int builtin = context.computeOnClient(mc -> dev.modernworkstations.BrewingGuide.builtinRecipeCount());
			log("built-in vanilla brewing recipes read: " + builtin);
			check(builtin > 100, "built-in vanilla brewing recipes missing: " + builtin);

			BlockPos stand = new BlockPos(60, 100, 2);
			String sp = stand.getX() + " " + stand.getY() + " " + stand.getZ();
			world.getServer().runCommand("clear @a");
			world.getServer().runCommand("tp @a " + stand.getX() + " " + (stand.getY() + 1) + " " + (stand.getZ() + 2));
			world.getServer().runCommand("fill " + (stand.getX() - 1) + " 99 1 " + (stand.getX() + 1) + " 99 5 stone");
			context.waitTicks(5);
			world.getServer().runCommand("setblock " + sp + " brewing_stand");
			world.getServer().runCommand("give @a potion[potion_contents={potion:\"minecraft:awkward\"}] 1");
			world.getServer().runCommand("give @a potion[potion_contents={potion:\"minecraft:awkward\"}] 1");
			world.getServer().runCommand("give @a potion[potion_contents={potion:\"minecraft:water\"}] 1");
			world.getServer().runCommand("give @a sugar 5");
			world.getServer().runCommand("give @a nether_wart 8");
			world.getServer().runCommand("give @a blaze_powder 4");
			context.waitTicks(5);
			openStand(context, world, stand);
			double scale = context.computeOnClient(mc -> mc.getWindow().getGuiScale());

			// 1) placing by hand still works with the guide open: pick up the water bottle, put it in bottle slot 0
			int[] water = slotPos(context, s -> s.getSection() == net.minecraft.world.inventory.Slot.Section.HOTBAR
				&& s.getItem().getHoverName().getString().contains("Water"));
			int[] bottle0 = slotPos(context, s -> s.index == 0);
			log("water at " + water[0] + "," + water[1] + " bottle0 at " + bottle0[0] + "," + bottle0[1] + " scale " + scale);
			click(context, scale, water[0], water[1]);
			log("after pickup: carried=" + context.computeOnClient(mc -> ((AbstractContainerScreen<?>) mc.gui.screen()).getMenu().getCarried().toString())
				+ " hovered=" + context.computeOnClient(mc -> String.valueOf(mc.mouseHandler.getScaledXPos(mc.getWindow())) + "," + mc.mouseHandler.getScaledYPos(mc.getWindow())));
			click(context, scale, bottle0[0], bottle0[1]);
			context.waitTicks(10);
			log("after place: carried=" + context.computeOnClient(mc -> ((AbstractContainerScreen<?>) mc.gui.screen()).getMenu().getCarried().toString())
				+ " slot0=" + context.computeOnClient(mc -> ((AbstractContainerScreen<?>) mc.gui.screen()).getMenu().getSlot(0).getItem().toString()));
			boolean placed = context.computeOnClient(mc -> ((AbstractContainerScreen<?>) mc.gui.screen()).getMenu().getSlot(0).hasItem());
			log("manual placement into bottle slot: " + placed);
			check(placed, "could not place a bottle by hand with the guide open");
			hover(context, scale, guideX(context) + 80, top(context) + 44 + 8);
			context.takeScreenshot("mw_guide_bottles");
			// take it back out (pick up, put back where it was) so the stand is empty again
			click(context, scale, bottle0[0], bottle0[1]);
			click(context, scale, water[0], water[1]);
			context.waitTicks(10);

			// 2) search: click the box, type, E must not close the screen
			click(context, scale, guideX(context) + 20, top(context) + 22);
			context.getInput().typeChars("swiftness");
			// a real "e" key press: the key event (inventory key) plus the typed character
			context.getInput().pressKey(options -> options.keyInventory);
			context.getInput().typeChars("e");
			context.waitTicks(5);
			boolean stillOpen = context.computeOnClient(mc -> mc.gui.screen() instanceof AbstractContainerScreen<?>);
			String typed = context.computeOnClient(mc -> searchValue(mc));
			log("search text='" + typed + "' screen still open after E: " + stillOpen);
			check(stillOpen && typed.equals("swiftnesse"), "search box did not capture typing");
			context.runOnClient(mc -> searchBox(mc).setValue("swift"));
			hover(context, scale, guideX(context) + 80, top(context) + 44 + 8);
			context.waitTicks(3);
			context.takeScreenshot("mw_guide_search");

			// 3) click the first recipe (Awkward + Sugar -> Swiftness): fills bottles and ingredient
			click(context, scale, guideX(context) + 80, top(context) + 44 + 8);
			context.waitTicks(10);
			int[] filled = context.computeOnClient(mc -> {
				var menu = ((AbstractContainerScreen<?>) mc.gui.screen()).getMenu();
				int bottles = 0;
				for (int b = 0; b < 3; b++) {
					if (menu.getSlot(b).hasItem()) bottles++;
				}
				return new int[] {bottles, menu.getSlot(3).getItem().getCount()};
			});
			log("click-to-fill: bottles=" + filled[0] + " ingredient count=" + filled[1]);
			check(filled[0] == 2 && filled[1] == 5, "click-to-fill did not move the bottles and sugar");
			context.runOnClient(mc -> searchBox(mc).setValue(""));
			context.getInput().setCursorPos(5, 5);
			context.waitTicks(40);
			context.takeScreenshot("mw_guide_filled");

			// 4) close with the x button, reopen with the book button
			click(context, scale, guideX(context) + guideW(context) - 14 + 5, top(context) + 4 + 5);
			context.waitTicks(3);
			boolean closed = context.computeOnClient(mc -> !dev.modernworkstations.BrewingGuide.open);
			int leftAfter = context.computeOnClient(mc -> acc(mc).modernWorkstations$leftPos());
			int centred = context.computeOnClient(mc -> (mc.gui.screen().width - 176) / 2);
			log("close button: closed=" + closed + " leftPos=" + leftAfter + " centred=" + centred);
			check(closed && leftAfter == centred, "close button did not hide the guide");
			context.takeScreenshot("mw_guide_hidden");
			int[] p0 = context.computeOnClient(mc -> new int[] {acc(mc).modernWorkstations$leftPos(), acc(mc).modernWorkstations$topPos()});
			click(context, scale, p0[0] + 176 - 16 + 6, p0[1] + 4 + 6);
			context.waitTicks(3);
			check(context.computeOnClient(mc -> dev.modernworkstations.BrewingGuide.open), "book button did not reopen the guide");

			// 5) E with nothing focused closes the screen as normal
			context.getInput().pressKey(options -> options.keyInventory);
			context.waitTicks(5);
			boolean closedScreen = context.computeOnClient(mc -> !(mc.gui.screen() instanceof AbstractContainerScreen<?>));
			log("E closes the brewing stand: " + closedScreen);
			check(closedScreen, "E did not close the brewing stand");

			// ---- player inventory with the recipe book ----
			world.getServer().runCommand("gamemode survival @a");
			context.waitTicks(10);
			context.setScreen(() -> new net.minecraft.client.gui.screens.inventory.InventoryScreen(net.minecraft.client.Minecraft.getInstance().player));
			context.waitTicks(10);
			context.getInput().setCursorPos(5, 5);
			context.takeScreenshot("mw_inventory");
			int[] book = context.computeOnClient(mc -> new int[] {acc(mc).modernWorkstations$leftPos() + 104 + 10, mc.gui.screen().height / 2 - 22 + 9});
			click(context, scale, book[0], book[1]);
			context.waitTicks(10);
			context.getInput().setCursorPos(5, 5);
			context.takeScreenshot("mw_inventory_recipe_book");
			context.runOnClient(mc -> mc.player.closeContainer());
			context.waitTicks(3);

			// ---- creative inventory: default tab, search tab, inventory tab ----
			world.getServer().runCommand("gamemode creative @a");
			context.waitTicks(10);
			context.runOnClient(mc -> mc.gui.setScreen(null));
			context.waitTicks(3);
			context.getInput().pressKey(options -> options.keyInventory);
			context.waitFor(mc -> mc.gui.screen() instanceof net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen);
			context.waitTicks(10);
			context.getInput().setCursorPos(5, 5);
			context.takeScreenshot("mw_creative");
			int[] cr = context.computeOnClient(mc -> new int[] {acc(mc).modernWorkstations$leftPos(), acc(mc).modernWorkstations$topPos()});
			click(context, scale, cr[0] + 195 - 14, cr[1] - 14);
			context.waitTicks(5);
			context.getInput().typeChars("glass");
			context.waitTicks(5);
			context.getInput().setCursorPos(5, 5);
			context.takeScreenshot("mw_creative_search");
			click(context, scale, cr[0] + 195 - 14, cr[1] + 136 + 14);
			context.waitTicks(5);
			context.getInput().setCursorPos(5, 5);
			context.takeScreenshot("mw_creative_inventory");
			context.runOnClient(mc -> mc.gui.setScreen(null));
			context.waitTicks(3);

			// ---- pause menu, settings screen, key binding, other theme ----
			context.setScreen(() -> new net.minecraft.client.gui.screens.PauseScreen(true));
			context.waitTicks(10);
			hover(context, scale, context.computeOnClient(mc -> mc.gui.screen().width / 2), context.computeOnClient(mc -> mc.gui.screen().height / 4 + 40));
			context.takeScreenshot("mw_pause");
			context.runOnClient(mc -> mc.gui.setScreen(null));
			context.waitTicks(3);
			context.getInput().pressKey(options -> dev.modernworkstations.Keys.OPEN_SETTINGS);
			context.waitTicks(5);
			boolean settingsOpen = context.computeOnClient(mc -> mc.gui.screen() instanceof dev.modernworkstations.SettingsScreen);
			log("K opens the settings: " + settingsOpen);
			check(settingsOpen, "settings key did not open the settings screen");
			context.getInput().setCursorPos(5, 5);
			context.takeScreenshot("mw_settings");
			// click every "look & motion" button once, like a player would, and report what changed
			for (int row = 0; row < 7; row++) {
				int bx = context.computeOnClient(mc -> mc.gui.screen().width / 2 + 5 + 75);
				click(context, scale, bx, 42 + row * 21 + 10);
			}
			context.waitTicks(3);
			log("after clicking: " + context.computeOnClient(mc -> {
				dev.modernworkstations.Config c = dev.modernworkstations.Config.get();
				return "theme=" + c.theme + " accent=" + c.accent + " opacity=" + c.opacity + " highlight=" + c.highlight
					+ " sweep=" + c.accentSweep + " pulse=" + c.pulsingResults + " smooth=" + c.smoothProgress;
			}));
			context.getInput().setCursorPos(5, 5);
			context.takeScreenshot("mw_settings_clicked");
			check(context.computeOnClient(mc -> {
				dev.modernworkstations.Config c = dev.modernworkstations.Config.get();
				return c.theme != dev.modernworkstations.Config.Theme.SLATE && c.accent != dev.modernworkstations.Config.Accent.PER_SCREEN
					&& c.opacity != 100 && c.highlight != dev.modernworkstations.Config.Highlight.GLOW && !c.accentSweep && !c.pulsingResults && !c.smoothProgress;
			}), "clicking the settings buttons did not change every setting");

			// Done saves; re-reading the file (as after a restart) keeps the choices
			int sx = context.computeOnClient(mc -> mc.gui.screen().width / 2 - 155);
			int sy = context.computeOnClient(mc -> Math.min(mc.gui.screen().height - 28, 42 + 8 * 21 + 6));
			click(context, scale, sx + 2 * 105 + 50, sy + 10);
			context.waitTicks(3);
			String reloaded = context.computeOnClient(mc -> {
				dev.modernworkstations.Config c = dev.modernworkstations.Config.reload();
				return c.theme + "/" + c.accent + "/" + c.opacity + "/" + c.highlight;
			});
			log("after Done + reload from file: " + reloaded);
			check(reloaded.equals("MIDNIGHT/TEAL/50/OUTLINE"), "settings were not saved");

			// a bold combination on real screens
			context.runOnClient(mc -> {
				dev.modernworkstations.Config c = dev.modernworkstations.Config.get();
				c.theme = dev.modernworkstations.Config.Theme.CRIMSON;
				c.accent = dev.modernworkstations.Config.Accent.RED;
				c.opacity = 60;
				c.highlight = dev.modernworkstations.Config.Highlight.GLOW;
				mc.gui.setScreen(new net.minecraft.client.gui.screens.inventory.CraftingScreen(
					new net.minecraft.world.inventory.CraftingMenu(0, mc.player.getInventory()), mc.player.getInventory(),
					net.minecraft.network.chat.Component.translatable("container.crafting")));
			});
			context.waitTicks(10);
			context.getInput().setCursorPos(5, 5);
			context.takeScreenshot("mw_custom_crafting");
			context.runOnClient(mc -> mc.gui.setScreen(null));
			context.waitTicks(3);
			context.getInput().pressKey(options -> options.keyInventory);
			context.waitFor(mc -> mc.gui.screen() instanceof net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen);
			context.waitTicks(10);
			context.takeScreenshot("mw_custom_creative");
			context.runOnClient(mc -> mc.gui.setScreen(null));
			context.waitTicks(3);

			// master switch: off greys out the options and restores vanilla everywhere
			context.getInput().pressKey(options -> dev.modernworkstations.Keys.OPEN_SETTINGS);
			context.waitTicks(5);
			click(context, scale, sx + 50, sy + 10);
			context.waitTicks(3);
			String master = context.computeOnClient(mc -> {
				boolean anyActive = false;
				for (var child : mc.gui.screen().children()) {
					if (child instanceof net.minecraft.client.gui.components.CycleButton<?> b && b.getY() < 42 + 8 * 21 && b.active) {
						anyActive = true;
					}
				}
				boolean styled = dev.modernworkstations.ModernGui.isStyled(new net.minecraft.client.gui.screens.inventory.CraftingScreen(
					new net.minecraft.world.inventory.CraftingMenu(0, mc.player.getInventory()), mc.player.getInventory(), net.minecraft.network.chat.Component.empty()));
				String sprite = dev.modernworkstations.SpriteSwap.swap(net.minecraft.resources.Identifier.withDefaultNamespace("container/creative_inventory/tab_top_selected_1")).toString();
				return dev.modernworkstations.Config.get().enabled + "/" + anyActive + "/" + styled + "/" + sprite
					+ "/" + dev.modernworkstations.MenuStyle.styleButtonsOn(new net.minecraft.client.gui.screens.PauseScreen(true));
			});
			log("master switch off: enabled/optionsActive/craftingStyled/creativeSprite/pauseStyled = " + master);
			check(master.equals("false/false/false/minecraft:container/creative_inventory/tab_top_selected_1/false"), "master switch did not turn everything off");
			context.getInput().setCursorPos(5, 5);
			context.takeScreenshot("mw_settings_master_off");
			click(context, scale, sx + 50, sy + 10);
			context.waitTicks(3);
			check(context.computeOnClient(mc -> dev.modernworkstations.Config.get().enabled), "master switch did not turn back on");
			context.runOnClient(mc -> {
				dev.modernworkstations.Config c = dev.modernworkstations.Config.get();
				c.theme = dev.modernworkstations.Config.Theme.AMETHYST;
				c.accent = dev.modernworkstations.Config.Accent.GOLD;
				mc.gui.setScreen(new net.minecraft.client.gui.screens.PauseScreen(true));
			});
			context.waitTicks(10);
			hover(context, scale, context.computeOnClient(mc -> mc.gui.screen().width / 2), context.computeOnClient(mc -> mc.gui.screen().height / 4 + 40));
			context.takeScreenshot("mw_pause_amethyst_gold");

			// ---- Minecraft's settings menus ----
			context.runOnClient(mc -> mc.gui.setScreen(new net.minecraft.client.gui.screens.options.OptionsScreen(null, mc.options)));
			context.waitTicks(10);
			context.getInput().setCursorPos(5, 5);
			context.takeScreenshot("mw_options");
			context.runOnClient(mc -> mc.gui.setScreen(new net.minecraft.client.gui.screens.options.VideoSettingsScreen(null, mc, mc.options)));
			context.waitTicks(10);
			hover(context, scale, context.computeOnClient(mc -> mc.gui.screen().width / 2 - 80), 60);
			context.takeScreenshot("mw_options_video");
			context.runOnClient(mc -> mc.gui.setScreen(new net.minecraft.client.gui.screens.options.SoundOptionsScreen(null, mc.options)));
			context.waitTicks(10);
			context.getInput().setCursorPos(5, 5);
			context.takeScreenshot("mw_options_sound");
			context.runOnClient(mc -> mc.gui.setScreen(new net.minecraft.client.gui.screens.options.controls.KeyBindsScreen(null, mc.options)));
			context.waitTicks(10);
			context.takeScreenshot("mw_options_keybinds");
			String styledOptions = context.computeOnClient(mc -> {
				var video = new net.minecraft.client.gui.screens.options.VideoSettingsScreen(null, mc, mc.options);
				var sound = new net.minecraft.client.gui.screens.options.SoundOptionsScreen(null, mc.options);
				var main = new net.minecraft.client.gui.screens.options.OptionsScreen(null, mc.options);
				String normal = dev.modernworkstations.MenuStyle.isStyledOptionsScreen(main) + "/" + dev.modernworkstations.MenuStyle.isStyledOptionsScreen(video)
					+ "/" + dev.modernworkstations.MenuStyle.isStyledOptionsScreen(sound);
				System.setProperty("modern_workstations.assumeSodium", "true");
				String withSodium = dev.modernworkstations.MenuStyle.isStyledOptionsScreen(main) + "/" + dev.modernworkstations.MenuStyle.isStyledOptionsScreen(video)
					+ "/" + dev.modernworkstations.MenuStyle.isStyledOptionsScreen(sound);
				return normal + " | sodium: " + withSodium;
			});
			log("options styled main/video/sound = " + styledOptions);
			check(styledOptions.equals("true/true/true | sodium: true/false/true"), "settings menus / Sodium rule wrong");
			context.runOnClient(mc -> mc.gui.setScreen(new net.minecraft.client.gui.screens.options.VideoSettingsScreen(null, mc, mc.options)));
			context.waitTicks(10);
			context.getInput().setCursorPos(5, 5);
			context.takeScreenshot("mw_options_video_with_sodium");
			context.runOnClient(mc -> {
				System.clearProperty("modern_workstations.assumeSodium");
				mc.gui.setScreen(null);
			});
			context.waitTicks(3);

			// ---- toggles: turning workstations off gives vanilla back ----
			boolean styledOn = context.computeOnClient(mc -> dev.modernworkstations.ModernGui.isStyled(new net.minecraft.client.gui.screens.inventory.CraftingScreen(
				new net.minecraft.world.inventory.CraftingMenu(0, mc.player.getInventory()), mc.player.getInventory(), net.minecraft.network.chat.Component.empty())));
			context.runOnClient(mc -> dev.modernworkstations.Config.get().workstations = false);
			boolean styledOff = context.computeOnClient(mc -> dev.modernworkstations.ModernGui.isStyled(new net.minecraft.client.gui.screens.inventory.CraftingScreen(
				new net.minecraft.world.inventory.CraftingMenu(0, mc.player.getInventory()), mc.player.getInventory(), net.minecraft.network.chat.Component.empty())));
			String sprite = context.computeOnClient(mc -> dev.modernworkstations.SpriteSwap.swap(net.minecraft.resources.Identifier.withDefaultNamespace("container/stonecutter/recipe")).toString());
			log("workstations toggle: on=" + styledOn + " off=" + styledOff + " stonecutter sprite when off=" + sprite);
			check(styledOn && !styledOff && sprite.startsWith("minecraft:"), "workstation toggle did not restore vanilla");
			context.runOnClient(mc -> {
				dev.modernworkstations.Config c = dev.modernworkstations.Config.get();
				c.workstations = true;
				c.theme = dev.modernworkstations.Config.Theme.SLATE;
				c.accent = dev.modernworkstations.Config.Accent.PER_SCREEN;
				mc.gui.setScreen(null);
			});
			context.waitTicks(3);
		}

		// ---- main menu (after leaving the world) ----
		context.waitForScreen(net.minecraft.client.gui.screens.TitleScreen.class);
		context.waitTicks(60);
		context.getInput().setCursorPos(5, 5);
		context.takeScreenshot("mw_title");
	}

	// ---- helpers ----

	private static void log(String message) {
		System.out.println("[modern_workstations test] " + message);
	}

	private static void check(boolean ok, String message) {
		if (!ok) {
			throw new AssertionError(message);
		}
	}

	private static dev.modernworkstations.mixin.ContainerScreenAccessor acc(net.minecraft.client.Minecraft mc) {
		return (dev.modernworkstations.mixin.ContainerScreenAccessor) mc.gui.screen();
	}

	private static int top(ClientGameTestContext context) {
		return context.computeOnClient(mc -> acc(mc).modernWorkstations$topPos());
	}

	private static int guideX(ClientGameTestContext context) {
		return context.computeOnClient(mc -> acc(mc).modernWorkstations$leftPos() + 176 + 4);
	}

	private static int guideW(ClientGameTestContext context) {
		return context.computeOnClient(mc -> dev.modernworkstations.BrewingGuide.widthFor(mc.gui.screen().width, 176));
	}

	private static net.minecraft.client.gui.components.EditBox searchBox(net.minecraft.client.Minecraft mc) {
		for (var child : mc.gui.screen().children()) {
			if (child instanceof net.minecraft.client.gui.components.EditBox box) {
				return box;
			}
		}
		throw new AssertionError("no search box");
	}

	private static String searchValue(net.minecraft.client.Minecraft mc) {
		return searchBox(mc).getValue();
	}

	/** Centre of the first slot matching the filter, in GUI coordinates. */
	private static int[] slotPos(ClientGameTestContext context, java.util.function.Predicate<net.minecraft.world.inventory.Slot> filter) {
		return context.computeOnClient(mc -> {
			var screen = (AbstractContainerScreen<?>) mc.gui.screen();
			for (var slot : screen.getMenu().slots) {
				if (filter.test(slot)) {
					return new int[] {acc(mc).modernWorkstations$leftPos() + slot.x + 8, acc(mc).modernWorkstations$topPos() + slot.y + 8};
				}
			}
			throw new AssertionError("slot not found");
		});
	}

	private static void hover(ClientGameTestContext context, double scale, int x, int y) {
		context.getInput().setCursorPos(x * scale, y * scale);
		context.waitTicks(3);
	}

	private static void click(ClientGameTestContext context, double scale, int x, int y) {
		hover(context, scale, x, y);
		context.getInput().pressMouse(1);
		context.waitTicks(3);
	}

	private static void openStand(ClientGameTestContext context, TestSingleplayerContext world, BlockPos pos) {
		world.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			ServerLevel level = (ServerLevel) player.level();
			player.openMenu(level.getBlockState(pos).getMenuProvider(level, pos));
		});
		context.waitFor(mc -> mc.gui.screen() instanceof AbstractContainerScreen<?>);
		context.waitTicks(5);
	}
}
