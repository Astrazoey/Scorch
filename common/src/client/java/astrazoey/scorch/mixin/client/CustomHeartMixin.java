package astrazoey.scorch.mixin.client;

import astrazoey.scorch.ClientCache;
import astrazoey.scorch.Constants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public class CustomHeartMixin {
    private static final Identifier BROKEN_HEART = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "hud/heart/broken");

    @Unique
    private int scorch$heartStartX;
    @Unique
    private int scorch$heartBaseY;
    @Unique
    private int scorch$heartRowHeight;
    @Unique
    private int scorch$brokenHeartCount;

    @Inject(method = "extractHearts", at = @At("HEAD"))
    private void scorch$captureHeartLayout(
            GuiGraphicsExtractor graphics,
            Player player,
            int xLeft,
            int yLineBase,
            int heartRowHeight,
            int heartOffsetIndex,
            float maxHealth,
            int currentHealth,
            int oldHealth,
            int absorption,
            boolean blink,
            CallbackInfo ci
    ) {
        scorch$heartStartX = xLeft;
        scorch$heartBaseY = yLineBase;
        scorch$heartRowHeight = heartRowHeight;
        scorch$brokenHeartCount = ClientCache.getHealthPenalty();
    }

    @Inject(method = "extractHeart", at = @At("HEAD"), cancellable = true)
    private void scorch$hideVanillaHeart(
            GuiGraphicsExtractor graphics,
            @Coerce Object type,
            int x,
            int y,
            boolean hardcore,
            boolean blinking,
            boolean half,
            CallbackInfo ci
    ) {
        if (scorch$brokenHeartCount <= 0 || scorch$heartRowHeight <= 0) {
            return;
        }

        int column = (x - scorch$heartStartX) / 8;
        int row = (scorch$heartBaseY - y) / scorch$heartRowHeight;
        int heartIndex = row * 10 + column;
        if (column >= 0 && column < 10 && row >= 0 && heartIndex < scorch$brokenHeartCount) {
            ci.cancel();
        }
    }

    @Inject(method = "extractHearts", at = @At("TAIL"))
    private void scorch$extractBrokenHearts(
            GuiGraphicsExtractor graphics,
            Player player,
            int xLeft,
            int yLineBase,
            int heartRowHeight,
            int heartOffsetIndex,
            float maxHealth,
            int currentHealth,
            int oldHealth,
            int absorption,
            boolean blink,
            CallbackInfo ci
    ) {
        int penalty = ClientCache.getHealthPenalty();
        if (penalty <= 0) {
            return;
        }

        int x = scorch$heartStartX;
        int y = scorch$heartBaseY;
        for (int index = 0; index < penalty; index++) {
            int row = index / 10;
            int column = index % 10;
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, BROKEN_HEART, x + column * 8, y - row * scorch$heartRowHeight, 9, 9);
        }
    }
}
