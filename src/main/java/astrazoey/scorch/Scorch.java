package astrazoey.scorch;

import astrazoey.scorch.block.PossessedChiseledIronstoneBlock;
import astrazoey.scorch.events.FinishUsingCallback;
import astrazoey.scorch.events.OnKilledByCallback;
import astrazoey.scorch.network.CurseActiveS2CPayload;
import astrazoey.scorch.network.CurseExposureS2CPayload;
import astrazoey.scorch.network.ReturningTotemS2CPayload;
import astrazoey.scorch.registry.ScorchBlocks;
import astrazoey.scorch.registry.ScorchCriteria;
import astrazoey.scorch.registry.ScorchItems;
import astrazoey.scorch.registry.ScorchSounds;
import astrazoey.scorch.world.gen.ScorchWorldGeneration;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.event.player.*;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatFormatter;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Scorch implements ModInitializer {
    public static final String MOD_ID = "scorch";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final Identifier CURSE_EXPOSURE = Identifier.fromNamespaceAndPath(MOD_ID, "curse_exposure");
    public static Stat<Identifier> CURSE_EXPOSURE_STAT;

    public static final Identifier CURSE_ACTIVE = Identifier.fromNamespaceAndPath(MOD_ID, "curse_active");
    public static Stat<Identifier> CURSE_ACTIVE_STAT;

    @Override
    public void onInitialize() {
        ScorchBlocks.initialize();
        ScorchSounds.initialize();
        ScorchItems.initialize();
        //ScorchComponents.initialize();
        ScorchCriteria.initialize();
        ScorchWorldGeneration.generateScorchWorldGen();


        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, entity) -> {
            if(player.isCreative()) {
                return;
            }
            triggerNearbyBlocks(world, pos);
        });

        OnKilledByCallback.EVENT.register((player, killedEntity) -> {
            if(player.isCreative()) {
                return InteractionResult.PASS;
            }
            if(player instanceof ServerPlayer serverPlayer) {
                if(killedEntity instanceof WitherSkeleton) {
                    triggerNearbyBlocks(player.level(), player.blockPosition());
                }
            }
            return InteractionResult.PASS;
        });

        Registry.register(BuiltInRegistries.CUSTOM_STAT, "curse_exposure", CURSE_EXPOSURE);
        Stats.CUSTOM.get(CURSE_EXPOSURE, StatFormatter.DEFAULT);
        CURSE_EXPOSURE_STAT = Stats.CUSTOM.get(CURSE_EXPOSURE);
        PayloadTypeRegistry.clientboundPlay().register(CurseExposureS2CPayload.ID, CurseExposureS2CPayload.CODEC);

        Registry.register(BuiltInRegistries.CUSTOM_STAT, "curse_active", CURSE_ACTIVE);
        Stats.CUSTOM.get(CURSE_ACTIVE, StatFormatter.DEFAULT);
        CURSE_ACTIVE_STAT = Stats.CUSTOM.get(CURSE_ACTIVE);
        PayloadTypeRegistry.clientboundPlay().register(CurseActiveS2CPayload.ID, CurseActiveS2CPayload.CODEC);

        // Reduce Curse when eating Golden Apple
        FinishUsingCallback.EVENT.register((player, stack) -> {
            if (player instanceof ServerPlayer serverPlayer) {

                int curseLevel = serverPlayer.getStats().getValue(Scorch.CURSE_EXPOSURE_STAT);

                if(curseLevel > 0) {
                    if (stack.getItem() == Items.GOLDEN_APPLE) {
                        player.awardStat(CURSE_EXPOSURE_STAT, -15);
                        ScorchCriteria.CURE_CURSE.trigger(serverPlayer);
                    }

                    if (stack.getItem() == Items.ENCHANTED_GOLDEN_APPLE) {
                        player.awardStat(CURSE_EXPOSURE_STAT, -100);
                        ScorchCriteria.CURE_CURSE.trigger(serverPlayer);
                    }
                }

                if (curseLevel < 0) {
                    player.resetStat(Scorch.CURSE_EXPOSURE_STAT);
                }
            }
            return InteractionResult.PASS;
        });

        // Payload for displaying the returning totem floating item effect
        PayloadTypeRegistry.clientboundPlay().register(ReturningTotemS2CPayload.ID, ReturningTotemS2CPayload.CODEC);



    }

    // Wake up Nearby Possessed Chiseled Ironstone Blocks
    private static void triggerNearbyBlocks(Level world, BlockPos eventPos) {
        BlockPos.betweenClosedStream(eventPos.offset(-5, -4, -5), eventPos.offset(5, 4, 5)).forEach(pos -> {
            if(world instanceof ServerLevel) {
                BlockState state = world.getBlockState(pos);
                if (state.getBlock() instanceof PossessedChiseledIronstoneBlock && !state.getValue(PossessedChiseledIronstoneBlock.ACTIVATED)) {
                    PossessedChiseledIronstoneBlock.wakeUp((ServerLevel) world, pos, state);
                    world.setBlockAndUpdate(pos, state.setValue(PossessedChiseledIronstoneBlock.ACTIVATED, true));
                }
            }
        });
    }
}