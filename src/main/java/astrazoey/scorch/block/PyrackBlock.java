package astrazoey.scorch.block;

import astrazoey.scorch.registry.ScorchBlocks;
import astrazoey.scorch.registry.ScorchCriteria;
import astrazoey.scorch.registry.ScorchSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

public class PyrackBlock extends Block {
    public PyrackBlock(Properties settings) {
        super(settings);

        registerDefaultState(defaultBlockState().setValue(ACTIVATED, false));
    }

    public static final BooleanProperty ACTIVATED = BooleanProperty.create("activated");

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVATED);
    }

    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Items.FLINT_AND_STEEL) && !stack.is(Items.FIRE_CHARGE)) {
            return super.useItemOn(stack, state, world, pos, player, hand, hit);
        } else {
            world.setBlockAndUpdate(pos, state.setValue(ACTIVATED, true));
            world.scheduleTick(pos, this, 3);

            Item item = stack.getItem();
            if (stack.is(Items.FLINT_AND_STEEL)) {
                stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
            } else {
                stack.consume(1, player);
            }
            player.awardStat(Stats.ITEM_USED.get(item));

            world.playSound(player, pos, ScorchSounds.PYRACK_IGNITES, SoundSource.PLAYERS, 1.0f, 1.0f);

            return InteractionResult.SUCCESS;
        }
    }

    public void onProjectileHit(Level world, BlockState state, BlockHitResult hit, Projectile projectile) {
        if (!world.isClientSide()) {
            BlockPos pos = hit.getBlockPos();
            Entity entity = projectile.getOwner();



            if (projectile.isOnFire() && projectile.mayInteract((ServerLevel) world, pos)) {
                world.setBlockAndUpdate(pos, state.setValue(ACTIVATED, true));
                world.scheduleTick(pos, this, 1);

                if (entity instanceof ServerPlayer) {
                    if(projectile instanceof Arrow) {
                        ScorchCriteria.SHOOT_BLOCK.trigger((ServerPlayer) entity);
                    }
                }

            }
        }
    }

    public void wasExploded(ServerLevel world, BlockPos pos, Explosion explosion) {
        //world.setBlockState(pos, ScorchBlocks.PYRACK.getDefaultState());
        BlockState state = ScorchBlocks.PYRACK.defaultBlockState();
        world.setBlockAndUpdate(pos, state.setValue(ACTIVATED, true));
        // Random delay from 2 to 4 ticks to prevent explosions from happening all at once
        int delay = (int) ((Math.random() * (4 - 2)) + 2);
        world.scheduleTick(pos, this, delay);
    }

    @Override
    public void tick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
        // Detonation
        detonate(world, pos);

    }

    public void detonate(ServerLevel world, BlockPos pos) {
        world.removeBlock(pos, false);
        world.explode(null, pos.getX()+0.5, pos.getY()+0.5, pos.getZ()+0.5, 1.2F, Level.ExplosionInteraction.BLOCK);
    }

    protected void spawnAfterBreak(BlockState state, ServerLevel world, BlockPos pos, ItemStack tool, boolean dropExperience) {
        super.spawnAfterBreak(state, world, pos, tool, dropExperience);
        if (dropExperience) {
            this.tryDropExperience(world, pos, tool, UniformInt.of(1, 5));
        }

    }


}
