package com.github.alienpatois.glued.init;

import com.github.alienpatois.glued.Glued;
import com.github.alienpatois.glued.common.blocks.entities.GluedFloorEntity;
import com.github.alienpatois.glued.common.blocks.entities.InvisibleGluedFloorEntity;
import com.github.alienpatois.glued.common.blocks.entities.MagicGluedFloorEntity;
import com.github.alienpatois.glued.common.blocks.entities.StrongGluedFloorEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class BlockEntityInit {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Glued.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GluedFloorEntity>> GLUED_FLOOR_ENTITY = BLOCK_ENTITIES.register(
            "glued_floor_entity", () -> BlockEntityType.Builder.of(GluedFloorEntity::new, BlockInit.GLUED_FLOOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MagicGluedFloorEntity>> MAGIC_GLUED_FLOOR_ENTITY = BLOCK_ENTITIES.register(
            "magic_glued_floor_entity", () -> BlockEntityType.Builder.of(MagicGluedFloorEntity::new, BlockInit.MAGIC_GLUED_FLOOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<InvisibleGluedFloorEntity>> INVISIBLE_GLUED_FLOOR_ENTITY = BLOCK_ENTITIES.register(
            "invisible_glued_floor_entity", () -> BlockEntityType.Builder.of(InvisibleGluedFloorEntity::new, BlockInit.INVISIBLE_GLUED_FLOOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StrongGluedFloorEntity>> STRONG_GLUED_FLOOR_ENTITY = BLOCK_ENTITIES.register(
            "strong_glued_floor_entity", () -> BlockEntityType.Builder.of(StrongGluedFloorEntity::new, BlockInit.STRONG_GLUED_FLOOR.get()).build(null));
}
