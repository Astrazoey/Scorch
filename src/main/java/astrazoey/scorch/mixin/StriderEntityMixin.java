package astrazoey.scorch.mixin;

import astrazoey.scorch.registry.ScorchCriteria;
import astrazoey.scorch.registry.ScorchSounds;
import astrazoey.scorch.strider.StriderHairInterface;
import astrazoey.scorch.strider.StriderInteractInterface;
import net.minecraft.world.entity.*;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ItemBasedSteering;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Strider.class)
public abstract class StriderEntityMixin extends Animal implements Shearable, StriderHairInterface, StriderInteractInterface {

    @Shadow
    public abstract boolean isSuffocating();

    @Unique
    private static EntityDataAccessor<Boolean> HAIR_STATE;

    @Unique
    private static EntityDataAccessor<Integer> HAIR_STYLE;

    @Unique
    private static EntityDataAccessor<Integer> HAIR_GROWTH;



    public StriderEntityMixin(EntityType<? extends Animal> entityType, Level world, ItemBasedSteering saddledComponent) {
        super(entityType, world);


    }

    @Inject(method = "defineSynchedData", at = @At(value="TAIL"))
    public void initDataTracker(SynchedEntityData.Builder builder, CallbackInfo ci) {
        builder.define(HAIR_STATE, true);
        builder.define(HAIR_STYLE, 0);
        builder.define(HAIR_GROWTH, 0);
    }

    public void saveWithoutId(ValueOutput view) {
        view.putBoolean("hasHair", scorch$hasHair());
        view.putInt("hairStyle", scorch$getHairStyle());
        view.putInt("hairGrowth", scorch$getHairGrowth());
        super.saveWithoutId(view);
    }

    public void load(ValueInput view) {
        super.load(view);
        setHasHair(view.getBooleanOr("hasHair", true));
        setHairStyle(view.getIntOr("hairStyle", 0));
        setHairGrowth(view.getIntOr("hairGrowth", 0));
    }



    @Inject(method = "mobInteract", at = @At(value="HEAD"), cancellable = true)
    public void shearStrider(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if(entityData.get(HAIR_STATE) && player.getItemInHand(hand).getItem() == Items.SHEARS) {
            Level world = player.level();

            if(world instanceof ServerLevel) {
                ItemEntity stringDrop = new ItemEntity(world, this.getX(), this.getY(), this.getZ(), new ItemStack(Items.STRING));
                world.addFreshEntity(stringDrop);

                setHasHair(false);

                player.getItemInHand(hand).hurtAndBreak(1, player, hand);

                world.playSound(null, this.blockPosition(), ScorchSounds.SHEAR_STRIDER, SoundSource.PLAYERS, 1.0F, 1.0F);

                ScorchCriteria.SHEAR_STRIDER.trigger((ServerPlayer) player);
            }
            cir.setReturnValue(InteractionResult.SUCCESS);
        }
    }

    @Inject(method = "mobInteract", at = @At(value="HEAD"), cancellable = true)
    public void creamStrider(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if(entityData.get(HAIR_STATE) && player.getItemInHand(hand).getItem() == Items.MAGMA_CREAM) {
            Level world = player.level();

            if(world instanceof ServerLevel) {
                setHairStyle((entityData.get(HAIR_STYLE)) +1);
                if(entityData.get(HAIR_STYLE) > 4) {
                    setHairStyle(0);
                }

                player.getItemInHand(hand).shrink(1);

                world.playSound(null, this.blockPosition(), ScorchSounds.APPLY_MAGMA, SoundSource.PLAYERS, 1.0F, 1.0F);

                ScorchCriteria.STYLE_STRIDER.trigger((ServerPlayer) player);
            }
            cir.setReturnValue(InteractionResult.SUCCESS);
        }
    }

    @Inject(method = "mobInteract", at = @At(value="HEAD"), cancellable = true)
    public void feedStrider(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if(!entityData.get(HAIR_STATE) && player.getItemInHand(hand).getItem() == Items.WARPED_ROOTS) {
            Level world = player.level();

            if(world instanceof ServerLevel) {
                entityData.set(HAIR_GROWTH, entityData.get(HAIR_GROWTH)+1200);

                player.getItemInHand(hand).shrink(1);

                world.playSound(null, this.blockPosition(), SoundEvents.STRIDER_EAT, SoundSource.NEUTRAL, 1.0F, 1.0F);
            }
            cir.setReturnValue(InteractionResult.SUCCESS);
        }
    }

    @Inject(method = "tick", at = @At(value="TAIL"))
    public void growHair(CallbackInfo ci) {
        if(!entityData.get(HAIR_STATE) && !this.isSuffocating()) {
            entityData.set(HAIR_GROWTH, entityData.get(HAIR_GROWTH)+1);
            if(entityData.get(HAIR_GROWTH) >= 6000) {
                entityData.set(HAIR_GROWTH, 0);
                entityData.set(HAIR_STATE, true);
            }
        }
    }

    @Unique
    public void setHasHair(boolean hasHair) {
        this.entityData.set(HAIR_STATE, hasHair);
    }

    public boolean scorch$hasHair() {

        return this.entityData.get(HAIR_STATE);
    }

    @Unique
    public void setHairStyle(int hairStyle) {this.entityData.set(HAIR_STYLE, hairStyle);}

    @Unique
    public int scorch$getHairStyle() {return this.entityData.get(HAIR_STYLE);}

    @Unique
    public void setHairGrowth(int hairGrowth) {this.entityData.set(HAIR_GROWTH, hairGrowth);}

    @Unique
    public int scorch$getHairGrowth() {return this.entityData.get(HAIR_GROWTH);}


    static {
        HAIR_STATE = SynchedEntityData.defineId(StriderEntityMixin.class, EntityDataSerializers.BOOLEAN);
        HAIR_GROWTH = SynchedEntityData.defineId(StriderEntityMixin.class, EntityDataSerializers.INT);
        HAIR_STYLE = SynchedEntityData.defineId(StriderEntityMixin.class, EntityDataSerializers.INT);
    }

}