package cofh.core.common.block;

import cofh.lib.common.block.CropBlockMushroom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.common.util.TriState;

import javax.annotation.Nullable;
import java.util.function.Supplier;

public class SoilBlock extends Block {

    protected static final VoxelShape SHAPE_TILLED = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 15.0D, 16.0D);

    protected Supplier<Block> otherBlock = () -> Blocks.DIRT;

    public SoilBlock(Properties properties) {

        super(properties);
    }

    public SoilBlock otherBlock(Supplier<Block> dirt) {

        this.otherBlock = dirt;
        return this;
    }

    @Override
    public TriState canSustainPlant(BlockState state, BlockGetter world, BlockPos pos, Direction facing, BlockState plant) {

        return canSustainPlant(world, pos, facing, plant, false);
    }

    protected TriState canSustainPlant(BlockGetter world, BlockPos pos, Direction facing, BlockState plant, boolean tilled) {

        if (facing != Direction.UP) {
            return TriState.DEFAULT;
        }
        Block block = plant.getBlock();
        if (block instanceof AttachedStemBlock) {
            return TriState.TRUE;
        }
        if (block instanceof SugarCaneBlock) {
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos neighbor = pos.relative(direction);
                if (world.getFluidState(neighbor).is(FluidTags.WATER) || world.getBlockState(neighbor).is(Blocks.FROSTED_ICE)) {
                    return TriState.TRUE;
                }
            }
            return TriState.FALSE;
        }
        // CoFH mushrooms extend CropBlock but grow on untilled soil.
        if (block instanceof CropBlockMushroom) {
            return tilled ? TriState.FALSE : TriState.TRUE;
        }
        if (block instanceof CropBlock || block instanceof StemBlock || plant.is(BlockTags.CROPS)) {
            return tilled ? TriState.TRUE : TriState.FALSE;
        }
        if (block instanceof NetherWartBlock || block instanceof FungusBlock || block instanceof RootsBlock
                || block instanceof NetherSproutsBlock || block instanceof WaterlilyBlock) {
            return TriState.DEFAULT;
        }
        if (block instanceof BushBlock || block instanceof CactusBlock) {
            return tilled ? TriState.FALSE : TriState.TRUE;
        }
        return TriState.DEFAULT;
    }

    public static boolean isPlant(BlockState state) {

        Block block = state.getBlock();
        return state.is(BlockTags.CROPS) || block instanceof BushBlock || block instanceof CactusBlock
                || block instanceof SugarCaneBlock || block instanceof BambooStalkBlock;
    }

    @Override
    public boolean isFertile(BlockState state, BlockGetter world, BlockPos pos) {

        return true;
    }

    @Nullable
    @Override
    public BlockState getToolModifiedState(BlockState state, UseOnContext context, ItemAbility ability, boolean simulate) {

        if (ability == ItemAbilities.HOE_TILL && context.getItemInHand().canPerformAction(ability)) {
            if (context.getLevel().getBlockState(context.getClickedPos().above()).isAir()) {
                return otherBlock.get().defaultBlockState();
            }
        }
        return super.getToolModifiedState(state, context, ability, simulate);
    }

}
