package com.ghostprank;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

public class GhostPrank implements ModInitializer {
    public static final String MOD_ID = "ghostprank";

    @Override
    public void onInitialize() {
        ModEntities.register();
        ModItems.register();
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> Story.onJoin(handler.player));
    }
}
