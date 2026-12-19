package dev.modernworkstations.mixin;

import dev.modernworkstations.Config;
import dev.modernworkstations.Keys;
import dev.modernworkstations.MenuStyle;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Panel behind the pause menu, and the settings gear in its corner. */
@Mixin(PauseScreen.class)
public abstract class PauseScreenMixin extends Screen {
	@Shadow
	private boolean showPauseMenu;

	private PauseScreenMixin(Component title) {
		super(title);
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void modernWorkstations$gear(CallbackInfo ci) {
		if (this.showPauseMenu) {
			this.addRenderableWidget(Keys.gearButton(this, 4, 4));
		}
	}

	@Inject(method = "extractBackground", at = @At("TAIL"))
	private void modernWorkstations$panel(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (this.showPauseMenu && Config.get().enabled && Config.get().pauseMenu) {
			MenuStyle.drawMenuPanel(graphics, this, 10);
		}
	}
}
