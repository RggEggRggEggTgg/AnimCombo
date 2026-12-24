package com.animcombo.mixin;

import com.animcombo.AnimCombo;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class KnockbackMixin {
    @Inject(method = "takeKnockback", at = @At("HEAD"), cancellable = true)
    private void animcombo$stableComboReaction(double strength, double x, double z, CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        AnimCombo.ComboState state = AnimCombo.combos.get(entity.getUuid());
        if (state == null || entity.getWorld().getTime() - state.lastHit > 8) return;
        double length = Math.sqrt(x * x + z * z);
        if (length > 0.0001) {
            entity.setVelocity(entity.getVelocity().add(-x / length * strength * 0.35, 0, -z / length * strength * 0.35));
            entity.velocityModified = true;
        }
        ci.cancel();
    }
}
