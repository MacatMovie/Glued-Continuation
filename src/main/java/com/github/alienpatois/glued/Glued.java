package com.github.alienpatois.glued;

import com.github.alienpatois.glued.common.GluedAiManager;
import com.github.alienpatois.glued.common.config.GluedConfig;
import com.github.alienpatois.glued.init.BlockEntityInit;
import com.github.alienpatois.glued.init.BlockInit;
import com.github.alienpatois.glued.init.ConditionInit;
import com.github.alienpatois.glued.init.CreativeTabInit;
import com.github.alienpatois.glued.init.ItemInit;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;

@Mod(Glued.MODID)
public class Glued {
    public static final String MODID = "glued";

    public Glued(IEventBus modEventBus, ModContainer modContainer) {
        BlockInit.BLOCKS.register(modEventBus);
        ItemInit.ITEMS.register(modEventBus);
        BlockEntityInit.BLOCK_ENTITIES.register(modEventBus);
        CreativeTabInit.TABS.register(modEventBus);
        ConditionInit.CONDITION_CODECS.register(modEventBus);
        modContainer.registerConfig(ModConfig.Type.COMMON, GluedConfig.SPEC);
        NeoForge.EVENT_BUS.addListener(GluedAiManager::onEntityTickPost);
    }
}
