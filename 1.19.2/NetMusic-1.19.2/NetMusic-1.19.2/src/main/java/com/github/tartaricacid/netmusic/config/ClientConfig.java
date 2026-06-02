package com.github.tartaricacid.netmusic.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class ClientConfig {
    public static ForgeConfigSpec.BooleanValue PAUSE_VANILLA_MUSIC_DURING_NET_MUSIC;

    public static ForgeConfigSpec init() {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("client");

        builder.comment("Whether vanilla Minecraft background music should be stopped while NetMusic is playing");
        PAUSE_VANILLA_MUSIC_DURING_NET_MUSIC = builder.define("PauseVanillaMusicDuringNetMusic", true);

        builder.pop();
        return builder.build();
    }
}
