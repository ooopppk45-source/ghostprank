package com.ghostprank;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.world.Heightmap;

public class ModEntities {
    public static final EntityType<PrankGhostEntity> PRANK_GHOST = Registry.register(
            Registries.ENTITY_TYPE, new Identifier(GhostPrank.MOD_ID, "prank_ghost"),
            FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, PrankGhostEntity::new)
                    .dimensions(EntityDimensions.fixed(0.4f, 0.8f)).trackRangeBlocks(8).build());

    public static final EntityType<BossGhostEntity> BOSS_GHOST = Registry.register(
            Registries.ENTITY_TYPE, new Identifier(GhostPrank.MOD_ID, "boss_ghost"),
            FabricEntityTypeBuilder.create(SpawnGroup.MONSTER, BossGhostEntity::new)
                    .dimensions(EntityDimensions.fixed(1.6f, 3.0f)).trackRangeBlocks(128).build());

    public static void register() {
        FabricDefaultAttributeRegistry.register(PRANK_GHOST, PrankGhostEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(BOSS_GHOST, BossGhostEntity.createAttributes());
        SpawnRestriction.register(PRANK_GHOST, SpawnRestriction.Location.NO_RESTRICTIONS,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, HostileEntity::canSpawnInDark);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), SpawnGroup.MONSTER, PRANK_GHOST, 25, 1, 2);
    }
}
