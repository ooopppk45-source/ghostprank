package com.ghostprank;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class HauntedLanternItem extends Item {
    public HauntedLanternItem(Settings settings) { super(settings); }

    @Override
    public boolean hasGlint(ItemStack stack) { return true; }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (!(world instanceof ServerWorld sw) || !(player instanceof ServerPlayerEntity sp)) {
            return TypedActionResult.success(stack, world.isClient);
        }
        if (!Story.canSummon(sp)) {
            sp.sendMessage(Text.literal("ตะเกียงยังเฉยๆ... ลองเปิดสมุดบันทึกผีดูก่อน").formatted(Formatting.GRAY), true);
            return TypedActionResult.fail(stack);
        }
        BossGhostEntity boss = ModEntities.BOSS_GHOST.create(sw);
        if (boss == null) return TypedActionResult.fail(stack);
        boss.refreshPositionAndAngles(sp.getX(), sp.getY() + 4, sp.getZ(), sp.getYaw(), 0);
        sw.spawnEntity(boss);
        Story.onBossSummoned(sp);
        if (!sp.isCreative()) stack.decrement(1);
        return TypedActionResult.success(stack, false);
    }
}
