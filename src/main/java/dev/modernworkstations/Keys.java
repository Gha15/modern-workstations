package dev.modernworkstations;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** The "Open Modern UI settings" key (default K) and the gear button used on the menus. */
public final class Keys {
	private Keys() {
	}

	public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("modern_workstations", "main"));
	/** SDL scancode 14 is K. Rebind it under Options &gt; Controls &gt; Key Binds &gt; Modern UI. */
	public static final KeyMapping OPEN_SETTINGS = new KeyMapping("key.modern_workstations.settings", 14, CATEGORY);

	private static final Identifier GEAR = Identifier.fromNamespaceAndPath("modern_workstations", "icon/settings");

	public static SpriteIconButton gearButton(Screen parent, int x, int y) {
		SpriteIconButton button = SpriteIconButton.builder(
				Component.translatable("modern_workstations.settings.title"),
				b -> Minecraft.getInstance().gui.setScreen(new SettingsScreen(parent)),
				true
			)
			.sprite(GEAR, 15, 15)
			.width(20)
			.build();
		button.setPosition(x, y);
		button.setTooltip(Tooltip.create(Component.translatable("modern_workstations.settings.title")));
		return button;
	}
}
