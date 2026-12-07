package com.ghostprank;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.VexEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

import java.util.List;

/** บอส: ราชาผีจอมกวน 3 เฟส (ตัวใหญ่ x3) */
public class BossGhostEntity extends VexEntity {
    private final ServerBossBar bar = new ServerBossBar(
            Text.literal("ราชาผีจอมกวน"), BossBar.Color.PURPLE, BossBar.Style.NOTCHED_10);
    private int phase = 0;
    private int ticks = 0;

    private static final String[] TAUNTS = {
            "ฮ่าๆ แค่นี้เองเหรอ?", "ข้าผีนะ ไม่ใช่ถุงทราย!", "อย่าตีหน้าสิ เดี๋ยวหน้ายับ!",
            "เหนื่อยยัง? ข้าไม่เหนื่อยเพราะข้าตายแล้ว", "จับข้าให้ได้สิ~"
    };

    public BossGhostEntity(EntityType<? extends BossGhostEntity> type, World world) {
        super(type, world);
        this.setPersistent();
        this.experiencePoints = 200;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return VexEntity.createVexAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 300.0)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 5.0)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 64.0);
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) return;
        ServerWorld w = (ServerWorld) getWorld();
        float ratio = getHealth() / getMaxHealth();
        bar.setPercent(ratio);
        ticks++;

        int newPhase = ratio > 0.66f ? 1 : ratio > 0.33f ? 2 : 3;
        if (newPhase != phase) { phase = newPhase; enterPhase(w); }

        int minionEvery = phase == 1 ? 200 : phase == 2 ? 140 : 100;
        if (ticks % minionEvery == 0) summonMinions(w, phase + 1);
        if (ticks % 160 == 0) prankNearest(w);
        if (phase == 3 && ticks % 60 == 0) {
            for (ServerPlayerEntity p : nearbyPlayers(w)) {
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 60, 0));
            }
        }
        if (ticks % 5 == 0) w.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY() + 1.5, getZ(), 3, 0.8, 1.0, 0.8, 0.01);
    }

    private List<ServerPlayerEntity> nearbyPlayers(ServerWorld w) {
        return w.getEntitiesByClass(ServerPlayerEntity.class, getBoundingBox().expand(40),
                p -> p.isAlive() && !p.isSpectator());
    }

    private void say(ServerWorld w, String line) {
        for (ServerPlayerEntity p : nearbyPlayers(w)) {
            p.sendMessage(Text.literal("[ราชาผี] ").formatted(Formatting.DARK_PURPLE)
                    .append(Text.literal(line).formatted(Formatting.WHITE)), false);
        }
    }

    private void enterPhase(ServerWorld w) {
        switch (phase) {
            case 1 -> say(w, "มาจนได้นะ มนุษย์! ข้าเบื่อมาสองร้อยปีแล้ว มาเล่นกัน!");
            case 2 -> { say(w, "เริ่มสนุกแล้วสิ! เรียกลูกน้องมาเลย!"); scareAll(w, "เฟส 2!"); summonMinions(w, 3); }
            case 3 -> { say(w, "โกรธแล้วนะ!! ...แต่ก็ยังใจดีอยู่ดี"); scareAll(w, "เฟสสุดท้าย!"); summonMinions(w, 4); }
        }
    }

    private void scareAll(ServerWorld w, String line) {
        for (ServerPlayerEntity p : nearbyPlayers(w)) Prank.jumpscare(p, line);
    }

    private void summonMinions(ServerWorld w, int n) {
        for (int i = 0; i < n; i++) {
            PrankGhostEntity g = ModEntities.PRANK_GHOST.create(w);
            if (g == null) continue;
            g.refreshPositionAndAngles(getX() + random.nextInt(7) - 3, getY() + 1, getZ() + random.nextInt(7) - 3, 0, 0);
            g.setLifeTicks(20 * 25);
            w.spawnEntity(g);
        }
        say(w, TAUNTS[random.nextInt(TAUNTS.length)]);
    }

    private void prankNearest(ServerWorld w) {
        PlayerEntity near = w.getClosestPlayer(this, 40);
        if (near instanceof ServerPlayerEntity sp && !sp.isSpectator()) {
            refreshPositionAfterTeleport(sp.getX() + 2, sp.getY() + 1, sp.getZ());
            Prank.jumpscare(sp, "ข้าอยู่ข้างหลังเจ้า!");
        }
    }

    @Override public void onStartedTrackingBy(ServerPlayerEntity player) { super.onStartedTrackingBy(player); bar.addPlayer(player); }
    @Override public void onStoppedTrackingBy(ServerPlayerEntity player) { super.onStoppedTrackingBy(player); bar.removePlayer(player); }

    @Override
    public void remove(RemovalReason reason) { bar.clearPlayers(); super.remove(reason); }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (getWorld() instanceof ServerWorld w) {
            w.spawnParticles(ParticleTypes.TOTEM_OF_UNDYING, getX(), getY() + 1.5, getZ(), 120, 1.0, 1.5, 1.0, 0.3);
            for (ServerPlayerEntity p : nearbyPlayers(w)) Story.onBossKilled(p);
        }
    }
}
