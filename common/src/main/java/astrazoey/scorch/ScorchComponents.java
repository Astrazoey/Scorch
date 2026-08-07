package astrazoey.scorch;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public class ScorchComponents {

    public static final DataComponentType<Boolean> STRIDER_HAIR_STATE = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "strider_hair_state"),
            DataComponentType.<Boolean>builder().persistent(Codec.BOOL).build()
    );

    public static final DataComponentType<Integer> STRIDER_HAIR_GROWTH = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "strider_hair_growth"),
            DataComponentType.<Integer>builder().persistent(Codec.INT).build()
    );

    public static final DataComponentType<Integer> STRIDER_HAIR_STYLE = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "strider_hair_style"),
            DataComponentType.<Integer>builder().persistent(Codec.INT).build()
    );

    protected static void initialize() {
        Constants.LOG.info("Registering {} components", Constants.MOD_ID);
    }
}
