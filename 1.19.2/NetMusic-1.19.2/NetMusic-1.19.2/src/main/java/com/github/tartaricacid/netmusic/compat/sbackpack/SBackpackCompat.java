package com.github.tartaricacid.netmusic.compat.sbackpack;

import com.github.tartaricacid.netmusic.NetMusic;
import net.minecraftforge.fml.ModList;

public class SBackpackCompat {
	private static final String SOPHISTICATED_CORE = "sophisticatedcore";
	private static final String DISC_HANDLER = "net.p3pp3rf1y.sophisticatedcore.api.IDiscHandler";

	private SBackpackCompat() {}

	public static void register() {
		if (!ModList.get().isLoaded(SOPHISTICATED_CORE)) {
			return;
		}
		try {
			Class.forName(DISC_HANDLER);
			SBackpackCompatInner.register();
		} catch (ClassNotFoundException e) {
			NetMusic.LOGGER.warn("Sophisticated Core is loaded but does not expose jukebox disc handlers; NetMusic CD integration is disabled");
		} catch (ReflectiveOperationException e) {
			NetMusic.LOGGER.error("Failed to register Sophisticated Core jukebox integration", e);
		}
	}
}
