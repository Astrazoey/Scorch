package astrazoey.scorch.mixin;

import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Strider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Strider.class)
public class StriderTemptRangeMixin {

    @Inject(method = "createAttributes", at = @At("RETURN"), cancellable = true)
    private static void scorch$doubleTemptRange(CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
        AttributeSupplier.Builder builder = cir.getReturnValue();
        if (builder != null) {
            // Strider default follow range is 10
            builder.add(Attributes.TEMPT_RANGE, 32.0);
        }
    }
}
