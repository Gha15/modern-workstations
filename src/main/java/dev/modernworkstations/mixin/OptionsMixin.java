package dev.modernworkstations.mixin;

import dev.modernworkstations.Keys;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import org.apache.commons.lang3.ArrayUtils;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds the "Open Modern UI settings" key to the game's key list (so it shows in Key Binds and is saved). */
@Mixin(Options.class)
public abstract class OptionsMixin {
	@Mutable
	@Final
	@Shadow
	public KeyMapping[] keyMappings;

	@Inject(method = "load", at = @At("HEAD"))
	private void modernWorkstations$addKey(CallbackInfo ci) {
		if (!ArrayUtils.contains(this.keyMappings, Keys.OPEN_SETTINGS)) {
			this.keyMappings = ArrayUtils.add(this.keyMappings, Keys.OPEN_SETTINGS);
		}
	}
}
