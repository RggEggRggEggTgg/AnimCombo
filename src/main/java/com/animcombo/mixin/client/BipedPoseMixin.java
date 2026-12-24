package com.animcombo.mixin.client;

import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BipedEntityModel.class)
public abstract class BipedPoseMixin {
    @Inject(method = "setAngles", at = @At("TAIL"))
    private void animcombo$nonPlayerPose(LivingEntity entity, float limbAngle, float limbDistance,
            float age, float headYaw, float headPitch, CallbackInfo ci) {
        if (entity instanceof PlayerEntity) return;
        BipedEntityModel<?> model = (BipedEntityModel<?>) (Object) this;
        StatusEffectInstance slow = entity.getStatusEffect(StatusEffects.SLOWNESS);
        if (slow != null && slow.getAmplifier() >= 4) {
            float pulse = (float) Math.sin(age * 0.8f) * 0.05f;
            model.head.pitch += 0.35f + pulse;
            model.body.pitch += 0.18f;
            model.rightArm.pitch += 0.25f;
            model.leftArm.pitch += 0.25f;
        } else if (slow != null && slow.getAmplifier() == 1) {
            model.body.roll += 0.08f;
            model.leftLeg.pitch *= 0.55f;
            model.rightLeg.pitch *= 0.55f;
        }
        if (entity.hurtTime > 0) {
            float recoil = entity.hurtTime / 10.0f;
            model.body.pitch += recoil * 0.12f;
            model.head.pitch -= recoil * 0.08f;
        }
    }
}
