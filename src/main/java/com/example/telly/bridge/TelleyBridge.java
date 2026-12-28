package com.example.telly.bridge;

import com.example.telly.movement.MovementHandler;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

public class TelleyBridge {

    private static boolean enabled = false;

    // per-jump state
    private static boolean inJump = false;
    private static int airTicks = 0;
    private static float baseYaw = 0f;
    private static float basePitch = 0f;
    private static int cooldown = 0;

    public static void toggle() {
        enabled = !enabled;
        if (!enabled) reset();
    }

    public static boolean isEnabled() {
        return enabled;
    }

    private static void reset() {
        inJump = false;
        airTicks = 0;
        cooldown = 0;
    }

    // Har client tick par TellyMod.java se call hota hai
    public static void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null || client.options == null) return;

        if (cooldown > 0) {
            cooldown--;
            return;
        }

        boolean onGround = player.isOnGround();

        if (onGround) {
            if (inJump) {
                // landed -> original view wapas, agle jump ke liye forward hold
                player.setYaw(baseYaw);
                player.setPitch(basePitch);
                inJump = false;
                airTicks = 0;
            }
            MovementHandler.applyKeys(client, 1f, 0f, true, true);
            return;
        }

        // hawa mein: jump start hua -> yaw yaad karo, look back + look down
        if (!inJump) {
            inJump = true;
            airTicks = 0;
            baseYaw = player.getYaw();
            basePitch = player.getPitch();
            player.setYaw(baseYaw + 180f);
            player.setPitch(75f);
        }

        airTicks++;

        // 2 ticks baad crosshair target update ho chuka hota hai -> place
        if (airTicks == 2) {
            tryPlace(client, player);
            cooldown = 3;
        }
    }

    private static void tryPlace(MinecraftClient client, ClientPlayerEntity player) {
        if (client.interactionManager == null) return;

        HitResult hit = client.crosshairTarget;
        if (hit == null || hit.getType() != HitResult.Type.BLOCK) return;
        if (!(hit instanceof BlockHitResult blockHit)) return;

        client.interactionManager.interactBlock(player, Hand.MAIN_HAND, blockHit);
    }
}
