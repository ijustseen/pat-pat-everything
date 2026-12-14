package dev.patpateverything.network;

import dev.patpateverything.PatPatEverything;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record BlockPatPayload(BlockPos pos, int face, double x, double y, double z) implements CustomPacketPayload {
	public static final Type<BlockPatPayload> TYPE = new Type<>(Ids.of(PatPatEverything.MOD_ID, "block_pat"));
	public static final StreamCodec<RegistryFriendlyByteBuf, BlockPatPayload> CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, BlockPatPayload::pos,
			ByteBufCodecs.VAR_INT, BlockPatPayload::face,
			ByteBufCodecs.DOUBLE, BlockPatPayload::x,
			ByteBufCodecs.DOUBLE, BlockPatPayload::y,
			ByteBufCodecs.DOUBLE, BlockPatPayload::z,
			BlockPatPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
