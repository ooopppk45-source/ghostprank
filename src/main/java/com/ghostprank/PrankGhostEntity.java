package com.ghostprank;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.VexEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

/** ผีป่วน: ลอยทะลุกำแพง ตีแล้วมีโอกาสแกล้งผู้เล่น (ใช้โมเดลและ texture ของ Vex) */
public class PrankGhostEntity extends VexEntity {
    private static final String[] DEATH_LINES = {
            "โอ๊ย! เลิกเล่นแล้ว!", "ฉันจะกลับมาเป็นผีที่เก่งกว่าเดิม!", "ผีก็มีหัวใจนะ!", "ไปก่อนนะ บ๊ายบาย~"
    };

    public PrankGhostEntity(EntityType<? extends PrankGhostEntity> type, World world) { super(type, world); }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return VexEntity.createVexAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 12.0)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 2.0);
    }

    @Override
    public boolean tryAttack(Entity target) {
        boolean hit = super.tryAttack(target);
        if (hit && target instanceof ServerPlayerEntity sp && this.random.nextFloat() < 0.4f) Prank.run(sp);
        return hit;
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (!getWorld().isClient && source.getAttacker() instanceof ServerPlayerEntity sp) {
            sp.sendMessage(Text.literal("[ผีป่วน] " + DEATH_LINES[this.random.nextInt(DEATH_LINES.length)])
                    .formatted(Formatting.AQUA), false);
            Story.onGhostKilled(sp);
        }
    }
}
