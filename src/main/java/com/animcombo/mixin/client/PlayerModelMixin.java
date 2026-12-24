package com.animcombo.mixin.client;

import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.AxeItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.TridentItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityModel.class)
public abstract class PlayerModelMixin {
    @Inject(method = "setAngles", at = @At("TAIL"))
    private void animcombo$playerCombatPose(LivingEntity entity, float limbAngle, float limbDistance,
            float age, float yaw, float pitch, CallbackInfo ci) {
        BipedEntityModel<?> model = (BipedEntityModel<?>) (Object) this;
        PlayerEntityModel<?> player = (PlayerEntityModel<?>) (Object) this;

        // Always reset model-part scales; otherwise an old injury pose can persist.
        model.leftArm.xScale = model.leftArm.yScale = model.leftArm.zScale = 1.0f;
        model.leftLeg.xScale = model.leftLeg.yScale = model.leftLeg.zScale = 1.0f;
        player.leftSleeve.xScale = player.leftSleeve.yScale = player.leftSleeve.zScale = 1.0f;
        player.leftPants.xScale = player.leftPants.yScale = player.leftPants.zScale = 1.0f;

        StatusEffectInstance fatigue = entity.getStatusEffect(StatusEffects.MINING_FATIGUE);
        if (fatigue != null && fatigue.getAmplifier() == 3) {
            model.leftArm.pitch = 0.0f;
            model.leftArm.roll = 0.12f;
            model.leftArm.xScale = model.leftArm.yScale = model.leftArm.zScale = 0.0f;
            player.leftSleeve.xScale = player.leftSleeve.yScale = player.leftSleeve.zScale = 0.0f;
        }

        StatusEffectInstance slow = entity.getStatusEffect(StatusEffects.SLOWNESS);
        if (slow != null && slow.getAmplifier() == 1) {
            model.leftLeg.pitch *= 0.55f;
            model.rightLeg.pitch *= 0.55f;
            model.body.roll += 0.08f;
        } else if (slow != null && slow.getAmplifier() == 4) {
            float stagger = (float) Math.sin(age * 0.9f) * 0.08f;
            model.body.roll += stagger;
            model.head.pitch += 0.12f;
            model.rightArm.pitch += 0.18f;
        } else if (slow != null && slow.getAmplifier() >= 6) {
            model.head.pitch += 0.45f;
            model.body.pitch += 0.22f;
            model.rightArm.pitch += 0.35f;
            model.leftArm.pitch += 0.35f;
        }

        StatusEffectInstance comboStep = entity.getStatusEffect(StatusEffects.LUCK);
        if (comboStep != null) {
            int step = comboStep.getAmplifier();
            float pulse = (float) Math.sin(age * 1.15f) * 0.06f;
            if (step == 0) {
                model.rightArm.roll -= pulse + 0.08f;
                model.body.yaw += pulse;
            } else if (step == 1) {
                model.body.pitch -= 0.10f + pulse;
                model.rightArm.pitch -= 0.12f;
                model.leftArm.pitch += 0.10f;
            } else {
                model.body.yaw -= 0.14f + pulse;
                model.rightArm.roll += 0.12f;
                model.leftArm.roll -= 0.10f;
            }
        }

        float swing = model.handSwingProgress;
        if (swing > 0.0f && swing < 1.0f) {
            float arc = (float) Math.sin(swing * Math.PI);
            if (entity.getMainHandStack().getItem() instanceof AxeItem) {
                model.body.pitch += arc * 0.30f;
                model.rightArm.pitch -= arc * 0.58f;
                model.leftArm.pitch -= arc * 0.22f;
            } else if (entity.getMainHandStack().getItem() instanceof SwordItem) {
                model.body.yaw += arc * 0.48f;
                model.rightArm.roll -= arc * 0.48f;
                model.leftArm.pitch += arc * 0.18f;
            } else if (entity.getMainHandStack().getItem() instanceof TridentItem) {
                model.body.pitch += arc * 0.16f;
                model.rightArm.pitch -= arc * 0.72f;
                model.body.yaw -= arc * 0.16f;
            } else {
                model.body.yaw += arc * 0.24f;
                model.rightArm.roll -= arc * 0.28f;
                model.leftArm.pitch += arc * 0.14f;
            }
        }

        if (entity.hurtTime > 0) {
            float recoil = entity.hurtTime / 10.0f;
            model.body.pitch += recoil * 0.14f;
            model.head.pitch -= recoil * 0.10f;
        }
    }
}
