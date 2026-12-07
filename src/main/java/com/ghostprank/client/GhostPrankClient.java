package com.ghostprank.client;

import com.ghostprank.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.VexEntityRenderer;

public class GhostPrankClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // ผีป่วนใช้เรนเดอร์ของ Vex ตรงๆ (ไม่ต้องมีไฟล์ภาพใหม่)
        EntityRendererRegistry.register(ModEntities.PRANK_GHOST, VexEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.BOSS_GHOST, BossGhostRenderer::new);
    }
}
