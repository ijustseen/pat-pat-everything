package dev.patpateverything.client;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.item.ItemEntity;

public final class ItemPats {
	private static final int DURATION_MS = ActivePats.DURATION_MS;
	private static final Map<Integer, Long> START = new HashMap<>();

	private ItemPats() {
	}

	public static void add(int entityId) {
		START.put(entityId, System.currentTimeMillis());
	}

	public static void tick() {
		long now = System.currentTimeMillis();
		START.entrySet().removeIf(entry -> now - entry.getValue() >= DURATION_MS);
	}

	public static void squash(int entityId, PoseStack poseStack) {
		Long start = START.get(entityId);
		if (start == null) {
			return;
		}
		float yScale = 1F - 0.425F * press(start, System.currentTimeMillis());
		poseStack.scale(1F, yScale, 1F);
	}

	public static List<Hand> hands() {
		Minecraft minecraft = Minecraft.getInstance();
		if (!(minecraft.level instanceof ClientLevel level) || START.isEmpty()) {
			return List.of();
		}
		long now = System.currentTimeMillis();
		List<Hand> hands = new ArrayList<>();
		for (var entry : START.entrySet()) {
			if (!(level.getEntity(entry.getKey()) instanceof ItemEntity item)) {
				continue;
			}
			float amount = press(entry.getValue(), now);
			float eased = eased(entry.getValue(), now);
			int frame = Math.min(ActivePats.FRAMES - 1, (int) (eased * ActivePats.FRAMES));
			hands.add(new Hand(item.getX(), item.getY() + item.getBbHeight() * 0.5, item.getZ(), amount, frame));
		}
		return hands;
	}

	private static float eased(long start, long now) {
		float t = Math.min(1F, Math.max(0F, (now - start) / (float) DURATION_MS));
		return 1F - (1F - t) * (1F - t);
	}

	private static float press(long start, long now) {
		return (float) Math.sin(eased(start, now) * Math.PI);
	}

	public record Hand(double x, double y, double z, float press, int frame) {
	}
}
