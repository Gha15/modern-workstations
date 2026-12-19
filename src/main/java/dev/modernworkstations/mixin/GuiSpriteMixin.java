package dev.modernworkstations.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.modernworkstations.SpriteSwap;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Mixin;

/** Swaps in the mod's sprite art for enabled parts of the UI (see SpriteSwap), tinted to the chosen theme. */
@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiSpriteMixin {
	@WrapMethod(method = "blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIIII)V")
	private void modernWorkstations$swapSprite(
		GuiPipeline pipeline, Identifier location, int x, int y, int width, int height, int color, Operation<Void> original
	) {
		Identifier swapped = SpriteSwap.swap(location);
		int tinted = swapped != location ? ARGB.multiply(color, SpriteSwap.themeTint()) : color;
		original.call(pipeline, swapped, x, y, width, height, tinted);
	}

	@WrapMethod(method = "blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIIIIIIII)V")
	private void modernWorkstations$swapRegionSprite(
		GuiPipeline pipeline, Identifier location, int spriteWidth, int spriteHeight, int textureX, int textureY,
		int x, int y, int width, int height, int color, Operation<Void> original
	) {
		Identifier swapped = SpriteSwap.swap(location);
		int tinted = swapped != location ? ARGB.multiply(color, SpriteSwap.themeTint()) : color;
		original.call(pipeline, swapped, spriteWidth, spriteHeight, textureX, textureY, x, y, width, height, tinted);
	}
}
