package com.rinkynooble.infectiouspatch;

import java.util.HashMap;
import java.util.Map;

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
import net.mcreator.infectious.procedures.AncientZombieBossEntityIsHurtProcedure;
import net.mcreator.infectious.procedures.BucketZombieEntityIsHurtProcedure;
import net.mcreator.infectious.procedures.DoorZombieEntityIsHurtProcedure;
import net.mcreator.infectious.procedures.GiantZombieEntityIsHurtProcedure;
import net.mcreator.infectious.procedures.GoldenZombieEntityIsHurtProcedure;
import net.mcreator.infectious.procedures.IronDoorZombieEntityIsHurtProcedure;
import net.mcreator.infectious.procedures.MuddyZombieEntityIsHurtProcedure;
import net.mcreator.infectious.procedures.PumpkinZombieEntityIsHurtProcedure;
import net.mcreator.infectious.procedures.PylonZombieEntityIsHurtProcedure;
import net.mcreator.infectious.procedures.WitheredZombieEntityIsHurtProcedure;
import net.mcreator.infectious.procedures.ZombieHorsemanEntityIsHurtProcedure;
import net.mcreator.infectious.procedures.ZombieWarriorEntityIsHurtProcedure;
import net.mcreator.infectious.procedures.ZombifiedRexEntityIsHurtProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;

/**
 * The hurt sound procedure of each mob in {@link com.rinkynooble.infectiouspatch.mixin.HurtSoundMixin}.
 *
 * <p>These 13 procedures only play a sound. Infectious has four more hurt procedures (Enchanted, Glitched,
 * Lootdrop, Nuke) that do real work and depend on running before the hit, or on refused hits: an axe breaks
 * a Lootdrop only through its procedure, because the Lootdrop refuses the player's own hit. Those four stay
 * as they are, and are silent for a hit without an attacker, such as barbed wire.
 */
public final class HurtSounds {

    private interface Procedure {
        void execute(LevelAccessor world, double x, double y, double z);
    }

    private static final Map<Class<?>, Procedure> PROCEDURES = new HashMap<>();

    static {
        add(AncientZombieBossEntity.class, AncientZombieBossEntityIsHurtProcedure::execute);
        add(BarrelZombieEntity.class, PumpkinZombieEntityIsHurtProcedure::execute);
        add(BeehiveZombieEntity.class, PumpkinZombieEntityIsHurtProcedure::execute);
        add(BucketZombieEntity.class, BucketZombieEntityIsHurtProcedure::execute);
        add(DoomZombieEntity.class, ZombieWarriorEntityIsHurtProcedure::execute);
        add(DoorZombieEntity.class, DoorZombieEntityIsHurtProcedure::execute);
        add(GiantZombieEntity.class, GiantZombieEntityIsHurtProcedure::execute);
        add(GoldenZombieEntity.class, GoldenZombieEntityIsHurtProcedure::execute);
        add(IronDoorZombieEntity.class, IronDoorZombieEntityIsHurtProcedure::execute);
        add(MechaZombieEntity.class, ZombieWarriorEntityIsHurtProcedure::execute);
        add(MuddyZombieEntity.class, MuddyZombieEntityIsHurtProcedure::execute);
        add(PumpkinZombieEntity.class, PumpkinZombieEntityIsHurtProcedure::execute);
        add(PylonZombieEntity.class, PylonZombieEntityIsHurtProcedure::execute);
        add(WitheredZombieEntity.class, WitheredZombieEntityIsHurtProcedure::execute);
        add(ZombieHorsemanEntity.class, ZombieHorsemanEntityIsHurtProcedure::execute);
        add(ZombieMinerEntity.class, BucketZombieEntityIsHurtProcedure::execute);
        add(ZombieOnSteltsEntity.class, PumpkinZombieEntityIsHurtProcedure::execute);
        add(ZombieWarriorEntity.class, ZombieWarriorEntityIsHurtProcedure::execute);
        add(ZombifiedRexEntity.class, ZombifiedRexEntityIsHurtProcedure::execute);
    }

    private HurtSounds() {
    }

    // Not Map.of: its type inference would need GeckoLib, which these mobs use, to compile.
    private static void add(Class<?> mob, Procedure procedure) {
        PROCEDURES.put(mob, procedure);
    }

    public static void play(Entity mob, LevelAccessor world, double x, double y, double z) {
        // Up the superclasses, in case another mod extends one of these mobs.
        for (Class<?> type = mob.getClass(); type != null; type = type.getSuperclass()) {
            Procedure procedure = PROCEDURES.get(type);
            if (procedure != null) {
                procedure.execute(world, x, y, z);
                return;
            }
        }
    }
}
