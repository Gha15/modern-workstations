package dev.modernworkstations.mixin;

import dev.modernworkstations.Config;
import dev.modernworkstations.Keys;
import dev.modernworkstations.MenuStyle;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Panel behind the main menu buttons (over the panorama), and the settings gear in its corner. */
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
	private TitleScreenMixin(Component title) {
		super(title);
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void modernWorkstations$gear(CallbackInfo ci) {
		this.addRenderableWidget(Keys.gearButton(this, 4, 4));
	}

	@Inject(
		method = "extractRenderState",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V")
	)
	private void modernWorkstations$panel(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (Config.get().enabled && Config.get().titleMenu) {
			MenuStyle.drawMenuPanel(graphics, this, 10);
		}
	}
}
