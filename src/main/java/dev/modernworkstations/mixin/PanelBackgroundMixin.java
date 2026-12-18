package dev.modernworkstations.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.modernworkstations.ModernGui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractFurnaceScreen;
import net.minecraft.client.gui.screens.inventory.BrewingStandScreen;
import net.minecraft.client.gui.screens.inventory.CartographyTableScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.CrafterScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.client.gui.screens.inventory.DispenserScreen;
import net.minecraft.client.gui.screens.inventory.HopperScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.client.gui.screens.inventory.GrindstoneScreen;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.client.gui.screens.inventory.LoomScreen;
import net.minecraft.client.gui.screens.inventory.StonecutterScreen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Each workstation screen draws its whole background with a single blit of its container
 * texture. That one call is swapped for the procedural modern panel; everything else the
 * screen draws (slots, items, buttons, recipe lists) is left as is.
 */
@Mixin({
	CraftingScreen.class,
	AbstractFurnaceScreen.class,
	ItemCombinerScreen.class,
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
})
public abstract class PanelBackgroundMixin {
	@WrapOperation(
		method = "extractBackground",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"
		)
	)
	private void modernWorkstations$drawPanel(
		GuiGraphicsExtractor graphics,
		GuiPipeline pipeline,
		Identifier texture,
		int x,
		int y,
		float u,
		float v,
		int width,
		int height,
		int textureWidth,
		int textureHeight,
		Operation<Void> original
	) {
		// Use the screen's real position: the brewing stand computes its own centred x, which
		// would be wrong while the recipe guide has moved the screen to the left.
		ContainerScreenAccessor screen = (ContainerScreenAccessor) this;
		int px = screen.modernWorkstations$leftPos();
		int py = screen.modernWorkstations$topPos();
		int pw = screen.modernWorkstations$imageWidth();
		int ph = screen.modernWorkstations$imageHeight();
		if (!ModernGui.drawPanel(this, graphics, texture, px, py, pw, ph, v)) {
			original.call(graphics, pipeline, texture, x, y, u, v, width, height, textureWidth, textureHeight);
		}
	}
}
