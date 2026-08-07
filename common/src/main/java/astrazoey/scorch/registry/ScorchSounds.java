package astrazoey.scorch.registry;

import astrazoey.scorch.Constants;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public class ScorchSounds {

    public static final SoundEvent IGNISTONE_DROPS_LAVA = registerSound("ignistone_drops_lava");
    public static final SoundEvent PYRACK_IGNITES = registerSound("pyrack_ignites");
    public static final SoundEvent CURSE_FIRST_TIME = registerSound("curse_first_time");
    public static final SoundEvent CURSE = registerSound("curse");
    public static final SoundEvent CURSE_ON_BREAK = registerSound("curse_on_break");
    public static final SoundEvent SHEAR_STRIDER = registerSound("shear_strider");
    public static final SoundEvent APPLY_MAGMA = registerSound("apply_magma");
    public static final SoundEvent RETURN = registerSound("return");

    private static SoundEvent registerSound(String id) {
        Identifier identifier = Identifier.fromNamespaceAndPath(Constants.MOD_ID, id);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, identifier, SoundEvent.createVariableRangeEvent(identifier));
    }

    public static void initialize() {
        // Static init happens when this class is first referenced.
    }
}
