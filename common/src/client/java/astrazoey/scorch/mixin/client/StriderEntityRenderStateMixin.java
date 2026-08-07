package astrazoey.scorch.mixin.client;

import astrazoey.scorch.StriderRenderStateAccess;
import net.minecraft.client.renderer.entity.state.StriderRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(StriderRenderState.class)
public class StriderEntityRenderStateMixin implements StriderRenderStateAccess {
    @Unique
    public boolean sc$hasHair;
    @Unique
    public int sc$hairStyle;
    @Unique
    public boolean sc$baby;

    @Override
    public boolean sc$hasHair() {
        return sc$hasHair;
    }

    @Override
    public void sc$setHasHair(boolean value) {
        sc$hasHair = value;
    }

    @Override
    public int sc$getHairStyle() {
        return sc$hairStyle;
    }

    @Override
    public void sc$setHairStyle(int value) {
        sc$hairStyle = value;
    }

    @Override
    public boolean sc$isBaby() {
        return sc$baby;
    }

    @Override
    public void sc$setBaby(boolean baby) {
        sc$baby = baby;
    }
}
