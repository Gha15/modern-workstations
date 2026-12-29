package dev.modernworkstations.mixin;

import dev.modernworkstations.MenuStyle;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Panel behind the main Options screen (its sub-menus get theirs from OptionsListMixin). */
@Mixin(Screen.class)
public abstract class OptionsPanelMixin {
	@Inject(method = "extractBackground", at = @At("TAIL"))
	private void modernWorkstations$optionsPanel(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		Screen self = (Screen) (Object) this;
		if (self instanceof OptionsScreen && MenuStyle.isStyledOptionsScreen(self)) {
			MenuStyle.drawMenuPanel(graphics, self, 10);
		}
	}
}
