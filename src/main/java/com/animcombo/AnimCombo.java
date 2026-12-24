package com.animcombo;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.util.*;
import java.util.*;
public class AnimCombo implements ModInitializer {
  static final Map<UUID,State> states = new HashMap<>();
  static class State { UUID attacker; long last; int hits; String weapon=""; }
  public void onInitialize() {
    AttackEntityCallback.EVENT.register((player,world,hand,target,hit) -> {
      if(world.isClient || !(target instanceof LivingEntity victim) || player.isSpectator()) return ActionResult.PASS;
      long now=world.getTime();
      State s=states.computeIfAbsent(victim.getUuid(), k -> new State());
      if(player.hasStatusEffect(StatusEffects.SLOWNESS) && player.getStatusEffect(StatusEffects.SLOWNESS).getAmplifier()==6) return ActionResult.FAIL;
      if(s.attacker!=null && s.attacker.equals(player.getUuid()) && now-s.last<14) s.hits++;
      else s.hits=1;
      s.attacker=player.getUuid(); s.last=now;
      ItemStack held=player.getMainHandStack();
      String kind=held.getItem() instanceof AxeItem ? "axe" : held.getItem() instanceof SwordItem ? "sword" : held.getItem() instanceof TridentItem ? "spear" : "other";
      boolean varied=!s.weapon.equals(kind); s.weapon=kind;
      if(s.hits>=3 && varied) victim.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 12, 6));
      return ActionResult.PASS;
    });
    ServerTickEvents.END_SERVER_TICK.register(server -> {
      long now=server.getOverworld().getTime();
      states.entrySet().removeIf(e -> now-e.getValue().last>40);
    });
  }
}
