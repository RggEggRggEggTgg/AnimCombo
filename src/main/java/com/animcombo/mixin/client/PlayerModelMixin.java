package com.animcombo.mixin.client;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.model.ModelPart;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.*;
import net.minecraft.entity.effect.StatusEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(PlayerEntityModel.class)
public abstract class PlayerModelMixin {
 @Inject(method="setAngles",at=@At("TAIL"))
 private void animcombo$pose(LivingEntity entity,float a,float b,float age,float yaw,float pitch,CallbackInfo ci){
  BipedEntityModel<?> model=(BipedEntityModel<?>)(Object)this;
  PlayerEntityModel<?> playerModel=(PlayerEntityModel<?>)(Object)this;
  float armScale=entity.hasStatusEffect(StatusEffects.MINING_FATIGUE)&&entity.getStatusEffect(StatusEffects.MINING_FATIGUE).getAmplifier()==3?0:1;
  float legScale=entity.hasStatusEffect(StatusEffects.SLOWNESS)&&entity.getStatusEffect(StatusEffects.SLOWNESS).getAmplifier()==2?0:1;
  playerModel.leftSleeve.xScale=playerModel.leftSleeve.yScale=playerModel.leftSleeve.zScale=armScale;
  playerModel.leftPants.xScale=playerModel.leftPants.yScale=playerModel.leftPants.zScale=legScale;
  float swing=model.handSwingProgress;
  if(swing>0 && swing<1){
   float arc=(float)Math.sin(swing*Math.PI);
   Item item=entity.getMainHandStack().getItem();
   if(item instanceof AxeItem){
    model.body.pitch+=arc*.35f;model.rightArm.pitch-=arc*.65f;model.leftArm.pitch-=arc*.3f;
   }else if(item instanceof SwordItem){
    model.body.yaw+=arc*.55f;model.rightArm.roll-=arc*.55f;model.leftArm.pitch+=arc*.22f;
   }else if(item instanceof TridentItem){
    model.body.pitch+=arc*.18f;model.rightArm.pitch-=arc*.8f;model.body.yaw-=arc*.2f;
   }else{
    model.body.yaw+=arc*.28f;model.rightArm.roll-=arc*.32f;model.leftArm.pitch+=arc*.18f;
   }
  }
 }
}
