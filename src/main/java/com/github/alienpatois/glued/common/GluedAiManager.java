package com.github.alienpatois.glued.common;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEvent;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

public final class GluedAiManager {
    private static final String TAG_WAS_NO_AI = "glued:was_no_ai";
    private static final String TAG_AI_LOCK_UNTIL = "glued:ai_lock_until";
    private static final String TAG_LOOK_TARGET_YAW = "glued:look_target_yaw";
    private static final String TAG_LOOK_TARGET_PITCH = "glued:look_target_pitch";
    private static final String TAG_NEXT_IDLE_LOOK_TICK = "glued:next_idle_look_tick";
    private static final String TAG_NEXT_TARGET_SCAN_TICK = "glued:next_target_scan_tick";
    private static final String TAG_LOOK_TARGET_UNTIL = "glued:look_target_until";
    private static final String TAG_HAS_LIVING_LOOK_TARGET = "glued:has_living_look_target";
    private static final String TAG_NEXT_PLAYER_LOOK_ALLOWED_TICK = "glued:next_player_look_allowed_tick";
    private static final String TAG_NEXT_MOB_LOOK_ALLOWED_TICK = "glued:next_mob_look_allowed_tick";

    private static final double PLAYER_LOOK_RANGE = 8.0D;
    private static final double MOB_LOOK_RANGE = 5.0D;

    private static final Set<Mob> TRACKED_MOBS = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<Mob, LookState> LOOK_STATES = new WeakHashMap<>();

    private GluedAiManager() {}

    public static void lockAi(Mob mob) {
        TRACKED_MOBS.add(mob);
        LOOK_STATES.computeIfAbsent(mob, LookState::new);

        CompoundTag data = mob.getPersistentData();
        if (!data.contains(TAG_WAS_NO_AI)) {
            data.putBoolean(TAG_WAS_NO_AI, mob.isNoAi());
        }

        data.putLong(TAG_AI_LOCK_UNTIL, mob.level().getGameTime() + 2L);
        if (!mob.isNoAi()) {
            mob.getNavigation().stop();
            mob.setNoAi(true);
        }
    }

    private static void updateNpcLook(Mob mob, LookState lookState) {
        long gameTime = mob.level().getGameTime();
        boolean hasLivingLookTarget = lookState.hasLivingLookTarget;

        if (hasLivingLookTarget && gameTime > lookState.lookTargetUntil) {
            hasLivingLookTarget = false;
            lookState.hasLivingLookTarget = false;

            // Do not immediately hunt for another target after finishing a glance.
            // This gives glued mobs a quieter, more vanilla-like pause between reactions.
            lookState.nextTargetScanTick = gameTime + 45L + mob.getRandom().nextInt(75);
            if (gameTime >= lookState.nextIdleLookTick) {
                chooseIdleLook(mob, lookState, gameTime);
            }
        }

        if (!hasLivingLookTarget && gameTime >= lookState.nextTargetScanTick) {
            LookTarget lookTarget = findLookTarget(mob, lookState, gameTime);
            if (lookTarget != null) {
                storeLookAtTarget(mob, lookTarget.entity(), lookState);
                lookState.hasLivingLookTarget = true;
                hasLivingLookTarget = true;

                if (lookTarget.isPlayer()) {
                    // Players are noticed more readily, but the mob still holds the look instead of twitching around.
                    lookState.lookTargetUntil = gameTime + 55L + mob.getRandom().nextInt(75);
                    lookState.nextPlayerLookAllowedTick = gameTime + 70L + mob.getRandom().nextInt(80);
                } else {
                    // Mob-to-mob looks are occasional glances, not constant staring contests.
                    lookState.lookTargetUntil = gameTime + 35L + mob.getRandom().nextInt(65);
                    lookState.nextMobLookAllowedTick = gameTime + 150L + mob.getRandom().nextInt(190);
                }

                lookState.nextTargetScanTick = lookState.lookTargetUntil + 45L + mob.getRandom().nextInt(85);
            } else {
                // Failed scans are also spaced out so crowds of glued mobs do not constantly search.
                lookState.nextTargetScanTick = gameTime + 55L + mob.getRandom().nextInt(95);
            }
        }

        if (!hasLivingLookTarget && (!lookState.hasTargetYaw || gameTime >= lookState.nextIdleLookTick)) {
            chooseIdleLook(mob, lookState, gameTime);
        }

        float targetYaw = lookState.targetYaw;
        float targetPitch = Mth.clamp(lookState.targetPitch, -35.0F, 35.0F);

        float bodyYaw = Mth.rotLerp(hasLivingLookTarget ? 0.055F : 0.035F, mob.getYRot(), targetYaw);
        float headYaw = Mth.rotLerp(hasLivingLookTarget ? 0.12F : 0.055F, mob.getYHeadRot(), targetYaw);
        float pitch = Mth.rotLerp(hasLivingLookTarget ? 0.10F : 0.045F, mob.getXRot(), targetPitch);

        mob.setYRot(bodyYaw);
        mob.yBodyRot = bodyYaw;
        mob.setYHeadRot(headYaw);
        mob.setXRot(pitch);
    }

    private static void chooseIdleLook(Mob mob, LookState lookState, long gameTime) {
        float currentYaw = lookState.hasTargetYaw ? lookState.targetYaw : mob.getYRot();
        lookState.targetYaw = currentYaw + (mob.getRandom().nextFloat() - 0.5F) * 80.0F;
        lookState.targetPitch = (mob.getRandom().nextFloat() - 0.5F) * 12.0F;
        lookState.nextIdleLookTick = gameTime + 90L + mob.getRandom().nextInt(170);
        lookState.hasTargetYaw = true;
    }

    private static LookTarget findLookTarget(Mob mob, LookState lookState, long gameTime) {
        if (gameTime >= lookState.nextPlayerLookAllowedTick && mob.getRandom().nextFloat() < 0.70F) {
            LivingEntity closestPlayer = findClosestLiving(mob, PLAYER_LOOK_RANGE, true);
            if (closestPlayer != null) return new LookTarget(closestPlayer, true);
        }

        if (gameTime >= lookState.nextMobLookAllowedTick && mob.getRandom().nextFloat() < 0.18F) {
            LivingEntity closestMob = findClosestLiving(mob, MOB_LOOK_RANGE, false);
            if (closestMob != null) return new LookTarget(closestMob, false);
        }

        return null;
    }

    private static LivingEntity findClosestLiving(Mob mob, double range, boolean playersOnly) {
        AABB box = mob.getBoundingBox().inflate(range, range * 0.5D, range);
        List<? extends LivingEntity> entities = playersOnly
                ? mob.level().getEntitiesOfClass(Player.class, box, entity -> isValidLookTarget(mob, entity))
                : mob.level().getEntitiesOfClass(LivingEntity.class, box, entity -> !(entity instanceof Player) && isValidLookTarget(mob, entity));

        LivingEntity closest = null;
        double closestDistance = range * range;
        for (LivingEntity entity : entities) {
            double distance = mob.distanceToSqr(entity);
            if (distance < closestDistance) {
                closestDistance = distance;
                closest = entity;
            }
        }
        return closest;
    }

    private static boolean isValidLookTarget(Mob mob, LivingEntity target) {
        return target != mob && target.isAlive() && EntitySelector.NO_SPECTATORS.test(target);
    }

    private record LookTarget(LivingEntity entity, boolean isPlayer) {}

    private static void storeLookAtTarget(Mob mob, LivingEntity target, LookState lookState) {
        Vec3 from = mob.getEyePosition();
        Vec3 to = target.getEyePosition();
        double dx = to.x - from.x;
        double dy = to.y - from.y;
        double dz = to.z - from.z;
        double horizontalDistance = Math.sqrt(dx * dx + dz * dz);

        lookState.targetYaw = (float)(Math.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        lookState.targetPitch = (float)(-(Math.atan2(dy, horizontalDistance) * (180.0D / Math.PI)));
        lookState.hasTargetYaw = true;
    }

    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        if (!(event.getEntity() instanceof Mob mob)) return;

        if (!TRACKED_MOBS.contains(mob)) {
            // Recovery path for glued mobs after world reloads or rare stale NoAI saves.
            // Keep this very infrequent so normal mobs skip without touching SynchedEntityData or NBT every tick.
            if ((mob.tickCount & 63) != 0) return;

            CompoundTag recoveryData = mob.getPersistentData();
            if (!recoveryData.contains(TAG_WAS_NO_AI)) return;

            TRACKED_MOBS.add(mob);
            tickTrackedMob(mob, recoveryData);
            return;
        }

        CompoundTag data = mob.getPersistentData();
        if (!data.contains(TAG_WAS_NO_AI)) {
            forgetMob(mob);
            return;
        }

        tickTrackedMob(mob, data);
    }

    private static void tickTrackedMob(Mob mob, CompoundTag data) {
        long lockedUntil = data.getLong(TAG_AI_LOCK_UNTIL);
        if (mob.level().getGameTime() <= lockedUntil) {
            updateNpcLook(mob, LOOK_STATES.computeIfAbsent(mob, LookState::new));
            return;
        }

        boolean wasNoAi = data.getBoolean(TAG_WAS_NO_AI);
        mob.setNoAi(wasNoAi);
        clearLockData(data);
        forgetMob(mob);
    }

    private static void clearLockData(CompoundTag data) {
        data.remove(TAG_WAS_NO_AI);
        data.remove(TAG_AI_LOCK_UNTIL);
        data.remove(TAG_LOOK_TARGET_YAW);
        data.remove(TAG_LOOK_TARGET_PITCH);
        data.remove(TAG_NEXT_IDLE_LOOK_TICK);
        data.remove(TAG_NEXT_TARGET_SCAN_TICK);
        data.remove(TAG_LOOK_TARGET_UNTIL);
        data.remove(TAG_HAS_LIVING_LOOK_TARGET);
        data.remove(TAG_NEXT_PLAYER_LOOK_ALLOWED_TICK);
        data.remove(TAG_NEXT_MOB_LOOK_ALLOWED_TICK);
    }

    private static void forgetMob(Mob mob) {
        TRACKED_MOBS.remove(mob);
        LOOK_STATES.remove(mob);
    }

    private static final class LookState {
        private boolean hasTargetYaw;
        private float targetYaw;
        private float targetPitch;
        private long nextIdleLookTick;
        private long nextTargetScanTick;
        private long lookTargetUntil;
        private boolean hasLivingLookTarget;
        private long nextPlayerLookAllowedTick;
        private long nextMobLookAllowedTick;

        private LookState(Mob mob) {
            this.hasTargetYaw = true;
            this.targetYaw = mob.getYRot();
            this.targetPitch = mob.getXRot();
        }
    }
}
