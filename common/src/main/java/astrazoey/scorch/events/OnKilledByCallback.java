package astrazoey.scorch.events;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

public interface OnKilledByCallback {
    List<OnKilledByCallback> LISTENERS = new ArrayList<>();

    static void register(OnKilledByCallback callback) {
        LISTENERS.add(callback);
    }

    static void invoke(Player player, LivingEntity killedEntity) {
        for (OnKilledByCallback callback : LISTENERS) {
            callback.onKilledBy(player, killedEntity);
        }
    }

    void onKilledBy(Player player, LivingEntity killedEntity);
}
