package dev.amble.lib.skin;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.amble.lib.AmbleKit;
import dev.amble.lib.skin.payload.SkinSyncPayload;
import dev.amble.lib.util.ServerLifecycleHooks;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.WorldSavePath;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class SkinTracker extends HashMap<UUID, SkinData> {

	private static SkinTracker INSTANCE;

	public static SkinTracker getInstance() {
		if (INSTANCE == null) {
			INSTANCE = new SkinTracker();
		}
		return INSTANCE;
	}

	public static void init() {
		PayloadTypeRegistry.playS2C().register(SkinSyncPayload.ID, SkinSyncPayload.CODEC);
		INSTANCE = new SkinTracker();

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			getInstance().sync(handler.getPlayer());
		});

		ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
			getInstance().write(server);
		});

		ServerLifecycleEvents.SERVER_STARTED.register(SkinTracker::read);

		if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
			initClient();
		}
	}

	@Environment(EnvType.CLIENT)
	private static void initClient() {
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> getInstance().clear());
		ClientPlayNetworking.registerGlobalReceiver(SkinSyncPayload.ID, (payload, context) -> getInstance().putAll(payload.skins()));
	}

	@Nullable
	public SkinData putSynced(UUID id, SkinData data) {
		SkinData previous = this.put(id, data);
		sync(new SkinSyncPayload(Map.of(id, data)));
		return previous;
	}

	@Nullable
	public SkinData removeSynced(UUID id) {
		SkinData previous = this.remove(id);
		sync(new SkinSyncPayload(Map.of(id, SkinData.clear())));
		return previous;
	}

	public Optional<SkinData> getOptional(UUID id) {
		return Optional.ofNullable(this.get(id));
	}

	private PacketByteBuf toBuf(UUID id, SkinData data) {
		PacketByteBuf buf = PacketByteBufs.create();

		buf.writeInt(1);

		buf.writeUuid(id);
		data.writeBuf(buf);

		return buf;
	}

	private PacketByteBuf toBuf() {
		return toBuf(this);
	}

	private PacketByteBuf toBuf(Map<UUID, SkinData> map) {
		PacketByteBuf buf = PacketByteBufs.create();

		buf.writeInt(map.size());

		for (Map.Entry<UUID, SkinData> entry : map.entrySet()) {
			buf.writeUuid(entry.getKey());

			entry.getValue().writeBuf(buf);
		}

		return buf;
	}

	private void sync(SkinSyncPayload payload) {
		ServerLifecycleHooks.get().getPlayerManager().getPlayerList().forEach(p -> this.sync(payload, p));
	}

	private void sync(SkinSyncPayload payload, ServerPlayerEntity player) {
		ServerPlayNetworking.send(player, payload);
	}

	public void sync() {
		sync(new SkinSyncPayload(Map.copyOf(this)));
	}

	public void sync(ServerPlayerEntity target) {
		sync(new SkinSyncPayload(Map.copyOf(this)), target);
	}

	private void receive(PacketByteBuf buf) {
		int count = buf.readInt();
		for (int i = 0; i < count; i++) {
			UUID id = buf.readUuid();
			SkinData val = SkinData.readBuf(buf);
			if (val == null) continue;
			this.put(id, val);
		}
	}

	private static Path getSavePath(MinecraftServer server) {
		return server.getSavePath(WorldSavePath.ROOT).resolve("amblekit").resolve("skins.json");
	}

	private void write(MinecraftServer server) {
		try {
			Path savePath = getSavePath(server);
			if (!Files.exists(savePath)) {
				Files.createDirectories(savePath.getParent());
			}

			Files.writeString(savePath, AmbleKit.GSON.toJson(this, SkinTracker.class));
		} catch (Exception e) {
			AmbleKit.LOGGER.error("Failed to write skins.json", e);
		}
	}

	private static void read(MinecraftServer server) {
		if (!(Files.exists(getSavePath(server)))) return;

		try {
			String raw = Files.readString(getSavePath(server));
			JsonObject object = JsonParser.parseString(raw).getAsJsonObject();
			INSTANCE = AmbleKit.GSON.fromJson(object, SkinTracker.class);
			INSTANCE.sync();
		} catch (Exception e) {
			AmbleKit.LOGGER.error("Failed to read skins.json", e);
		}
	}
}
