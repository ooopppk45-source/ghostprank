package com.ghostprank;

import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.UUID;

/**
 * เนื้อเรื่อง "ผีป่วนเมือง"
 * stage 1 = ตามกำจัดผีป่วน 5 ตัว | 2 = ทำตะเกียงผี | 3 = เรียกและสู้บอส | 4 = จบเรื่อง
 */
public class Story {
    public static final int KILL_GOAL = 5;

    private static void say(ServerPlayerEntity p, String s, Formatting f) {
        p.sendMessage(Text.literal(s).formatted(f), false);
    }

    public static void onJoin(ServerPlayerEntity p) {
        StoryState st = StoryState.get(p.getServer());
        UUID id = p.getUuid();
        if (st.stage(id) != 0) return;
        st.setStage(id, 1);
        p.giveItemStack(new ItemStack(ModItems.DIARY));
        say(p, "━━ บทที่ 1: ผีขี้เหงา ━━", Formatting.GOLD);
        say(p, "หมู่บ้านนี้เคยเงียบสงบ จนกระทั่ง 'ราชาผีจอมกวน' ตื่นขึ้นมาเพราะเบื่อมากๆ", Formatting.WHITE);
        say(p, "มันส่งลูกน้อง 'ผีป่วน' มาแกล้งชาวบ้านทุกคืน คุณได้รับ 'สมุดบันทึกผี' มา", Formatting.WHITE);
        say(p, "ภารกิจ: กำจัดผีป่วนให้ครบ " + KILL_GOAL + " ตัว (คลิกขวาที่สมุดเพื่อดูคำใบ้)", Formatting.YELLOW);
    }

    public static void onGhostKilled(ServerPlayerEntity p) {
        StoryState st = StoryState.get(p.getServer());
        UUID id = p.getUuid();
        if (st.stage(id) != 1) return;
        int k = st.kills(id) + 1;
        st.setKills(id, k);
        p.sendMessage(Text.literal("ผีป่วนที่กำจัดแล้ว: " + k + "/" + KILL_GOAL).formatted(Formatting.AQUA), true);
        if (k >= KILL_GOAL) {
            st.setStage(id, 2);
            say(p, "━━ บทที่ 2: ตะเกียงเรียกผี ━━", Formatting.GOLD);
            say(p, "สมุดบันทึกเรืองแสง: 'ราชาผีเริ่มโมโหแล้ว... ถึงเวลาไปหามันเอง'", Formatting.WHITE);
            say(p, "ภารกิจ: รวบรวม 'ของเหลวผี' 8 ชิ้น แล้วคราฟต์ 'ตะเกียงผีสิง'", Formatting.YELLOW);
            say(p, "สูตร: ล้อมตะเกียงวิญญาณ (Soul Lantern) ด้วยของเหลวผี 8 ช่อง", Formatting.GRAY);
        }
    }

    public static boolean canSummon(ServerPlayerEntity p) {
        return StoryState.get(p.getServer()).stage(p.getUuid()) >= 2;
    }

    public static void onBossSummoned(ServerPlayerEntity p) {
        StoryState st = StoryState.get(p.getServer());
        if (st.stage(p.getUuid()) < 3) st.setStage(p.getUuid(), 3);
        say(p, "━━ บทที่ 3: ศึกกับราชาผี ━━", Formatting.GOLD);
        say(p, "[ราชาผี] ใครมาจุดตะเกียงปลุกข้า?! ...ดีเลย ข้าเหงาพอดี!", Formatting.DARK_PURPLE);
    }

    public static void onBossKilled(ServerPlayerEntity p) {
        StoryState st = StoryState.get(p.getServer());
        st.setStage(p.getUuid(), 4);
        say(p, "━━ บทจบ: ผีที่แค่อยากมีเพื่อน ━━", Formatting.GOLD);
        say(p, "[ราชาผี] เออ... แพ้แล้ว สนุกดีนะ ขอบใจที่เล่นด้วย", Formatting.DARK_PURPLE);
        say(p, "[ราชาผี] จริงๆ ข้าแค่อยากให้ใครสักคนคุยด้วย ไว้เจอกันใหม่คืนหน้านะ!", Formatting.DARK_PURPLE);
        say(p, "ชาวบ้านกลับมานอนหลับสบาย และคุณได้ 'ดาบผีกวน' เป็นของที่ระลึก — จบเรื่อง", Formatting.GREEN);
    }

    public static void showHint(ServerPlayerEntity p) {
        StoryState st = StoryState.get(p.getServer());
        UUID id = p.getUuid();
        String s = switch (st.stage(id)) {
            case 1 -> "ผีป่วนยังป่วนอยู่! กำจัดแล้ว " + st.kills(id) + "/" + KILL_GOAL + " ตัว";
            case 2 -> "คราฟต์ตะเกียงผีสิง: ของเหลวผี 8 + ตะเกียงวิญญาณ 1 แล้วคลิกขวาเพื่อเรียกราชาผี";
            case 3 -> "ราชาผีอยู่ใกล้ๆ! ระวังเฟสที่ 2 และ 3 มันจะเรียกลูกน้องมาเพิ่ม";
            case 4 -> "เรื่องจบแล้ว แต่จะจุดตะเกียงใหม่เพื่อสู้ซ้ำก็ได้นะ";
            default -> "สมุดว่างเปล่า...";
        };
        p.sendMessage(Text.literal("[สมุดบันทึกผี] " + s).formatted(Formatting.YELLOW), false);
    }
}
