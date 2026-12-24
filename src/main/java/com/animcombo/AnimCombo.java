package com.animcombo;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.*;
import net.minecraft.entity.effect.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.*;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import java.util.*;
public class AnimCombo implements ModInitializer {
 public static final Map<UUID,State> states=new HashMap<>();
 public static final Map<UUID,Long> stunned=new HashMap<>();
 public static final Map<UUID,Long> offhandInjury=new HashMap<>();
 public static class State { UUID attacker; long last; int hits,kind,zone; float multiplier=1; }
 public static boolean stunned(LivingEntity e){return stunned.getOrDefault(e.getUuid(),0L)>e.getWorld().getTime();}
 public static float multiplier(LivingEntity e){State s=states.get(e.getUuid());return s==null?1:s.multiplier;}
 public static void feedback(PlayerEntity p,String msg, SoundEvent sound){
  p.sendMessage(Text.literal(msg),true);
  p.getWorld().playSound(null,p.getBlockPos(),sound,SoundCategory.PLAYERS,0.8f,1.2f);
 }
 public static boolean escape(PlayerEntity p){
  State s=states.get(p.getUuid());
  ItemStack shield=p.getOffHandStack();
  if(stunned(p)||s==null||s.hits<2||p.getWorld().getTime()-s.last>16||!(shield.getItem() instanceof ShieldItem))return false;
  states.remove(p.getUuid());
  p.addExhaustion(4.0f);
  shield.damage(80,p,e->e.sendToolBreakStatus(Hand.OFF_HAND));
  p.stopUsingItem();
  feedback(p,"Combo break!",SoundEvents.ITEM_SHIELD_BREAK);
  return true;
 }
 public void onInitialize(){
 AttackBlockCallback.EVENT.register((p,w,h,pos,dir)->{
  if(w.isClient)return ActionResult.PASS;
  if(escape(p))return ActionResult.FAIL;
  if(stunned(p))return ActionResult.FAIL;
  if(h==Hand.MAIN_HAND && p.getMainHandStack().getItem() instanceof AxeItem && p.fallDistance>1.5f && !p.isOnGround() && dir==net.minecraft.util.math.Direction.UP && w instanceof ServerWorld sw){
   float power=Math.min(8,2+p.fallDistance*.5f);
   for(LivingEntity e:sw.getEntitiesByClass(LivingEntity.class,p.getBoundingBox().expand(4),e->e!=p&&e.isAlive())){
    if(e.squaredDistanceTo(p)>16)continue;
    e.damage(p.getDamageSources().playerAttack(p),power);
    Vec3d d=e.getPos().subtract(p.getPos());double n=Math.max(.1,Math.sqrt(d.x*d.x+d.z*d.z));
    e.setVelocity(e.getVelocity().add(d.x/n*.45,0,d.z/n*.45));e.velocityModified=true;
   }
   sw.spawnParticles(ParticleTypes.CLOUD,p.getX(),p.getY()+.1,p.getZ(),45,1.5,.08,1.5,.05);
   feedback(p,"Shockwave!",SoundEvents.ENTITY_GENERIC_EXPLODE);
  }
  return ActionResult.PASS;
 });
 UseItemCallback.EVENT.register((p,w,h)->(stunned(p)||(h==Hand.OFF_HAND&&offhandInjury.getOrDefault(p.getUuid(),0L)>w.getTime()))?TypedActionResult.fail(p.getStackInHand(h)):TypedActionResult.pass(p.getStackInHand(h)));
 AttackEntityCallback.EVENT.register((p,w,h,t,hit)->{
  if(w.isClient || !(t instanceof LivingEntity v) || p.isSpectator())return ActionResult.PASS;
  if(stunned(p))return ActionResult.FAIL;
  if(escape(p))return ActionResult.FAIL;
  if(p.getAttackCooldownProgress(0.5f)<0.7f)return ActionResult.PASS;
  long now=w.getTime();
  State s=states.computeIfAbsent(v.getUuid(),k->new State());
  ItemStack stack=p.getMainHandStack();
  int kind=stack.getItem() instanceof AxeItem?1:stack.getItem() instanceof SwordItem?2:stack.getItem() instanceof TridentItem?3:0;
  Vec3d pos=hit!=null?hit.getPos():v.getBoundingBox().raycast(p.getEyePos(),p.getEyePos().add(p.getRotationVec(1).multiply(4))).orElse(v.getPos().add(0,v.getHeight()*.6,0));
  double height=(pos.y-v.getY())/Math.max(.1,v.getHeight());
  int zone=height>.78?1:height>.45?2:3;
  double side=pos.subtract(v.getPos()).dotProduct(new Vec3d(Math.cos(Math.toRadians(v.getYaw())),0,Math.sin(Math.toRadians(v.getYaw()))));
  boolean chain=p.getUuid().equals(s.attacker)&&now-s.last<=16;
  boolean varied=chain&&(kind!=s.kind||zone!=s.zone);
  s.hits=chain?s.hits+1:1;
  s.multiplier=!chain?1:varied?1.25f:0.75f;
  if(zone==1&&varied)s.multiplier=1.5f;
  s.attacker=p.getUuid();s.last=now;s.kind=kind;s.zone=zone;
  if(chain){
   feedback(p,varied?"✦ Coordinated combo x"+s.hits:"Weak combo x"+s.hits,varied?SoundEvents.ENTITY_PLAYER_ATTACK_CRIT:SoundEvents.ENTITY_PLAYER_ATTACK_WEAK);
   if(varied&&zone==3&&s.hits>=3) v.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS,100,2));
   if(varied&&zone==2&&side>0.15&&s.hits>=3){offhandInjury.put(v.getUuid(),now+100);v.stopUsingItem();v.addStatusEffect(new StatusEffectInstance(StatusEffects.MINING_FATIGUE,100,3));}
   if(varied&&zone==1&&s.hits>=2){stunned.put(v.getUuid(),now+12);v.stopUsingItem();v.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS,12,6));}
  }
  if(p.getMainHandStack().getItem() instanceof AxeItem && p.fallDistance>1.5f && !p.isOnGround() && w instanceof ServerWorld sw){
   float power=Math.min(8,2+p.fallDistance*.5f);
   for(LivingEntity e:sw.getEntitiesByClass(LivingEntity.class,p.getBoundingBox().expand(4),e->e!=p&&e!=v&&e.isAlive())){
    if(e.squaredDistanceTo(p)>16)continue;
    e.damage(p.getDamageSources().playerAttack(p),power);
    Vec3d d=e.getPos().subtract(p.getPos());double n=Math.max(.1,Math.sqrt(d.x*d.x+d.z*d.z));
    e.setVelocity(e.getVelocity().add(d.x/n*.45,0,d.z/n*.45));e.velocityModified=true;
   }
   sw.spawnParticles(ParticleTypes.CLOUD,p.getX(),p.getY()+.1,p.getZ(),35,1.5,.08,1.5,.05);
   feedback(p,"Shockwave!",SoundEvents.ENTITY_GENERIC_EXPLODE);
  }
  return ActionResult.PASS;
 });
 ServerTickEvents.END_SERVER_TICK.register(server->{
  long now=server.getOverworld().getTime();
  states.entrySet().removeIf(e->now-e.getValue().last>40);
  stunned.entrySet().removeIf(e->e.getValue()<=now);
  offhandInjury.entrySet().removeIf(e->e.getValue()<=now);
 });
 }
}
