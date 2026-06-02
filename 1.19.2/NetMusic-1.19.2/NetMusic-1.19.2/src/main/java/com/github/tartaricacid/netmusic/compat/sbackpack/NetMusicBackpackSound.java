package com.github.tartaricacid.netmusic.compat.sbackpack;

import com.github.tartaricacid.netmusic.NetMusic;
import com.github.tartaricacid.netmusic.client.audio.Mp3AudioStream;
import com.github.tartaricacid.netmusic.client.audio.VanillaMusicSuppressor;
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
import java.util.UUID;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

import static com.github.tartaricacid.netmusic.client.audio.NetMusicSound.ERROR_SOUND;

public class NetMusicBackpackSound extends AbstractTickableSoundInstance {
	private static final int PLAYBACK_GRACE_TICKS = 100;

	private final URL songUrl;
	private final int tickTimes;
	private final UUID storageUuid;
	private final int requestId;
	@Nullable
	private final Entity entity;
	private volatile boolean cancelled;
	private volatile boolean streamReady;
	private int playbackTick;
	private int tick;

	public NetMusicBackpackSound(BlockPos pos, @Nullable Entity entity, URL songUrl, int timeSecond, UUID storageUuid, int requestId) {
		super(InitSounds.NET_MUSIC.get(), SoundSource.RECORDS, SoundInstance.createUnseededRandom());
		this.songUrl = songUrl;
		this.tickTimes = timeSecond * 20;
		this.storageUuid = storageUuid;
		this.requestId = requestId;
		this.entity = entity;
		this.cancelled = false;
		this.streamReady = false;
		this.playbackTick = 0;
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
		StorageMusicDebugLog.log(storageUuid, requestId, "sound-created", "entity=" + (entity == null ? "block" : entity.getId()) + ", url=" + StorageMusicDebugLog.sanitizeUrl(songUrl.toString()));
	}

	@Override
	public void tick() {
		if (cancelled) {
			stop();
			return;
		}
		if (++tick >= tickTimes + PLAYBACK_GRACE_TICKS) {
			StorageMusicDebugLog.log(storageUuid, requestId, "sound-timeout", "tick=" + tick + ", tickTimes=" + tickTimes);
			stop();
			return;
		}
		if (streamReady) {
			VanillaMusicSuppressor.tick(playbackTick);
			playbackTick++;
		}
		updatePositionFromEntity(entity);
	}

	private void updatePositionFromEntity(@Nullable Entity entity) {
		if (entity == null) {
			return;
		}
		if (entity.isRemoved()) {
			StorageMusicDebugLog.log(storageUuid, requestId, "sound-entity-removed", "entity=" + entity.getId());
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
		if (cancelled) {
			return;
		}
		StorageMusicDebugLog.log(storageUuid, requestId, "sound-error-stop", "showing error overlay");
		this.tick = tickTimes + PLAYBACK_GRACE_TICKS;
		MutableComponent error = Component.translatable("message.netmusic.music_player.play_error");
		Minecraft.getInstance().gui.setOverlayMessage(error, false);
	}

	public void cancel() {
		StorageMusicDebugLog.log(storageUuid, requestId, "sound-cancel", "streamReady=" + streamReady + ", tick=" + tick);
		cancelled = true;
		stop();
	}

	@Override
	public CompletableFuture<AudioStream> getStream(SoundBufferLibrary soundBuffers, Sound sound, boolean looping) {
		return CompletableFuture.supplyAsync(() -> {
			if (cancelled) {
				StorageMusicDebugLog.log(storageUuid, requestId, "stream-cancel-before-load", "cancelled before loading");
				throw new CancellationException("NetMusic storage sound was cancelled before loading");
			}
			try {
				StorageMusicDebugLog.log(storageUuid, requestId, "stream-load-start", StorageMusicDebugLog.sanitizeUrl(songUrl.toString()));
				Mp3AudioStream stream = new Mp3AudioStream(songUrl);
				if (cancelled) {
					stream.close();
					StorageMusicDebugLog.log(storageUuid, requestId, "stream-cancel-after-load", "cancelled while loading");
					throw new CancellationException("NetMusic storage sound was cancelled while loading");
				}
				streamReady = true;
				StorageMusicDebugLog.log(storageUuid, requestId, "stream-ready", "loaded");
				return stream;
			} catch (CancellationException e) {
				throw e;
			} catch (IOException | UnsupportedAudioFileException e) {
				NetMusic.LOGGER.error("Failed to play netmusic song from url: {}", songUrl, e);
				StorageMusicDebugLog.log(storageUuid, requestId, "stream-load-error", e.toString());
				Minecraft.getInstance().submit(this::errorStop);
			}

			if (cancelled) {
				StorageMusicDebugLog.log(storageUuid, requestId, "stream-cancel-after-error", "cancelled after load error");
				throw new CancellationException("NetMusic storage sound was cancelled after a load error");
			}
			try {
				InputStream inputstream = Minecraft.getInstance().getResourceManager().open(ERROR_SOUND);
				StorageMusicDebugLog.log(storageUuid, requestId, "stream-error-sound", "fallback");
				return new OggAudioStream(inputstream);
			} catch (IOException ioexception) {
				throw new CompletionException(ioexception);
			}
		}, Util.backgroundExecutor());
	}
}
