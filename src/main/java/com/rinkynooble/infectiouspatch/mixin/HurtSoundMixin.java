package com.rinkynooble.infectiouspatch.mixin;

import com.rinkynooble.infectiouspatch.HurtSounds;
import net.mcreator.infectious.entity.AncientZombieBossEntity;
import net.mcreator.infectious.entity.BarrelZombieEntity;
import net.mcreator.infectious.entity.BeehiveZombieEntity;
import net.mcreator.infectious.entity.BucketZombieEntity;
import net.mcreator.infectious.entity.DoomZombieEntity;
import net.mcreator.infectious.entity.DoorZombieEntity;
import net.mcreator.infectious.entity.GiantZombieEntity;
import net.mcreator.infectious.entity.GoldenZombieEntity;
import net.mcreator.infectious.entity.IronDoorZombieEntity;
import net.mcreator.infectious.entity.MechaZombieEntity;
import net.mcreator.infectious.entity.MuddyZombieEntity;
import net.mcreator.infectious.entity.PumpkinZombieEntity;
import net.mcreator.infectious.entity.PylonZombieEntity;
import net.mcreator.infectious.entity.WitheredZombieEntity;
import net.mcreator.infectious.entity.ZombieHorsemanEntity;
import net.mcreator.infectious.entity.ZombieMinerEntity;
import net.mcreator.infectious.entity.ZombieOnSteltsEntity;
import net.mcreator.infectious.entity.ZombieWarriorEntity;
import net.mcreator.infectious.entity.ZombifiedRexEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Plays these mobs' hurt sound only when the hit counts.
 *
 * <p>Their {@code hurt} plays it first and then asks the game whether the hit counts, so it also sounded for
 * hits the game refuses: during the half second after a hit, damage the mob is immune to, a dying mob.
 * Something that hits every tick, such as barbed wire or fire, repeated it every tick.
 *
 * <p>Only on the server. A client's {@code hurt} never counts a hit itself; it runs once for each counted hit
 * the server reports (and for the player's own clicks), so its sound stays as it is.
 */
@Mixin(value = {
        AncientZombieBossEntity.class,
        BarrelZombieEntity.class,
        BeehiveZombieEntity.class,
        BucketZombieEntity.class,
        DoomZombieEntity.class,
        DoorZombieEntity.class,
        GiantZombieEntity.class,
        GoldenZombieEntity.class,
        IronDoorZombieEntity.class,
        MechaZombieEntity.class,
        MuddyZombieEntity.class,
        PumpkinZombieEntity.class,
        PylonZombieEntity.class,
        WitheredZombieEntity.class,
        ZombieHorsemanEntity.class,
        ZombieMinerEntity.class,
        ZombieOnSteltsEntity.class,
        ZombieWarriorEntity.class,
        ZombifiedRexEntity.class,
}, remap = false)
public abstract class HurtSoundMixin {

    @Redirect(
            method = {"hurt", "m_6469_"},
            at = @At(value = "INVOKE", target = "execute(Lnet/minecraft/world/level/LevelAccessor;DDD)V"))
    private void infectiouspatch$holdHurtSound(LevelAccessor world, double x, double y, double z) {
        if (world.isClientSide()) {
            HurtSounds.play((Entity) (Object) this, world, x, y, z);
        }
    }

    @Inject(method = {"hurt", "m_6469_"}, at = @At("RETURN"))
    private void infectiouspatch$hurtSoundIfCounted(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) {
            Entity mob = (Entity) (Object) this;
            HurtSounds.play(mob, mob.level(), mob.getX(), mob.getY(), mob.getZ());
        }
    }
}
