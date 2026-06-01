package com.github.tartaricacid.netmusic.compat.sbackpack;

import com.github.tartaricacid.netmusic.NetMusic;
import com.github.tartaricacid.netmusic.client.audio.Mp3AudioStream;
import com.github.tartaricacid.netmusic.init.InitSounds;
import com.mojang.blaze3d.audio.OggAudioStream;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

import static com.github.tartaricacid.netmusic.client.audio.NetMusicSound.ERROR_SOUND;

public class NetMusicBackpackSound extends AbstractTickableSoundInstance {
	private final URL songUrl;
	private final int tickTimes;
	@Nullable
	private final Entity entity;
	private int tick;

	public NetMusicBackpackSound(BlockPos pos, @Nullable Entity entity, URL songUrl, int timeSecond) {
		super(InitSounds.NET_MUSIC.get(), SoundSource.RECORDS, SoundInstance.createUnseededRandom());
		this.songUrl = songUrl;
		this.tickTimes = timeSecond * 20;
		this.entity = entity;
		this.tick = 0;
		if (entity == null) {
			this.x = pos.getX() + 0.5F;
			this.y = pos.getY() + 0.5F;
			this.z = pos.getZ() + 0.5F;
			this.volume = 4.0F;
		} else {
			updatePositionFromEntity(entity);
			if (entity instanceof Player player && player.isLocalPlayer()) {
				this.relative = true;
				this.attenuation = SoundInstance.Attenuation.NONE;
			}
			this.volume = 2.0F;
		}
	}

	@Override
	public void tick() {
		if (++tick >= tickTimes + 50) {
			stop();
			return;
		}
		updatePositionFromEntity(entity);
	}

	private void updatePositionFromEntity(@Nullable Entity entity) {
		if (entity == null) {
			return;
		}
		if (entity.isRemoved()) {
			stop();
			return;
		}
		if (entity instanceof Player player && player.isLocalPlayer()) {
			return;
		}
		x = entity.getX();
		y = entity.getY();
		z = entity.getZ();
	}

	private void errorStop() {
		this.tick = tickTimes;
		MutableComponent error = Component.translatable("message.netmusic.music_player.play_error");
		Minecraft.getInstance().gui.setOverlayMessage(error, false);
	}

	@Override
	public CompletableFuture<AudioStream> getStream(SoundBufferLibrary soundBuffers, Sound sound, boolean looping) {
		return CompletableFuture.supplyAsync(() -> {
			try {
				return new Mp3AudioStream(songUrl);
			} catch (IOException | UnsupportedAudioFileException e) {
				NetMusic.LOGGER.error("Failed to play netmusic song from url: {}", songUrl, e);
				Minecraft.getInstance().submit(this::errorStop);
			}

			try {
				InputStream inputstream = Minecraft.getInstance().getResourceManager().open(ERROR_SOUND);
				return new OggAudioStream(inputstream);
			} catch (IOException ioexception) {
				throw new CompletionException(ioexception);
			}
		}, Util.backgroundExecutor());
	}
}
