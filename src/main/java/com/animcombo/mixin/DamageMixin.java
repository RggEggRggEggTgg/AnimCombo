package com.animcombo.mixin;

import com.animcombo.AnimCombo;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public abstract class DamageMixin {
    @ModifyVariable(method = "damage", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float animcombo$comboDamage(float amount, DamageSource source) {
        LivingEntity victim = (LivingEntity) (Object) this;
        if (source.getAttacker() instanceof PlayerEntity attacker
                && source.getSource() == attacker) {
            return amount * AnimCombo.damageScale(victim, attacker);
        }
        return amount;
    }
}
