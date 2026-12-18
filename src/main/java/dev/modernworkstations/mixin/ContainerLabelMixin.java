package dev.modernworkstations.mixin;

import dev.modernworkstations.ModernGui;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Re-colours the title and "Inventory" labels so they read well on the dark panel. */
@Mixin({AbstractContainerScreen.class, InventoryScreen.class, CreativeModeInventoryScreen.class})
public abstract class ContainerLabelMixin {
	private static final int VANILLA_LABEL = 0xFF404040;

	@ModifyArg(
		method = "extractLabels",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V"
		),
		index = 4
	)
	private int modernWorkstations$labelColor(int color) {
		return color == VANILLA_LABEL && ModernGui.isStyled(this) ? ModernGui.LABEL : color;
	}
}
