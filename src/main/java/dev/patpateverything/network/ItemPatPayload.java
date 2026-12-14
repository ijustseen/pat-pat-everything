package dev.patpateverything.network;

import dev.patpateverything.PatPatEverything;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ItemPatPayload(int entityId) implements CustomPacketPayload {
	public static final Type<ItemPatPayload> TYPE = new Type<>(Ids.of(PatPatEverything.MOD_ID, "item_pat"));
	public static final StreamCodec<RegistryFriendlyByteBuf, ItemPatPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, ItemPatPayload::entityId,
			ItemPatPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
