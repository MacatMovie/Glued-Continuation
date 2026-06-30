package com.github.alienpatois.glued.init;

import com.github.alienpatois.glued.Glued;
import com.github.alienpatois.glued.common.blocks.GluedFloor;
import com.github.alienpatois.glued.common.blocks.InvisibleGluedFloor;
import com.github.alienpatois.glued.common.blocks.MagicGluedFloor;
import com.github.alienpatois.glued.common.blocks.StrongGluedFloor;
import com.github.alienpatois.glued.common.items.StrongGluedFloorBlockItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class BlockInit {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, Glued.MODID);

    public static final DeferredHolder<Block, Block> GLUED_FLOOR = register("glued_floor",
            () -> new GluedFloor(BlockBehaviour.Properties.of().noCollission().strength(0.0F).sound(SoundType.SLIME_BLOCK).noOcclusion()), new Item.Properties());
    public static final DeferredHolder<Block, Block> MAGIC_GLUED_FLOOR = register("magic_glued_floor",
            () -> new MagicGluedFloor(BlockBehaviour.Properties.of().noCollission().strength(0.0F).sound(SoundType.SLIME_BLOCK).noOcclusion()), new Item.Properties());
    public static final DeferredHolder<Block, Block> INVISIBLE_GLUED_FLOOR = register("invisible_glued_floor",
            () -> new InvisibleGluedFloor(BlockBehaviour.Properties.of().noCollission().strength(0.0F).sound(SoundType.SLIME_BLOCK).noOcclusion()), new Item.Properties());
    public static final DeferredHolder<Block, Block> STRONG_GLUED_FLOOR = registerStrong("strong_glued_floor",
            () -> new StrongGluedFloor(BlockBehaviour.Properties.of().noCollission().strength(0.0F).sound(SoundType.SLIME_BLOCK).noOcclusion()), new Item.Properties());

    private static <T extends Block> DeferredHolder<Block, T> register(String name, Supplier<T> supplier, Item.Properties properties) {
        DeferredHolder<Block, T> block = BLOCKS.register(name, supplier);
        ItemInit.ITEMS.register(name, () -> new BlockItem(block.get(), properties));
        return block;
    }

    private static <T extends Block> DeferredHolder<Block, T> registerStrong(String name, Supplier<T> supplier, Item.Properties properties) {
        DeferredHolder<Block, T> block = BLOCKS.register(name, supplier);
        ItemInit.ITEMS.register(name, () -> new StrongGluedFloorBlockItem(block.get(), properties));
        return block;
    }
}
