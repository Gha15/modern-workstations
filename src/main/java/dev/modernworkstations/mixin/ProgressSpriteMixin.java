package dev.modernworkstations.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.modernworkstations.ModernGui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractFurnaceScreen;
import net.minecraft.client.gui.screens.inventory.BrewingStandScreen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Suppresses the stepped vanilla progress sprites (furnace flame and arrow; brewing fuel,
 * progress and bubbles) on restyled screens; the panel draws smooth animated versions instead.
 */
@Mixin({AbstractFurnaceScreen.class, BrewingStandScreen.class})
public abstract class ProgressSpriteMixin {
	@WrapOperation(
		method = "extractBackground",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIIIIIII)V"
		),
		require = 1
	)
	private void modernWorkstations$skipSteppedProgress(
		GuiGraphicsExtractor graphics,
		GuiPipeline pipeline,
		Identifier sprite,
		int spriteWidth,
		int spriteHeight,
		int textureX,
		int textureY,
		int x,
		int y,
		int width,
		int height,
		Operation<Void> original
	) {
		if (!ModernGui.isStyled(this)) {
			original.call(graphics, pipeline, sprite, spriteWidth, spriteHeight, textureX, textureY, x, y, width, height);
		}
	}
}
