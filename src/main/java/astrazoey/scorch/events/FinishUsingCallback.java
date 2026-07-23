package astrazoey.scorch.events;


import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public interface FinishUsingCallback {
    Event<FinishUsingCallback> EVENT = EventFactory.createArrayBacked(FinishUsingCallback.class,
            (listeners) -> (player, itemStack) -> {
                for (FinishUsingCallback listener : listeners) {
                    InteractionResult result = listener.finishUsing(player, itemStack);

                    if (result != InteractionResult.PASS) {
                        return result;
                    }
                }

                return InteractionResult.PASS;
            });

    InteractionResult finishUsing(Player player, ItemStack itemStack);
}
