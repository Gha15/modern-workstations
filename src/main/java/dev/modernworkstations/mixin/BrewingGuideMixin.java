package dev.modernworkstations.mixin;

import dev.modernworkstations.BrewingGuide;
import dev.modernworkstations.ModernGui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.BrewingStandScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.BrewingStandMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds the potion recipe guide beside the brewing stand. Like the vanilla recipe book, the
 * stand moves left to make room; the menu and its slots are unchanged.
 */
@Mixin(BrewingStandScreen.class)
public abstract class BrewingGuideMixin extends AbstractContainerScreen<BrewingStandMenu> {
	@Unique
	private BrewingGuide modernWorkstations$guide;

	private BrewingGuideMixin(BrewingStandMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void modernWorkstations$init(CallbackInfo ci) {
		if (this.modernWorkstations$guide == null) {
			this.modernWorkstations$guide = new BrewingGuide(this.menu);
		}
		this.modernWorkstations$applyLayout();
	}

	@Unique
	private void modernWorkstations$applyLayout() {
		int guideWidth = BrewingGuide.widthFor(this.width, this.imageWidth);
		boolean show = BrewingGuide.open && guideWidth > 0;
		int total = this.imageWidth + (show ? BrewingGuide.GAP + guideWidth : 0);
		this.leftPos = (this.width - total) / 2;
		this.updateScreenPositions();
		this.modernWorkstations$guide.layout(this.leftPos, this.topPos, this.imageWidth, this.imageHeight, guideWidth);
	}

	@Inject(method = "extractBackground", at = @At("TAIL"))
	private void modernWorkstations$renderGuide(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (this.modernWorkstations$guide != null) {
			this.modernWorkstations$guide.render(graphics, this.font, ModernGui.BREWING_ACCENT);
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		BrewingGuide guide = this.modernWorkstations$guide;
		if (guide != null) {
			if (event.button() == 0 && guide.isOverButton(event.x(), event.y())) {
				BrewingGuide.open = !BrewingGuide.open;
				this.modernWorkstations$applyLayout();
				Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
				return true;
			}
			if (guide.isOverGuide(event.x(), event.y())) {
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
		BrewingGuide guide = this.modernWorkstations$guide;
		if (guide != null && guide.isOverGuide(x, y)) {
			return guide.scroll(scrollY);
		}
		return super.mouseScrolled(x, y, scrollX, scrollY);
	}

	@Override
	protected boolean hasClickedOutside(double mx, double my) {
		BrewingGuide guide = this.modernWorkstations$guide;
		return super.hasClickedOutside(mx, my) && !(guide != null && (guide.isOverGuide(mx, my) || guide.isOverButton(mx, my)));
	}
}
