package astrazoey.scorch;

import net.minecraft.world.level.material.FogType;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Nullable;

public class CurseFogModifier extends FogEnvironment {

    @Override
    public int getBaseColor(ClientLevel world, Camera camera, int viewDistance, float skyDarkness) {
        return 0x95fdfb;
    }

    @Override
    public void setupFog(FogData data, Camera camera, ClientLevel world, float viewDistance, DeltaTracker tickCounter) {
        Entity cameraEntity = camera.entity();
        if (cameraEntity.isSpectator()) {
            data.environmentalStart = -8.0F;
            data.environmentalEnd = viewDistance * 0.5F;
        } else {
            data.environmentalStart = (float) -ClientCache.getCurseActive() / 40;
            data.environmentalEnd = viewDistance / ((float) ClientCache.getCurseActive() / 20);
        }

        data.skyEnd = data.environmentalEnd;
        data.cloudEnd = data.environmentalEnd;

    }

    @Override
    public boolean isApplicable(@Nullable FogType submersionType, Entity cameraEntity) {
        return ClientCache.getCurseActive() > 0;
    }
}
