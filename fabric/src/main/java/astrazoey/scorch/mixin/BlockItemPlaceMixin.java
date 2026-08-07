package astrazoey.scorch.mixin;

import astrazoey.scorch.events.BlockPlaceCallback;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public class BlockItemPlaceMixin {

    @Inject(method = "useOn", at = @At("HEAD"))
    private void scorch$onBlockItemUseOn(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (context.getPlayer() == null || context.getPlayer().isCreative()) {
            return;
        }
        BlockPlaceContext placeContext = new BlockPlaceContext(context);
        BlockPlaceCallback.invoke(context.getPlayer(), placeContext.getClickedPos().relative(placeContext.getClickedFace()));
    }
}
