package com.github.alienpatois.glued.init;

import com.github.alienpatois.glued.Glued;
import com.github.alienpatois.glued.common.blocks.GluedFloor;
import com.github.alienpatois.glued.common.blocks.InvisibleGluedFloor;
import com.github.alienpatois.glued.common.blocks.MagicGluedFloor;
import com.github.alienpatois.glued.common.blocks.StrongGluedFloor;
import com.github.alienpatois.glued.common.items.StrongGluedFloorBlockItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class BlockInit {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, Glued.MODID);

    public static final RegistryObject<Block> GLUED_FLOOR = register("glued_floor",
            () -> new GluedFloor(BlockBehaviour.Properties.of().noCollission().strength(0.0F).sound(SoundType.SLIME_BLOCK).noOcclusion()), new Item.Properties());
    public static final RegistryObject<Block> MAGIC_GLUED_FLOOR = register("magic_glued_floor",
            () -> new MagicGluedFloor(BlockBehaviour.Properties.of().noCollission().strength(0.0F).sound(SoundType.SLIME_BLOCK).noOcclusion()), new Item.Properties());
    public static final RegistryObject<Block> INVISIBLE_GLUED_FLOOR = register("invisible_glued_floor",
            () -> new InvisibleGluedFloor(BlockBehaviour.Properties.of().noCollission().strength(0.0F).sound(SoundType.SLIME_BLOCK).noOcclusion()), new Item.Properties());
    public static final RegistryObject<Block> STRONG_GLUED_FLOOR = registerStrong("strong_glued_floor",
            () -> new StrongGluedFloor(BlockBehaviour.Properties.of().noCollission().strength(0.0F).sound(SoundType.SLIME_BLOCK).noOcclusion()), new Item.Properties());

    private static <T extends Block> RegistryObject<T> register(String name, Supplier<T> supplier, Item.Properties properties) {
        RegistryObject<T> block = BLOCKS.register(name, supplier);
        ItemInit.ITEMS.register(name, () -> new BlockItem(block.get(), properties));
        return block;
    }

    private static <T extends Block> RegistryObject<T> registerStrong(String name, Supplier<T> supplier, Item.Properties properties) {
        RegistryObject<T> block = BLOCKS.register(name, supplier);
        ItemInit.ITEMS.register(name, () -> new StrongGluedFloorBlockItem(block.get(), properties));
        return block;
    }
}
