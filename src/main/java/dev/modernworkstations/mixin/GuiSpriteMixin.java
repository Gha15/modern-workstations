package dev.modernworkstations.mixin;

import dev.modernworkstations.SpriteSwap;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Swaps in the mod's sprite art for enabled parts of the UI (see SpriteSwap). */
@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiSpriteMixin {
	@ModifyVariable(
		method = "blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIIII)V",
		at = @At("HEAD"),
		argsOnly = true
	)
	private Identifier modernWorkstations$swapSprite(Identifier location) {
		return SpriteSwap.swap(location);
	}

	@ModifyVariable(
		method = "blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIIIIIIII)V",
		at = @At("HEAD"),
		argsOnly = true
	)
	private Identifier modernWorkstations$swapRegionSprite(Identifier location) {
		return SpriteSwap.swap(location);
	}
}
