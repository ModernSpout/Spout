package spout.gamecontent.builtin.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;
import spout.gamecontent.datadriven.block.subtypes.BlockStateFunction;
import java.util.Optional;

public class CattailStalkBlock extends BreathingAmphibiousStalkedPlantStalkBlock {

    public static final IntegerProperty COUNT = SpoutBlockStateProperties.CATTAIL_COUNT;

    public CattailStalkBlock(
        final ResourceKey<Block> top,
        final BlockStateFunction<AABB> shape,
        final Optional<Boolean> canBottomBeAir,
        final Optional<Boolean> canBottomBeWater,
        final Optional<Boolean> canMiddleBeAir,
        final Optional<Boolean> canMiddleBeWater,
        final Optional<Integer> minHeight,
        final Optional<Integer> maxHeight,
        final Properties properties
    ) {
        super(
            top,
            shape,
            canBottomBeAir,
            canBottomBeWater,
            canMiddleBeAir,
            canMiddleBeWater,
            minHeight,
            maxHeight,
            properties
        );
        this.registerDefaultState(this.defaultBlockState().setValue(BOTTOM, true).setValue(WATERLOGGED, false).setValue(COUNT, 1));
    }

    @Override
    protected @Nullable BlockState getStateForPlacementSelf(final BlockPlaceContext context, final BlockState state) {
        return state.setValue(COUNT, Math.min(COUNT.max, state.getValue(COUNT) + 1));
    }

    @Override
    public boolean canBeReplaced(final BlockState state, final BlockPlaceContext context) {
        return !context.isSecondaryUseActive()
            && context.getItemInHand().getItem() == this.asItem()
            && state.getValue(COUNT) < COUNT.max;
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BOTTOM, COUNT, WATERLOGGED);
    }

    @Override
    public BlockState updateShape(
        final BlockState state,
        final LevelReader level,
        final ScheduledTickAccess ticks,
        final BlockPos pos,
        final Direction directionToNeighbour,
        final BlockPos neighbourPos,
        final BlockState neighbourState,
        final RandomSource random
    ) {
        // Check for count increase
        if (directionToNeighbour == Direction.DOWN || directionToNeighbour == Direction.UP) {
            if (neighbourState.is(this) || neighbourState.is(this.top)) {
                int newValue = neighbourState.getValue(COUNT);
                if (newValue > state.getValue(COUNT)) {
                    return state.setValue(COUNT, newValue);
                }
            }
        }
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    @Override
    protected boolean isNewlyPlaced(final BlockState state) {
        return state.getValue(COUNT) == 1 && super.isNewlyPlaced(state);
    }

    @Override
    protected BlockState getMatchingTopState(final BlockState state, final BlockState topState) {
        return super.getMatchingTopState(state, topState).setValue(COUNT, state.getValue(COUNT));
    }

    @Override
    protected BlockState getReplacementStalkState(final BlockState reference, final BlockState toModify) {
        return toModify.setValue(COUNT, reference.getValue(COUNT));
    }

}
