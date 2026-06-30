package com.github.alienpatois.glued.init;

import com.github.alienpatois.glued.Glued;
import com.github.alienpatois.glued.common.items.Glue;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ItemInit {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Glued.MODID);

    public static final RegistryObject<Item> GLUE = CreativeTabInit.addToTab(
            ITEMS.register("glue", () -> new Glue(0, new Item.Properties().stacksTo(10)))
    );
    public static final RegistryObject<Item> MAGIC_GLUE = CreativeTabInit.addToTab(
            ITEMS.register("magic_glue", () -> new Glue(1, new Item.Properties().stacksTo(30)))
    );
    public static final RegistryObject<Item> INVISIBLE_GLUE = CreativeTabInit.addToTab(
            ITEMS.register("invisible_glue", () -> new Glue(2, new Item.Properties().stacksTo(10)))
    );
    public static final RegistryObject<Item> STRONG_GLUE = CreativeTabInit.addToTab(
            ITEMS.register("strong_glue", () -> new Glue(3, new Item.Properties().stacksTo(10)))
    );
}
