package astrazoey.scorch.neoforge;

import astrazoey.scorch.ClientCache;
import astrazoey.scorch.network.CurseActiveS2CPayload;
import astrazoey.scorch.network.CurseExposureS2CPayload;
import astrazoey.scorch.network.ReturningTotemS2CPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class ScorchClientNeoForge {

    public static void handleCurseExposure(CurseExposureS2CPayload payload, IPayloadContext context) {
        ClientLevel world = Minecraft.getInstance().level;
        if (world == null) {
            return;
        }
        ClientCache.setHealthPenalty(payload.curseExposure());
    }

    public static void handleCurseActive(CurseActiveS2CPayload payload, IPayloadContext context) {
        ClientLevel world = Minecraft.getInstance().level;
        if (world == null) {
            return;
        }
        ClientCache.setCurseActive(payload.curseActive());
    }

    public static void handleReturningTotem(ReturningTotemS2CPayload payload, IPayloadContext context) {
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
    }
}
