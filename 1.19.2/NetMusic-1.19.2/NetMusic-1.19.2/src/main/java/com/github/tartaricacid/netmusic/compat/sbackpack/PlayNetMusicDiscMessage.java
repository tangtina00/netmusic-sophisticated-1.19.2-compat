package com.github.tartaricacid.netmusic.compat.sbackpack;

import com.github.tartaricacid.netmusic.NetMusic;
import com.github.tartaricacid.netmusic.api.NetWorker;
import com.github.tartaricacid.netmusic.item.ItemMusicCD;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkEvent;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

public class PlayNetMusicDiscMessage {
	private static final String ERROR_404 = "http://music.163.com/404";
	private static final String MUSIC_163_URL = "https://music.163.com/";
	private static final String LOCAL_FILE_PROTOCOL = "file";
	private static final String STORAGE_SOUND_HANDLER = "net.p3pp3rf1y.sophisticatedcore.upgrades.jukebox.StorageSoundHandler";
	private static final String LOGIN_NEED_UTIL = "com.gly091020.NetMusicLoginNeed.NetMusicLoginNeedUtil";

	private final boolean blockStorage;
	private final UUID storageUuid;
	private final ItemMusicCD.SongInfo songInfo;
	private final int entityId;
	private final BlockPos pos;

	public PlayNetMusicDiscMessage(UUID storageUuid, ItemMusicCD.SongInfo songInfo, BlockPos pos) {
		this.blockStorage = true;
		this.storageUuid = storageUuid;
		this.songInfo = songInfo;
		this.entityId = 0;
		this.pos = pos;
	}

	public PlayNetMusicDiscMessage(UUID storageUuid, ItemMusicCD.SongInfo songInfo, int entityId) {
		this.blockStorage = false;
		this.storageUuid = storageUuid;
		this.songInfo = songInfo;
		this.entityId = entityId;
		this.pos = BlockPos.ZERO;
	}

	public static PlayNetMusicDiscMessage decode(FriendlyByteBuf buf) {
		boolean blockStorage = buf.readBoolean();
		UUID storageUuid = buf.readUUID();
		String songUrl = buf.readUtf();
		String songName = buf.readUtf();
		int songTime = buf.readInt();
		ItemMusicCD.SongInfo songInfo = new ItemMusicCD.SongInfo(songUrl, songName, songTime, false);
		if (blockStorage) {
			return new PlayNetMusicDiscMessage(storageUuid, songInfo, buf.readBlockPos());
		}
		return new PlayNetMusicDiscMessage(storageUuid, songInfo, buf.readInt());
	}

	public static void encode(PlayNetMusicDiscMessage message, FriendlyByteBuf buf) {
		buf.writeBoolean(message.blockStorage);
		buf.writeUUID(message.storageUuid);
		buf.writeUtf(message.songInfo.songUrl);
		buf.writeUtf(message.songInfo.songName);
		buf.writeInt(message.songInfo.songTime);
		if (message.blockStorage) {
			buf.writeBlockPos(message.pos);
		} else {
			buf.writeInt(message.entityId);
		}
	}

	public static void handle(PlayNetMusicDiscMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
		NetworkEvent.Context context = contextSupplier.get();
		if (context.getDirection().getReceptionSide().isClient()) {
			context.enqueueWork(() -> CompletableFuture.runAsync(() -> onHandle(message), Util.backgroundExecutor()));
		}
		context.setPacketHandled(true);
	}

	@OnlyIn(Dist.CLIENT)
	private static void onHandle(PlayNetMusicDiscMessage message) {
		String url = resolveUrl(message.songInfo.songUrl);
		if (url == null || url.equals(ERROR_404)) {
			return;
		}
		try {
			URL finalUrl = new URL(url);
			if (finalUrl.getProtocol().equals(LOCAL_FILE_PROTOCOL) && !new File(finalUrl.toURI()).exists()) {
				NetMusic.LOGGER.info("File not found: {}", url);
				return;
			}
			Minecraft.getInstance().submitAsync(() -> play(message, finalUrl));
		} catch (MalformedURLException | URISyntaxException e) {
			NetMusic.LOGGER.error("Failed to play NetMusic disc from URL: {}", url, e);
		}
	}

	private static String resolveUrl(String url) {
		String loginNeedUrl = resolveLoginNeedUrl(url);
		if (loginNeedUrl != null && !loginNeedUrl.isEmpty()) {
			return loginNeedUrl;
		}
		if (url.startsWith(MUSIC_163_URL)) {
			try {
				return NetWorker.getRedirectUrl(url, NetMusic.NET_EASE_WEB_API.getRequestPropertyData());
			} catch (IOException e) {
				NetMusic.LOGGER.error("Failed to resolve NetEase music URL: {}", url, e);
				return null;
			}
		}
		return url;
	}

	private static String resolveLoginNeedUrl(String url) {
		try {
			Object resolvedUrl = Class.forName(LOGIN_NEED_UTIL).getMethod("pasteVIPUrl", String.class).invoke(null, url);
			return resolvedUrl instanceof String urlString ? urlString : null;
		} catch (ClassNotFoundException e) {
			return null;
		} catch (ReflectiveOperationException e) {
			NetMusic.LOGGER.error("Failed to resolve NetMusic login URL: {}", url, unwrap(e));
			return null;
		}
	}

	@OnlyIn(Dist.CLIENT)
	private static void play(PlayNetMusicDiscMessage message, URL finalUrl) {
		SoundInstance sound;
		if (message.blockStorage) {
			sound = new NetMusicBackpackSound(message.pos, null, finalUrl, message.songInfo.songTime);
		} else {
			ClientLevel level = Minecraft.getInstance().level;
			if (level == null) {
				return;
			}
			Entity entity = level.getEntity(message.entityId);
			if (entity == null) {
				stopStorageSound(message.storageUuid);
				return;
			}
			sound = new NetMusicBackpackSound(BlockPos.ZERO, entity, finalUrl, message.songInfo.songTime);
		}
		playStorageSound(message.storageUuid, sound);
		Minecraft.getInstance().gui.setNowPlaying(Component.literal(message.songInfo.songName));
	}

	private static void playStorageSound(UUID storageUuid, SoundInstance sound) {
		try {
			Class.forName(STORAGE_SOUND_HANDLER).getMethod("playStorageSound", UUID.class, SoundInstance.class).invoke(null, storageUuid, sound);
		} catch (ReflectiveOperationException e) {
			NetMusic.LOGGER.error("Failed to hand NetMusic disc sound to Sophisticated Core", unwrap(e));
		}
	}

	private static void stopStorageSound(UUID storageUuid) {
		try {
			Class.forName(STORAGE_SOUND_HANDLER).getMethod("stopStorageSound", UUID.class).invoke(null, storageUuid);
		} catch (ReflectiveOperationException e) {
			NetMusic.LOGGER.error("Failed to stop Sophisticated Core storage sound", unwrap(e));
		}
	}

	private static Throwable unwrap(ReflectiveOperationException e) {
		return e instanceof InvocationTargetException invocationTargetException ? invocationTargetException.getTargetException() : e;
	}
}
