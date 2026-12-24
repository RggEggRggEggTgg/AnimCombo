package com.animcombo.mixin;
import com.animcombo.AnimCombo;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(LivingEntity.class)
public abstract class DamageMixin {
 @ModifyVariable(method="damage",at=@At("HEAD"),argsOnly=true,ordinal=0)
 private float animcombo$damage(float amount,DamageSource source){
  LivingEntity self=(LivingEntity)(Object)this;
  if(source.getAttacker() instanceof PlayerEntity && source.getSource()==source.getAttacker())
   return amount*AnimCombo.multiplier(self);
  return amount;
 }
}
