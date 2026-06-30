package com.github.alienpatois.glued.common.conditions;

import com.github.alienpatois.glued.common.config.GluedConfig;
import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.conditions.ICondition;

public record StrongGlueRecipeEnabledCondition() implements ICondition {
    public static final MapCodec<StrongGlueRecipeEnabledCondition> CODEC = MapCodec.unit(new StrongGlueRecipeEnabledCondition());

    @Override
    public boolean test(ICondition.IContext context) {
        return GluedConfig.isStrongGlueRecipeEnabled();
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
