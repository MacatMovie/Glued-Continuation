package com.github.alienpatois.glued.common.config;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;
import java.util.Locale;

public final class GluedConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue ENABLE_STRONG_GLUE;
    public static final ForgeConfigSpec.BooleanValue STRONG_GLUE_CREATIVE_ONLY;
    public static final ForgeConfigSpec.BooleanValue STRONG_GLUE_AFFECTS_BOSSES;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> STRONG_GLUE_MOB_BLACKLIST;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("strong_glue");
        ENABLE_STRONG_GLUE = builder
                .comment("Enables Strong Glue and Strong Glued Floor. Disabling this hides them from the Glued creative tab, disables their recipe, and prevents the Strong Glue item from placing new Strong Glued Floors.")
                .define("enableStrongGlue", true);
        STRONG_GLUE_CREATIVE_ONLY = builder
                .comment("When true, Strong Glue is restricted to Creative mode/admin decoration use. Its survival recipe is only loaded when this is false.")
                .define("strongGlueCreativeOnly", true);
        STRONG_GLUE_AFFECTS_BOSSES = builder
                .comment("When false, Strong Glue ignores boss-like mobs such as the Wither and Warden.")
                .define("strongGlueAffectsBosses", false);
        STRONG_GLUE_MOB_BLACKLIST = builder
                .comment("Entity ids that Strong Glue should never affect. Example: [\"minecraft:warden\"]")
                .defineList("strongGlueMobBlacklist", List.of(), entry -> entry instanceof String string && ResourceLocation.tryParse(string) != null);
        builder.pop();

        SPEC = builder.build();
    }

    private GluedConfig() {}

    public static boolean isStrongGlueEnabled() {
        return ENABLE_STRONG_GLUE.get();
    }

    public static boolean isStrongGlueCreativeOnly() {
        return STRONG_GLUE_CREATIVE_ONLY.get();
    }

    public static boolean isStrongGlueRecipeEnabled() {
        return isStrongGlueEnabled() && !isStrongGlueCreativeOnly();
    }

    public static boolean canStrongGlueAffect(Mob mob) {
        if (!isStrongGlueEnabled()) return false;
        if (!STRONG_GLUE_AFFECTS_BOSSES.get() && isBossLike(mob)) return false;

        ResourceLocation entityId = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
        if (entityId == null) return true;

        String normalizedId = entityId.toString().toLowerCase(Locale.ROOT);
        for (String blockedId : STRONG_GLUE_MOB_BLACKLIST.get()) {
            if (normalizedId.equals(blockedId.toLowerCase(Locale.ROOT))) {
                return false;
            }
        }
        return true;
    }

    private static boolean isBossLike(Mob mob) {
        return mob instanceof WitherBoss || mob instanceof Warden;
    }
}
