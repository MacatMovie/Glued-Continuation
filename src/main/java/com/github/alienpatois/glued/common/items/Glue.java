package com.github.alienpatois.glued.common.items;

import com.github.alienpatois.glued.common.config.GluedConfig;
import com.github.alienpatois.glued.init.BlockInit;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.List;

public class Glue extends Item {
    private final int glueType;

    public Glue(int glueType, Properties properties) {
        super(properties);
        this.glueType = glueType;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        String keyBase = switch (glueType) {
            case 1 -> "item.glued.magic_glue.tooltip";
            case 2 -> "item.glued.invisible_glue.tooltip";
            case 3 -> "item.glued.strong_glue.tooltip";
            default -> "item.glued.glue.tooltip";
        };
        tooltipComponents.add(Component.translatable(keyBase + ".1").withStyle(ChatFormatting.GRAY));
        tooltipComponents.add(Component.translatable(keyBase + ".2").withStyle(ChatFormatting.GRAY));
        if (glueType == 3) {
            if (!GluedConfig.isStrongGlueEnabled()) {
                tooltipComponents.add(Component.translatable("item.glued.strong_glue.tooltip.disabled").withStyle(ChatFormatting.RED));
            } else if (GluedConfig.isStrongGlueCreativeOnly()) {
                tooltipComponents.add(Component.translatable("item.glued.strong_glue.tooltip.restricted").withStyle(ChatFormatting.YELLOW));
            }
        }
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hitResult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if (hitResult.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(stack);
        }

        BlockPos clickedPos = hitResult.getBlockPos();
        Direction face = hitResult.getDirection();
        BlockState clickedState = level.getBlockState(clickedPos);
        BlockPlaceContext clickedContext = new BlockPlaceContext(player, hand, stack, hitResult);
        boolean replaceClickedBlock = clickedState.canBeReplaced(clickedContext);
        BlockPos targetPos = replaceClickedBlock ? clickedPos : clickedPos.relative(face);

        if (glueType == 3 && (!GluedConfig.isStrongGlueEnabled() || (GluedConfig.isStrongGlueCreativeOnly() && !player.getAbilities().instabuild))) {
            return InteractionResultHolder.fail(stack);
        }

        if (clickedState.is(BlockInit.GLUED_FLOOR.get()) || clickedState.is(BlockInit.MAGIC_GLUED_FLOOR.get()) || clickedState.is(BlockInit.INVISIBLE_GLUED_FLOOR.get()) || clickedState.is(BlockInit.STRONG_GLUED_FLOOR.get())) {
            return InteractionResultHolder.fail(stack);
        }
        if (!level.mayInteract(player, clickedPos) || !player.mayUseItemAt(targetPos, face, stack)) {
            return InteractionResultHolder.fail(stack);
        }

        BlockHitResult targetHitResult = replaceClickedBlock
                ? hitResult
                : new BlockHitResult(hitResult.getLocation(), face, targetPos, hitResult.isInside());
        if (!level.getBlockState(targetPos).canBeReplaced(new BlockPlaceContext(player, hand, stack, targetHitResult))) {
            return InteractionResultHolder.fail(stack);
        }

        Block block = switch (glueType) {
            case 1 -> BlockInit.MAGIC_GLUED_FLOOR.get();
            case 2 -> BlockInit.INVISIBLE_GLUED_FLOOR.get();
            case 3 -> BlockInit.STRONG_GLUED_FLOOR.get();
            default -> BlockInit.GLUED_FLOOR.get();
        };
        BlockState state = block.defaultBlockState();
        if (!state.canSurvive(level, targetPos)) {
            return InteractionResultHolder.fail(stack);
        }

        if (!level.isClientSide) {
            level.setBlock(targetPos, state, 11);
            level.playSound(null, targetPos, SoundEvents.SLIME_BLOCK_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
