package dev.patpateverything.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.patpateverything.client.ItemPatId;
import dev.patpateverything.client.ItemPats;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public class ItemEntityRendererMixin {
	//? if >=1.21.2 {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/item/ItemEntity;Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;F)V", at = @At("TAIL"))
	private void patpatEverything$remember(
			net.minecraft.world.entity.item.ItemEntity entity,
			net.minecraft.client.renderer.entity.state.ItemEntityRenderState state,
			float partialTick,
			CallbackInfo ci
	) {
		((ItemPatId) (Object) state).patpatEverything$setId(entity.getId());
	}
	//?}

	//? if >=26.1 {
	@Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At("HEAD"))
	private void patpatEverything$squash(
			net.minecraft.client.renderer.entity.state.ItemEntityRenderState state,
			PoseStack poseStack,
			net.minecraft.client.renderer.SubmitNodeCollector collector,
			net.minecraft.client.renderer.state.level.CameraRenderState camera,
			CallbackInfo ci
	) {
		ItemPats.squash(((ItemPatId) (Object) state).patpatEverything$getId(), poseStack);
	}
	//?} elif >=1.21.9 {
	/*@Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V", at = @At("HEAD"))
	private void patpatEverything$squash(
			net.minecraft.client.renderer.entity.state.ItemEntityRenderState state,
			PoseStack poseStack,
			net.minecraft.client.renderer.SubmitNodeCollector collector,
			net.minecraft.client.renderer.state.CameraRenderState camera,
			CallbackInfo ci
	) {
		ItemPats.squash(((ItemPatId) (Object) state).patpatEverything$getId(), poseStack);
	}
	*///?} elif >=1.21.2 {
	/*@Inject(method = "render(Lnet/minecraft/client/renderer/entity/state/ItemEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("HEAD"))
	private void patpatEverything$squash(
			net.minecraft.client.renderer.entity.state.ItemEntityRenderState state,
			PoseStack poseStack,
			net.minecraft.client.renderer.MultiBufferSource buffer,
			int light,
			CallbackInfo ci
	) {
		ItemPats.squash(((ItemPatId) (Object) state).patpatEverything$getId(), poseStack);
	}
	*///?} else {
	/*@Inject(method = "render(Lnet/minecraft/world/entity/item/ItemEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("HEAD"))
	private void patpatEverything$squash(
			net.minecraft.world.entity.item.ItemEntity entity,
			float yaw,
			float partialTick,
			PoseStack poseStack,
			net.minecraft.client.renderer.MultiBufferSource buffer,
			int light,
			CallbackInfo ci
	) {
		ItemPats.squash(entity.getId(), poseStack);
	}
	*///?}
}
