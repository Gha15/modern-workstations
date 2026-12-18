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
					world.getServer().runCommand(station[c].replace("P", p));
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
			System.out.println("[modern_workstations test] built-in vanilla brewing recipes read: " + builtin);
			if (builtin < 100) {
				throw new AssertionError("expected the built-in vanilla brewing recipes, got " + builtin);
			}

			BlockPos stand = new BlockPos(40, 100, 2);
			String sp = stand.getX() + " " + stand.getY() + " " + stand.getZ();
			world.getServer().runCommand("tp @a " + stand.getX() + " " + (stand.getY() + 1) + " " + (stand.getZ() + 2));
			world.getServer().runCommand("fill " + (stand.getX() - 1) + " 99 1 " + (stand.getX() + 1) + " 99 5 stone");
			context.waitTicks(5);
			world.getServer().runCommand("setblock " + sp + " brewing_stand");
			world.getServer().runCommand("give @a nether_wart 8");
			world.getServer().runCommand("give @a potion[potion_contents={potion:\"minecraft:awkward\"}] 1");
			world.getServer().runCommand("give @a sugar 4");
			openStand(context, world, stand);

			// empty stand: "All potions", hover the second row to show its tooltip
			int[] guide = context.computeOnClient(mc -> {
				var accessor = (dev.modernworkstations.mixin.ContainerScreenAccessor) mc.gui.screen();
				return new int[] {accessor.modernWorkstations$leftPos(), accessor.modernWorkstations$topPos()};
			});
			double scale = context.computeOnClient(mc -> mc.getWindow().getGuiScale());
			int guideX = guide[0] + 176 + 4;
			context.getInput().setCursorPos((guideX + 80) * scale, (guide[1] + 28 + 20 + 8) * scale);
			context.waitTicks(5);
			context.takeScreenshot("mw_guide_all");

			// scroll down a bit
			context.getInput().scroll(-3);
			context.waitTicks(3);
			context.takeScreenshot("mw_guide_scrolled");

			// ingredient only: recipes that use sugar
			context.runOnClient(mc -> mc.player.closeContainer());
			context.waitTicks(3);
			world.getServer().runCommand("item replace block " + sp + " container.3 with sugar 1");
			openStand(context, world, stand);
			context.getInput().setCursorPos(5, 5);
			context.waitTicks(5);
			context.takeScreenshot("mw_guide_ingredient");

			// toggle the guide off with its button: the stand re-centres
			int[] pos = context.computeOnClient(mc -> {
				var accessor = (dev.modernworkstations.mixin.ContainerScreenAccessor) mc.gui.screen();
				return new int[] {accessor.modernWorkstations$leftPos(), accessor.modernWorkstations$topPos()};
			});
			context.getInput().setCursorPos((pos[0] + 176 - 16 + 6) * scale, (pos[1] + 4 + 6) * scale);
			context.waitTicks(2);
			context.getInput().pressMouse(0);
			context.waitTicks(5);
			boolean closed = context.computeOnClient(mc -> !dev.modernworkstations.BrewingGuide.open);
			int leftAfter = context.computeOnClient(mc -> ((dev.modernworkstations.mixin.ContainerScreenAccessor) mc.gui.screen()).modernWorkstations$leftPos());
			int centred = context.computeOnClient(mc -> (mc.gui.screen().width - 176) / 2);
			System.out.println("[modern_workstations test] toggle closed=" + closed + " leftPos=" + leftAfter + " centred=" + centred);
			if (!closed || leftAfter != centred) {
				throw new AssertionError("guide toggle did not close and re-centre the stand");
			}
			context.takeScreenshot("mw_guide_hidden");
			context.getInput().pressMouse(0);
			context.waitTicks(3);
			context.runOnClient(mc -> mc.player.closeContainer());
		}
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
