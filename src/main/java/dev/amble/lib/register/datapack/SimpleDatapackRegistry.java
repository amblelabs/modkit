package dev.amble.lib.register.datapack;

import java.io.InputStream;
import java.util.List;
import java.util.function.Function;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import dev.amble.lib.AmbleKit;
import dev.amble.lib.api.Identifiable;
import dev.amble.lib.util.ServerLifecycleHooks;

public abstract class SimpleDatapackRegistry<T extends Identifiable> extends DatapackRegistry<T>
        implements SimpleSynchronousResourceReloadListener {

    private final Function<InputStream, T> deserializer;
    private final Codec<T> codec;
    protected final Identifier packet;
    private final Identifier name;
    private final boolean sync;
    private final CustomPayload.Id<SyncPayload<T>> payloadId;

    public SimpleDatapackRegistry(Function<InputStream, T> deserializer, Codec<T> codec, Identifier packet,
                                  Identifier name, boolean sync) {
        this.deserializer = deserializer;
        this.codec = codec;
        this.packet = packet;
        this.name = name;
        this.sync = sync;
        this.payloadId = new CustomPayload.Id<>(packet);
    }

    protected SimpleDatapackRegistry(Function<InputStream, T> deserializer, Codec<T> codec, String packet, String name,
                                     boolean sync, String modid) {
        this(deserializer, codec, Identifier.of(modid, "sync_" + packet), Identifier.of(modid, name), sync);
    }

    protected SimpleDatapackRegistry(Function<InputStream, T> deserializer, Codec<T> codec, String name, boolean sync, String modid) {
        this(deserializer, codec, name, name, sync, modid);
    }

    /**
     * @deprecated Use {@link #SimpleDatapackRegistry(Function, Codec, String, boolean, String)} instead and provide your own modid
     */
    @Deprecated(forRemoval = true, since = "1.0.11")
    protected SimpleDatapackRegistry(Function<InputStream, T> deserializer, Codec<T> codec, String name) {
        this(deserializer, codec, name, name, true, AmbleKit.MOD_ID);
    }

    public void onClientInit() {
        if (!this.sync)
            return;

        ClientPlayNetworking.registerGlobalReceiver(this.payloadId,
                (payload, context) -> this.readFromServer(payload.values()));

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            this.clearCache();
            this.defaults();
        });
    }

    /**
     * @implNote Currently not implemented as there's no dedicated server-side logic
     */
    public void onServerInit() {
    }

    public void onCommonInit() {
        ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(this);

        if (!this.sync)
            return;

        PacketCodec<RegistryByteBuf, SyncPayload<T>> payloadCodec = PacketCodecs.registryCodec(this.codec)
                .collect(PacketCodecs.toList())
                .xmap(values -> new SyncPayload<>(this.payloadId, values), SyncPayload::values);
        PayloadTypeRegistry.playS2C().register(this.payloadId, payloadCodec);

        ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((player, joined) -> this.syncToClient(player));
    }

    @Override
    public void syncToEveryone() {
        if (!this.sync || ServerLifecycleHooks.get() == null)
            return;

        super.syncToEveryone();
    }

    @Override
    public void syncToClient(ServerPlayerEntity player) {
        if (!this.sync)
            return;

        ServerPlayNetworking.send(player, new SyncPayload<>(this.payloadId, List.copyOf(REGISTRY.values())));
    }

    public void readFromServer(List<T> values) {
        if (!this.sync)
            return;

        this.clearCache();
        this.defaults();
        values.forEach(this::register);

        AmbleKit.LOGGER.info("Read {} {} from server", values.size(), this.name);
    }

    protected abstract void defaults();

    protected T read(InputStream stream) {
        return this.deserializer.apply(stream);
    }

    @Override
    public Identifier getFabricId() {
        return this.name;
    }

    @Override
    public void reload(ResourceManager manager) {
        // this.clearCache();
        this.defaults();

        for (Identifier id : manager
                .findResources(this.name.getPath(), filename -> filename.getPath().endsWith(".json")).keySet()) {
            try (InputStream stream = manager.getResource(id).get().getInputStream()) {
                T created = this.read(stream);

                if (created == null)
                    continue;

                this.register(created);
                AmbleKit.LOGGER.info("Loaded datapack {} {}", this.name, created.id());
            } catch (Exception e) {
                AmbleKit.LOGGER.error("Error occurred while loading resource json {}", id, e);
            }
        }

        this.syncToEveryone();
    }

    public record SyncPayload<T>(CustomPayload.Id<SyncPayload<T>> payloadId, List<T> values) implements CustomPayload {
        @Override
        public CustomPayload.Id<? extends CustomPayload> getId() {
            return this.payloadId;
        }
    }
}