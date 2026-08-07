package astrazoey.scorch.block;

import astrazoey.scorch.CommonClass;
import astrazoey.scorch.registry.ScorchSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class PossessedChiseledIronstoneBlock extends Block {

    public PossessedChiseledIronstoneBlock(Properties settings) {
        super(settings);
        registerDefaultState(defaultBlockState().setValue(ACTIVATED, false));
    }

    public static final BooleanProperty ACTIVATED = BooleanProperty.create("activated");
    final int curseCheckTime = 20;
    final int curseCheckRadius = 7;
    final int wakeCurseAmount = 5;
    final int curseExposureBreakAmount = 12;

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVATED);
    }

    @Override
    public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
        if (state.getValue(ACTIVATED)) {
            for (int i = 0; i < 3; i++) {
                double x = pos.getX() + 3 + (random.nextDouble() - 3);
                double y = pos.getY() + 0.5 + random.nextDouble() * 2;
                double z = pos.getZ() + 3 + (random.nextDouble() - 3);
                world.addParticle(ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 0.0, 0.01, 0.0);
            }
        }
    }

    @Override
    public void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean notify) {
        if (!world.isClientSide()) {
            world.scheduleTick(pos, this, curseCheckTime);
        }
    }

    @Override
    public BlockState playerWillDestroy(Level world, BlockPos pos, BlockState state, Player player) {
        BlockState result = super.playerWillDestroy(world, pos, state, player);
        playDestroyEffects(world, pos);
        return result;
    }

    @Override
    public void wasExploded(ServerLevel world, BlockPos pos, Explosion explosion) {
        playDestroyEffects(world, pos);
    }

    public void playDestroyEffects(Level world, BlockPos pos) {
        if (!world.isClientSide()) {
            List<Player> nearbyPlayers = world.getEntitiesOfClass(
                    Player.class,
                    new AABB(pos).inflate(curseCheckRadius),
                    p -> true
            );

            for (Player nearbyPlayer : nearbyPlayers) {
                if (!nearbyPlayer.isCreative()) {
                    nearbyPlayer.awardStat(CommonClass.CURSE_EXPOSURE_STAT, curseExposureBreakAmount);
                }
            }
        }

        RandomSource random = world.getRandom();
        for (int i = 0; i < 16; i++) {
            double x = pos.getX() + 0.6 + (random.nextDouble() - 0.6);
            double y = pos.getY() + 0.6 + (random.nextDouble() - 0.6);
            double z = pos.getZ() + 0.6 + (random.nextDouble() - 0.6);
            world.addParticle(ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 0.0, 0.01, 0.0);
        }

        world.playSound(null, pos, ScorchSounds.CURSE_ON_BREAK, SoundSource.BLOCKS, 1.0F, 0.8F + world.getRandom().nextFloat() * 0.4F);
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel world, BlockPos pos, boolean moved) {
        tryCursePlayer(state, world, pos);
    }

    @Override
    public void tick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
        tryCursePlayer(state, world, pos);
    }

    public void tryCursePlayer(BlockState state, ServerLevel world, BlockPos pos) {
        if (state.getValue(ACTIVATED)) {
            checkForCursedPlayers(world, pos, true);
            world.scheduleTick(pos, this, curseCheckTime);
        }
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
        if (!checkForCursedPlayers(world, pos, false)) {
            world.setBlock(pos, state.setValue(ACTIVATED, false), 3);
        } else {
            if (!state.getValue(ACTIVATED)) {
                wakeUp(world, pos, state);
            }
        }
    }

    private boolean checkForCursedPlayers(ServerLevel world, BlockPos pos, boolean addCurseToPlayer) {
        boolean foundCursedPlayer = false;

        List<Player> players = world.getEntitiesOfClass(
                Player.class,
                new AABB(pos).inflate(curseCheckRadius),
                player -> true
        );

        if (!players.isEmpty()) {
            for (Player player : players) {
                ServerPlayer serverPlayer = (ServerPlayer) player;

                if (addCurseToPlayer && serverPlayer.getStats().getValue(CommonClass.CURSE_EXPOSURE_STAT) <= 0) {
                    serverPlayer.awardStat(CommonClass.CURSE_EXPOSURE_STAT, 1);
                    if (serverPlayer.getStats().getValue(CommonClass.CURSE_ACTIVE_STAT) < 2) {
                        serverPlayer.awardStat(CommonClass.CURSE_ACTIVE_STAT, 2);
                    }
                }

                if (serverPlayer.getStats().getValue(CommonClass.CURSE_EXPOSURE_STAT) > 0) {
                    serverPlayer.awardStat(CommonClass.CURSE_EXPOSURE_STAT, 1);
                    world.playSound(null, pos, ScorchSounds.CURSE, SoundSource.BLOCKS, 1.0F, 0.9F + world.getRandom().nextFloat() * 0.2F);
                    if (serverPlayer.getStats().getValue(CommonClass.CURSE_ACTIVE_STAT) < 2) {
                        serverPlayer.awardStat(CommonClass.CURSE_ACTIVE_STAT, 2);
                    }
                }

                if (serverPlayer.getStats().getValue(CommonClass.CURSE_EXPOSURE_STAT) >= wakeCurseAmount) {
                    foundCursedPlayer = true;
                }
            }
        }
        return foundCursedPlayer;
    }

    public static void wakeUp(ServerLevel world, BlockPos pos, BlockState state) {
        world.playSound(null, pos, ScorchSounds.CURSE_FIRST_TIME, SoundSource.BLOCKS, 1.0F, 0.8F + world.getRandom().nextFloat() * 0.4F);
        world.setBlock(pos, state.setValue(ACTIVATED, true), 3);
    }

    @Override
    protected void spawnAfterBreak(BlockState state, ServerLevel world, BlockPos pos, ItemStack tool, boolean dropExperience) {
        super.spawnAfterBreak(state, world, pos, tool, dropExperience);
        if (dropExperience) {
            this.tryDropExperience(world, pos, tool, UniformInt.of(10, 18));
        }
    }
}
