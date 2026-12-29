package dev.modernworkstations.mixin;

import dev.modernworkstations.MenuStyle;
import dev.modernworkstations.ModernGui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * On the restyled settings menus, the scrolling option list gets a modern panel around its rows
 * (and its scrollbar) instead of the full-width list texture and separator lines.
 */
@Mixin(AbstractSelectionList.class)
public abstract class OptionsListMixin {
	@Inject(method = "extractListBackground", at = @At("HEAD"), cancellable = true)
	private void modernWorkstations$background(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (MenuStyle.currentIsStyledOptionsScreen()) {
			AbstractSelectionList<?> self = (AbstractSelectionList<?>) (Object) this;
			int left = self.getRowLeft() - 8;
			int right = self.getRowRight() + 22;
			ModernGui.drawFrame(graphics, left, self.getY() + 2, right - left, self.getHeight() - 4, MenuStyle.accent());
			ci.cancel();
		}
	}

	@Inject(method = "extractListSeparators", at = @At("HEAD"), cancellable = true)
	private void modernWorkstations$separators(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (MenuStyle.currentIsStyledOptionsScreen()) {
			ci.cancel();
		}
	}
}
