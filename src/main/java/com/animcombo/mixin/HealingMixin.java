package com.animcombo.mixin;

import com.animcombo.AnimCombo;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class HealingMixin {
    @Inject(method = "heal", at = @At("TAIL"))
    private void animcombo$recoverOnHealing(float amount, CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (entity.getWorld().isClient || amount <= 0) return;
        // Serious combat impairments clear naturally once the player has recovered
        // to at least three quarters health, rather than only from a golden apple.
        if (entity.getHealth() >= entity.getMaxHealth() * 0.75f) {
            AnimCombo.offhandDisabled.remove(entity.getUuid());
            AnimCombo.stunned.remove(entity.getUuid());
            entity.removeStatusEffect(StatusEffects.MINING_FATIGUE);
            if (entity.getStatusEffect(StatusEffects.SLOWNESS) != null
                    && entity.getStatusEffect(StatusEffects.SLOWNESS).getAmplifier() >= 4) {
                entity.removeStatusEffect(StatusEffects.SLOWNESS);
            }
        }
    }

    @Inject(method = "eatFood", at = @At("RETURN"))
    private void animcombo$foodRecovery(World world, ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (world.isClient) return;
        if (stack.isOf(Items.GOLDEN_APPLE) || stack.isOf(Items.ENCHANTED_GOLDEN_APPLE)) {
            AnimCombo.offhandDisabled.remove(entity.getUuid());
            AnimCombo.stunned.remove(entity.getUuid());
            entity.removeStatusEffect(StatusEffects.MINING_FATIGUE);
            if (entity.getStatusEffect(StatusEffects.SLOWNESS) != null
                    && entity.getStatusEffect(StatusEffects.SLOWNESS).getAmplifier() >= 4) {
                entity.removeStatusEffect(StatusEffects.SLOWNESS);
            }
        }
    }
}
