package com.github.alienpatois.glued;

import com.github.alienpatois.glued.common.GluedAiManager;
import com.github.alienpatois.glued.init.BlockEntityInit;
import com.github.alienpatois.glued.init.BlockInit;
import com.github.alienpatois.glued.init.CreativeTabInit;
import com.github.alienpatois.glued.init.ItemInit;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(Glued.MODID)
public class Glued {
    public static final String MODID = "glued";

    public Glued(IEventBus modEventBus) {
        BlockInit.BLOCKS.register(modEventBus);
        ItemInit.ITEMS.register(modEventBus);
        BlockEntityInit.BLOCK_ENTITIES.register(modEventBus);
        CreativeTabInit.TABS.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(GluedAiManager::onEntityTickPost);
    }
}
