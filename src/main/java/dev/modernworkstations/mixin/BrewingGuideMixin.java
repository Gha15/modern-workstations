package dev.modernworkstations.mixin;

import dev.modernworkstations.BrewingGuide;
import dev.modernworkstations.ModernGui;
import net.minecraft.client.Minecraft;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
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
		BrewingGuide guide = this.modernWorkstations$guide;
		String previous = guide.search == null ? "" : guide.search.getValue();
		EditBox search = new EditBox(this.font, 0, 0, 100, 12, Component.translatable("modern_workstations.guide.search"));
		search.setHint(Component.translatable("modern_workstations.guide.search").withStyle(ChatFormatting.DARK_GRAY));
		search.setMaxLength(40);
		search.setValue(previous);
		search.setResponder(text -> guide.scroll(Double.MAX_VALUE));
		guide.search = this.addRenderableWidget(search);
		this.modernWorkstations$applyLayout();
	}

	@Unique
	private void modernWorkstations$applyLayout() {
		int guideWidth = BrewingGuide.widthFor(this.width, this.imageWidth);
		boolean show = BrewingGuide.enabled() && BrewingGuide.open && guideWidth > 0;
		int total = this.imageWidth + (show ? BrewingGuide.GAP + guideWidth : 0);
		this.leftPos = (this.width - total) / 2;
		this.updateScreenPositions();
		this.modernWorkstations$guide.layout(this.leftPos, this.topPos, this.imageWidth, this.imageHeight, guideWidth);
	}

	@Inject(method = "extractBackground", at = @At("TAIL"))
	private void modernWorkstations$renderGuide(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (this.modernWorkstations$guide != null) {
			this.modernWorkstations$guide.render(graphics, this.font, ModernGui.accent(ModernGui.BREWING_ACCENT));
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		BrewingGuide guide = this.modernWorkstations$guide;
		if (guide != null) {
			if (event.isLeftMouse() && guide.isOverButton(event.x(), event.y())) {
				BrewingGuide.open = !BrewingGuide.open;
				this.modernWorkstations$applyLayout();
				Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
				return true;
			}
			if (guide.isOverClose(event.x(), event.y())) {
				BrewingGuide.open = false;
				this.modernWorkstations$applyLayout();
				Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
				return true;
			}
			if (guide.isOverSearch(event.x(), event.y())) {
				guide.search.mouseClicked(event, doubleClick);
				this.setFocused(guide.search);
				return true;
			}
			if (guide.isOverGuide(event.x(), event.y())) {
				this.setFocused(null);
				if (event.isLeftMouse()) {
					guide.clickRow(event.x(), event.y());
				}
				return true;
			}
			if (guide.search != null && this.getFocused() == guide.search) {
				this.setFocused(null);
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
	public boolean isInputCaptured() {
		BrewingGuide guide = this.modernWorkstations$guide;
		return super.isInputCaptured() || guide != null && guide.search != null && guide.search.isFocused() && guide.search.isVisible();
	}

	@Override
	protected boolean hasClickedOutside(double mx, double my) {
		BrewingGuide guide = this.modernWorkstations$guide;
		return super.hasClickedOutside(mx, my) && !(guide != null && (guide.isOverGuide(mx, my) || guide.isOverButton(mx, my)));
	}
}
