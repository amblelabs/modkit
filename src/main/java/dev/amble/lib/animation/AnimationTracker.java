package dev.amble.lib.animation;

import dev.amble.lib.AmbleKit;
import dev.amble.lib.client.bedrock.BedrockAnimationReference;
import dev.amble.lib.util.ServerLifecycleHooks;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class AnimationTracker {
	private static final AnimationTracker SERVER = new AnimationTracker();
	private static final AnimationTracker CLIENT = new AnimationTracker();
	public static final Identifier SYNC_KEY = AmbleKit.id("animation_sync");

	public record Entry(BedrockAnimationReference reference, long startTime) {
	}

	public static AnimationTracker getInstance() {
		return SERVER;
	}

	public static AnimationTracker getInstance(@Nullable World world) {
		return world != null && world.isClient() ? CLIENT : SERVER;
	}

	public static void init() {
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> SERVER.sync(handler.getPlayer()));
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> SERVER.clear());
		ServerEntityEvents.ENTITY_UNLOAD.register((entity, world) -> {
			Entity.RemovalReason reason = entity.getRemovalReason();

			if (entity instanceof AnimatedInstance && reason != null && reason.shouldDestroy())
				SERVER.remove(entity.getUuid());
		});

		if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
			initClient();
		}
	}

	@Environment(EnvType.CLIENT)
	private static void initClient() {
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> CLIENT.clear());

		ClientPlayNetworking.registerGlobalReceiver(SYNC_KEY, (client, handler, buf, responseSender) -> {
			int count = buf.readInt();

			if (count == -1) {
				UUID id = buf.readUuid();
				client.execute(() -> CLIENT.removeLocal(id));
				return;
			}

			Map<UUID, Entry> received = new HashMap<>();

			for (int i = 0; i < count; i++) {
				UUID id = buf.readUuid();
				BedrockAnimationReference reference = BedrockAnimationReference.parse(buf.readIdentifier());
				long startTime = buf.readLong();

				received.put(id, new Entry(reference, startTime));
			}

			client.execute(() -> received.forEach(CLIENT::putLocal));
		});
	}

	@Environment(EnvType.CLIENT)
	static void playLocal(AnimatedInstance entity, BedrockAnimationReference animation) {
		MinecraftClient client = MinecraftClient.getInstance();
		long now = client.world == null ? 0 : client.world.getTime();

		CLIENT.putLocal(entity.getUuid(), new Entry(animation, now));
	}

	private final Map<UUID, Entry> animations = new HashMap<>();
	private final Set<UUID> updated = new HashSet<>();

	@Nullable
	public Entry getEntry(UUID id) {
		return this.animations.get(id);
	}

	@Nullable
	public BedrockAnimationReference get(AnimatedInstance entity) {
		Entry entry = this.animations.get(entity.getUuid());
		return entry == null ? null : entry.reference();
	}

	public long getElapsedTicks(AnimatedInstance entity) {
		Entry entry = this.animations.get(entity.getUuid());
		World world = entity.getWorld();

		if (entry == null || world == null)
			return 0;

		return Math.max(0, world.getTime() - entry.startTime());
	}

	public void add(UUID id, BedrockAnimationReference animation) {
		MinecraftServer server = ServerLifecycleHooks.get();
		Entry entry = new Entry(animation, server == null ? 0 : server.getOverworld().getTime());

		this.animations.put(id, entry);
		this.sync(this.toBuf(id, entry));
	}

	public void add(AnimatedInstance entity, BedrockAnimationReference animation) {
		this.add(entity.getUuid(), animation);
	}

	public void putLocal(UUID id, Entry entry) {
		this.animations.put(id, entry);
		this.updated.add(id);
	}

	public void removeLocal(UUID id) {
		this.animations.remove(id);
		this.updated.remove(id);
	}

	public void removeLocal(AnimatedInstance entity) {
		this.removeLocal(entity.getUuid());
	}

	public void remove(UUID id) {
		if (this.animations.remove(id) == null)
			return;

		this.updated.remove(id);
		this.sync(this.toRemovalBuf(id));
	}

	public void remove(AnimatedInstance entity) {
		this.remove(entity.getUuid());
	}

	public boolean isDirty(AnimatedInstance entity) {
		return this.updated.remove(entity.getUuid());
	}

	private void clear() {
		this.animations.clear();
		this.updated.clear();
	}

	private PacketByteBuf toBuf(Map<UUID, Entry> map) {
		PacketByteBuf buf = PacketByteBufs.create();

		buf.writeInt(map.size());
		map.forEach((id, entry) -> writeEntry(buf, id, entry));

		return buf;
	}

	private PacketByteBuf toBuf(UUID id, Entry entry) {
		PacketByteBuf buf = PacketByteBufs.create();

		buf.writeInt(1);
		writeEntry(buf, id, entry);

		return buf;
	}

	private static void writeEntry(PacketByteBuf buf, UUID id, Entry entry) {
		buf.writeUuid(id);
		buf.writeIdentifier(entry.reference().id());
		buf.writeLong(entry.startTime());
	}

	private PacketByteBuf toRemovalBuf(UUID id) {
		PacketByteBuf buf = PacketByteBufs.create();

		buf.writeInt(-1);
		buf.writeUuid(id);

		return buf;
	}

	public void sync() {
		this.sync(this.toBuf(this.animations));
	}

	public void sync(ServerPlayerEntity target) {
		this.sync(this.toBuf(this.animations), target);
	}

	private void sync(PacketByteBuf buf) {
		MinecraftServer server = ServerLifecycleHooks.get();

		if (server == null)
			return;

		server.getPlayerManager().getPlayerList().forEach(p -> this.sync(buf, p));
	}

	private void sync(PacketByteBuf buf, ServerPlayerEntity player) {
		ServerPlayNetworking.send(player, SYNC_KEY, buf);
	}
}
