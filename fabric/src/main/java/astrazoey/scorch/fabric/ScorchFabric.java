package astrazoey.scorch.fabric;

import astrazoey.scorch.CommonClass;
import astrazoey.scorch.CurseHelper;
import astrazoey.scorch.events.BlockPlaceCallback;
import astrazoey.scorch.events.FinishUsingCallback;
import astrazoey.scorch.events.OnKilledByCallback;
import astrazoey.scorch.registry.ScorchBlocks;
import astrazoey.scorch.registry.ScorchCriteria;
import astrazoey.scorch.registry.ScorchItems;
import astrazoey.scorch.world.gen.ScorchOreGeneration;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import astrazoey.scorch.network.CurseActiveS2CPayload;
import astrazoey.scorch.network.CurseExposureS2CPayload;
import astrazoey.scorch.network.ReturningTotemS2CPayload;
import astrazoey.scorch.network.StriderDataS2CPayload;
import astrazoey.scorch.block.PossessedChiseledIronstoneBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class ScorchFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        CommonClass.init();

        ScorchOreGeneration.generateOres();

        PayloadTypeRegistry.clientboundPlay().register(CurseExposureS2CPayload.ID, CurseExposureS2CPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(CurseActiveS2CPayload.ID, CurseActiveS2CPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ReturningTotemS2CPayload.ID, ReturningTotemS2CPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(StriderDataS2CPayload.ID, StriderDataS2CPayload.CODEC);

        registerCreativeTabs();

        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, entity) -> {
            if (player.isCreative()) {
                return;
            }
            triggerNearbyBlocks(world, pos);
        });

        OnKilledByCallback.register((player, killedEntity) -> {
            if (player.isCreative()) {
                return;
            }
            if (player instanceof ServerPlayer serverPlayer) {
                if (killedEntity instanceof WitherSkeleton) {
                    triggerNearbyBlocks(serverPlayer.level(), serverPlayer.blockPosition());
                }
            }
        });

        BlockPlaceCallback.register((player, pos) -> {
            if (player.isCreative()) {
                return;
            }
            triggerNearbyBlocks(player.level(), pos);
        });

        FinishUsingCallback.register(CurseHelper::checkForCureCurse);
    }

    private void registerCreativeTabs() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS).register(itemGroup ->
                itemGroup.insertAfter(Blocks.NETHERRACK, ScorchBlocks.PYRACK, ScorchBlocks.IGNISTONE, ScorchBlocks.IRONSAND));

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register((itemGroup) -> itemGroup.accept(ScorchBlocks.IRONSTONE));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register((itemGroup) -> itemGroup.accept(ScorchBlocks.CHISELED_IRONSTONE));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register((itemGroup) -> itemGroup.accept(ScorchBlocks.POSSESSED_CHISELED_IRONSTONE));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register((itemGroup) -> itemGroup.accept(ScorchBlocks.POSSESSED_CHISELED_IRONSTONE));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register((itemGroup) -> itemGroup.accept(ScorchBlocks.IRONSTONE_STAIRS));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register((itemGroup) -> itemGroup.accept(ScorchBlocks.IRONSTONE_SLAB));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register((itemGroup) -> itemGroup.accept(ScorchBlocks.IRONSTONE_WALL));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register((itemGroup) -> itemGroup.accept(ScorchBlocks.BURIAL_URN));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register((itemGroup) -> itemGroup.accept(ScorchBlocks.BURIAL_URN));

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register((itemGroup) -> itemGroup.accept(ScorchItems.RETURNING_TOTEM));

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS)
                .register((itemGroup) -> itemGroup.accept(ScorchItems.IRONSAND_CLUMP));
    }

    // Wake up Nearby Possessed Chiseled Ironstone Blocks
    private static void triggerNearbyBlocks(Level world, BlockPos eventPos) {
        BlockPos.betweenClosedStream(eventPos.offset(-5, -4, -5), eventPos.offset(5, 4, 5)).forEach(pos -> {
            if (world instanceof ServerLevel serverLevel) {
                BlockState state = world.getBlockState(pos);
                if (state.getBlock() instanceof PossessedChiseledIronstoneBlock && !state.getValue(PossessedChiseledIronstoneBlock.ACTIVATED)) {
                    PossessedChiseledIronstoneBlock.wakeUp(serverLevel, pos, state);
                    world.setBlockAndUpdate(pos, state.setValue(PossessedChiseledIronstoneBlock.ACTIVATED, true));
                }
            }
        });
    }
}
