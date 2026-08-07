package astrazoey.scorch.registry;

import astrazoey.scorch.Constants;
import astrazoey.scorch.block.*;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

public class ScorchBlocks {

    private static Block register(String name, Function<BlockBehaviour.Properties, Block> blockFactory, BlockBehaviour.Properties settings, boolean shouldRegisterItem) {
        ResourceKey<Block> blockKey = keyOfBlock(name);
        Block block = blockFactory.apply(settings.setId(blockKey));

        if (shouldRegisterItem) {
            ResourceKey<Item> itemKey = keyOfItem(name);
            BlockItem blockItem = new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix());
            Registry.register(BuiltInRegistries.ITEM, itemKey, blockItem);
        }

        return Registry.register(BuiltInRegistries.BLOCK, blockKey, block);
    }

    private static ResourceKey<Block> keyOfBlock(String name) {
        return ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(Constants.MOD_ID, name));
    }

    private static ResourceKey<Item> keyOfItem(String name) {
        return ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Constants.MOD_ID, name));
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
            BlockBehaviour.Properties.of().sound(SoundType.SOUL_SOIL).destroyTime(0.5f).strength(0.8f),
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
        // Static init happens when this class is first referenced.
    }
}
