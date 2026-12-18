package dev.modernworkstations.mixin;

import dev.modernworkstations.Keys;
import dev.modernworkstations.SettingsScreen;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Opens the settings screen when its key is pressed in game. */
@Mixin(Minecraft.class)
public abstract class KeybindTickMixin {
	@Inject(method = "handleKeybinds", at = @At("HEAD"))
	private void modernWorkstations$openSettings(CallbackInfo ci) {
		Minecraft minecraft = (Minecraft) (Object) this;
		while (Keys.OPEN_SETTINGS.consumeClick()) {
			if (minecraft.gui.screen() == null) {
				minecraft.gui.setScreen(new SettingsScreen(null));
			}
		}
	}
}
