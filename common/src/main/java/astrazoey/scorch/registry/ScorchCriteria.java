package astrazoey.scorch.registry;

import astrazoey.scorch.Constants;
import astrazoey.scorch.criterion.*;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public class ScorchCriteria {
    public static final ShootBlockCriterion SHOOT_BLOCK = register("shoot_block", new ShootBlockCriterion());
    public static final WitherFireballCriterion WITHER_FIREBALL = register("wither_fireball", new WitherFireballCriterion());
    public static final CureCurseCriterion CURE_CURSE = register("cure_curse", new CureCurseCriterion());
    public static final UseReturningTotemCriterion USE_RETURNING_TOTEM = register("use_returning_totem", new UseReturningTotemCriterion());
    public static final StyleStriderCriterion STYLE_STRIDER = register("style_strider", new StyleStriderCriterion());
    public static final ShearStriderCriterion SHEAR_STRIDER = register("shear_strider", new ShearStriderCriterion());

    private static <T extends net.minecraft.advancements.triggers.CriterionTrigger<?>> T register(String name, T trigger) {
        return Registry.register(BuiltInRegistries.TRIGGER_TYPES, Identifier.fromNamespaceAndPath(Constants.MOD_ID, name), trigger);
    }

    public static void initialize() {
        // Static init happens when this class is first referenced.
    }
}
