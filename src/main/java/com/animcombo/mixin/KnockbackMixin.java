package com.animcombo.mixin;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(LivingEntity.class)
public abstract class KnockbackMixin {
 @Inject(method="takeKnockback",at=@At("HEAD"),cancellable=true)
 private void animcombo$ground(double strength,double x,double z,CallbackInfo ci){
  LivingEntity e=(LivingEntity)(Object)this;
  if(!com.animcombo.AnimCombo.states.containsKey(e.getUuid()))return;
  double n=Math.sqrt(x*x+z*z);
  if(n>0){e.setVelocity(e.getVelocity().add(-x/n*strength*.65,0,-z/n*strength*.65));e.velocityModified=true;}
  ci.cancel();
 }
}
