package astrazoey.scorch.events;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public interface FinishUsingCallback {
    List<FinishUsingCallback> LISTENERS = new ArrayList<>();

    static void register(FinishUsingCallback callback) {
        LISTENERS.add(callback);
    }

    static void invoke(Player player, ItemStack itemStack) {
        for (FinishUsingCallback callback : LISTENERS) {
            callback.finishUsing(player, itemStack);
        }
    }

    void finishUsing(Player player, ItemStack itemStack);
}
