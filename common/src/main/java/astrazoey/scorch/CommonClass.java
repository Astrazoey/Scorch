package astrazoey.scorch;

import astrazoey.scorch.registry.ScorchBlocks;
import astrazoey.scorch.registry.ScorchCriteria;
import astrazoey.scorch.registry.ScorchItems;
import astrazoey.scorch.registry.ScorchSounds;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatFormatter;
import net.minecraft.stats.Stats;

public class CommonClass {

    public static final Identifier CURSE_EXPOSURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "curse_exposure");
    public static Stat<Identifier> CURSE_EXPOSURE_STAT;

    public static final Identifier CURSE_ACTIVE = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "curse_active");
    public static Stat<Identifier> CURSE_ACTIVE_STAT;

    private static boolean initialized = false;

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;

        Constants.LOG.info("Initializing Scorch");

        ScorchBlocks.initialize();
        ScorchSounds.initialize();
        ScorchItems.initialize();
        ScorchCriteria.initialize();

        registerCustomStats();
    }

    private static void registerCustomStats() {
        Registry.register(BuiltInRegistries.CUSTOM_STAT, "curse_exposure", CURSE_EXPOSURE);
        Stats.CUSTOM.get(CURSE_EXPOSURE, StatFormatter.DEFAULT);
        CURSE_EXPOSURE_STAT = Stats.CUSTOM.get(CURSE_EXPOSURE);

        Registry.register(BuiltInRegistries.CUSTOM_STAT, "curse_active", CURSE_ACTIVE);
        Stats.CUSTOM.get(CURSE_ACTIVE, StatFormatter.DEFAULT);
        CURSE_ACTIVE_STAT = Stats.CUSTOM.get(CURSE_ACTIVE);
    }
}
