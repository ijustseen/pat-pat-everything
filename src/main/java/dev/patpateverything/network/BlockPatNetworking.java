package dev.patpateverything.network;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;

public final class BlockPatNetworking {
	private static final double MAX_DISTANCE_SQR = 8.0 * 8.0;
	private static final int MIN_INTERVAL_TICKS = 4;
	private static final Map<UUID, Long> LAST_PAT = new ConcurrentHashMap<>();

	private BlockPatNetworking() {
	}

	public static void registerPayloads() {
		//? if >=26.1 {
		PayloadTypeRegistry.serverboundPlay().register(BlockPatPayload.TYPE, BlockPatPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(BlockPatPayload.TYPE, BlockPatPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(ItemPatPayload.TYPE, ItemPatPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(ItemPatPayload.TYPE, ItemPatPayload.CODEC);
		//?} else {
		/*PayloadTypeRegistry.playC2S().register(BlockPatPayload.TYPE, BlockPatPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(BlockPatPayload.TYPE, BlockPatPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(ItemPatPayload.TYPE, ItemPatPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(ItemPatPayload.TYPE, ItemPatPayload.CODEC);
		*///?}
	}

	public static void registerServer() {
		ServerPlayNetworking.registerGlobalReceiver(BlockPatPayload.TYPE, (payload, context) -> {
			ServerPlayer sender = context.player();
			if (!(sender.level() instanceof ServerLevel level)) {
				return;
			}
			if (sender.distanceToSqr(payload.x(), payload.y(), payload.z()) > MAX_DISTANCE_SQR) {
				return;
			}
			if (level.getBlockState(payload.pos()).isAir()) {
				return;
			}
			long now = level.getGameTime();
			Long last = LAST_PAT.get(sender.getUUID());
			if (last != null && now - last < MIN_INTERVAL_TICKS) {
				return;
			}
			LAST_PAT.put(sender.getUUID(), now);
			for (ServerPlayer other : PlayerLookup.tracking(sender)) {
				if (other != sender) {
					ServerPlayNetworking.send(other, payload);
				}
			}
		});
		ServerPlayNetworking.registerGlobalReceiver(ItemPatPayload.TYPE, (payload, context) -> {
			ServerPlayer sender = context.player();
			if (!(sender.level() instanceof ServerLevel level)) {
				return;
			}
			if (!(level.getEntity(payload.entityId()) instanceof ItemEntity item)) {
				return;
			}
			if (sender.distanceToSqr(item) > MAX_DISTANCE_SQR) {
				return;
			}
			long now = level.getGameTime();
			Long last = LAST_PAT.get(sender.getUUID());
			if (last != null && now - last < MIN_INTERVAL_TICKS) {
				return;
			}
			LAST_PAT.put(sender.getUUID(), now);
			for (ServerPlayer other : PlayerLookup.tracking(item)) {
				if (other != sender) {
					ServerPlayNetworking.send(other, payload);
				}
			}
		});
	}
}
