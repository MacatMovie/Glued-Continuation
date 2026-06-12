package com.github.alienpatois.glued.common.blocks.entities;

import com.github.alienpatois.glued.init.BlockEntityInit;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class MagicGluedFloorEntity extends BlockEntity {
    public int timer = 200;

    public MagicGluedFloorEntity(BlockPos pos, BlockState state) { super(BlockEntityInit.MAGIC_GLUED_FLOOR_ENTITY.get(), pos, state); }

    public static void tick(Level level, BlockPos pos, BlockState state, MagicGluedFloorEntity blockEntity) {
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) return;
        if (blockEntity.timer-- <= 0) { level.destroyBlock(pos, true); return; }
        for (Mob mob : serverLevel.getEntitiesOfClass(Mob.class, new AABB(pos), EntitySelector.NO_SPECTATORS)) {
            GluedFloorEntity.stickMob(mob, pos);
            if (mob instanceof Frog || mob instanceof Goat || mob instanceof Rabbit || mob instanceof Parrot) {
                mob.getNavigation().stop();
                mob.setDeltaMovement(Vec3.ZERO);
            }
        }
    }
}
