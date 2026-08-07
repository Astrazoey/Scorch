package astrazoey.scorch.fabric;

import astrazoey.scorch.ClientCache;
import astrazoey.scorch.network.CurseActiveS2CPayload;
import astrazoey.scorch.network.CurseExposureS2CPayload;
import astrazoey.scorch.network.ReturningTotemS2CPayload;
import astrazoey.scorch.network.StriderDataS2CPayload;
import astrazoey.scorch.strider.StriderDataHandler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ScorchClientFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(CurseExposureS2CPayload.ID, (payload, context) -> {
            ClientLevel world = context.client().level;

            if (world == null) {
                return;
            }
            int healthPenalty = payload.curseExposure();
            ClientCache.setHealthPenalty(healthPenalty);
        });

        ClientPlayNetworking.registerGlobalReceiver(CurseActiveS2CPayload.ID, (payload, context) -> {
            ClientLevel world = context.client().level;

            if (world == null) {
                return;
            }
            int curseActive = payload.curseActive();
            ClientCache.setCurseActive(curseActive);
        });

        ClientPlayNetworking.registerGlobalReceiver(ReturningTotemS2CPayload.ID, (payload, context) -> {
            Minecraft client = Minecraft.getInstance();

            ItemStack totemStack = payload.stack();
            Player user = client.player;

            if (client.level != null) {
                for (int i = 0; i < 64; i++) {
                    double dx = user.getX() + (client.level.getRandom().nextDouble() - 0.5) * 2.0;
                    double dy = user.getY() + user.getBbHeight() * 0.5;
                    double dz = user.getZ() + (client.level.getRandom().nextDouble() - 0.5) * 2.0;
                    client.level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, dx, dy, dz, 0.0, 0.0, 0.0);
                }
            }
        });

        ClientPlayNetworking.registerGlobalReceiver(StriderDataS2CPayload.ID, (payload, context) -> StriderDataHandler.handle(payload));
    }
}
