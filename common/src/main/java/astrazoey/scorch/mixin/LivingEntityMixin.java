package astrazoey.scorch.mixin;

import astrazoey.scorch.events.OnKilledByCallback;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// i don't actually remember what the point of this is
@Mixin(LivingEntity.class)
public class LivingEntityMixin {

    @Inject(method = "createWitherRose", at = @At(value = "RETURN"))
    public void finishUsingEvent(LivingEntity adversary, CallbackInfo ci) {
        if (!(adversary instanceof Player)) {
            return;
        }

        OnKilledByCallback.invoke((Player) adversary, (LivingEntity) (Object) this);
    }
}
