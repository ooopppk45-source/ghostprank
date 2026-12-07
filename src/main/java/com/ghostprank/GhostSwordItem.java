package com.ghostprank;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

public class GhostSwordItem extends SwordItem {
    public GhostSwordItem(Settings settings) { super(ToolMaterials.DIAMOND, 3, -2.4f, settings); }

    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!attacker.getWorld().isClient) {
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 100));
            attacker.getWorld().playSound(null, target.getBlockPos(), SoundEvents.ENTITY_CHICKEN_HURT,
                    SoundCategory.PLAYERS, 1f, 0.6f + attacker.getRandom().nextFloat());
        }
        return super.postHit(stack, target, attacker);
    }

    @Override
    public boolean hasGlint(ItemStack stack) { return true; }
}
