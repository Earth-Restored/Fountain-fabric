package micheal65536.fountain.fabric.content.entities;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public class PersonaMobSkinPacket {
	public record PersonaMobSkinPayload(int entityId, String skinId, String skinData, String ownerPlayfabId) implements CustomPayload {
		public static final CustomPayload.Id<PersonaMobSkinPayload> ID = new CustomPayload.Id<>(Identifier.of("fountain", "persona_mob_skin"));

		public static final PacketCodec<RegistryByteBuf, PersonaMobSkinPayload> CODEC = PacketCodec.tuple(
				PacketCodecs.VAR_INT, PersonaMobSkinPayload::entityId,
				PacketCodecs.STRING, PersonaMobSkinPayload::skinId,
				PacketCodecs.STRING, PersonaMobSkinPayload::skinData,
				PacketCodecs.STRING, PersonaMobSkinPayload::ownerPlayfabId,
				PersonaMobSkinPayload::new
		);

		@Override
		public CustomPayload.Id<? extends CustomPayload> getId() {
			return ID;
		}
	}

	public static void register() {
		PayloadTypeRegistry.playC2S().register(PersonaMobSkinPayload.ID, PersonaMobSkinPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(PersonaMobSkinPayload.ID, PersonaMobSkinPacket::handle);
	}

	private static void handle(PersonaMobSkinPayload payload, ServerPlayNetworking.Context context) {
		var player = context.player();
		Entity entity = player.getWorld().getEntityById(payload.entityId());
		if (entity instanceof PersonaMobEntity personaMob) {
			personaMob.setSkinId(payload.skinId());
			personaMob.setSkinData(payload.skinData());
			if (!payload.ownerPlayfabId().isEmpty()) {
				personaMob.setOwnerPlayfabId(payload.ownerPlayfabId());
			}
		}
	}
}
