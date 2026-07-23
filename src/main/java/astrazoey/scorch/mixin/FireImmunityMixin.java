package astrazoey.scorch.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemEntity.class)
public abstract class FireImmunityMixin extends Entity {
    public FireImmunityMixin(EntityType<?> type, Level world) {
        super(type, world);
    }

    @Inject(method = "fireImmune", at = @At("HEAD"), cancellable = true)
    private void makeWitherSkullFireproof(CallbackInfoReturnable<Boolean> cir) {
        ItemEntity self = (ItemEntity) (Object) this;
        ItemStack stack = self.getItem();

        // Preserve vanilla logic but add extra fire immunity for wither skulls
        if (stack.is(Items.WITHER_SKELETON_SKULL) ||
                stack.is(Items.NETHER_STAR)) {
            cir.setReturnValue(true);
        }
    }
}
