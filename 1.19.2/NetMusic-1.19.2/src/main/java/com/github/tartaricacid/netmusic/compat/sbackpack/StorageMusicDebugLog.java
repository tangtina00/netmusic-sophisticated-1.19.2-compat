package com.github.tartaricacid.netmusic.compat.sbackpack;

import net.minecraftforge.fml.loading.FMLPaths;

import javax.annotation.Nullable;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.UUID;
import java.util.stream.Stream;

final class StorageMusicDebugLog {
	private static final int MAX_LOG_FILES = 8;
	private static final DateTimeFormatter FILE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss.SSS");
	private static final DateTimeFormatter LINE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

	@Nullable
	private static Path logFile;

	private StorageMusicDebugLog() {}

	static void log(UUID storageUuid, int requestId, String event, String details) {
		log(storageUuid, String.valueOf(requestId), event, details);
	}

	static void log(UUID storageUuid, String event, String details) {
		log(storageUuid, "-", event, details);
	}

	static String sanitizeUrl(String url) {
		try {
			URL parsed = new URL(url);
			if ("file".equals(parsed.getProtocol())) {
				return "file://<local-file>";
			}
			String sanitized = parsed.getProtocol() + "://" + parsed.getHost() + parsed.getPath();
			return sanitized.isEmpty() ? "<empty>" : sanitized;
		} catch (MalformedURLException e) {
			return "<malformed>";
		}
	}

	private static synchronized void log(UUID storageUuid, String requestId, String event, String details) {
		try {
			Path file = getLogFile();
			String line = LINE_TIME.format(LocalDateTime.now())
					+ " thread=" + Thread.currentThread().getName()
					+ " storage=" + storageUuid
					+ " request=" + requestId
					+ " event=" + event
					+ " details=" + details
					+ System.lineSeparator();
			Files.writeString(file, line, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
		} catch (IOException ignored) {
			// Debug logging must never affect playback.
		}
	}

	private static Path getLogFile() throws IOException {
		if (logFile == null) {
			Path logDir = FMLPaths.GAMEDIR.get().resolve("netmusic-storage-debug");
			Files.createDirectories(logDir);
			logFile = logDir.resolve(FILE_TIME.format(LocalDateTime.now()) + ".log");
			rotateLogs(logDir);
		}
		return logFile;
	}

	private static void rotateLogs(Path logDir) throws IOException {
		try (Stream<Path> logs = Files.list(logDir)) {
			Path[] sortedLogs = logs
					.filter(path -> path.getFileName().toString().endsWith(".log"))
					.sorted(Comparator.comparing((Path path) -> path.getFileName().toString()).reversed())
					.toArray(Path[]::new);
			for (int i = MAX_LOG_FILES; i < sortedLogs.length; i++) {
				Files.deleteIfExists(sortedLogs[i]);
			}
		}
	}
}
