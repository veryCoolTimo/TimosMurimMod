package com.timo.murim.block;

import com.timo.murim.TimosMurim;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/**
 * Inscription Table - used for:
 * - Setting technique loadout
 * - Reading technique manuals
 * - Meditation (accelerated Qi/Stability regen when sneaking nearby)
 */
public class InscriptionTableBlock extends Block {

    // Table shape (slightly shorter than full block)
    private static final VoxelShape SHAPE = VoxelShapes.union(
            Block.createCuboidShape(0, 0, 0, 16, 12, 16),  // Table top
            Block.createCuboidShape(1, 0, 1, 4, 12, 4),    // Leg 1
            Block.createCuboidShape(12, 0, 1, 15, 12, 4),  // Leg 2
            Block.createCuboidShape(1, 0, 12, 4, 12, 15),  // Leg 3
            Block.createCuboidShape(12, 0, 12, 15, 12, 15) // Leg 4
    );

    public InscriptionTableBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world.isClient) {
            return ActionResult.SUCCESS;
        }

        // Server side - open GUI or start meditation
        player.sendMessage(Text.literal("§6[Inscription Table]§r Sneak nearby to meditate. Right-click to manage techniques."), true);

        // TODO: Open InscriptionTableScreen
        // TODO: Check if player has dantian, show appropriate options

        TimosMurim.LOGGER.info("Player {} used Inscription Table at {}", player.getName().getString(), pos);

        return ActionResult.CONSUME;
    }
}
