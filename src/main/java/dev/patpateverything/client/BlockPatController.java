package dev.patpateverything.client;

import dev.patpateverything.mixin.KeyMappingAccessor;
import dev.patpateverything.network.BlockPatPayload;
import dev.patpateverything.network.ItemPatPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
//? if >=26.3 {
import com.mojang.blaze3d.platform.InputConstants;
//?}
//? if >=26.4 {
import org.lwjgl.sdl.SDLMouse;
//?}
//? if <26.3 {
/*
import org.lwjgl.glfw.GLFW;
*///?}

public final class BlockPatController {
	private static final int COOLDOWN_TICKS = 4;
	private static int cooldown;

	private BlockPatController() {
	}

	public static void register() {
		ClientTickEvents.START_CLIENT_TICK.register(BlockPatController::tick);
	}

	public static void playRemote(BlockPatPayload payload) {
		Minecraft minecraft = Minecraft.getInstance();
		if (!(minecraft.level instanceof ClientLevel level)) {
			return;
		}
		BlockState state = level.getBlockState(payload.pos());
		if (state.isAir()) {
			return;
		}
		var face = net.minecraft.core.Direction.from3DDataValue(payload.face() & 7);
		ActivePats.add(level, payload.pos(), state, payload.x(), payload.y(), payload.z(), face.getStepX(), face.getStepY(), face.getStepZ());
		feedback(minecraft, payload.x(), payload.y(), payload.z(), false);
	}

	private static void tick(Minecraft minecraft) {
		if (cooldown > 0) {
			cooldown--;
		}
		if (!(minecraft.level instanceof ClientLevel level) || minecraft.player == null) {
			return;
		}
		ActivePats.tick(level);
		ItemPats.tick();
		if (screenOpen(minecraft) || !comboHeld(minecraft)) {
			return;
		}
		ItemEntity item = aimedItem(minecraft, level);
		if (item != null) {
			patItem(minecraft, item);
			return;
		}
		if (!(minecraft.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
			return;
		}
		BlockState state = level.getBlockState(hit.getBlockPos());
		if (state.isAir()) {
			return;
		}

		minecraft.options.keyUse.setDown(false);
		((KeyMappingAccessor) minecraft.options.keyUse).setClickCount(0);
		if (cooldown > 0) {
			return;
		}
		cooldown = COOLDOWN_TICKS;

		var point = hit.getLocation();
		var face = hit.getDirection();
		ActivePats.add(level, hit.getBlockPos(), state, point.x, point.y, point.z, face.getStepX(), face.getStepY(), face.getStepZ());
		feedback(minecraft, point.x, point.y, point.z, true);
		if (ClientPlayNetworking.canSend(BlockPatPayload.TYPE)) {
			ClientPlayNetworking.send(new BlockPatPayload(
					hit.getBlockPos(),
					face.get3DDataValue(),
					point.x,
					point.y,
					point.z
			));
		}
	}

	static void playRemoteItem(ItemPatPayload payload) {
		Minecraft minecraft = Minecraft.getInstance();
		if (!(minecraft.level instanceof ClientLevel level)) {
			return;
		}
		if (!(level.getEntity(payload.entityId()) instanceof ItemEntity item)) {
			return;
		}
		ItemPats.add(item.getId());
		feedback(minecraft, item.getX(), item.getY(), item.getZ(), false);
	}

	private static ItemEntity aimedItem(Minecraft minecraft, ClientLevel level) {
		var player = minecraft.player;
		if (player == null) {
			return null;
		}
		double reach = player.entityInteractionRange();
		Vec3 start = player.getEyePosition(1.0F);
		Vec3 end = start.add(player.getViewVector(1.0F).scale(reach));
		double limit = reach * reach;
		if (minecraft.hitResult instanceof BlockHitResult block && block.getType() == HitResult.Type.BLOCK) {
			limit = Math.min(limit, start.distanceToSqr(block.getLocation()));
		}
		AABB search = player.getBoundingBox().expandTowards(end.subtract(start)).inflate(1.0);
		ItemEntity best = null;
		for (ItemEntity item : level.getEntities(EntityTypeTest.forClass(ItemEntity.class), search, entity -> true)) {
			var point = item.getBoundingBox().inflate(0.3).clip(start, end);
			if (point.isEmpty()) {
				continue;
			}
			double distance = start.distanceToSqr(point.get());
			if (distance < limit) {
				best = item;
				limit = distance;
			}
		}
		return best;
	}

	private static void patItem(Minecraft minecraft, ItemEntity item) {
		minecraft.options.keyUse.setDown(false);
		((KeyMappingAccessor) minecraft.options.keyUse).setClickCount(0);
		if (cooldown > 0) {
			return;
		}
		cooldown = COOLDOWN_TICKS;
		ItemPats.add(item.getId());
		feedback(minecraft, item.getX(), item.getY(), item.getZ(), true);
		if (ClientPlayNetworking.canSend(ItemPatPayload.TYPE)) {
			ClientPlayNetworking.send(new ItemPatPayload(item.getId()));
		}
	}

	static void feedback(Minecraft minecraft, double x, double y, double z, boolean local) {
		var player = minecraft.player;
		var level = minecraft.level;
		if (player == null || level == null) {
			return;
		}
		if (local) {
			//? if >=26.3 {
			player.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
			//?} else {
			/*player.swing(InteractionHand.MAIN_HAND);
			*///?}
		}
		SoundEvent sound = PatSounds.pat();
		if (sound != null) {
			float pitch = 0.9F + player.getRandom().nextFloat() * 0.2F;
			level.playLocalSound(x, y, z, sound, SoundSource.PLAYERS, 0.7F, pitch, false);
		}
	}

	private static boolean screenOpen(Minecraft minecraft) {
		//? if >=26.2 {
		return minecraft.gui.screen() != null;
		//?} else {
		/*return minecraft.screen != null;
		*///?}
	}

	private static boolean comboHeld(Minecraft minecraft) {
		var use = minecraft.options.keyUse;
		boolean mouse = use.isDown() || ((KeyMappingAccessor) use).getClickCount() > 0 || physicalMouse(minecraft);
		boolean shift = minecraft.options.keyShift.isDown() || physicalShift(minecraft);
		return mouse && shift && physicalControl(minecraft);
	}

	private static boolean physicalMouse(Minecraft minecraft) {
		//? if >=26.4 {
		return (SDLMouse.SDL_GetMouseState(null, null) & SDLMouse.SDL_BUTTON_RMASK) != 0;
		//?} elif >=26.3 {
		/*return minecraft.mouseHandler.isRightPressed();
		*///?} else {
		/*long window = windowHandle(minecraft);
		return GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
		*///?}
	}

	private static boolean physicalShift(Minecraft minecraft) {
		//? if >=26.3 {
		return InputConstants.isKeyDown(InputConstants.KEY_LSHIFT) || InputConstants.isKeyDown(InputConstants.KEY_RSHIFT);
		//?} else {
		/*long window = windowHandle(minecraft);
		return GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS
				|| GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
		*///?}
	}

	private static boolean physicalControl(Minecraft minecraft) {
		//? if >=26.3 {
		return InputConstants.isKeyDown(InputConstants.KEY_LCONTROL) || InputConstants.isKeyDown(InputConstants.KEY_RCONTROL);
		//?} else {
		/*long window = windowHandle(minecraft);
		return GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT_CONTROL) == GLFW.GLFW_PRESS
				|| GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS;
		*///?}
	}

	private static long windowHandle(Minecraft minecraft) {
		//? if >=1.21.9 {
		return minecraft.getWindow().handle();
		//?} else {
		/*return minecraft.getWindow().getWindow();
		*///?}
	}
}
