package dev.modernworkstations;

import net.fabricmc.loader.api.FabricLoader;

/** Checks for other mods whose screens this mod must leave alone. */
public final class Compat {
	private Compat() {
	}

	private static Boolean sodium;

	/**
	 * Sodium replaces the Video Settings menu with its own; when it is installed the vanilla Video
	 * Settings screen is not restyled either. The system property lets the visual test simulate it.
	 */
	public static boolean sodium() {
		if (sodium == null) {
			sodium = FabricLoader.getInstance().isModLoaded("sodium");
		}
		return sodium || Boolean.getBoolean("modern_workstations.assumeSodium");
	}
}
