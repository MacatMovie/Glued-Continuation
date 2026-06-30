package com.github.alienpatois.glued.common.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class GluedBlockEffects {
    private GluedBlockEffects() {
    }

    public static void spawnSlimeParticles(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel)) return;

        serverLevel.sendParticles(
                new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.SLIME_BALL)),
                pos.getX() + 0.5D,
                pos.getY() + 0.1D,
                pos.getZ() + 0.5D,
                8,
                0.25D,
                0.05D,
                0.25D,
                0.02D
        );
    }

    public static void spawnBlockParticles(Level level, BlockPos pos, BlockState state) {
        if (!(level instanceof ServerLevel serverLevel)) return;

        serverLevel.sendParticles(
                new BlockParticleOption(ParticleTypes.BLOCK, state),
                pos.getX() + 0.5D,
                pos.getY() + 0.1D,
                pos.getZ() + 0.5D,
                8,
                0.25D,
                0.05D,
                0.25D,
                0.02D
        );
    }
}
