package com.github.tartaricacid.netmusic.client.event;

import com.github.tartaricacid.netmusic.NetMusic;
import com.github.tartaricacid.netmusic.config.GeneralConfig;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import org.apache.commons.lang3.math.NumberUtils;

@Mod.EventBusSubscriber(modid = NetMusic.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ConfigEvent {
    private static final String CONFIG_NAME = NetMusic.MOD_ID + "-common.toml";

    public static int PLAYER_ORIGINAL_COLOR = 0xFF_AAAAAA;
    public static int PLAYER_TRANSLATED_COLOR = 0xFF_FFFFFF;

    @SubscribeEvent
    public static void onConfigLoading(ModConfigEvent.Loading event) {
        if (CONFIG_NAME.equals(event.getConfig().getFileName())) {
            reloadColors();
        }
    }

    @SubscribeEvent
    public static void onConfigReloading(ModConfigEvent.Reloading event) {
        if (CONFIG_NAME.equals(event.getConfig().getFileName())) {
            reloadColors();
        }
    }

    public static void reloadColors() {
        PLAYER_ORIGINAL_COLOR = parseColor(GeneralConfig.ORIGINAL_PLAYER_LYRICS_COLOR.get());
        PLAYER_TRANSLATED_COLOR = parseColor(GeneralConfig.TRANSLATED_PLAYER_LYRICS_COLOR.get());
    }

    public static int parseColor(String colorString) {
        if (colorString == null || !colorString.startsWith("#")) {
            return 0xFF_FFFFFF;
        }

        try {
            String hex = colorString.substring(1);
            if (hex.length() == 6) {
                hex = "FF" + hex;
            }
            return NumberUtils.createLong("0x" + hex).intValue();
        } catch (NumberFormatException e) {
            return 0xFF_FFFFFF;
        }
    }
}
