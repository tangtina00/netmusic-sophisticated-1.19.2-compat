package com.github.tartaricacid.netmusic.compat.sbackpack;

import com.github.tartaricacid.netmusic.item.ItemMusicCD;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.Optional;
import java.util.UUID;

public class NetMusicDiscHandler implements InvocationHandler {
	private static final String PACKET_HANDLER = "net.p3pp3rf1y.sophisticatedcore.network.PacketHandler";
	private static final String SERVER_STORAGE_SOUND_HANDLER = "net.p3pp3rf1y.sophisticatedcore.upgrades.jukebox.ServerStorageSoundHandler";
	private static final int PLAYBACK_GRACE_TICKS = 100;

	@Override
	public Object invoke(Object proxy, Method method, Object[] args) throws ReflectiveOperationException {
		return switch (method.getName()) {
			case "getSongInfo" -> Optional.ofNullable(ItemMusicCD.getSongInfo((ItemStack) args[0]));
			case "playDisc" -> {
				if (args[1] instanceof BlockPos pos) {
					playDisc((ServerLevel) args[0], pos, (UUID) args[2], (ItemStack) args[3], (Runnable) args[4]);
				} else {
					playDisc((ServerLevel) args[0], (Vec3) args[1], (UUID) args[2], (ItemStack) args[3], (Integer) args[4], (Runnable) args[5]);
				}
				yield null;
			}
			case "getMusicLengthInTicks" -> Optional.ofNullable(ItemMusicCD.getSongInfo((ItemStack) args[0])).map(this::getMusicLengthInTicks);
			case "supports" -> ItemMusicCD.getSongInfo((ItemStack) args[0]) != null;
			case "getRandomDisc" -> getRandomDisc((RandomSource) args[0]);
			case "getMusicDiscSize" -> 0;
			case "toString" -> "NetMusicDiscHandler";
			case "hashCode" -> System.identityHashCode(proxy);
			case "equals" -> proxy == args[0];
			default -> throw new UnsupportedOperationException("Unsupported disc handler method: " + method.getName());
		};
	}

	private void playDisc(ServerLevel serverLevel, BlockPos position, UUID storageUuid, ItemStack discItemStack, Runnable onFinished) throws ReflectiveOperationException {
		ItemMusicCD.SongInfo songInfo = ItemMusicCD.getSongInfo(discItemStack);
		if (songInfo == null) {
			return;
		}
		Vec3 pos = Vec3.atCenterOf(position);
		putSoundInfo(serverLevel, storageUuid, onFinished, pos, serverLevel.getGameTime() + getMusicLengthInTicks(songInfo));
		sendToAllNear(serverLevel, pos, new PlayNetMusicDiscMessage(storageUuid, songInfo, position));
	}

	private void playDisc(ServerLevel serverLevel, Vec3 position, UUID storageUuid, ItemStack discItemStack, int entityId, Runnable onFinished) throws ReflectiveOperationException {
		ItemMusicCD.SongInfo songInfo = ItemMusicCD.getSongInfo(discItemStack);
		if (songInfo == null) {
			return;
		}
		putSoundInfo(serverLevel, storageUuid, onFinished, position, serverLevel.getGameTime() + getMusicLengthInTicks(songInfo));
		sendToAllNear(serverLevel, position, new PlayNetMusicDiscMessage(storageUuid, songInfo, entityId));
	}

	private int getMusicLengthInTicks(ItemMusicCD.SongInfo songInfo) {
		return songInfo.songTime * 20 + PLAYBACK_GRACE_TICKS;
	}

	private Optional<ItemStack> getRandomDisc(RandomSource randomSource) {
		return Optional.empty();
	}

	private void putSoundInfo(ServerLevel serverLevel, UUID storageUuid, Runnable onFinished, Vec3 pos, long finishTime) throws ReflectiveOperationException {
		Class.forName(SERVER_STORAGE_SOUND_HANDLER)
				.getMethod("putSoundInfo", ServerLevel.class, UUID.class, Runnable.class, Vec3.class, long.class)
				.invoke(null, serverLevel, storageUuid, onFinished, pos, finishTime);
	}

	private void sendToAllNear(ServerLevel serverLevel, Vec3 pos, PlayNetMusicDiscMessage message) throws ReflectiveOperationException {
		Class<?> packetHandlerClass = Class.forName(PACKET_HANDLER);
		Object packetHandler = packetHandlerClass.getField("INSTANCE").get(null);
		packetHandlerClass
				.getMethod("sendToAllNear", ServerLevel.class, ResourceKey.class, Vec3.class, int.class, Object.class)
				.invoke(packetHandler, serverLevel, serverLevel.dimension(), pos, 128, message);
	}
}
