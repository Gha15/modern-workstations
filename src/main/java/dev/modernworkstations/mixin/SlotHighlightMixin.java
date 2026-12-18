package dev.modernworkstations.mixin;

import dev.modernworkstations.ModernGui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Replaces the slot hover highlight with an animated, accent-coloured one on restyled screens. */
@Mixin(SlotWidget.class)
public abstract class SlotHighlightMixin {
	@Inject(method = "extractSlotHighlight", at = @At("HEAD"), cancellable = true)
	private void modernWorkstations$highlight(GuiGraphicsExtractor graphics, Identifier sprite, CallbackInfo ci) {
		if (!ModernGui.isCurrentScreenStyled()) {
			return;
		}
		SlotWidget self = (SlotWidget) (Object) this;
		Minecraft minecraft = Minecraft.getInstance();
		boolean keyboardFocused = self.isFocused() && minecraft.getLastInputType().isKeyboard();
		boolean active = keyboardFocused || self.isHovered() && self.slot().isHighlightable();
		boolean backPass = sprite.getPath().endsWith("_back");
		ModernGui.drawSlotHighlight(self, graphics, active, backPass);
		ci.cancel();
	}
}
