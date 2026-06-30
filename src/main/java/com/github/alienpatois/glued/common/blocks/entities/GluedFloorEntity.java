package com.github.alienpatois.glued.common.blocks.entities;

import com.github.alienpatois.glued.common.GluedAiManager;
import com.github.alienpatois.glued.init.BlockEntityInit;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;
import java.util.function.Predicate;

public class GluedFloorEntity extends BlockEntity {
    private static final double SNAP_DISTANCE_SQR = 0.00390625D;
    private UUID stuckMobId;

    public GluedFloorEntity(BlockPos pos, BlockState state) {
        super(BlockEntityInit.GLUED_FLOOR_ENTITY.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, GluedFloorEntity blockEntity) {
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) return;

        if (blockEntity.stuckMobId == null) {
            for (Mob mob : serverLevel.getEntitiesOfClass(Mob.class, new AABB(pos), EntitySelector.NO_SPECTATORS)) {
                if (mob instanceof Turtle) {
                    level.destroyBlock(pos, true);
                    return;
                }
            }
        }

        Mob mob = findMobToStick(serverLevel, pos, blockEntity.stuckMobId, candidate -> !candidate.isPassenger() && !(candidate instanceof Pillager) && !(candidate instanceof Monster));
        blockEntity.stuckMobId = mob == null ? null : mob.getUUID();
        if (mob != null) {
            stickMob(mob, pos);
        }
    }

    protected static Mob findMobToStick(ServerLevel serverLevel, BlockPos pos, UUID currentMobId, Predicate<Mob> predicate) {
        AABB box = new AABB(pos);
        if (currentMobId != null) {
            Entity entity = serverLevel.getEntity(currentMobId);
            if (entity instanceof Mob mob && mob.isAlive() && box.intersects(mob.getBoundingBox()) && EntitySelector.NO_SPECTATORS.test(mob) && predicate.test(mob)) {
                return mob;
            }
        }

        double targetX = pos.getX() + 0.5D;
        double targetY = pos.getY();
        double targetZ = pos.getZ() + 0.5D;

        Mob closest = null;
        double closestDistance = Double.MAX_VALUE;
        for (Mob mob : serverLevel.getEntitiesOfClass(Mob.class, box, EntitySelector.NO_SPECTATORS)) {
            if (!predicate.test(mob)) continue;

            double distance = mob.distanceToSqr(targetX, targetY, targetZ);
            if (distance < closestDistance) {
                closestDistance = distance;
                closest = mob;
            }
        }
        return closest;
    }

    protected static void stickMob(Mob mob, BlockPos pos) {
        GluedAiManager.lockAi(mob);

        if (mob.isNoGravity()) {
            mob.setNoGravity(false);
        }

        double targetX = pos.getX() + 0.5D;
        double targetY = pos.getY();
        double targetZ = pos.getZ() + 0.5D;
        double dx = mob.getX() - targetX;
        double dy = mob.getY() - targetY;
        double dz = mob.getZ() - targetZ;

        if (dx * dx + dy * dy + dz * dz > SNAP_DISTANCE_SQR) {
            mob.teleportTo(targetX, targetY, targetZ);
        }

        if (mob.getDeltaMovement().lengthSqr() > 1.0E-7D) {
            mob.setDeltaMovement(Vec3.ZERO);
        }
    }
}
