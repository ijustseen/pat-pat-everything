package dev.patpateverything;

import dev.patpateverything.network.BlockPatNetworking;
import net.fabricmc.api.ModInitializer;

public final class PatPatEverything implements ModInitializer {
	public static final String MOD_ID = "patpat_everything";

	@Override
	public void onInitialize() {
		BlockPatNetworking.registerPayloads();
		BlockPatNetworking.registerServer();
	}
}
