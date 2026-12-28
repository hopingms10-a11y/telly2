package com.example.telly;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public class TellyMod implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        System.out.println("[TellyBridge] Client mod initialized for Minecraft 1.21.11");

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            // future mod logic goes here
        });
    }
}
