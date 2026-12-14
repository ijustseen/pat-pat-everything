package dev.patpateverything.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.patpateverything.PatPatEverything;
import dev.patpateverything.client.ActivePats.Pat;
import dev.patpateverything.network.Ids;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.RenderShape;
//? if <26.1 {
/*
import net.minecraft.client.renderer.MultiBufferSource;
*///?}
import org.joml.Matrix4f;

//? if >=1.21.9 {
import net.minecraft.client.renderer.SubmitNodeCollector;
//?}

public final class BlockPatRenderer {
	private static final int FULL_BRIGHT = 15728880;

	private BlockPatRenderer() {
	}

	public static void register() {
		//? if >=26.1 {
		net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents.COLLECT_SUBMITS.register(context ->
				renderWithCollector(context.poseStack(), context.submitNodeCollector()));
		//?} elif >=1.21.10 {
		/*net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.AFTER_ENTITIES.register(context ->
				renderWithBuffer(context.matrices(), context.consumers()));
		*///?} elif <1.21.9 {
		/*net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.AFTER_ENTITIES.register(context -> {
			if (context.matrixStack() == null || context.consumers() == null) {
				return;
			}
			renderWithBuffer(context.matrixStack(), context.consumers());
		});
		*///?}
	}

	//? if >=1.21.9 {
	public static void renderWithCollector(PoseStack poseStack, SubmitNodeCollector collector) {
		long now = System.currentTimeMillis();
		List<Pat> pats = ActivePats.snapshot();
		List<ItemPats.Hand> hands = ItemPats.hands();
		if (pats.isEmpty() && hands.isEmpty()) {
			return;
		}
		//? if >=26.2 {
		Camera camera = Minecraft.getInstance().gameRenderer.mainCamera();
		//?} else {
		/*Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
		*///?}
		var texture = findTexture();
		var layer = texture == null ? null : layer(texture);
		for (Pat pat : pats) {
			submitSquash(poseStack, collector, pat, camera, now);
			if (layer == null) {
				continue;
			}
			poseStack.pushPose();
			place(poseStack, camera, pat, now);
			int frame = pat.frame(now);
			collector.submitCustomGeometry(poseStack, layer, (entry, builder) -> emit(builder, entry.pose(), frame));
			poseStack.popPose();
		}
		if (layer != null) {
			for (ItemPats.Hand hand : hands) {
				poseStack.pushPose();
				placeFacing(poseStack, camera, hand.x(), hand.y(), hand.z(), 0, 0, 0, hand.press());
				int frame = hand.frame();
				collector.submitCustomGeometry(poseStack, layer, (entry, builder) -> emit(builder, entry.pose(), frame));
				poseStack.popPose();
			}
		}
	}

	private static void submitSquash(PoseStack poseStack, SubmitNodeCollector collector, Pat pat, Camera camera, long now) {
		if (!(Minecraft.getInstance().level instanceof ClientLevel level)) {
			return;
		}
		if (pat.state().getRenderShape() != RenderShape.MODEL) {
			return;
		}
		poseStack.pushPose();
		placeSquash(poseStack, camera, pat, now);
		//? if >=26.2 {
		collector.submitMovingBlock(poseStack, movingState(level, pat), 0);
		//?} elif >=26.1 {
		/*collector.submitMovingBlock(poseStack, movingState(level, pat));
		*///?} else {
		/*var moving = new net.minecraft.client.renderer.block.MovingBlockRenderState();
		moving.randomSeedPos = pat.pos();
		moving.blockPos = pat.pos();
		moving.blockState = pat.state();
		moving.biome = level.getBiome(pat.pos());
		moving.level = level;
		collector.submitMovingBlock(poseStack, moving);
		*///?}
		poseStack.popPose();
	}
	//?}

	//? if >=26.1 {
	private static net.minecraft.client.renderer.block.MovingBlockRenderState movingState(ClientLevel level, Pat pat) {
		var moving = new net.minecraft.client.renderer.block.MovingBlockRenderState();
		moving.randomSeedPos = pat.pos();
		moving.blockPos = pat.pos();
		moving.blockState = pat.state();
		moving.biome = level.getBiome(pat.pos());
		moving.cardinalLighting = level.cardinalLighting();
		moving.lightEngine = level.getLightEngine();
		return moving;
	}
	//?}

	//? if <26.1 {
	/*
	private static void renderWithBuffer(PoseStack poseStack, MultiBufferSource buffers) {
		long now = System.currentTimeMillis();
		List<Pat> pats = ActivePats.snapshot();
		List<ItemPats.Hand> hands = ItemPats.hands();
		if (pats.isEmpty() && hands.isEmpty()) {
			return;
		}
		var texture = findTexture();
		var layer = texture == null ? null : layer(texture);
		VertexConsumer consumer = layer == null ? null : buffers.getBuffer(layer);
		Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
		var minecraft = Minecraft.getInstance();
		for (Pat pat : pats) {
			if (pat.state().getRenderShape() == RenderShape.MODEL && minecraft.level != null) {
				poseStack.pushPose();
				placeSquash(poseStack, camera, pat, now);
				int light = net.minecraft.client.renderer.LevelRenderer.getLightColor(minecraft.level, pat.pos());
				minecraft.getBlockRenderer().renderSingleBlock(pat.state(), poseStack, buffers, light, OverlayTexture.NO_OVERLAY);
				poseStack.popPose();
			}
			if (consumer == null) {
				continue;
			}
			poseStack.pushPose();
			place(poseStack, camera, pat, now);
			emit(consumer, poseStack.last().pose(), pat.frame(now));
			poseStack.popPose();
		}
		if (consumer != null) {
			for (ItemPats.Hand hand : hands) {
				poseStack.pushPose();
				placeFacing(poseStack, camera, hand.x(), hand.y(), hand.z(), 0, 0, 0, hand.press());
				emit(consumer, poseStack.last().pose(), hand.frame());
				poseStack.popPose();
			}
		}
	}
	*///?}

	private static void place(PoseStack poseStack, Camera camera, Pat pat, long now) {
		placeFacing(poseStack, camera, pat.x(), pat.y(), pat.z(), pat.stepX(), pat.stepY(), pat.stepZ(), pat.press(now));
	}

	private static void placeFacing(PoseStack poseStack, Camera camera, double x, double y, double z, int stepX, int stepY, int stepZ, float press) {
		double out = 0.22 - press * 0.16;
		//? if >=1.21.11 {
		var cam = camera.position();
		//?} else {
		/*var cam = camera.getPosition();
		*///?}
		poseStack.translate(
				x + stepX * out - cam.x,
				y + stepY * out - cam.y,
				z + stepZ * out - cam.z
		);
		//? if >=26.3 {
		poseStack.rotate(camera.rotation());
		//?} else {
		/*poseStack.mulPose(camera.rotation());
		*///?}
		poseStack.scale(0.75F, -0.75F, 0.75F);
	}

	private static void placeSquash(PoseStack poseStack, Camera camera, Pat pat, long now) {
		float yScale = 1F - 0.425F * pat.press(now);
		//? if >=1.21.11 {
		var cam = camera.position();
		//?} else {
		/*var cam = camera.getPosition();
		*///?}
		poseStack.translate(pat.pos().getX() - cam.x, pat.pos().getY() - cam.y, pat.pos().getZ() - cam.z);
		poseStack.scale(1F, yScale, 1F);
	}

	private static void emit(VertexConsumer consumer, Matrix4f matrix, int frame) {
		float u1 = frame / (float) ActivePats.FRAMES;
		float u2 = u1 + 1F / ActivePats.FRAMES;
		float x1 = -0.5F;
		float x2 = 0.5F;
		float y1 = -0.5F;
		float y2 = 0.5F;
		vertex(consumer, matrix, x1, y1, u1, 0F);
		vertex(consumer, matrix, x1, y2, u1, 1F);
		vertex(consumer, matrix, x2, y2, u2, 1F);
		vertex(consumer, matrix, x2, y1, u2, 0F);
	}

	private static void vertex(VertexConsumer consumer, Matrix4f matrix, float x, float y, float u, float v) {
		consumer.addVertex(matrix, x, y, 0F)
				.setColor(255, 255, 255, 255)
				.setUv(u, v)
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(FULL_BRIGHT)
				.setNormal(0F, 1F, 0F);
	}

	//? if >=1.21.11 {
	private static net.minecraft.resources.Identifier findTexture() {
		var manager = Minecraft.getInstance().getResourceManager();
		var patpat = Ids.of("patpat", "textures/default/patpat.png");
		if (manager.getResource(patpat).isPresent()) {
			return patpat;
		}
		var fallback = Ids.of(PatPatEverything.MOD_ID, "textures/pat.png");
		if (manager.getResource(fallback).isPresent()) {
			return fallback;
		}
		return null;
	}

	private static net.minecraft.client.renderer.rendertype.RenderType layer(net.minecraft.resources.Identifier texture) {
		return net.minecraft.client.renderer.rendertype.RenderTypes.entityTranslucent(texture);
	}
	//?} else {
	/*private static net.minecraft.resources.ResourceLocation findTexture() {
		var manager = Minecraft.getInstance().getResourceManager();
		var patpat = Ids.of("patpat", "textures/default/patpat.png");
		if (manager.getResource(patpat).isPresent()) {
			return patpat;
		}
		var fallback = Ids.of(PatPatEverything.MOD_ID, "textures/pat.png");
		if (manager.getResource(fallback).isPresent()) {
			return fallback;
		}
		return null;
	}

	private static net.minecraft.client.renderer.RenderType layer(net.minecraft.resources.ResourceLocation texture) {
		return net.minecraft.client.renderer.RenderType.entityTranslucent(texture);
	}
	*///?}
}
