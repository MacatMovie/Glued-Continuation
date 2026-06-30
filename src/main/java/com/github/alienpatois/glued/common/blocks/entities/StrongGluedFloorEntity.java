package com.github.alienpatois.glued.common.blocks.entities;

import com.github.alienpatois.glued.common.config.GluedConfig;
import com.github.alienpatois.glued.init.BlockEntityInit;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.UUID;

public class StrongGluedFloorEntity extends BlockEntity {
    private UUID stuckMobId;

    public StrongGluedFloorEntity(BlockPos pos, BlockState state) {
        super(BlockEntityInit.STRONG_GLUED_FLOOR_ENTITY.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, StrongGluedFloorEntity blockEntity) {
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel) || !GluedConfig.isStrongGlueEnabled()) return;

        Mob mob = GluedFloorEntity.findMobToStick(serverLevel, pos, blockEntity.stuckMobId, candidate -> !candidate.isPassenger() && GluedConfig.canStrongGlueAffect(candidate));
        blockEntity.stuckMobId = mob == null ? null : mob.getUUID();
        if (mob != null) {
            GluedFloorEntity.stickMob(mob, pos);
        }
    }
}
