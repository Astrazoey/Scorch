package astrazoey.scorch.events;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

public interface BlockPlaceCallback {
    List<BlockPlaceCallback> LISTENERS = new ArrayList<>();

    static void register(BlockPlaceCallback callback) {
        LISTENERS.add(callback);
    }

    static void invoke(Player player, BlockPos pos) {
        for (BlockPlaceCallback callback : LISTENERS) {
            callback.onBlockPlaced(player, pos);
        }
    }

    void onBlockPlaced(Player player, BlockPos pos);
}
