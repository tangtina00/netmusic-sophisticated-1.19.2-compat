package com.github.tartaricacid.netmusic.client.audio;

import com.github.tartaricacid.netmusic.config.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.SoundEvent;

import javax.annotation.Nullable;

public final class VanillaMusicSuppressor {
    private static final int SUPPRESS_INTERVAL_TICKS = 100;
    private static final String VANILLA_NAMESPACE = "minecraft";

    private VanillaMusicSuppressor() {
    }

    public static void tick(int playbackTick) {
        if (!ClientConfig.PAUSE_VANILLA_MUSIC_DURING_NET_MUSIC.get() || playbackTick % SUPPRESS_INTERVAL_TICKS != 0) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        Music music = minecraft.getSituationalMusic();
        ResourceLocation location = getLocation(music);
        if (location != null && VANILLA_NAMESPACE.equals(location.getNamespace())) {
            minecraft.getMusicManager().stopPlaying();
        }
    }

    private static @Nullable ResourceLocation getLocation(@Nullable Music music) {
        if (music == null) {
            return null;
        }

        Object eventOrHolder = music.getEvent();
        if (eventOrHolder instanceof SoundEvent soundEvent) {
            return soundEvent.getLocation();
        }
        if (eventOrHolder instanceof Holder<?> holder && holder.value() instanceof SoundEvent soundEvent) {
            return soundEvent.getLocation();
        }
        return null;
    }
}
