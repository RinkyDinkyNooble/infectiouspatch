package com.rinkynooble.infectiouspatch.verify;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import net.mcreator.infectious.init.InfectiousModBlocks;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.PlayLevelSoundEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Dev-only hurt sound checks (see {@link SpawnCheck}); compared by research/server/compare_hurt.py.
 *
 * <p>{@code hurt} gives every Infectious mob the same list of hits and writes, for each hit, whether it
 * counted, the health lost and every sound the server played. {@code wire} stands the mobs with a hurt
 * procedure on real barbed wire for 100 ticks. {@code cost} times a refused barbed wire contact.
 */
final class HurtCheck {

    /** The 19 mobs the patch changes, the 4 whose hurt procedure it leaves alone, and a plain zombie. */
    private static final String[] WIRE_MOBS = {
            "ancient_zombie_boss", "barrel_zombie", "beehive_zombie", "bucket_zombie", "doom_zombie", "door_zombie",
            "giant_zombie", "golden_zombie", "iron_door_zombie", "mecha_zombie", "muddy_zombie", "pumpkin_zombie",
            "pylon_zombie", "withered_zombie", "zombie_horseman", "zombie_miner", "zombie_on_stelts",
            "zombie_warrior", "zombified_rex",
            "enchanted_zombie", "glitched_zombie", "lootdrop", "nuke", "zombie",
    };
    private static final BlockPos STAGE = new BlockPos(8, 150, 200);
    private static final int WIRE_TICKS = 100;

    private static List<String> heard;
    private static WireRun wireRun;

    private HurtCheck() {
    }

    static void register() {
        MinecraftForge.EVENT_BUS.addListener(HurtCheck::onSound);
        MinecraftForge.EVENT_BUS.addListener(HurtCheck::onAttack);
        MinecraftForge.EVENT_BUS.addListener(HurtCheck::onTick);
    }

    // ---- hurt: the same hits for every mob ----

    static int hurt(CommandContext<CommandSourceStack> ctx) {
        try {
            ServerLevel level = ctx.getSource().getServer().overworld();
            level.setChunkForced(STAGE.getX() >> 4, STAGE.getZ() >> 4, true);
            List<String> lines = new ArrayList<>();
            int mobs = 0;
            for (ResourceLocation id : ForgeRegistries.ENTITY_TYPES.getKeys().stream().sorted().toList()) {
                if (id.getNamespace().equals("infectious")
                        && ForgeRegistries.ENTITY_TYPES.getValue(id).create(level) instanceof Mob mob) {
                    mobs++;
                    hits(level, id.getPath(), mob, lines);
                    SpawnCheck.clearCell(level, STAGE, mob);
                }
            }
            Files.write(Path.of("infectiouspatch-verify-hurt.txt"), lines, StandardCharsets.UTF_8);
            SpawnCheck.say(ctx, "HURT DONE " + mobs + " mobs, " + lines.size() + " hits");
            return Command.SINGLE_SUCCESS;
        } catch (Throwable t) {
            SpawnCheck.say(ctx, "FAIL: " + t);
            t.printStackTrace();
            return 0;
        }
    }

    private static void hits(ServerLevel level, String id, Mob mob, List<String> lines) {
        prepare(mob, STAGE);
        level.addFreshEntity(mob);
        DamageSources sources = level.damageSources();
        FakePlayer player = FakePlayerFactory.getMinecraft(level);
        player.setPos(mob.getX() + 2, mob.getY(), mob.getZ());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_AXE));
        BlockState wire = InfectiousModBlocks.BARBED_WIRE.get().defaultBlockState();

        hit(lines, id, "fresh", mob, true, () -> mob.hurt(sources.generic(), 5));
        for (int i = 1; i <= 3; i++) {
            hit(lines, id, "again" + i, mob, false, () -> mob.hurt(sources.generic(), 5));
        }
        hit(lines, id, "stronger", mob, false, () -> mob.hurt(sources.generic(), 8));
        hit(lines, id, "zero", mob, true, () -> mob.hurt(sources.generic(), 0));
        hit(lines, id, "drown", mob, true, () -> mob.hurt(sources.drown(), 5));
        hit(lines, id, "fire", mob, true, () -> mob.hurt(sources.inFire(), 5));
        hit(lines, id, "cactus", mob, true, () -> mob.hurt(sources.cactus(), 5));
        hit(lines, id, "wither", mob, true, () -> mob.hurt(sources.wither(), 5));
        hit(lines, id, "wire", mob, true, () -> contact(level, wire, mob));
        for (int i = 1; i <= 3; i++) {
            hit(lines, id, "wireagain" + i, mob, false, () -> contact(level, wire, mob));
        }
        hit(lines, id, "player", mob, true, () -> mob.hurt(sources.playerAttack(player), 5));
        hit(lines, id, "playeragain", mob, false, () -> mob.hurt(sources.playerAttack(player), 5));
        hit(lines, id, "kill", mob, true, () -> mob.hurt(sources.generic(), 100000));
        hit(lines, id, "dead", mob, true, () -> mob.hurt(sources.generic(), 5));
    }

    private interface Hit {
        boolean run();
    }

    /** The block's own code; whether the hit counted shows in the health. */
    private static boolean contact(ServerLevel level, BlockState wire, Mob mob) {
        float before = mob.getHealth();
        wire.entityInside(level, mob.blockPosition(), mob);
        return mob.getHealth() < before;
    }

    private static void hit(List<String> lines, String id, String step, Mob mob, boolean cooldownOver, Hit hit) {
        if (cooldownOver) {
            mob.invulnerableTime = 0;
        }
        float before = mob.getHealth();
        heard = new ArrayList<>();
        boolean counted = hit.run();
        List<String> sounds = heard;
        heard = null;
        sounds.sort(null);
        lines.add(id + " " + step + " counted=" + (counted ? "yes" : "no")
                + " lost=" + String.format(Locale.ROOT, "%.3f", before - mob.getHealth())
                + " sounds=" + (sounds.isEmpty() ? "-" : String.join("|", sounds)));
    }

    // ---- wire: standing on real barbed wire ----

    private static final class WireRun {
        final CommandContext<CommandSourceStack> ctx;
        final List<Standing> mobs = new ArrayList<>();
        int ticks;

        WireRun(CommandContext<CommandSourceStack> ctx) {
            this.ctx = ctx;
        }
    }

    private static final class Standing {
        final String id;
        final Mob mob;
        final BlockPos spot;
        final Map<String, Integer> sounds = new TreeMap<>();
        final List<Integer> hitTicks = new ArrayList<>();
        int attempts;
        float lastHealth;
        float lost;

        Standing(String id, Mob mob, BlockPos spot) {
            this.id = id;
            this.mob = mob;
            this.spot = spot;
        }
    }

    static int wire(CommandContext<CommandSourceStack> ctx) {
        ServerLevel level = ctx.getSource().getServer().overworld();
        WireRun run = new WireRun(ctx);
        for (int i = 0; i < WIRE_MOBS.length; i++) {
            BlockPos spot = new BlockPos(32 * i + 8, 100, 408);
            level.setChunkForced(spot.getX() >> 4, spot.getZ() >> 4, true);
            for (BlockPos pos : BlockPos.betweenClosed(spot.offset(-3, -1, -3), spot.offset(3, -1, 3))) {
                level.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
                level.setBlockAndUpdate(pos.above(), InfectiousModBlocks.BARBED_WIRE.get().defaultBlockState());
            }
            Mob mob = (Mob) ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("infectious", WIRE_MOBS[i])).create(level);
            prepare(mob, spot);
            // No targets: a Zombie Warrior gets a second of resistance each time it picks one, at random.
            mob.goalSelector.removeAllGoals(goal -> true);
            mob.targetSelector.removeAllGoals(goal -> true);
            level.addFreshEntity(mob);
            Standing standing = new Standing(WIRE_MOBS[i], mob, spot);
            standing.lastHealth = mob.getHealth();
            run.mobs.add(standing);
        }
        wireRun = run;
        SpawnCheck.say(ctx, "WIRE started: " + run.mobs.size() + " mobs for " + WIRE_TICKS + " ticks");
        return Command.SINGLE_SUCCESS;
    }

    private static void onTick(TickEvent.ServerTickEvent event) {
        WireRun run = wireRun;
        if (run == null || event.phase != TickEvent.Phase.END) {
            return;
        }
        run.ticks++;
        for (Standing standing : run.mobs) {
            float health = standing.mob.getHealth();
            if (health < standing.lastHealth) {
                standing.lost += standing.lastHealth - health;
                standing.hitTicks.add(run.ticks);
            }
            standing.lastHealth = health;
        }
        if (run.ticks < WIRE_TICKS) {
            return;
        }
        wireRun = null;
        List<String> lines = new ArrayList<>();
        for (Standing standing : run.mobs) {
            lines.add(standing.id + " attempts=" + standing.attempts + " hits=" + standing.hitTicks.size()
                    + " lost=" + String.format(Locale.ROOT, "%.3f", standing.lost)
                    + " ticks=" + standing.hitTicks.toString().replace(" ", "")
                    + " sounds=" + (standing.sounds.isEmpty() ? "-" : standing.sounds.toString().replace(" ", "")));
            standing.mob.discard();
        }
        try {
            Files.write(Path.of("infectiouspatch-verify-wire.txt"), lines, StandardCharsets.UTF_8);
            SpawnCheck.say(run.ctx, "WIRE DONE " + lines.size() + " mobs");
        } catch (Exception e) {
            SpawnCheck.say(run.ctx, "FAIL: " + e);
        }
    }

    // ---- cost: a refused contact ----

    static int cost(CommandContext<CommandSourceStack> ctx) {
        ServerLevel level = ctx.getSource().getServer().overworld();
        level.setChunkForced(STAGE.getX() >> 4, STAGE.getZ() >> 4, true);
        BlockState wire = InfectiousModBlocks.BARBED_WIRE.get().defaultBlockState();
        List<String> lines = new ArrayList<>();
        for (String id : new String[] {"zombie", "giant_zombie", "zombie", "giant_zombie"}) {
            Mob mob = (Mob) ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("infectious", id)).create(level);
            prepare(mob, STAGE);
            level.addFreshEntity(mob);
            wire.entityInside(level, STAGE, mob);
            float health = mob.getHealth();
            int calls = 100_000;
            long[] rounds = new long[9];
            for (int round = 0; round < rounds.length; round++) {
                long start = System.nanoTime();
                for (int i = 0; i < calls; i++) {
                    wire.entityInside(level, STAGE, mob);
                }
                rounds[round] = System.nanoTime() - start;
            }
            Arrays.sort(rounds);
            String line = "COST " + id + ": " + rounds[rounds.length / 2] / calls + " ns per refused contact"
                    + (mob.getHealth() == health ? "" : " (INVALID: some counted)");
            lines.add(line);
            SpawnCheck.say(ctx, line);
            mob.discard();
        }
        try {
            Files.write(Path.of("infectiouspatch-verify-cost.txt"), lines, StandardCharsets.UTF_8);
        } catch (Exception e) {
            SpawnCheck.say(ctx, "FAIL: " + e);
        }
        return Command.SINGLE_SUCCESS;
    }

    // ---- shared ----

    /** 1000 health so nothing dies early, no walking, no despawning. */
    private static void prepare(Mob mob, BlockPos spot) {
        mob.moveTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 0, 0);
        mob.setPersistenceRequired();
        setBase(mob, Attributes.MAX_HEALTH, 1000);
        setBase(mob, Attributes.MOVEMENT_SPEED, 0);
        setBase(mob, Attributes.KNOCKBACK_RESISTANCE, 1);
        mob.setHealth(1000);
    }

    private static void setBase(LivingEntity mob, Attribute attribute, double value) {
        if (mob.getAttribute(attribute) != null) {
            mob.getAttribute(attribute).setBaseValue(value);
        }
    }

    private static void onSound(PlayLevelSoundEvent.AtPosition event) {
        if (event.getLevel().isClientSide() || event.getSound() == null) {
            return;
        }
        String name = event.getSound().value().getLocation().toString();
        if (heard != null) {
            Vec3 at = event.getPosition();
            // Vanilla's own sounds have a random pitch.
            heard.add(name + "," + event.getSource().getName() + ",vol" + event.getOriginalVolume()
                    + (event.getOriginalPitch() == 1 ? ",pitch1" : ",pitchrandom")
                    + String.format(Locale.ROOT, ",at%.2f/%.2f/%.2f", at.x, at.y, at.z));
        }
        if (wireRun != null) {
            for (Standing standing : wireRun.mobs) {
                if (event.getPosition().distanceToSqr(Vec3.atCenterOf(standing.spot)) < 12 * 12) {
                    standing.sounds.merge(name, 1, Integer::sum);
                }
            }
        }
    }

    private static void onAttack(LivingAttackEvent event) {
        if (wireRun != null) {
            for (Standing standing : wireRun.mobs) {
                if (event.getEntity() == standing.mob) {
                    standing.attempts++;
                }
            }
        }
    }
}
