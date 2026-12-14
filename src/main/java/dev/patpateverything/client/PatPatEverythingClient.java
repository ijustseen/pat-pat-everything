package dev.patpateverything.client;

import dev.patpateverything.network.BlockPatPayload;
import dev.patpateverything.network.ItemPatPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class PatPatEverythingClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		BlockPatRenderer.register();
		BlockPatController.register();
		ClientPlayNetworking.registerGlobalReceiver(BlockPatPayload.TYPE, (payload, context) ->
				context.client().execute(() -> BlockPatController.playRemote(payload)));
		ClientPlayNetworking.registerGlobalReceiver(ItemPatPayload.TYPE, (payload, context) ->
				context.client().execute(() -> BlockPatController.playRemoteItem(payload)));
	}
}
