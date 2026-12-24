package com.animcombo;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ShieldItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.TridentItem;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.*;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import java.util.*;

public class AnimCombo implements ModInitializer {
    public static final Map<UUID, ComboState> combos = new HashMap<>();
    public static final Map<UUID, Long> stunned = new HashMap<>();
    public static final Map<UUID, Long> offhandDisabled = new HashMap<>();

    public static final class ComboState {
        public UUID attacker;
        public long lastHit;
        public int hits;
        public int weapon;
        public int zone;
        public float damageScale = 1.0f;
    }

    public static boolean isStunned(LivingEntity entity) {
        return stunned.getOrDefault(entity.getUuid(), 0L) > entity.getWorld().getTime();
    }

    public static float damageScale(LivingEntity victim, LivingEntity attacker) {
        ComboState state = combos.get(victim.getUuid());
        return state == null || !attacker.getUuid().equals(state.attacker) ? 1.0f : state.damageScale;
    }

    private static void message(PlayerEntity player, String value, SoundEvent sound) {
        player.sendMessage(Text.literal(value), true);
        player.getWorld().playSound(null, player.getBlockPos(), sound,
                SoundCategory.PLAYERS, 0.8f, 1.0f + player.getRandom().nextFloat() * 0.2f);
    }

    private static boolean hasShield(PlayerEntity player) {
        return player.getMainHandStack().getItem() instanceof ShieldItem
                || player.getOffHandStack().getItem() instanceof ShieldItem;
    }

    // A defender can break a combo with a shield even while a stun effect is active.
    public static boolean tryShieldEscape(PlayerEntity player) {
        ComboState state = combos.get(player.getUuid());
        long now = player.getWorld().getTime();
        if (state == null || state.hits < 2 || now - state.lastHit > 24 || !hasShield(player)) {
            return false;
        }

        combos.remove(player.getUuid());
        stunned.remove(player.getUuid());
        offhandDisabled.remove(player.getUuid());
        player.removeStatusEffect(StatusEffects.SLOWNESS);
        player.removeStatusEffect(StatusEffects.WEAKNESS);
        player.removeStatusEffect(StatusEffects.MINING_FATIGUE);

        // Small cost: the shield takes a little wear and the defender spends stamina.
        player.addExhaustion(2.0f);
        if (player.getMainHandStack().getItem() instanceof ShieldItem) {
            player.getMainHandStack().damage(2, player, p -> p.sendToolBreakStatus(Hand.MAIN_HAND));
        } else if (player.getOffHandStack().getItem() instanceof ShieldItem) {
            player.getOffHandStack().damage(2, player, p -> p.sendToolBreakStatus(Hand.OFF_HAND));
        }
        message(player, "COMBO BROKEN!", SoundEvents.ITEM_SHIELD_BLOCK);
        return true;
    }

    private static int weaponType(PlayerEntity player) {
        if (player.getMainHandStack().getItem() instanceof AxeItem) return 1;
        if (player.getMainHandStack().getItem() instanceof SwordItem) return 2;
        if (player.getMainHandStack().getItem() instanceof TridentItem) return 3;
        return 0;
    }

    private static int hitZone(LivingEntity victim, Vec3d hit) {
        double relative = (hit.y - victim.getY()) / Math.max(0.1, victim.getHeight());
        if (relative >= 0.76) return 1; // upper body / head area
        if (relative >= 0.42) return 2; // torso
        return 3;                       // legs
    }

    private static void applyComboReaction(LivingEntity victim, int zone, int hits, boolean varied, long now) {
        if (zone == 1 && hits >= 2) {
            stunned.put(victim.getUuid(), now + 10);
            victim.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 10, 6, false, false, false));
            victim.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 10, 1, false, false, false));
        } else if (zone == 2 && hits >= 2) {
            // Short torso stagger; amplifier 4 is reserved for this mod's animation.
            victim.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 9, 4, false, false, false));
        } else if (zone == 3 && hits >= 2) {
            victim.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 28, 1, false, false, false));
        }

        if (varied && zone == 2 && hits >= 3) {
            offhandDisabled.put(victim.getUuid(), now + 80);
            victim.stopUsingItem();
            victim.addStatusEffect(new StatusEffectInstance(StatusEffects.MINING_FATIGUE, 80, 3, false, false, false));
        }
    }

    private static void axeImpact(PlayerEntity player, LivingEntity directTarget) {
        if (!(player.getWorld() instanceof ServerWorld world)
                || !(player.getMainHandStack().getItem() instanceof AxeItem)
                || player.isOnGround() || player.fallDistance < 1.5f) return;

        float power = Math.min(8.0f, 2.0f + player.fallDistance * 0.5f);
        Box area = player.getBoundingBox().expand(3.5);
        for (LivingEntity entity : world.getEntitiesByClass(LivingEntity.class, area,
                e -> e != player && e != directTarget && e.isAlive())) {
            if (entity.squaredDistanceTo(player) > 12.25) continue;
            entity.damage(player.getDamageSources().playerAttack(player), power);
            Vec3d direction = entity.getPos().subtract(player.getPos());
            double length = Math.max(0.1, Math.sqrt(direction.x * direction.x + direction.z * direction.z));
            entity.setVelocity(entity.getVelocity().add(direction.x / length * 0.42, 0.12, direction.z / length * 0.42));
            entity.velocityModified = true;
        }
        world.spawnParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.1, player.getZ(),
                32, 1.2, 0.08, 1.2, 0.04);
        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE,
                SoundCategory.PLAYERS, 0.7f, 1.5f);
        player.sendMessage(Text.literal("Axe shockwave!"), true);
    }

    @Override
    public void onInitialize() {
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClient) return TypedActionResult.pass(player.getStackInHand(hand));

            // Check the shield before the stun lock so this is a genuine escape action.
            if (player.getStackInHand(hand).getItem() instanceof ShieldItem
                    && tryShieldEscape(player)) {
                return TypedActionResult.fail(player.getStackInHand(hand));
            }
            if (isStunned(player)) return TypedActionResult.fail(player.getStackInHand(hand));
            if (hand == Hand.OFF_HAND && offhandDisabled.getOrDefault(player.getUuid(), 0L) > world.getTime()) {
                return TypedActionResult.fail(player.getStackInHand(hand));
            }
            return TypedActionResult.pass(player.getStackInHand(hand));
        });

        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
            if (world.isClient) return ActionResult.PASS;
            if (isStunned(player)) return ActionResult.FAIL;
            if (hand == Hand.MAIN_HAND && player.getMainHandStack().getItem() instanceof AxeItem
                    && !player.isOnGround() && player.fallDistance >= 1.5f
                    && direction == Direction.UP) {
                axeImpact(player, null);
            }
            return ActionResult.PASS;
        });

        AttackEntityCallback.EVENT.register((player, world, hand, target, hitResult) -> {
            if (world.isClient || player.isSpectator() || !(target instanceof LivingEntity victim)) {
                return ActionResult.PASS;
            }
            if (isStunned(player)) return ActionResult.FAIL;
            if (player.getAttackCooldownProgress(0.5f) < 0.75f) return ActionResult.PASS;

            long now = world.getTime();
            ComboState state = combos.computeIfAbsent(victim.getUuid(), id -> new ComboState());
            boolean continuing = player.getUuid().equals(state.attacker) && now - state.lastHit <= 24;
            int weapon = weaponType(player);
            Vec3d hit = hitResult == null ? victim.getPos().add(0, victim.getHeight() * 0.6, 0) : hitResult.getPos();
            int zone = hitZone(victim, hit);
            boolean changed = continuing && (weapon != state.weapon || zone != state.zone);

            state.hits = continuing ? Math.min(12, state.hits + 1) : 1;
            state.damageScale = !continuing ? 1.0f : changed ? 1.18f : 0.82f;
            if (changed && zone == 1) state.damageScale = 1.28f;
            state.attacker = player.getUuid();
            state.lastHit = now;
            state.weapon = weapon;
            state.zone = zone;
            if (continuing) {
                // A short, invisible Luck effect synchronizes the combo step to clients
                // without changing attack damage or movement.
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.LUCK, 6, (state.hits - 1) % 3, false, false, false));
            }

            if (continuing) {
                String kind = changed ? "COMBO" : "REPEATED HIT";
                message(player, kind + " x" + state.hits,
                        changed ? SoundEvents.ENTITY_PLAYER_ATTACK_CRIT : SoundEvents.ENTITY_PLAYER_ATTACK_WEAK);
                applyComboReaction(victim, zone, state.hits, changed, now);
            }
            axeImpact(player, victim);
            return ActionResult.PASS;
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            long now = server.getOverworld().getTime();
            combos.entrySet().removeIf(entry -> now - entry.getValue().lastHit > 40);
            stunned.entrySet().removeIf(entry -> entry.getValue() <= now);
            offhandDisabled.entrySet().removeIf(entry -> entry.getValue() <= now);
        });
    }
}
