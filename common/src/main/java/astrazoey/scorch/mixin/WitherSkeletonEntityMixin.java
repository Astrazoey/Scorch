package astrazoey.scorch.mixin;

import astrazoey.scorch.registry.ScorchCriteria;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(WitherSkeleton.class)
public abstract class WitherSkeletonEntityMixin extends AbstractSkeleton {


    protected WitherSkeletonEntityMixin(EntityType<? extends AbstractSkeleton> entityType, Level world) {
        super(entityType, world);
    }

    @Override
    public void die(DamageSource source) {

        if (source.getDirectEntity() instanceof LargeFireball) {
            Item skull = Items.WITHER_SKELETON_SKULL;
            spawnAtLocation((ServerLevel) this.level(), skull);

            //Grant advancement
            if(source.getEntity() instanceof Player) {
                //Direct hit from a player
                ScorchCriteria.WITHER_FIREBALL.trigger((ServerPlayer) source.getEntity());
            } else {
                //not a direct hit from a player, award advancement to the nearest player
                Player nearestPlayer = this.level().getNearestPlayer(this, -1);
                ScorchCriteria.WITHER_FIREBALL.trigger((ServerPlayer) nearestPlayer);
            }
        }

        super.die(source);

    }


}