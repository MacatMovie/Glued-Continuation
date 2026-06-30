package com.github.alienpatois.glued.common.conditions;

import com.github.alienpatois.glued.Glued;
import com.github.alienpatois.glued.common.config.GluedConfig;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.IConditionSerializer;

public class StrongGlueRecipeEnabledCondition implements ICondition {
    private static final ResourceLocation ID = new ResourceLocation(Glued.MODID, "strong_glue_recipe_enabled");

    @Override
    public ResourceLocation getID() {
        return ID;
    }

    @Override
    public boolean test(ICondition.IContext context) {
        return GluedConfig.isStrongGlueRecipeEnabled();
    }

    public static class Serializer implements IConditionSerializer<StrongGlueRecipeEnabledCondition> {
        public static final Serializer INSTANCE = new Serializer();

        @Override
        public void write(JsonObject json, StrongGlueRecipeEnabledCondition value) {}

        @Override
        public StrongGlueRecipeEnabledCondition read(JsonObject json) {
            return new StrongGlueRecipeEnabledCondition();
        }

        @Override
        public ResourceLocation getID() {
            return ID;
        }
    }
}
