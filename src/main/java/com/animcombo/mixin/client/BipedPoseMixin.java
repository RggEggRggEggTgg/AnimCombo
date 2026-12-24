package com.animcombo.mixin.client;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(BipedEntityModel.class)
public abstract class BipedPoseMixin {
 @Inject(method="setAngles",at=@At("TAIL"))
 private void animcombo$pose(LivingEntity e,float limb,float speed,float age,float yaw,float pitch,CallbackInfo ci){
  BipedEntityModel<?> m=(BipedEntityModel<?>)(Object)this;
  m.leftArm.xScale=m.leftArm.yScale=m.leftArm.zScale=1;
  m.leftLeg.xScale=m.leftLeg.yScale=m.leftLeg.zScale=1;
  if(e.hasStatusEffect(StatusEffects.SLOWNESS) && e.getStatusEffect(StatusEffects.SLOWNESS).getAmplifier()==6){
   m.head.pitch+=.45f;m.body.pitch+=.2f;m.rightArm.pitch+=.4f;m.leftArm.pitch+=.4f;
  }
  if(e.hasStatusEffect(StatusEffects.MINING_FATIGUE) && e.getStatusEffect(StatusEffects.MINING_FATIGUE).getAmplifier()==3){
   m.leftArm.pitch=0;m.leftArm.roll=.08f;
   m.leftArm.xScale=m.leftArm.yScale=m.leftArm.zScale=0;
  }
  if(e.hasStatusEffect(StatusEffects.SLOWNESS) && e.getStatusEffect(StatusEffects.SLOWNESS).getAmplifier()==2){
   m.leftLeg.pitch*=.25f;m.rightLeg.pitch*=.25f;m.body.roll+=.12f;
   m.leftLeg.xScale=m.leftLeg.yScale=m.leftLeg.zScale=0;
  }
  if(e.hurtTime>0){float recoil=e.hurtTime/10f;m.body.pitch+=recoil*.18f;m.head.pitch-=recoil*.12f;}
 }
}
