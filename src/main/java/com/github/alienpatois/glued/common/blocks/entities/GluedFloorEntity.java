package com.github.alienpatois.glued.common.blocks.entities;

import com.github.alienpatois.glued.common.GluedAiManager;
import com.github.alienpatois.glued.init.BlockEntityInit;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class GluedFloorEntity extends BlockEntity {
    public GluedFloorEntity(BlockPos pos, BlockState state) { super(BlockEntityInit.GLUED_FLOOR_ENTITY.get(), pos, state); }

    public static void tick(Level level, BlockPos pos, BlockState state, GluedFloorEntity blockEntity) {
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) return;
        for (Mob mob : serverLevel.getEntitiesOfClass(Mob.class, new AABB(pos), EntitySelector.NO_SPECTATORS)) {
            if (mob.isPassenger() || mob instanceof Pillager || mob instanceof Monster) continue;
            if (mob instanceof Turtle) { level.destroyBlock(pos, true); return; }
            stickMob(mob, pos);
            if (mob instanceof Frog || mob instanceof Goat || mob instanceof Rabbit || mob instanceof Parrot) {
                mob.getNavigation().stop();
                mob.setDeltaMovement(Vec3.ZERO);
            }
        }
    }

    protected static void stickMob(Mob mob, BlockPos pos) {
        GluedAiManager.lockAi(mob);
        mob.setSpeed(0.0F);
        mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 255, false, false));
        mob.setNoGravity(false);
        mob.setTicksFrozen(5);
        mob.teleportTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        mob.setDeltaMovement(Vec3.ZERO);
    }
}
