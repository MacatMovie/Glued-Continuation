package com.github.alienpatois.glued.common.blocks.entities;

import com.github.alienpatois.glued.init.BlockEntityInit;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.UUID;

public class MagicGluedFloorEntity extends BlockEntity {
    public int timer = 200;
    private UUID stuckMobId;

    public MagicGluedFloorEntity(BlockPos pos, BlockState state) {
        super(BlockEntityInit.MAGIC_GLUED_FLOOR_ENTITY.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, MagicGluedFloorEntity blockEntity) {
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) return;
        if (blockEntity.timer-- <= 0) {
            level.destroyBlock(pos, true);
            return;
        }

        Mob mob = GluedFloorEntity.findMobToStick(serverLevel, pos, blockEntity.stuckMobId, candidate -> true);
        blockEntity.stuckMobId = mob == null ? null : mob.getUUID();
        if (mob != null) {
            GluedFloorEntity.stickMob(mob, pos);
        }
    }
}
