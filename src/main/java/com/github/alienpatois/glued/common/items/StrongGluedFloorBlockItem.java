package com.github.alienpatois.glued.common.items;

import com.github.alienpatois.glued.common.config.GluedConfig;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;

public class StrongGluedFloorBlockItem extends BlockItem {
    public StrongGluedFloorBlockItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult place(BlockPlaceContext context) {
        Player player = context.getPlayer();
        if (!GluedConfig.isStrongGlueEnabled() || (GluedConfig.isStrongGlueCreativeOnly() && (player == null || !player.getAbilities().instabuild))) {
            return InteractionResult.FAIL;
        }
        return super.place(context);
    }
}
