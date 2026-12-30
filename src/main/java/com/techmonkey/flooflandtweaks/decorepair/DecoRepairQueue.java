package com.techmonkey.flooflandtweaks.decorepair;

import com.techmonkey.flooflandtweaks.mixin.decocraft.DecoFillerBlockAccessor;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * Decocraft fills in missing furniture pieces while a chunk loads. With WorldEdit installed, Lithium then looks for
 * hoppers next to each piece. At a chunk's edge that waits for the next chunk, which can be waiting for this one, and
 * the server freezes. Pieces next to a chunk that isn't ready are placed at the end of the tick instead.
 */
public final class DecoRepairQueue {
	private record Piece(ServerLevel level, BlockPos pos, BlockState before, BlockState after, int flags) {}

	private static List<Piece> waiting = new ArrayList<>();

	private DecoRepairQueue() {}

	public static void init() {
		ServerTickEvents.END_SERVER_TICK.register(server -> placeWaiting());
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> waiting.clear());
	}

	/** True if the piece has to wait, false if it can be placed right now. */
	public static boolean placeOrWait(LevelChunk chunk, BlockPos pos, BlockState state, int flags) {
		if (!(chunk.getLevel() instanceof ServerLevel level) || neighborsReady(level, pos)) return false;
		waiting.add(new Piece(level, pos.immutable(), chunk.getBlockState(pos), state, flags));
		return true;
	}

	private static boolean neighborsReady(ServerLevel level, BlockPos pos) {
		int x = SectionPos.blockToSectionCoord(pos.getX()), z = SectionPos.blockToSectionCoord(pos.getZ());
		for (Direction side : Direction.Plane.HORIZONTAL) {
			int nextX = SectionPos.blockToSectionCoord(pos.getX() + side.getStepX()), nextZ = SectionPos.blockToSectionCoord(pos.getZ() + side.getStepZ());
			if ((nextX != x || nextZ != z) && level.getChunkSource().getChunkNow(nextX, nextZ) == null) return false;
		}
		return true;
	}

	/** No chunk is in the middle of loading here, so waiting for a neighbor is safe. More pieces may queue up meanwhile. */
	private static void placeWaiting() {
		if (waiting.isEmpty()) return;
		List<Piece> pieces = waiting;
		waiting = new ArrayList<>();
		for (Piece piece : pieces) {
			ServerLevel level = piece.level();
			BlockPos pos = piece.pos();
			LevelChunk chunk = level.getChunkSource().getChunkNow(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
			// Unloaded again, or changed since: Decocraft checks it again the next time the chunk loads
			if (chunk == null || chunk.getBlockState(pos) != piece.before()) continue;
			DecoFillerBlockAccessor.floofland_tweaks$beginCleanup();
			try {
				if (chunk.setBlockState(pos, piece.after(), piece.flags()) == null) continue;
			} finally {
				DecoFillerBlockAccessor.floofland_tweaks$endCleanup();
			}
			chunk.markUnsaved();
			level.getChunkSource().blockChanged(pos);
		}
	}
}
