package dev.patpateverything.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

final class ActivePats {
	static final int DURATION_MS = 240;
	static final int FRAMES = 5;
	private static final int REPLACE_FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_IMMEDIATE;
	private static final List<Pat> PATS = new ArrayList<>();

	private ActivePats() {
	}

	static void add(ClientLevel level, BlockPos pos, BlockState state, double x, double y, double z, int stepX, int stepY, int stepZ) {
		BlockPos key = pos.immutable();
		long now = System.currentTimeMillis();
		for (int i = 0; i < PATS.size(); i++) {
			Pat pat = PATS.get(i);
			if (pat.pos().equals(key)) {
				PATS.set(i, pat.restart(x, y, z, stepX, stepY, stepZ, now));
				return;
			}
		}
		boolean hidden = false;
		if (state.getRenderShape() == RenderShape.MODEL && !state.hasBlockEntity()) {
			hidden = level.setBlock(key, Blocks.BARRIER.defaultBlockState(), REPLACE_FLAGS);
		}
		PATS.add(new Pat(key, state, x, y, z, stepX, stepY, stepZ, now, hidden));
	}

	static void tick(ClientLevel level) {
		long now = System.currentTimeMillis();
		for (int i = PATS.size() - 1; i >= 0; i--) {
			Pat pat = PATS.get(i);
			if (now - pat.startMs < DURATION_MS) {
				continue;
			}
			restore(level, pat);
			PATS.remove(i);
		}
	}

	static List<Pat> snapshot() {
		return List.copyOf(PATS);
	}

	private static void restore(ClientLevel level, Pat pat) {
		if (!pat.hidden()) {
			return;
		}
		if (level.getBlockState(pat.pos()).is(Blocks.BARRIER)) {
			level.setBlock(pat.pos(), pat.state(), REPLACE_FLAGS);
		}
	}

	record Pat(
			BlockPos pos,
			BlockState state,
			double x,
			double y,
			double z,
			int stepX,
			int stepY,
			int stepZ,
			long startMs,
			boolean hidden
	) {
		Pat restart(double x, double y, double z, int stepX, int stepY, int stepZ, long now) {
			return new Pat(pos, state, x, y, z, stepX, stepY, stepZ, now, hidden);
		}

		float progress(long now) {
			return Math.min(1F, Math.max(0F, (now - startMs) / (float) DURATION_MS));
		}

		float eased(long now) {
			float t = progress(now);
			return 1F - (1F - t) * (1F - t);
		}

		float press(long now) {
			return (float) Math.sin(eased(now) * Math.PI);
		}

		int frame(long now) {
			return Math.min(FRAMES - 1, (int) (eased(now) * FRAMES));
		}
	}
}
