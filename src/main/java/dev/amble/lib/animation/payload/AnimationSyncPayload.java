package dev.amble.lib.animation.payload;

import dev.amble.lib.AmbleKit;
import dev.amble.lib.animation.AnimationTracker;
import dev.amble.lib.client.bedrock.BedrockAnimationReference;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public record AnimationSyncPayload(Map<UUID, AnimationTracker.Entry> entries, Optional<UUID> removed) implements CustomPayload {
	public static final CustomPayload.Id<AnimationSyncPayload> ID = new CustomPayload.Id<>(AmbleKit.id("animation_sync"));
	public static final PacketCodec<PacketByteBuf, AnimationSyncPayload> CODEC =
			PacketCodec.of(AnimationSyncPayload::write, AnimationSyncPayload::read);

	private void write(PacketByteBuf buf) {
		buf.writeBoolean(this.removed.isPresent());

		if (this.removed.isPresent()) {
			buf.writeUuid(this.removed.get());
			return;
		}

		buf.writeInt(this.entries.size());
		this.entries.forEach((id, entry) -> {
			buf.writeUuid(id);
			buf.writeIdentifier(entry.reference().id());
			buf.writeLong(entry.startTime());
		});
	}

	private static AnimationSyncPayload read(PacketByteBuf buf) {
		if (buf.readBoolean())
			return new AnimationSyncPayload(Map.of(), Optional.of(buf.readUuid()));

		int count = buf.readInt();
		Map<UUID, AnimationTracker.Entry> entries = new HashMap<>();

		for (int i = 0; i < count; i++) {
			UUID id = buf.readUuid();
			BedrockAnimationReference reference = BedrockAnimationReference.parse(buf.readIdentifier());
			long startTime = buf.readLong();

			entries.put(id, new AnimationTracker.Entry(reference, startTime));
		}

		return new AnimationSyncPayload(entries, Optional.empty());
	}

	@Override
	public CustomPayload.Id<? extends CustomPayload> getId() {
		return ID;
	}
}