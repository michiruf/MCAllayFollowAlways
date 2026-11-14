package de.michiruf.allayfollowalways.allay;

import de.michiruf.allayfollowalways.AllayFollowAlwaysMod;
import de.michiruf.allayfollowalways.helper.EntityHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.block.Blocks;

/**
 * Vanilla erases the liked noteblock of an allay, as soon as it did not hear the noteblock for 30 seconds.
 * Vanilla allays then just hover around and re-bind on the next note, but with teleportation enabled, they
 * would get teleported to the liked player instantly. This keeps the noteblock while the allay could hear it.
 *
 * @author Michael Ruf
 * @since 2026-11-14
 */
public class AllayNoteblockBehaviour {

    /**
     * See vanilla Allay.VibrationUser.getListenerRadius()
     */
    public static final double HEARING_RANGE = 16;

    public static boolean shouldKeepLikedNoteblock(LivingEntity entity) {
        if (!AllayFollowAlwaysMod.CONFIG.keepNoteblockInHearingRange())
            return false;

        var optionalNoteblock = entity.getBrain().getMemory(MemoryModuleType.LIKED_NOTEBLOCK_POSITION);
        if (optionalNoteblock.isEmpty())
            return false;

        var level = EntityHelper.getLevel(entity);
        var noteblock = optionalNoteblock.get();
        if (!noteblock.dimension().equals(level.dimension()))
            return false;

        var pos = noteblock.pos();
        // Do not trigger synchronous chunk loads
        if (!level.hasChunkAt(pos))
            return false;
        if (!level.getBlockState(pos).is(Blocks.NOTE_BLOCK))
            return false;

        return pos.closerToCenterThan(entity.position(), HEARING_RANGE);
    }
}
