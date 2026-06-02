package com.github.tartaricacid.netmusic.network.message;

import com.github.tartaricacid.netmusic.NetMusic;
import com.github.tartaricacid.netmusic.api.lyric.LyricParser;
import com.github.tartaricacid.netmusic.api.lyric.LyricRecord;
import com.github.tartaricacid.netmusic.client.audio.MusicPlayManager;
import com.github.tartaricacid.netmusic.client.audio.NetMusicSound;
import com.github.tartaricacid.netmusic.config.GeneralConfig;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkEvent;
import org.apache.commons.lang3.StringUtils;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import java.util.OptionalLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MusicToClientMessage {
    private static final String MUSIC_163_HOST = "music.163.com";
    private static final Pattern NET_EASE_ID_PATTERN = Pattern.compile("[?&]id=(\\d+)");

    private final BlockPos pos;
    private final String url;
    private final String rawUrl;
    private final int timeSecond;
    private final String songName;

    public MusicToClientMessage(BlockPos pos, String url, int timeSecond, String songName) {
        this(pos, url, url, timeSecond, songName);
    }

    public MusicToClientMessage(BlockPos pos, String url, String rawUrl, int timeSecond, String songName) {
        this.pos = pos;
        this.url = url;
        this.rawUrl = StringUtils.defaultIfBlank(rawUrl, url);
        this.timeSecond = timeSecond;
        this.songName = songName;
    }

    public static MusicToClientMessage decode(FriendlyByteBuf buf) {
        return new MusicToClientMessage(BlockPos.of(buf.readLong()), buf.readUtf(), buf.readUtf(), buf.readInt(), buf.readUtf());
    }

    public static void encode(MusicToClientMessage message, FriendlyByteBuf buf) {
        buf.writeLong(message.pos.asLong());
        buf.writeUtf(message.url);
        buf.writeUtf(message.rawUrl);
        buf.writeInt(message.timeSecond);
        buf.writeUtf(message.songName);
    }

    public static void handle(MusicToClientMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        if (context.getDirection().getReceptionSide().isClient()) {
            context.enqueueWork(() -> CompletableFuture.runAsync(() -> onHandle(message), Util.backgroundExecutor()));
        }
        context.setPacketHandled(true);
    }

    @OnlyIn(Dist.CLIENT)
    private static void onHandle(MusicToClientMessage message) {
        CompletableFuture<LyricRecord> lyricRecord = loadLyric(message);
        MusicPlayManager.play(message.url, message.songName, url -> new NetMusicSound(message.pos, url, message.timeSecond, lyricRecord));
    }

    private static CompletableFuture<LyricRecord> loadLyric(MusicToClientMessage message) {
        if (!GeneralConfig.ENABLE_PLAYER_LYRICS.get()) {
            return CompletableFuture.completedFuture(null);
        }

        OptionalLong musicId = getNetEaseMusicId(message.rawUrl);
        if (musicId.isEmpty()) {
            musicId = getNetEaseMusicId(message.url);
        }
        if (musicId.isPresent()) {
            long id = musicId.getAsLong();
            return CompletableFuture.supplyAsync(() -> {
                try {
                    String lyric = NetMusic.NET_EASE_WEB_API.lyric(id);
                    LyricRecord lyricRecord = LyricParser.parseLyric(lyric, message.songName);
                    if (lyricRecord == null) {
                        NetMusic.LOGGER.warn("No lyric content found for NetEase music id: {}", id);
                    }
                    return lyricRecord;
                } catch (Exception e) {
                    NetMusic.LOGGER.error("Failed to load lyric for music id: {}", id, e);
                    return null;
                }
            }, Util.backgroundExecutor());
        }

        if (isNetEaseMusicUrl(message.rawUrl) || isNetEaseMusicUrl(message.url)) {
            NetMusic.LOGGER.warn("Unable to extract NetEase music id for lyrics. rawUrl={}, url={}", message.rawUrl, message.url);
        }
        return CompletableFuture.completedFuture(null);
    }

    private static OptionalLong getNetEaseMusicId(String url) {
        if (!isNetEaseMusicUrl(url)) {
            return OptionalLong.empty();
        }
        Matcher matcher = NET_EASE_ID_PATTERN.matcher(url);
        if (!matcher.find()) {
            return OptionalLong.empty();
        }
        try {
            return OptionalLong.of(Long.parseLong(matcher.group(1)));
        } catch (NumberFormatException e) {
            return OptionalLong.empty();
        }
    }

    private static boolean isNetEaseMusicUrl(String url) {
        return StringUtils.isNotBlank(url) && StringUtils.containsIgnoreCase(url, MUSIC_163_HOST);
    }
}
