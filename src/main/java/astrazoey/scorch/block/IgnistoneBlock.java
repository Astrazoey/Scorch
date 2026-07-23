package astrazoey.scorch.block;

import astrazoey.scorch.registry.ScorchSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;


public class IgnistoneBlock extends Block {
    public IgnistoneBlock(Properties settings) {
        super(settings);
    }

    @Override
    public BlockState playerWillDestroy(Level world, BlockPos pos, BlockState state, Player player) {
        if (!world.isClientSide()) {
            ItemStack stack = player.getMainHandItem();

            Holder<Enchantment> enchantment = player.registryAccess().lookup(Registries.ENCHANTMENT).get().getOrThrow(Enchantments.SILK_TOUCH);
            boolean hasSilkTouch = EnchantmentHelper.getItemEnchantmentLevel(enchantment, stack) > 0;

            if (!hasSilkTouch && !player.isCreative()) {
                placeLava(world, pos);
            }
        }

        super.playerWillDestroy(world, pos, state, player);
        return state;
    }

    @Override
    public void wasExploded(ServerLevel world, BlockPos blockPos, Explosion explosion) {
        placeLava(world, blockPos);

    }

    public void placeLava(Level world, BlockPos pos) {
        world.setBlockAndUpdate(pos, Blocks.LAVA.defaultBlockState());
        world.playSound(null, pos, ScorchSounds.IGNISTONE_DROPS_LAVA, SoundSource.BLOCKS, 1.0F, 0.75F);
        if (world instanceof ServerLevel serverWorld) {
            serverWorld.sendParticles(ParticleTypes.LAVA, pos.getX(), pos.getY(), pos.getZ(), 5,  0.1d, 0.1d, 0.1d, 0.2d);
            serverWorld.sendParticles(ParticleTypes.SMOKE, pos.getX(), pos.getY(), pos.getZ(), 5,  0.1d, 0.1d, 0.1d, 0.2d);
        }
    }

}
