package com.ghostprank.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.VexEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.mob.VexEntity;
import net.minecraft.util.Identifier;

/** บอส = Vex ตัวใหญ่ x3 ใช้ texture ตอนโกรธของ vanilla */
public class BossGhostRenderer extends VexEntityRenderer {
    private static final Identifier TEX = new Identifier("textures/entity/illager/vex_charging.png");

    public BossGhostRenderer(EntityRendererFactory.Context ctx) { super(ctx); }

    @Override
    public Identifier getTexture(VexEntity entity) { return TEX; }

    @Override
    protected void scale(VexEntity entity, MatrixStack matrices, float amount) {
        super.scale(entity, matrices, amount);
        matrices.scale(3.0f, 3.0f, 3.0f);
    }
}
