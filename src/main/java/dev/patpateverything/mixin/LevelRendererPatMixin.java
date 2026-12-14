package dev.patpateverything.mixin;

import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;

//? if =1.21.9 {
/*
import com.mojang.blaze3d.vertex.PoseStack;
import dev.patpateverything.client.BlockPatRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.LevelRenderState;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
*///?}

@Mixin(LevelRenderer.class)
public class LevelRendererPatMixin {
	//? if =1.21.9 {
	/*
	@Inject(method = "submitEntities", at = @At("RETURN"))
	private void patpatEverything$afterEntities(
			PoseStack poseStack,
			LevelRenderState state,
			SubmitNodeCollector collector,
			CallbackInfo ci
	) {
		BlockPatRenderer.renderWithCollector(poseStack, collector);
	}
	*///?}
}
