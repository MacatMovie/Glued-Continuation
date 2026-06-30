package com.github.alienpatois.glued.init;

import com.github.alienpatois.glued.Glued;
import com.github.alienpatois.glued.common.items.Glue;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ItemInit {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Glued.MODID);

    public static final DeferredHolder<Item, Item> GLUE = CreativeTabInit.addToTab(
            ITEMS.register("glue", () -> new Glue(0, new Item.Properties().stacksTo(10).setNoRepair()))
    );
    public static final DeferredHolder<Item, Item> MAGIC_GLUE = CreativeTabInit.addToTab(
            ITEMS.register("magic_glue", () -> new Glue(1, new Item.Properties().stacksTo(30).setNoRepair()))
    );
    public static final DeferredHolder<Item, Item> INVISIBLE_GLUE = CreativeTabInit.addToTab(
            ITEMS.register("invisible_glue", () -> new Glue(2, new Item.Properties().stacksTo(10).setNoRepair()))
    );
    public static final DeferredHolder<Item, Item> STRONG_GLUE = CreativeTabInit.addToTab(
            ITEMS.register("strong_glue", () -> new Glue(3, new Item.Properties().stacksTo(10).setNoRepair()))
    );
}
