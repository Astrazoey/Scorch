package astrazoey.scorch.block;

import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BurialUrnBlock extends Block {
    public BurialUrnBlock(Properties settings) {
        super(settings);
        registerDefaultState(defaultBlockState().setValue(NATURAL, false));
    }

    public static final BooleanProperty NATURAL = BooleanProperty.create("natural");

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NATURAL);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter view, BlockPos pos, CollisionContext context) {

        return Stream.of(
                Block.box(5, 2, 5, 11, 4, 11),
                Block.box(4, 0, 4, 12, 2, 12),
                Block.box(4, 4, 4, 12, 10, 12),
                Block.box(5, 10, 5, 11, 12, 11)
        ).reduce(Shapes::or).get();
    }

}
