package astrazoey.scorch.registry;

import astrazoey.scorch.Scorch;
import astrazoey.scorch.block.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.world.level.block.*;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import java.util.function.BiFunction;
import java.util.function.Function;

public class ScorchBlocks implements ModInitializer {

    private static Block register(String name, Function<BlockBehaviour.Properties, Block> blockFactory, BlockBehaviour.Properties settings, boolean shouldRegisterItem) {
        // Create a registry key for the block
        ResourceKey<Block> blockKey = keyOfBlock(name);
        // Create the block instance
        Block block = blockFactory.apply(settings.setId(blockKey));

        // Sometimes, you may not want to register an item for the block.
        // Eg: if it's a technical block like `minecraft:moving_piston` or `minecraft:end_gateway`
        if (shouldRegisterItem) {
            // Items need to be registered with a different type of registry key, but the ID
            // can be the same.
            ResourceKey<Item> itemKey = keyOfItem(name);

            BlockItem blockItem = new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix());
            Registry.register(BuiltInRegistries.ITEM, itemKey, blockItem);
        }

        return Registry.register(BuiltInRegistries.BLOCK, blockKey, block);
    }

    private static ResourceKey<Block> keyOfBlock(String name) {
        return ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Scorch.MOD_ID, name));
    }

    private static ResourceKey<Item> keyOfItem(String name) {
        return ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Scorch.MOD_ID, name));
    }

    public static final Block PYRACK = register(
            "pyrack",
            PyrackBlock::new,
            BlockBehaviour.Properties.of().sound(SoundType.NETHERRACK).destroyTime(3.0f).requiresCorrectToolForDrops().strength(3.0f),
            true
    );

    public static final Block IGNISTONE = register(
            "ignistone",
            IgnistoneBlock::new,
            BlockBehaviour.Properties.of().sound(SoundType.NETHERRACK).destroyTime(6.0f).requiresCorrectToolForDrops().strength(3.0f),
            true
    );

    public static final Block IRONSAND = register(
            "ironsand",
            IronsandBlock::new,
            BlockBehaviour.Properties.of().sound(SoundType.SOUL_SOIL).destroyTime(0.5f).requiresCorrectToolForDrops().strength(0.8f),
            true
    );

    public static final Block IRONSTONE = register(
            "ironstone",
            Block::new,
            BlockBehaviour.Properties.of().sound(SoundType.IRON).destroyTime(5f).requiresCorrectToolForDrops().strength(6.0f),
            true
    );

    public static final Block CHISELED_IRONSTONE = register(
            "chiseled_ironstone",
            Block::new,
            BlockBehaviour.Properties.of().sound(SoundType.IRON).destroyTime(5f).requiresCorrectToolForDrops().strength(6.0f),
            true
    );

    public static final Block POSSESSED_CHISELED_IRONSTONE = register(
            "possessed_chiseled_ironstone",
            PossessedChiseledIronstoneBlock::new,
            BlockBehaviour.Properties.of().sound(SoundType.IRON).destroyTime(5f).requiresCorrectToolForDrops().strength(12.0f),
            true
    );

    public static final Block IRONSTONE_SLAB = register(
            "ironstone_slab",
            SlabBlock::new,
            BlockBehaviour.Properties.of().sound(SoundType.IRON).destroyTime(5f).requiresCorrectToolForDrops().strength(6.0f),
            true
    );

    public static final Block IRONSTONE_STAIRS = register(
            "ironstone_stairs",
            settings -> new StairBlock(IRONSTONE.defaultBlockState(), settings),
            BlockBehaviour.Properties.of()
                    .sound(SoundType.IRON)
                    .destroyTime(5f)
                    .requiresCorrectToolForDrops()
                    .strength(6.0f),
            true
    );

    public static final Block IRONSTONE_WALL = register(
            "ironstone_wall",
            WallBlock::new,
            BlockBehaviour.Properties.of()
                    .sound(SoundType.IRON)
                    .destroyTime(5f)
                    .requiresCorrectToolForDrops()
                    .strength(6.0f),
            true
    );

    public static final Block BURIAL_URN = register(
            "burial_urn",
            BurialUrnBlock::new,
            BlockBehaviour.Properties.of()
                    .sound(SoundType.IRON)
                    .destroyTime(2f)
                    .strength(0.3f),
            true
    );


    public static void initialize() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS).register(itemGroup ->
                itemGroup.insertAfter(Blocks.NETHERRACK, PYRACK, IGNISTONE, IRONSAND));

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register((itemGroup) -> itemGroup.accept(ScorchBlocks.IRONSTONE));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register((itemGroup) -> itemGroup.accept(ScorchBlocks.CHISELED_IRONSTONE));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register((itemGroup) -> itemGroup.accept(ScorchBlocks.POSSESSED_CHISELED_IRONSTONE));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register((itemGroup) -> itemGroup.accept(ScorchBlocks.POSSESSED_CHISELED_IRONSTONE));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register((itemGroup) -> itemGroup.accept(ScorchBlocks.IRONSTONE_STAIRS));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register((itemGroup) -> itemGroup.accept(ScorchBlocks.IRONSTONE_SLAB));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register((itemGroup) -> itemGroup.accept(ScorchBlocks.IRONSTONE_WALL));

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register((itemGroup) -> itemGroup.accept(ScorchBlocks.BURIAL_URN));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register((itemGroup) -> itemGroup.accept(ScorchBlocks.BURIAL_URN));

    }

    @Override
    public void onInitialize() {

    }
}
