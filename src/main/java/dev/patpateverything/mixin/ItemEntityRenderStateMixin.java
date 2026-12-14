package dev.patpateverything.mixin;

import dev.patpateverything.client.ItemPatId;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

//? if >=1.21.2 {
@Mixin(net.minecraft.client.renderer.entity.state.ItemEntityRenderState.class)
public class ItemEntityRenderStateMixin implements ItemPatId {
	@Unique
	private int patpatEverything$id = -1;

	@Override
	public int patpatEverything$getId() {
		return this.patpatEverything$id;
	}

	@Override
	public void patpatEverything$setId(int id) {
		this.patpatEverything$id = id;
	}
}
//?} else {
/*public final class ItemEntityRenderStateMixin {
}
*///?}
