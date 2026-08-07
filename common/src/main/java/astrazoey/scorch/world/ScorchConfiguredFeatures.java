package astrazoey.scorch.world;

import astrazoey.scorch.Constants;
import astrazoey.scorch.registry.ScorchBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

import java.util.List;

public class ScorchConfiguredFeatures {

    public static final ResourceKey<ConfiguredFeature<?, ?>> PYRACK_ORE_LARGE_KEY = registerKey("pyrack_ore_large");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PYRACK_ORE_SMALL_KEY = registerKey("pyrack_ore_small");

    public static void bootstrap(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        RuleTest netherReplaceable = new TagMatchTest(BlockTags.BASE_STONE_NETHER);

        List<OreConfiguration.TargetBlockState> smallPyrackOres = List.of(OreConfiguration.target(netherReplaceable, ScorchBlocks.PYRACK.defaultBlockState()));
        List<OreConfiguration.TargetBlockState> largePyrackOres = List.of(OreConfiguration.target(netherReplaceable, ScorchBlocks.PYRACK.defaultBlockState()));

        register(context, PYRACK_ORE_SMALL_KEY, Feature.ORE, new OreConfiguration(smallPyrackOres, 16));
        register(context, PYRACK_ORE_LARGE_KEY, Feature.ORE, new OreConfiguration(largePyrackOres, 32));
    }

    public static ResourceKey<ConfiguredFeature<?, ?>> registerKey(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, Identifier.fromNamespaceAndPath(Constants.MOD_ID, name));
    }

    private static <FC extends FeatureConfiguration, F extends Feature<FC>> void register(BootstrapContext<ConfiguredFeature<?, ?>> context,
                                                                                        ResourceKey<ConfiguredFeature<?, ?>> key, F feature, FC configuration) {
        context.register(key, new ConfiguredFeature<>(feature, configuration));
    }
}
