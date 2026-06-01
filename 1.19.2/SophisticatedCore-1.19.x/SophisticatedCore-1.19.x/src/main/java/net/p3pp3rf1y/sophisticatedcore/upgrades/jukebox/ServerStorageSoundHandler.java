package net.p3pp3rf1y.sophisticatedcore.upgrades.jukebox;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.RecordItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.p3pp3rf1y.sophisticatedcore.network.PacketHandler;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ServerStorageSoundHandler {
	private ServerStorageSoundHandler() {}

	private static final int KEEP_ALIVE_CHECK_INTERVAL = 10;
	private static final Map<ResourceKey<Level>, Long> lastWorldCheck = new HashMap<>();
	private static final Map<ResourceKey<Level>, Map<UUID, SoundInfo>> worldStorageSoundInfos = new HashMap<>();

	public static void init() {
		MinecraftForge.EVENT_BUS.addListener(ServerStorageSoundHandler::tick);
	}

	public static void tick(TickEvent.LevelTickEvent event) {
		if (event.phase != TickEvent.Phase.END || event.level.isClientSide()) {
			return;
		}
		ServerLevel world = (ServerLevel) event.level;
		ResourceKey<Level> dim = world.dimension();
		if (!worldStorageSoundInfos.containsKey(dim)) {
			return;
		}

		removeFinished(world, dim);

		if (lastWorldCheck.computeIfAbsent(dim, key -> world.getGameTime()) > world.getGameTime() - KEEP_ALIVE_CHECK_INTERVAL || !worldStorageSoundInfos.containsKey(dim)) {
			return;
		}
		lastWorldCheck.put(dim, world.getGameTime());

		worldStorageSoundInfos.get(dim).entrySet().removeIf(entry -> {
			if (entry.getValue().getLastKeepAliveTime() < world.getGameTime() - KEEP_ALIVE_CHECK_INTERVAL) {
				sendStopMessage(world, entry.getValue().getLastPosition(), entry.getKey());
				return true;
			}
			return false;
		});
	}

	private static void removeFinished(ServerLevel world, ResourceKey<Level> dim) {
		List<UUID> storageIdsToRemove = new ArrayList<>();
		worldStorageSoundInfos.get(dim).forEach((storageId, soundInfo) -> {
			if (soundInfo.getFinishTime() <= world.getGameTime()) {
				storageIdsToRemove.add(storageId);
			}
		});
		storageIdsToRemove.forEach(storageId -> removeSoundInfo(world, storageId, true));
	}

	public static void updateKeepAlive(UUID storageUuid, Level world, Vec3 position, Runnable onNoLongerRunning) {
		ResourceKey<Level> dim = world.dimension();
		if (!worldStorageSoundInfos.containsKey(dim) || !worldStorageSoundInfos.get(dim).containsKey(storageUuid)) {
			onNoLongerRunning.run();
			return;
		}
		if (worldStorageSoundInfos.get(dim).containsKey(storageUuid)) {
			worldStorageSoundInfos.get(dim).get(storageUuid).update(world.getGameTime(), position);
		}
	}

	public static void onSoundStopped(ServerLevel world, UUID storageUuid) {
		removeSoundInfo(world, storageUuid, true);
	}

	private static class SoundInfo {
		private final WeakReference<Runnable> onFinishedHandler;
		private long lastKeepAliveTime;
		private Vec3 lastPosition;
		private final long finishTime;

		private SoundInfo(Runnable onFinishedHandler, long lastKeepAliveTime, Vec3 lastPosition, long finishTime) {
			this.onFinishedHandler = new WeakReference<>(onFinishedHandler);
			this.lastKeepAliveTime = lastKeepAliveTime;
			this.lastPosition = lastPosition;
			this.finishTime = finishTime;
		}

		public long getLastKeepAliveTime() {
			return lastKeepAliveTime;
		}

		public Vec3 getLastPosition() {
			return lastPosition;
		}

		public long getFinishTime() {
			return finishTime;
		}

		public void update(long gameTime, Vec3 position) {
			lastKeepAliveTime = gameTime;
			lastPosition = position;
		}

		public void runOnFinished() {
			Runnable handler = onFinishedHandler.get();
			if (handler != null) {
				handler.run();
			}
		}
	}

	public static void startPlayingDisc(ServerLevel serverWorld, BlockPos position, UUID storageUuid, int discItemId, Runnable onStopHandler) {
		Vec3 pos = Vec3.atCenterOf(position);
		PacketHandler.INSTANCE.sendToAllNear(serverWorld, serverWorld.dimension(), pos, 128, new PlayDiscMessage(storageUuid, discItemId, position));
		Item discItem = Item.byId(discItemId);
		putSoundInfo(serverWorld, storageUuid, onStopHandler, pos, serverWorld.getGameTime() + getDiscLengthInTicks(discItem));
	}

	public static void startPlayingDisc(ServerLevel serverWorld, Vec3 position, UUID storageUuid, int entityId, int discItemId, Runnable onStopHandler) {
		PacketHandler.INSTANCE.sendToAllNear(serverWorld, serverWorld.dimension(), position, 128, new PlayDiscMessage(storageUuid, discItemId, entityId));
		Item discItem = Item.byId(discItemId);
		putSoundInfo(serverWorld, storageUuid, onStopHandler, position, serverWorld.getGameTime() + getDiscLengthInTicks(discItem));
	}

	private static int getDiscLengthInTicks(Item discItem) {
		return discItem instanceof RecordItem recordItem ? recordItem.m_43036_() : 0;
	}

	public static void putSoundInfo(ServerLevel serverWorld, UUID storageUuid, Runnable onFinishedHandler, Vec3 pos, long finishTime) {
		worldStorageSoundInfos.computeIfAbsent(serverWorld.dimension(), dim -> new HashMap<>()).put(storageUuid, new SoundInfo(onFinishedHandler, serverWorld.getGameTime(), pos, finishTime));
	}

	public static void stopPlayingDisc(ServerLevel serverWorld, Vec3 position, UUID storageUuid) {
		removeSoundInfo(serverWorld, storageUuid, false);
		sendStopMessage(serverWorld, position, storageUuid);
	}

	private static void removeSoundInfo(ServerLevel serverWorld, UUID storageUuid, boolean finished) {
		ResourceKey<Level> dim = serverWorld.dimension();
		if (worldStorageSoundInfos.containsKey(dim) && worldStorageSoundInfos.get(dim).containsKey(storageUuid)) {
			SoundInfo soundInfo = worldStorageSoundInfos.get(dim).remove(storageUuid);
			if (finished) {
				soundInfo.runOnFinished();
			}
		}
	}

	private static void sendStopMessage(ServerLevel serverWorld, Vec3 position, UUID storageUuid) {
		PacketHandler.INSTANCE.sendToAllNear(serverWorld, serverWorld.dimension(), position, 128, new StopDiscPlaybackMessage(storageUuid));
	}
}
