package astrazoey.scorch;

import astrazoey.scorch.datagen.ScorchRegistryDataGenerator;
import astrazoey.scorch.world.ScorchConfiguredFeatures;
import astrazoey.scorch.world.ScorchPlacedFeatures;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;

public class ScorchDataGenerator implements DataGeneratorEntrypoint {
    @Override
    public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
        FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();
        pack.addProvider(ScorchRegistryDataGenerator::new);
        System.out.println("Scorch Data Generator Initialized!");
    }

    @Override
    public void buildRegistry(RegistrySetBuilder registryBuilder) {
        registryBuilder.add(Registries.CONFIGURED_FEATURE, ScorchConfiguredFeatures::bootstrap);
        registryBuilder.add(Registries.PLACED_FEATURE, ScorchPlacedFeatures::bootstrap);
    }
}
