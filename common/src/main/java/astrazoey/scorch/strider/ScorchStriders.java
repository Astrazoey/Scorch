package astrazoey.scorch.strider;

import astrazoey.scorch.registry.ScorchCriteria;
import astrazoey.scorch.registry.ScorchSounds;
import astrazoey.scorch.strider.StriderAccess;
import astrazoey.scorch.strider.StriderClientCache;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public class ScorchStriders {

    public static final int HAIR_STYLE_COUNT = 5;
    public static final int TICKS_FOR_FULL_GROWTH = 6000;
    public static final int WARPED_ROOTS_GROWTH_BONUS = 1200;

    public static boolean canInteract(Strider strider) {
        return !strider.isBaby();
    }

    public static boolean tryShear(Strider strider, Player player, InteractionHand hand, ItemStack stack) {
        if (!canInteract(strider) || !hasHair(strider)) {
            return false;
        }

        Level level = player.level();
        boolean server = level instanceof ServerLevel;

        if (server) {
            dropShearLoot((ServerLevel) level, strider, player);
            ((StriderAccess) strider).scorch$shear();
            stack.hurtAndBreak(1, player, hand);
            level.playSound(null, strider.blockPosition(), ScorchSounds.SHEAR_STRIDER, SoundSource.PLAYERS, 1.0F, 1.0F);
            if (player instanceof ServerPlayer serverPlayer) {
                ScorchCriteria.SHEAR_STRIDER.trigger(serverPlayer);
            }
        }
        return true;
    }

    public static void dropShearLoot(ServerLevel level, Strider strider, Player player) {
        LootTable lootTable = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, ScorchStriderLoot.SHEARING_LOOT_TABLE));
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.THIS_ENTITY, strider)
                .withParameter(LootContextParams.ORIGIN, strider.position())
                .withParameter(LootContextParams.DAMAGE_SOURCE, level.damageSources().generic())
                .withLuck(player.getLuck())
                .create(LootContextParamSets.ENTITY);
        for (ItemStack stack : lootTable.getRandomItems(params)) {
            ItemEntity item = new ItemEntity(level, strider.getX(), strider.getY(), strider.getZ(), stack);
            level.addFreshEntity(item);
        }
    }

    public static boolean tryApplyMagmaCream(Strider strider, Player player, ItemStack stack) {
        if (!canInteract(strider) || !hasHair(strider)) {
            return false;
        }

        Level level = player.level();
        boolean server = level instanceof ServerLevel;

        if (server) {
            ((StriderAccess) strider).scorch$cycleHairStyle();
            stack.shrink(1);
            level.playSound(null, strider.blockPosition(), ScorchSounds.APPLY_MAGMA, SoundSource.PLAYERS, 1.0F, 1.0F);
            if (player instanceof ServerPlayer serverPlayer) {
                ScorchCriteria.STYLE_STRIDER.trigger(serverPlayer);
            }
        }
        return true;
    }

    public static boolean tryFeedWarpedRoots(Strider strider, Player player, ItemStack stack) {
        if (!canInteract(strider) || hasHair(strider)) {
            return false;
        }

        Level level = player.level();
        boolean server = level instanceof ServerLevel;

        if (server) {
            ((StriderAccess) strider).scorch$feedWarpedRoots();
            stack.shrink(1);
            level.playSound(null, strider.blockPosition(), SoundEvents.STRIDER_EAT, SoundSource.NEUTRAL, 1.0F, 1.0F);
        }
        return true;
    }

    private static boolean hasHair(Strider strider) {
        if (strider.level().isClientSide()) {
            return StriderClientCache.get(strider.getUUID()).hasHair();
        }
        return ((StriderAccess) strider).scorch$hasHair();
    }
}
