package com.ghostprank;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** เก็บความคืบหน้าเนื้อเรื่องของผู้เล่นแต่ละคน (บันทึกลงโลก) */
public class StoryState extends PersistentState {
    private final Map<UUID, int[]> data = new HashMap<>(); // [stage, kills]

    public static StoryState get(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager()
                .getOrCreate(StoryState::fromNbt, StoryState::new, "ghostprank_story");
    }

    public int stage(UUID id) { return data.computeIfAbsent(id, k -> new int[2])[0]; }
    public int kills(UUID id) { return data.computeIfAbsent(id, k -> new int[2])[1]; }
    public void setStage(UUID id, int s) { data.computeIfAbsent(id, k -> new int[2])[0] = s; markDirty(); }
    public void setKills(UUID id, int k) { data.computeIfAbsent(id, x -> new int[2])[1] = k; markDirty(); }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        NbtList list = new NbtList();
        data.forEach((id, v) -> {
            NbtCompound c = new NbtCompound();
            c.putUuid("id", id);
            c.putInt("stage", v[0]);
            c.putInt("kills", v[1]);
            list.add(c);
        });
        nbt.put("players", list);
        return nbt;
    }

    public static StoryState fromNbt(NbtCompound nbt) {
        StoryState s = new StoryState();
        NbtList list = nbt.getList("players", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < list.size(); i++) {
            NbtCompound c = list.getCompound(i);
            s.data.put(c.getUuid("id"), new int[]{c.getInt("stage"), c.getInt("kills")});
        }
        return s;
    }
}
