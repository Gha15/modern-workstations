package dev.modernworkstations.mixin;

import dev.modernworkstations.MenuStyle;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Modern buttons on the pause menu, main menu and the settings screen. */
@Mixin(AbstractButton.class)
public abstract class ButtonStyleMixin {
	@Inject(method = "extractDefaultSprite", at = @At("HEAD"), cancellable = true)
	private void modernWorkstations$button(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (MenuStyle.styleCurrentButtons()) {
			MenuStyle.drawButton(graphics, (AbstractButton) (Object) this);
			ci.cancel();
		}
	}
}
