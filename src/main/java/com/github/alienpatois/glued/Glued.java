package com.github.alienpatois.glued;

import com.github.alienpatois.glued.common.GluedAiManager;
import com.github.alienpatois.glued.common.conditions.StrongGlueRecipeEnabledCondition;
import com.github.alienpatois.glued.common.config.GluedConfig;
import com.github.alienpatois.glued.init.BlockEntityInit;
import com.github.alienpatois.glued.init.BlockInit;
import com.github.alienpatois.glued.init.CreativeTabInit;
import com.github.alienpatois.glued.init.ItemInit;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Glued.MODID)
public class Glued {
    public static final String MODID = "glued";

    public Glued() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        BlockInit.BLOCKS.register(modEventBus);
        ItemInit.ITEMS.register(modEventBus);
        BlockEntityInit.BLOCK_ENTITIES.register(modEventBus);
        CreativeTabInit.TABS.register(modEventBus);

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, GluedConfig.SPEC);
        modEventBus.addListener(this::commonSetup);

        MinecraftForge.EVENT_BUS.addListener(GluedAiManager::onLivingTick);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> CraftingHelper.register(StrongGlueRecipeEnabledCondition.Serializer.INSTANCE));
    }
}
