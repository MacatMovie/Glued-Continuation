package com.github.alienpatois.glued.init;

import com.github.alienpatois.glued.Glued;
import com.github.alienpatois.glued.common.conditions.StrongGlueRecipeEnabledCondition;
import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class ConditionInit {
    public static final DeferredRegister<MapCodec<? extends ICondition>> CONDITION_CODECS =
            DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, Glued.MODID);

    public static final Supplier<MapCodec<StrongGlueRecipeEnabledCondition>> STRONG_GLUE_RECIPE_ENABLED =
            CONDITION_CODECS.register("strong_glue_recipe_enabled", () -> StrongGlueRecipeEnabledCondition.CODEC);
}
