package com.github.alienpatois.glued.common;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

public final class GluedAiManager {
    private static final String TAG_WAS_NO_AI = "glued:was_no_ai";
    private static final String TAG_AI_LOCK_UNTIL = "glued:ai_lock_until";

    private GluedAiManager() {}

    public static void lockAi(Mob mob) {
        CompoundTag data = mob.getPersistentData();
        if (!data.contains(TAG_WAS_NO_AI)) {
            data.putBoolean(TAG_WAS_NO_AI, mob.isNoAi());
        }

        data.putLong(TAG_AI_LOCK_UNTIL, mob.level().getGameTime() + 2L);
        mob.getNavigation().stop();
        mob.setNoAi(true);
    }

    public static void onEntityTickPost(EntityTickEvent.Post event) {
        if (event.getEntity().level().isClientSide()) return;
        if (!(event.getEntity() instanceof Mob mob)) return;

        CompoundTag data = mob.getPersistentData();
        if (!data.contains(TAG_WAS_NO_AI)) return;

        long lockedUntil = data.getLong(TAG_AI_LOCK_UNTIL);
        if (mob.level().getGameTime() <= lockedUntil) return;

        boolean wasNoAi = data.getBoolean(TAG_WAS_NO_AI);
        mob.setNoAi(wasNoAi);
        data.remove(TAG_WAS_NO_AI);
        data.remove(TAG_AI_LOCK_UNTIL);
    }
}
