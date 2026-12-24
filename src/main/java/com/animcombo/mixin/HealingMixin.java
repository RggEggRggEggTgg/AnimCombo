package com.animcombo.mixin;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.*;
import net.minecraft.entity.effect.StatusEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(LivingEntity.class)
public abstract class HealingMixin {
 @Inject(method="eatFood",at=@At("RETURN"))
 private void animcombo$heal(net.minecraft.world.World world,ItemStack stack,CallbackInfoReturnable<ItemStack> cir){
  LivingEntity e=(LivingEntity)(Object)this;
  if(world.isClient)return;
  if(stack.isOf(Items.GOLDEN_APPLE)||stack.isOf(Items.ENCHANTED_GOLDEN_APPLE)){
   e.removeStatusEffect(StatusEffects.MINING_FATIGUE);
   e.removeStatusEffect(StatusEffects.SLOWNESS);
   com.animcombo.AnimCombo.offhandInjury.remove(e.getUuid());
   com.animcombo.AnimCombo.stunned.remove(e.getUuid());
  }
 }
}
