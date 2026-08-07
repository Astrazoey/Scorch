package astrazoey.scorch.mixin;

import astrazoey.scorch.registry.ScorchBlocks;
import net.minecraft.world.level.block.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CryingObsidianBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

import java.util.Random;

@Mixin(CryingObsidianBlock.class)
public class CryingObsidianBlockMixin extends Block {

    public CryingObsidianBlockMixin(Properties settings) {
        super(settings);
    }


    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel world, BlockPos pos, net.minecraft.util.RandomSource random) {
        Random r = new Random();
        int result = r.nextInt(100-1);

        if(result < 10) {
            BlockPos.MutableBlockPos checkedPos = pos.mutable();

            checkedPos = checkedPos.move(0,-1,0);

            for (int i = 1; i <= 10; i++) {
                BlockState checkedBlock = world.getBlockState(checkedPos);
                if (checkedBlock.isAir()) {
                    checkedPos = checkedPos.move(0,-1,0);
                } else {
                    if(checkedBlock.is(Blocks.LAVA)) {
                        if (checkedBlock.getFluidState().isSource()) {
                            world.setBlockAndUpdate(checkedPos, ScorchBlocks.IGNISTONE.defaultBlockState());
                        } else {
                            world.setBlockAndUpdate(checkedPos, Blocks.NETHERRACK.defaultBlockState());
                        }
                    }
                    break;
                }
            }
        }
    }
}