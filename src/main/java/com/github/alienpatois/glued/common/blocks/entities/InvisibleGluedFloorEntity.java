package com.github.alienpatois.glued.common.blocks.entities;

import com.github.alienpatois.glued.init.BlockEntityInit;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.UUID;

public class InvisibleGluedFloorEntity extends BlockEntity {
    private UUID stuckMobId;

    public InvisibleGluedFloorEntity(BlockPos pos, BlockState state) {
        super(BlockEntityInit.INVISIBLE_GLUED_FLOOR_ENTITY.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, InvisibleGluedFloorEntity blockEntity) {
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) return;

        if (blockEntity.stuckMobId == null) {
            for (Mob mob : serverLevel.getEntitiesOfClass(Mob.class, new AABB(pos), EntitySelector.NO_SPECTATORS)) {
                if (mob instanceof Turtle) {
                    level.destroyBlock(pos, true);
                    return;
                }
            }
        }

        Mob mob = GluedFloorEntity.findMobToStick(serverLevel, pos, blockEntity.stuckMobId, candidate -> !candidate.isPassenger() && !(candidate instanceof Pillager) && !(candidate instanceof Monster));
        blockEntity.stuckMobId = mob == null ? null : mob.getUUID();
        if (mob != null) {
            GluedFloorEntity.stickMob(mob, pos);
        }
    }
}
