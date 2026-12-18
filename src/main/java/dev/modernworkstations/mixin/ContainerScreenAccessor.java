package dev.modernworkstations.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractContainerScreen.class)
public interface ContainerScreenAccessor {
	@Accessor("leftPos")
	int modernWorkstations$leftPos();

	@Accessor("topPos")
	int modernWorkstations$topPos();

	@Accessor("imageWidth")
	int modernWorkstations$imageWidth();

	@Accessor("imageHeight")
	int modernWorkstations$imageHeight();
}
