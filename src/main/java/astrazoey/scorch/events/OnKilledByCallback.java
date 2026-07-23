package astrazoey.scorch.events;


import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public interface OnKilledByCallback {
    Event<OnKilledByCallback> EVENT = EventFactory.createArrayBacked(OnKilledByCallback.class,
            (listeners) -> (player, killedEntity) -> {
                for (OnKilledByCallback listener : listeners) {
                    InteractionResult result = listener.onKilledBy(player, killedEntity);

                    if (result != InteractionResult.PASS) {
                        return result;
                    }
                }

                return InteractionResult.PASS;
            });

    InteractionResult onKilledBy(Player player, LivingEntity killedEntity);
}
