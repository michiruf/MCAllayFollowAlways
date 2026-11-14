package de.michiruf.allayfollowalways.mixin;

import de.michiruf.allayfollowalways.AllayFollowAlwaysMod;
import de.michiruf.allayfollowalways.allay.AllayNoteblockBehaviour;
import de.michiruf.allayfollowalways.config.LogLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.allay.AllayAi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * @author Michael Ruf
 * @since 2022-11-29
 */
@Mixin(AllayAi.class)
public class AllayBrainMixin {

    @ModifyConstant(method = "getLikedPlayer", constant = @Constant(doubleValue = 64.0))
    private static double getLikedPlayer_increaseRange(double range) {
        return range * AllayFollowAlwaysMod.CONFIG.rangeFactor();
    }

    @Redirect(method = "getItemDepositPosition", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/ai/Brain;eraseMemory(Lnet/minecraft/world/entity/ai/memory/MemoryModuleType;)V"))
    private static void getItemDepositPosition_keepNoteblockInHearingRange(Brain<?> brain, MemoryModuleType<?> memoryType, LivingEntity entity) {
        if (AllayNoteblockBehaviour.shouldKeepLikedNoteblock(entity)) {
            AllayFollowAlwaysMod.LOGGER.teleport(LogLevel.DEBUG, "Keeping liked noteblock for allay {}, since it is in hearing range",
                    entity.getStringUUID());
            return;
        }
        brain.eraseMemory(memoryType);
    }
}
