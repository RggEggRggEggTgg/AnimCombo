package com.animcombo.mixin.client;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.model.ModelPart;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(PlayerEntityModel.class)
public abstract class PlayerModelMixin {
 @Inject(method="setAngles",at=@At("TAIL"))
 private void animcombo$pose(LivingEntity entity,float a,float b,float age,float yaw,float pitch,CallbackInfo ci){
  BipedEntityModel<?> model=(BipedEntityModel<?>)(Object)this;
  float swing=model.handSwingProgress;
  if(swing>0 && swing<1){
   float arc=(float)Math.sin(swing*Math.PI);
   model.body.yaw+=arc*.28f;
   model.rightArm.roll-=arc*.32f;
   model.leftArm.pitch+=arc*.18f;
  }
 }
}
