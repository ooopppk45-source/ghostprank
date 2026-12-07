package com.ghostprank;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.network.packet.s2c.play.SubtitleS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleFadeS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** ลูกเล่นหลอกกวนๆ ไม่น่ากลัวมาก เน้นตลก */
public class Prank {
    private static final SoundEvent[] SCREAMS = {
            SoundEvents.ENTITY_GHAST_SCREAM, SoundEvents.ENTITY_ENDERMAN_SCREAM,
            SoundEvents.ENTITY_VILLAGER_NO, SoundEvents.ENTITY_CAT_HISS, SoundEvents.ENTITY_CHICKEN_HURT
    };
    private static final String[] LINES = {
            "ตกใจเหรอ? ฮ่าๆๆ", "ผีเองก็ตกใจเหมือนกันนะ!", "แค่เล่นๆ น่า~", "หันมาดูหน่อยสิ!",
            "ใครเป็นคนปิดไฟ?!", "ขอยืมตังค์ 5 บาท", "ไปกินข้าวยัง?"
    };

    public static void jumpscare(ServerPlayerEntity p, String line) {
        ServerWorld w = p.getServerWorld();
        p.networkHandler.sendPacket(new TitleFadeS2CPacket(2, 25, 10));
        p.networkHandler.sendPacket(new SubtitleS2CPacket(Text.literal(line).formatted(Formatting.YELLOW)));
        p.networkHandler.sendPacket(new TitleS2CPacket(Text.literal("บู้วว!!").formatted(Formatting.WHITE, Formatting.BOLD)));
        SoundEvent s = SCREAMS[w.random.nextInt(SCREAMS.length)];
        w.playSound(null, p.getX(), p.getY(), p.getZ(), s, SoundCategory.HOSTILE, 1.2f, 0.8f + w.random.nextFloat() * 0.6f);
        w.spawnParticles(ParticleTypes.SOUL, p.getX(), p.getY() + 1, p.getZ(), 25, 0.6, 0.6, 0.6, 0.05);
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 12, 0, false, false, false));
    }

    public static void run(ServerPlayerEntity p) {
        ServerWorld w = p.getServerWorld();
        switch (w.random.nextInt(6)) {
            case 0 -> jumpscare(p, LINES[w.random.nextInt(LINES.length)]);
            case 1 -> {
                w.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_CREEPER_PRIMED, SoundCategory.HOSTILE, 1f, 1f);
                p.sendMessage(Text.literal("[ผี] ซู่ววว... หลอกเฉยๆ ไม่ระเบิดหรอก").formatted(Formatting.GRAY), false);
            }
            case 2 -> {
                p.getInventory().selectedSlot = w.random.nextInt(9);
                p.sendMessage(Text.literal("[ผี] สลับช่องของให้ ไม่ต้องขอบคุณ").formatted(Formatting.GRAY), false);
            }
            case 3 -> p.sendMessage(Text.literal("[ผี] " + LINES[w.random.nextInt(LINES.length)]).formatted(Formatting.AQUA), false);
            case 4 -> {
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.LEVITATION, 30, 0));
                p.sendMessage(Text.literal("[ผี] ลอยสิ ลอยยย~").formatted(Formatting.GRAY), false);
            }
            default -> {
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 100, 0));
                p.sendMessage(Text.literal("[ผี] มึนๆ ไหม? ผีเสกเอง").formatted(Formatting.GRAY), false);
            }
        }
    }
}
