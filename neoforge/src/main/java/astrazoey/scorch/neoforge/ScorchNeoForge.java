package astrazoey.scorch.neoforge;

import astrazoey.scorch.CommonClass;
import astrazoey.scorch.Constants;
import astrazoey.scorch.CurseHelper;
import astrazoey.scorch.block.PossessedChiseledIronstoneBlock;
import astrazoey.scorch.events.BlockPlaceCallback;
import astrazoey.scorch.events.FinishUsingCallback;
import astrazoey.scorch.events.OnKilledByCallback;
import astrazoey.scorch.strider.StriderDataHandler;
import astrazoey.scorch.network.CurseActiveS2CPayload;
import astrazoey.scorch.network.CurseExposureS2CPayload;
import astrazoey.scorch.network.ReturningTotemS2CPayload;
import astrazoey.scorch.network.StriderDataS2CPayload;
import astrazoey.scorch.registry.ScorchBlocks;
import astrazoey.scorch.registry.ScorchCriteria;
import astrazoey.scorch.registry.ScorchItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(Constants.MOD_ID)
public class ScorchNeoForge {

    public ScorchNeoForge(IEventBus modEventBus) {
        modEventBus.addListener(this::onRegister);
        modEventBus.addListener(this::registerPayloadHandlers);
        modEventBus.addListener(this::buildCreativeTab);

        NeoForge.EVENT_BUS.addListener(this::onBlockBreak);
        NeoForge.EVENT_BUS.addListener(this::onBlockPlace);

        registerCallbacks();
    }

    private void onRegister(RegisterEvent event) {
        try {
            CommonClass.init();
        } catch (Throwable t) {
            Constants.LOG.error("Scorch initialization failed", t);
            throw t;
        }
    }

    private void registerCallbacks() {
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

    private void buildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            event.insertAfter(
                    new ItemStack(net.minecraft.world.level.block.Blocks.NETHERRACK),
                    new ItemStack(ScorchBlocks.PYRACK),
                    CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS
            );
            event.insertAfter(
                    new ItemStack(ScorchBlocks.PYRACK),
                    new ItemStack(ScorchBlocks.IGNISTONE),
                    CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS
            );
            event.insertAfter(
                    new ItemStack(ScorchBlocks.IGNISTONE),
                    new ItemStack(ScorchBlocks.IRONSAND),
                    CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS
            );
        } else if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(new ItemStack(ScorchBlocks.IRONSTONE));
            event.accept(new ItemStack(ScorchBlocks.CHISELED_IRONSTONE));
            event.accept(new ItemStack(ScorchBlocks.POSSESSED_CHISELED_IRONSTONE));
            event.accept(new ItemStack(ScorchBlocks.IRONSTONE_STAIRS));
            event.accept(new ItemStack(ScorchBlocks.IRONSTONE_SLAB));
            event.accept(new ItemStack(ScorchBlocks.IRONSTONE_WALL));
            event.accept(new ItemStack(ScorchBlocks.BURIAL_URN));
        } else if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(new ItemStack(ScorchBlocks.POSSESSED_CHISELED_IRONSTONE));
            event.accept(new ItemStack(ScorchBlocks.BURIAL_URN));
        } else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(new ItemStack(ScorchItems.RETURNING_TOTEM));
        } else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(new ItemStack(ScorchItems.IRONSAND_CLUMP));
        }
    }

    private void registerPayloadHandlers(RegisterPayloadHandlersEvent event) {
        event.registrar("1")
                .playToClient(CurseExposureS2CPayload.ID, CurseExposureS2CPayload.CODEC, ScorchClientNeoForge::handleCurseExposure)
                .playToClient(CurseActiveS2CPayload.ID, CurseActiveS2CPayload.CODEC, ScorchClientNeoForge::handleCurseActive)
                .playToClient(ReturningTotemS2CPayload.ID, ReturningTotemS2CPayload.CODEC, ScorchClientNeoForge::handleReturningTotem)
                .playToClient(StriderDataS2CPayload.ID, StriderDataS2CPayload.CODEC, (payload, context) -> StriderDataHandler.handle(payload));
    }

    private void onBlockBreak(BreakBlockEvent event) {
        if (event.getPlayer().isCreative()) {
            return;
        }
        triggerNearbyBlocks(event.getPlayer().level(), event.getPos());
    }

    private void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.isCreative()) {
            return;
        }
        BlockPlaceCallback.invoke(player, event.getPos());
    }

    // Wake up Nearby Possessed Chiseled Ironstone Blocks
    private static void triggerNearbyBlocks(Level world, BlockPos eventPos) {
        BlockPos.betweenClosedStream(eventPos.offset(-5, -4, -5), eventPos.offset(5, 4, 5)).forEach(pos -> {
            if (world instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                BlockState state = world.getBlockState(pos);
                if (state.getBlock() instanceof PossessedChiseledIronstoneBlock && !state.getValue(PossessedChiseledIronstoneBlock.ACTIVATED)) {
                    PossessedChiseledIronstoneBlock.wakeUp(serverLevel, pos, state);
                    world.setBlockAndUpdate(pos, state.setValue(PossessedChiseledIronstoneBlock.ACTIVATED, true));
                }
            }
        });
    }
}
