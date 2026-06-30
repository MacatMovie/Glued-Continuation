package com.github.alienpatois.glued.init;

import com.github.alienpatois.glued.Glued;
import com.github.alienpatois.glued.common.config.GluedConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class CreativeTabInit {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Glued.MODID);
    public static final List<Supplier<? extends ItemLike>> GLUED_TAB_ITEMS = new ArrayList<>();

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> GLUED_TAB = TABS.register("glued_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.glued_tab"))
                    .icon(() -> new ItemStack(ItemInit.GLUE.get()))
                    .displayItems((displayParams, output) -> GLUED_TAB_ITEMS.forEach(itemLike -> {
                        ItemLike resolvedItem = itemLike.get();
                        if (!GluedConfig.isStrongGlueEnabled() && isStrongGlueEntry(resolvedItem)) return;
                        output.accept(resolvedItem);
                    }))
                    .build()
    );

    public static <T extends Item> DeferredHolder<Item, T> addToTab(DeferredHolder<Item, T> itemLike) {
        GLUED_TAB_ITEMS.add(itemLike);
        return itemLike;
    }
    private static boolean isStrongGlueEntry(ItemLike itemLike) {
        return itemLike == ItemInit.STRONG_GLUE.get();
    }
}
