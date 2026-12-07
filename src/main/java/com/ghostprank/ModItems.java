package com.ghostprank;

import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public class ModItems {
    public static final Item ECTOPLASM = reg("ectoplasm", new Item(new FabricItemSettings()));
    public static final Item DIARY = reg("ghost_diary", new GhostDiaryItem(new FabricItemSettings().maxCount(1)));
    public static final Item LANTERN = reg("haunted_lantern",
            new HauntedLanternItem(new FabricItemSettings().maxCount(1).rarity(Rarity.EPIC)));
    public static final Item SWORD = reg("ghost_sword", new GhostSwordItem(new FabricItemSettings().rarity(Rarity.RARE)));
    public static final Item PRANK_EGG = reg("prank_ghost_spawn_egg",
            new SpawnEggItem(ModEntities.PRANK_GHOST, 0xE8F4FF, 0x7FD6FF, new FabricItemSettings()));
    public static final Item BOSS_EGG = reg("boss_ghost_spawn_egg",
            new SpawnEggItem(ModEntities.BOSS_GHOST, 0x6A0DAD, 0xFFFFFF, new FabricItemSettings()));

    private static Item reg(String id, Item item) {
        return Registry.register(Registries.ITEM, new Identifier(GhostPrank.MOD_ID, id), item);
    }

    public static void register() {
        ItemGroup group = FabricItemGroup.builder()
                .icon(() -> new ItemStack(ECTOPLASM))
                .displayName(Text.translatable("itemGroup.ghostprank.main"))
                .entries((ctx, e) -> {
                    e.add(DIARY); e.add(ECTOPLASM); e.add(LANTERN); e.add(SWORD);
                    e.add(PRANK_EGG); e.add(BOSS_EGG);
                }).build();
        Registry.register(Registries.ITEM_GROUP, new Identifier(GhostPrank.MOD_ID, "main"), group);
    }
}
