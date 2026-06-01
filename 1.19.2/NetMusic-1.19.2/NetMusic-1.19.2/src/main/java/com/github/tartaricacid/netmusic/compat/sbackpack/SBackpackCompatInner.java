package com.github.tartaricacid.netmusic.compat.sbackpack;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.lang.reflect.Proxy;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class SBackpackCompatInner {
	private static final String PACKET_HANDLER = "net.p3pp3rf1y.sophisticatedcore.network.PacketHandler";
	private static final String DISC_HANDLER = "net.p3pp3rf1y.sophisticatedcore.api.IDiscHandler";
	private static final String DISC_HANDLER_REGISTRY = "net.p3pp3rf1y.sophisticatedcore.upgrades.jukebox.DiscHandlerRegistry";

	private SBackpackCompatInner() {}

	static void register() throws ReflectiveOperationException {
		registerNetworkMessage();
		registerDiscHandler();
	}

	private static void registerNetworkMessage() throws ReflectiveOperationException {
		Class<?> packetHandlerClass = Class.forName(PACKET_HANDLER);
		Object packetHandler = packetHandlerClass.getField("INSTANCE").get(null);
		packetHandlerClass.getMethod("registerMessage", Class.class, BiConsumer.class, Function.class, BiConsumer.class).invoke(
				packetHandler,
				PlayNetMusicDiscMessage.class,
				(BiConsumer<PlayNetMusicDiscMessage, FriendlyByteBuf>) PlayNetMusicDiscMessage::encode,
				(Function<FriendlyByteBuf, PlayNetMusicDiscMessage>) PlayNetMusicDiscMessage::decode,
				(BiConsumer<PlayNetMusicDiscMessage, Supplier<NetworkEvent.Context>>) PlayNetMusicDiscMessage::handle
		);
	}

	private static void registerDiscHandler() throws ReflectiveOperationException {
		Class<?> discHandlerInterface = Class.forName(DISC_HANDLER);
		Object discHandler = Proxy.newProxyInstance(
				SBackpackCompatInner.class.getClassLoader(),
				new Class<?>[] {discHandlerInterface},
				new NetMusicDiscHandler()
		);
		Class.forName(DISC_HANDLER_REGISTRY).getMethod("registerHandler", discHandlerInterface).invoke(null, discHandler);
	}
}
