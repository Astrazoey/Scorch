package astrazoey.scorch.mixin;

import astrazoey.scorch.platform.Services;
import astrazoey.scorch.network.StriderDataS2CPayload;
import astrazoey.scorch.strider.ScorchStriders;
import astrazoey.scorch.strider.StriderAccess;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(Strider.class)
public abstract class StriderEntityMixin extends Animal implements StriderAccess {

    @Unique
    private boolean scorch$hasHair = true;
    @Unique
    private int scorch$hairStyle = 0;
    @Unique
    private int scorch$hairGrowthTicks = 0;
    @Unique
    private int scorch$syncCooldown = 0;

    public StriderEntityMixin(EntityType<? extends Animal> entityType, Level world) {
        super(entityType, world);
    }

    public void saveWithoutId(ValueOutput output) {
        super.saveWithoutId(output);
        output.putBoolean("scorch:hasHair", this.scorch$hasHair);
        output.putInt("scorch:hairStyle", this.scorch$hairStyle);
        output.putInt("scorch:hairGrowthTicks", this.scorch$hairGrowthTicks);
    }

    public void load(ValueInput input) {
        super.load(input);
        this.scorch$hasHair = input.getBooleanOr("scorch:hasHair", true);
        this.scorch$hairStyle = input.getIntOr("scorch:hairStyle", 0);
        this.scorch$hairGrowthTicks = input.getIntOr("scorch:hairGrowthTicks", 0);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void scorch$tick(CallbackInfo ci) {
        Strider self = (Strider) (Object) this;
        if (!self.level().isClientSide() && ScorchStriders.canInteract(self)) {
            if (!this.scorch$hasHair && !self.isSuffocating()) {
                this.scorch$hairGrowthTicks++;
                if (this.scorch$hairGrowthTicks >= ScorchStriders.TICKS_FOR_FULL_GROWTH) {
                    this.scorch$setHasHair(true);
                    this.scorch$setHairStyle(0);
                    this.scorch$setHairGrowthTicks(0);
                }
            }

            if (this.scorch$syncCooldown-- <= 0) {
                this.scorch$syncCooldown = 100;
                this.scorch$syncToNearbyPlayers();
            }
        }
    }

    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void scorch$mobInteract(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        Strider self = (Strider) (Object) this;
        ItemStack stack = player.getItemInHand(hand);

        if (stack.getItem() == Items.SHEARS) {
            if (ScorchStriders.tryShear(self, player, hand, stack)) {
                cir.setReturnValue(InteractionResult.SUCCESS);
            }
        } else if (stack.getItem() == Items.MAGMA_CREAM) {
            if (ScorchStriders.tryApplyMagmaCream(self, player, stack)) {
                cir.setReturnValue(InteractionResult.SUCCESS);
            }
        } else if (stack.getItem() == Items.WARPED_ROOTS) {
            if (ScorchStriders.tryFeedWarpedRoots(self, player, stack)) {
                cir.setReturnValue(InteractionResult.SUCCESS);
            }
        }
    }

    @Unique
    private void scorch$syncToNearbyPlayers() {
        Strider self = (Strider) (Object) this;
        Level level = self.level();
        if (level.isClientSide()) {
            return;
        }
        StriderDataS2CPayload payload = new StriderDataS2CPayload(self.getUUID(), this.scorch$hasHair, this.scorch$hairStyle);
        List<ServerPlayer> players = level.getEntitiesOfClass(ServerPlayer.class, self.getBoundingBox().inflate(64.0));
        for (ServerPlayer player : players) {
            Services.PLATFORM.sendToPlayer(player, payload);
        }
    }

    @Override
    public boolean scorch$hasHair() {
        return this.scorch$hasHair;
    }

    @Override
    public int scorch$getHairStyle() {
        return this.scorch$hairStyle;
    }

    @Override
    public int scorch$getHairGrowthTicks() {
        return this.scorch$hairGrowthTicks;
    }

    @Override
    public void scorch$setHasHair(boolean hasHair) {
        this.scorch$hasHair = hasHair;
        this.scorch$syncToNearbyPlayers();
    }

    @Override
    public void scorch$setHairStyle(int style) {
        this.scorch$hairStyle = style;
        this.scorch$syncToNearbyPlayers();
    }

    @Override
    public void scorch$setHairGrowthTicks(int ticks) {
        this.scorch$hairGrowthTicks = ticks;
        this.scorch$syncToNearbyPlayers();
    }

    @Override
    public void scorch$feedWarpedRoots() {
        int ticks = this.scorch$hairGrowthTicks + ScorchStriders.WARPED_ROOTS_GROWTH_BONUS;
        if (ticks >= ScorchStriders.TICKS_FOR_FULL_GROWTH) {
            this.scorch$setHasHair(true);
            this.scorch$setHairStyle(0);
            this.scorch$setHairGrowthTicks(0);
        } else {
            this.scorch$setHairGrowthTicks(ticks);
        }
    }

    @Override
    public void scorch$shear() {
        this.scorch$setHasHair(false);
        this.scorch$setHairGrowthTicks(0);
    }

    @Override
    public void scorch$cycleHairStyle() {
        int next = this.scorch$hairStyle + 1;
        if (next >= ScorchStriders.HAIR_STYLE_COUNT) {
            next = 0;
        }
        this.scorch$setHairStyle(next);
    }

    @Override
    public void scorch$tickHairGrowth() {
        // growth is handled in the tick inject
    }
}
