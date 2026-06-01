package com.github.tartaricacid.netmusic.compat.sbackpack;

import com.github.tartaricacid.netmusic.client.audio.Mp3AudioStream;
import com.github.tartaricacid.netmusic.init.InitSounds;
import net.minecraft.Util;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.IOException;
import java.net.URL;
import java.util.concurrent.CompletableFuture;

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

	@Override
	public CompletableFuture<AudioStream> getStream(SoundBufferLibrary soundBuffers, Sound sound, boolean looping) {
		return CompletableFuture.supplyAsync(() -> {
			try {
				return new Mp3AudioStream(songUrl);
			} catch (IOException | UnsupportedAudioFileException e) {
				e.printStackTrace();
			}
			return null;
		}, Util.backgroundExecutor());
	}
}
