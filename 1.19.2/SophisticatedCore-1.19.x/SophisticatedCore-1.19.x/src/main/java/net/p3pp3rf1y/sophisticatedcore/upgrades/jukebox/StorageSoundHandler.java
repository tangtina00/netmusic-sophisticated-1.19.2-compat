package net.p3pp3rf1y.sophisticatedcore.upgrades.jukebox;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.EntityBoundSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class StorageSoundHandler {
	private static final int SOUND_STOP_CHECK_INTERVAL = 10;
	private static final String NETMUSIC_PLAY_MESSAGE = "com.github.tartaricacid.netmusic.compat.sbackpack.PlayNetMusicDiscMessage";

	private StorageSoundHandler() {}

	private static final Map<UUID, SoundInstance> storageSounds = new ConcurrentHashMap<>();
	private static long lastPlaybackChecked = 0;

	public static void playStorageSound(UUID storageUuid, SoundInstance sound) {
		logNetMusic(storageUuid, "storage-play", "type=" + sound.getClass().getName());
		stopStorageSound(storageUuid, false);
		storageSounds.put(storageUuid, sound);
		Minecraft.getInstance().getSoundManager().play(sound);
	}

	public static void stopStorageSound(UUID storageUuid) {
		stopStorageSound(storageUuid, true);
	}

	private static void stopStorageSound(UUID storageUuid, boolean cancelPending) {
		logNetMusic(storageUuid, "storage-stop", "cancelPending=" + cancelPending + ", hasSound=" + storageSounds.containsKey(storageUuid));
		if (cancelPending) {
			cancelPendingStorageSound(storageUuid);
		}
		SoundInstance sound = storageSounds.remove(storageUuid);
		if (sound != null) {
			cancelStorageSound(sound);
			Minecraft.getInstance().getSoundManager().stop(sound);
		}
	}

	public static void tick(TickEvent.LevelTickEvent event) {
		if (!storageSounds.isEmpty() && lastPlaybackChecked < event.level.getGameTime() - SOUND_STOP_CHECK_INTERVAL) {
			lastPlaybackChecked = event.level.getGameTime();
			storageSounds.entrySet().removeIf(entry -> {
				SoundInstance sound = entry.getValue();
				if (Minecraft.getInstance().getSoundManager().isActive(sound)) {
					return false;
				}
				boolean remove = !(sound instanceof TickableSoundInstance tickableSound) || tickableSound.isStopped();
				if (remove) {
					logNetMusic(entry.getKey(), "storage-remove-inactive", "type=" + sound.getClass().getName());
				}
				return remove;
			});
		}
	}

	private static void cancelStorageSound(SoundInstance sound) {
		try {
			sound.getClass().getMethod("cancel").invoke(sound);
		} catch (NoSuchMethodException ignored) {
			// Vanilla sounds do not expose cancellation; SoundManager.stop handles them.
		} catch (ReflectiveOperationException ignored) {
			// Optional compatibility hook only; do not break vanilla disc stopping.
		}
	}

	private static void cancelPendingStorageSound(UUID storageUuid) {
		try {
			Class.forName(NETMUSIC_PLAY_MESSAGE).getMethod("cancelStorageSound", UUID.class).invoke(null, storageUuid);
		} catch (ClassNotFoundException | NoSuchMethodException ignored) {
			// NetMusic is optional.
		} catch (ReflectiveOperationException ignored) {
			// Optional compatibility hook only.
		}
	}

	private static void logNetMusic(UUID storageUuid, String event, String details) {
		try {
			Class.forName(NETMUSIC_PLAY_MESSAGE).getMethod("logStorageSound", UUID.class, String.class, String.class).invoke(null, storageUuid, event, details);
		} catch (ClassNotFoundException | NoSuchMethodException ignored) {
			// NetMusic is optional.
		} catch (ReflectiveOperationException ignored) {
			// Optional debug hook only.
		}
	}

	public static void playStorageSound(SoundEvent soundEvent, UUID storageUuid, BlockPos pos) {
		playStorageSound(storageUuid, SimpleSoundInstance.forRecord(soundEvent, pos.getX(), pos.getY(), pos.getZ()));
	}

	public static void playStorageSound(SoundEvent soundEvent, UUID storageUuid, int entityId) {
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null) {
			return;
		}

		Entity entity = level.getEntity(entityId);
		if (!(entity instanceof LivingEntity)) {
			return;
		}
		playStorageSound(storageUuid, new EntityBoundSoundInstance(soundEvent, SoundSource.RECORDS, 2, 1, entity, level.random.nextLong()));
	}

	@SuppressWarnings({"unused", "java:S1172"}) // needs to be here for addListener to recognize which event this method should be subscribed to
	public static void onWorldUnload(LevelEvent.Unload evt) {
		storageSounds.keySet().forEach(storageUuid -> logNetMusic(storageUuid, "storage-world-unload", "stopping sound"));
		storageSounds.values().forEach(sound -> {
			cancelStorageSound(sound);
			Minecraft.getInstance().getSoundManager().stop(sound);
		});
		storageSounds.clear();
		lastPlaybackChecked = 0;
	}
}
