package dev.modernworkstations.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.modernworkstations.Config;
import dev.modernworkstations.ModernGui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Restyles the recipe book panel when it is opened from a restyled screen. */
@Mixin(RecipeBookComponent.class)
public abstract class RecipeBookMixin {
	@WrapOperation(
		method = "extractWidgetRenderState",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"
		)
	)
	private void modernWorkstations$drawBook(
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
		if (Config.get().enabled && Config.get().recipeBook && ModernGui.isCurrentScreenStyled()) {
			ModernGui.drawRecipeBook(graphics, x, y, width, height);
		} else {
			original.call(graphics, pipeline, texture, x, y, u, v, width, height, textureWidth, textureHeight);
		}
	}
}
