package astrazoey.scorch.strider;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public interface StriderInteractInterface {
    void interactWithStrider(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir);
    void useShears(Player player, ItemStack itemStack, InteractionHand hand);
    void sheared(SoundSource shearedSoundCategory);
    InteractionResult shearStrider(Player player, ItemStack itemStack, InteractionHand hand, SoundSource soundCategory);
    InteractionResult creamStrider(Player player, ItemStack itemStack, InteractionHand hand, SoundSource soundCategory);
    InteractionResult feedStrider(Player player, ItemStack itemStack, InteractionHand hand, SoundSource soundCategory);
}
