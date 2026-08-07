package astrazoey.scorch.mixin.client;

import net.minecraft.client.renderer.fog.environment.AtmosphericFogEnvironment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(AtmosphericFogEnvironment.class)
public abstract class NetherFogMixin {

    @ModifyConstant(method = "setupFog", constant = @Constant(floatValue = 192.0F))
    public float changeThickFog(float constant) {
        return 3000f;
    }

    @ModifyConstant(method = "setupFog", constant = @Constant(floatValue = 0.5F))
    public float changeThickFog2(float constant) {
        return 2.0f;
    }

}
