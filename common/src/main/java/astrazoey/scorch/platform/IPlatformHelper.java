package astrazoey.scorch.platform;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

import java.nio.file.Path;

public interface IPlatformHelper {

    Path getConfigDirectory();

    void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);

    void killWithCurse(ServerPlayer player, net.minecraft.world.damagesource.DamageSource source);
}
