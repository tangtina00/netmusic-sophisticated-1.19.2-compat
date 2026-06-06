package com.github.tartaricacid.netmusic.client.audio;

import com.github.tartaricacid.netmusic.NetMusic;
import com.github.tartaricacid.netmusic.api.lyric.LyricRecord;
import com.github.tartaricacid.netmusic.init.InitSounds;
import com.github.tartaricacid.netmusic.tileentity.TileEntityMusicPlayer;
import com.mojang.blaze3d.audio.OggAudioStream;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import javax.annotation.Nullable;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

public class NetMusicSound extends AbstractTickableSoundInstance {
    public static final ResourceLocation ERROR_SOUND = new ResourceLocation(NetMusic.MOD_ID, "sounds/error.ogg");
    private static final int PLAYBACK_GRACE_TICKS = 100;

    private final URL songUrl;
    private final int tickTimes;
    private final BlockPos pos;
    private final CompletableFuture<LyricRecord> lyricRecordFuture;
    private @Nullable LyricRecord lyricRecord;
    private boolean lyricResolved;
    private volatile boolean streamReady;
    private int playbackTick;
    private int tick;

    public NetMusicSound(BlockPos pos, URL songUrl, int timeSecond) {
        this(pos, songUrl, timeSecond, CompletableFuture.completedFuture(null));
    }

    public NetMusicSound(BlockPos pos, URL songUrl, int timeSecond, CompletableFuture<LyricRecord> lyricRecordFuture) {
        super(InitSounds.NET_MUSIC.get(), SoundSource.RECORDS, SoundInstance.createUnseededRandom());
        this.songUrl = songUrl;
        this.x = pos.getX() + 0.5f;
        this.y = pos.getY() + 0.5f;
        this.z = pos.getZ() + 0.5f;
        this.tickTimes = timeSecond * 20;
        this.volume = 4.0f;
        this.tick = 0;
        this.pos = pos;
        this.lyricRecordFuture = lyricRecordFuture;
        this.lyricResolved = false;
        this.streamReady = false;
        this.playbackTick = 0;
    }

    @Override
    public void tick() {
        Level world = Minecraft.getInstance().level;
        if (world == null) {
            return;
        }
        tick++;
        if (tick > tickTimes + PLAYBACK_GRACE_TICKS) {
            BlockEntity te = world.getBlockEntity(pos);
            if (te instanceof TileEntityMusicPlayer musicPlay) {
                musicPlay.lyricRecord = null;
            }
            this.stop();
        } else {
            if (world.getGameTime() % 8 == 0) {
                for (int i = 0; i < 2; i++) {
                    world.addParticle(ParticleTypes.NOTE,
                            x - 0.5f + world.random.nextDouble(),
                            y + world.random.nextDouble() + 1,
                            z - 0.5f + world.random.nextDouble(),
                            world.random.nextGaussian(), world.random.nextGaussian(), world.random.nextInt(3));
                }
            }
        }

        updateLyricRecord();
        if (streamReady) {
            VanillaMusicSuppressor.tick(playbackTick);
            playbackTick++;
            if (this.lyricRecord != null) {
                this.lyricRecord.updateCurrentLine(playbackTick);
            }
        }

        BlockEntity te = world.getBlockEntity(pos);
        if (te instanceof TileEntityMusicPlayer) {
            TileEntityMusicPlayer musicPlay = (TileEntityMusicPlayer) te;
            if (!musicPlay.isPlay()) {
                musicPlay.lyricRecord = null;
                this.stop();
            } else {
                musicPlay.lyricRecord = this.lyricRecord;
            }
        } else {
            this.stop();
        }
    }

    private void updateLyricRecord() {
        if (lyricResolved || !lyricRecordFuture.isDone()) {
            return;
        }
        lyricResolved = true;
        try {
            lyricRecord = lyricRecordFuture.join();
        } catch (CompletionException e) {
            NetMusic.LOGGER.error("Failed to resolve lyric record", e);
            lyricRecord = null;
        }
    }

    private void errorStop() {
        this.tick = tickTimes + PLAYBACK_GRACE_TICKS;
        MutableComponent error = Component.translatable("message.netmusic.music_player.play_error");
        Minecraft.getInstance().gui.setOverlayMessage(error, false);
    }

    @Override
    public CompletableFuture<AudioStream> getStream(SoundBufferLibrary soundBuffers, Sound sound, boolean looping) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Mp3AudioStream stream = new Mp3AudioStream(this.songUrl);
                streamReady = true;
                return stream;
            } catch (IOException | UnsupportedAudioFileException e) {
                NetMusic.LOGGER.error("Failed to create audio stream for URL: {}", songUrl, e);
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
