package dev.modernworkstations.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.modernworkstations.MenuStyle;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Modern sliders (FOV, volume, sensitivity...) on the restyled settings menus. */
@Mixin(AbstractSliderButton.class)
public abstract class SliderStyleMixin {
	@Shadow
	protected double value;

	private static final String BLIT =
		"Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIIII)V";

	@WrapOperation(method = "extractWidgetRenderState", at = @At(value = "INVOKE", target = BLIT, ordinal = 0))
	private void modernWorkstations$track(
		GuiGraphicsExtractor g, GuiPipeline pipeline, Identifier sprite, int x, int y, int w, int h, int color, Operation<Void> original
	) {
		if (MenuStyle.styleCurrentButtons()) {
			AbstractSliderButton self = (AbstractSliderButton) (Object) this;
			MenuStyle.drawSliderTrack(g, x, y, w, h, this.value, self.getAlpha());
		} else {
			original.call(g, pipeline, sprite, x, y, w, h, color);
		}
	}

	@WrapOperation(method = "extractWidgetRenderState", at = @At(value = "INVOKE", target = BLIT, ordinal = 1))
	private void modernWorkstations$handle(
		GuiGraphicsExtractor g, GuiPipeline pipeline, Identifier sprite, int x, int y, int w, int h, int color, Operation<Void> original
	) {
		if (MenuStyle.styleCurrentButtons()) {
			AbstractSliderButton self = (AbstractSliderButton) (Object) this;
			MenuStyle.drawSliderHandle(g, x, y, w, h, self.isHighlighted(), self.getAlpha());
		} else {
			original.call(g, pipeline, sprite, x, y, w, h, color);
		}
	}
}
