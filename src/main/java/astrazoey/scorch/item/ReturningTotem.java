package astrazoey.scorch.item;

import astrazoey.scorch.network.ReturningTotemS2CPayload;
import astrazoey.scorch.registry.ScorchCriteria;
import astrazoey.scorch.registry.ScorchSounds;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import java.util.Set;

public class ReturningTotem extends Item {
    private static final int USE_DURATION = 60;

    public ReturningTotem(Properties settings) {
        super(settings);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return USE_DURATION;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BOW;
    }

    @Override
    public InteractionResult use(Level world, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level world, LivingEntity user, int remainingUseTicks) {

        if(!(user instanceof ServerPlayer serverPlayer) || world.isClientSide()) return false;

        int useTime = this.getUseDuration(stack, user) - remainingUseTicks;

        if(useTime < 20) return false;

        // Get respawn info
        var respawnData = serverPlayer.getRespawnConfig() != null ? serverPlayer.getRespawnConfig().respawnData() : null;
        ResourceKey<Level> dimensionKey = respawnData != null ? respawnData.dimension() : Level.OVERWORLD;

        MinecraftServer server = serverPlayer.level().getServer();

        ServerLevel targetWorld = server.getLevel(dimensionKey);
        if (targetWorld == null) return false;

        BlockPos spawnPos = respawnData != null && respawnData.pos() != null
                ? respawnData.pos()
                : targetWorld.getRespawnData().pos();

        // Send a packet first to prevent bugs with mid-teleportation
        ReturningTotemS2CPayload returningPayload = new ReturningTotemS2CPayload(stack);
        ServerPlayNetworking.send(serverPlayer, returningPayload);

        // Grant Advancement
        ScorchCriteria.USE_RETURNING_TOTEM.trigger(serverPlayer);

        // Teleport
        serverPlayer.teleportTo(
                targetWorld,
                spawnPos.getX() + 0.5,
                spawnPos.getY() + 0.1,
                spawnPos.getZ() + 0.5,
                Set.of(),
                user.getYRot(),
                user.getXRot(),
                false
        );

        targetWorld.playSound(
                null,
                spawnPos,
                ScorchSounds.RETURN,
                SoundSource.PLAYERS,
                1.0F,
                1.0F
        );

        if (!serverPlayer.isCreative()) stack.shrink(1);
        return true;
    }

}