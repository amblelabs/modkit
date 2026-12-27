package dev.amble.lib.skin.payload;

import dev.amble.lib.AmbleKit;
import dev.amble.lib.skin.SkinData;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public record SkinSyncPayload(Map<UUID, SkinData> skins) implements CustomPayload {
	public static final CustomPayload.Id<SkinSyncPayload> ID = new CustomPayload.Id<>(AmbleKit.id("skin_sync"));
	public static final PacketCodec<PacketByteBuf, SkinSyncPayload> CODEC =
			PacketCodec.of(SkinSyncPayload::write, SkinSyncPayload::read);

	private void write(PacketByteBuf buf) {
		buf.writeInt(this.skins.size());

		this.skins.forEach((id, data) -> {
			buf.writeUuid(id);
			data.writeBuf(buf);
		});
	}

	private static SkinSyncPayload read(PacketByteBuf buf) {
		int count = buf.readInt();
		Map<UUID, SkinData> skins = new HashMap<>();

		for (int i = 0; i < count; i++) {
			UUID id = buf.readUuid();
			SkinData data = SkinData.readBuf(buf);

			if (data != null)
				skins.put(id, data);
		}

		return new SkinSyncPayload(skins);
	}

	@Override
	public CustomPayload.Id<? extends CustomPayload> getId() {
		return ID;
	}
}