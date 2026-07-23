package astrazoey.scorch.mixin;

import astrazoey.scorch.events.FinishUsingCallback;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public class ItemMixin {

    @Inject(method = "finishUsingItem", at = @At(value="HEAD"))
    public void finishUsingEvent(ItemStack stack, Level world, LivingEntity user, CallbackInfoReturnable<ItemStack> cir) {

        if(!(user instanceof Player)) {
            return;
        }

        InteractionResult result = FinishUsingCallback.EVENT.invoker().finishUsing((Player) user, stack);

    }

}
