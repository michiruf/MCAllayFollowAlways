package de.michiruf.allayfollowalways;

import de.michiruf.allayfollowalways.testhelper.Assert;
import de.michiruf.allayfollowalways.testhelper.TestConfigHelper;
import de.michiruf.allayfollowalways.testhelper.TestExecutor;
import de.michiruf.allayfollowalways.testhelper.TestObjectHolder;
import de.michiruf.allayfollowalways.helper.Teleport;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
//? if <=1.21.4 {
/*import net.minecraft.gametest.framework.GameTest;
*///? } else {
import net.fabricmc.fabric.api.gametest.v1.GameTest;
//? }
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Vanilla erases the liked noteblock when the allay did not hear it for 30 seconds (cooldown memory expired).
 * These tests simulate the expired cooldown by setting only the noteblock position memory.
 */
@SuppressWarnings("unused")
public class NoteblockGameTest {

    /**
     * Places a noteblock at the given offset from the allay, sets it as liked noteblock without cooldown
     * and moves the player far away.
     */
    private void setupExpiredNoteblock(GameTestHelper context, TestObjectHolder holder, int noteblockOffset) {
        var world = context.getLevel();
        var noteblockPos = holder.allay.blockPosition().offset(noteblockOffset, 0, 0);
        world.setBlockAndUpdate(noteblockPos, Blocks.NOTE_BLOCK.defaultBlockState());

        var brain = holder.allay.getBrain();
        brain.setMemory(MemoryModuleType.LIKED_NOTEBLOCK_POSITION, GlobalPos.of(world.dimension(), noteblockPos));
        brain.eraseMemory(MemoryModuleType.LIKED_NOTEBLOCK_COOLDOWN_TICKS);
        // Before 1.19.4, StayCloseToTarget (which looks up the deposit position) only starts without a walk target.
        // Due to the movement speed of 0, a walk target set by a random stroll would never be reached nor cleared.
        brain.eraseMemory(MemoryModuleType.WALK_TARGET);

        Teleport.teleport(holder.player,
                new Vec3(holder.player.getX(), holder.player.getY() + 20, holder.player.getZ()),
                world);
    }

    private void setupAllay(TestObjectHolder holder, boolean keepNoteblockInHearingRange) {
        TestConfigHelper.resetToDefaults();
        AllayFollowAlwaysMod.CONFIG.teleportDistance(1f);
        AllayFollowAlwaysMod.CONFIG.movementSpeedFactor(0);
        AllayFollowAlwaysMod.CONFIG.keepNoteblockInHearingRange(keepNoteblockInHearingRange);
        holder.createUniquePlayer();
        holder.createAllayLinkedToPlayer();
    }

    /**
     * Allay in hearing range of its noteblock should keep it and NOT teleport, even though the cooldown expired.
     */
    /*? if <1.20.5 { */
    /*@GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100000)
     *//*? } elif <1.21.5 { */
    /*@GameTest(template = "fabric-gametest-api-v1:empty", skyAccess = true, timeoutTicks = 100000)
     *//*?} else { */
    @GameTest(skyAccess = true, maxTicks = 100000)
     /*?} */
    public void keepsNoteblockInHearingRange(GameTestHelper context) {
        var check = new Assert(context);
        var holder = new TestObjectHolder(context);

        new TestExecutor(context, 3)
                .immediate(() -> {
                    context.killAllEntities();
                    setupAllay(holder, true);
                })
                .then(() -> setupExpiredNoteblock(context, holder, 2))
                .then(10, () -> {
                    check.assertTrue(holder.allay.getBrain().hasMemoryValue(MemoryModuleType.LIKED_NOTEBLOCK_POSITION),
                            "Allay should keep its liked noteblock while in hearing range");
                    var distance = holder.allay.position().distanceTo(holder.player.position());
                    check.assertTrue(distance > 10.0,
                            "Allay should NOT teleport while bound to a noteblock in hearing range. Distance: " + distance);
                })
                .then(holder::cleanup)
                .immediate(check::complete)
                .runSync();
    }

    /**
     * With the option disabled, vanilla erases the noteblock and the allay teleports to the player.
     */
    /*? if <1.20.5 { */
    /*@GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100000)
     *//*? } elif <1.21.5 { */
    /*@GameTest(template = "fabric-gametest-api-v1:empty", skyAccess = true, timeoutTicks = 100000)
     *//*?} else { */
    @GameTest(skyAccess = true, maxTicks = 100000)
     /*?} */
    public void losesNoteblockWhenOptionDisabled(GameTestHelper context) {
        var check = new Assert(context);
        var holder = new TestObjectHolder(context);

        new TestExecutor(context, 3)
                .immediate(() -> {
                    context.killAllEntities();
                    setupAllay(holder, false);
                })
                .then(() -> setupExpiredNoteblock(context, holder, 2))
                .then(10, () -> {
                    check.assertFalse(holder.allay.getBrain().hasMemoryValue(MemoryModuleType.LIKED_NOTEBLOCK_POSITION),
                            "Allay should lose its liked noteblock when the option is disabled");
                    var distance = holder.allay.position().distanceTo(holder.player.position());
                    check.assertTrue(distance < 1.0,
                            "Allay should teleport to the player after losing its noteblock. Distance: " + distance);
                })
                .then(holder::cleanup)
                .immediate(check::complete)
                .runSync();
    }

    /**
     * Allay out of hearing range of its noteblock should lose it and teleport to the player.
     */
    /*? if <1.20.5 { */
    /*@GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100000)
     *//*? } elif <1.21.5 { */
    /*@GameTest(template = "fabric-gametest-api-v1:empty", skyAccess = true, timeoutTicks = 100000)
     *//*?} else { */
    @GameTest(skyAccess = true, maxTicks = 100000)
     /*?} */
    public void losesNoteblockOutOfHearingRange(GameTestHelper context) {
        var check = new Assert(context);
        var holder = new TestObjectHolder(context);

        new TestExecutor(context, 3)
                .immediate(() -> {
                    context.killAllEntities();
                    setupAllay(holder, true);
                })
                .then(() -> setupExpiredNoteblock(context, holder, 20))
                .then(10, () -> {
                    check.assertFalse(holder.allay.getBrain().hasMemoryValue(MemoryModuleType.LIKED_NOTEBLOCK_POSITION),
                            "Allay should lose its liked noteblock when out of hearing range");
                    var distance = holder.allay.position().distanceTo(holder.player.position());
                    check.assertTrue(distance < 1.0,
                            "Allay should teleport to the player after losing its noteblock. Distance: " + distance);
                })
                .then(holder::cleanup)
                .immediate(check::complete)
                .runSync();
    }
}
