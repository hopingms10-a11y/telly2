package com.example.telly.bridge;

import com.example.telly.TellyMod;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.client.*;
import net.fabricmc.fabric.api.client.keybinding.v1.*;
import net.minecraft.client.*;
import net.minecraft.util.*;
import net.minecraft.world.*;
import org.lwjgl.glfw.*;

import java.util.*;

public class TelleyBridge implements KeyHandler {

    // state tracking
    private boolean isJumping = false;
    private float lastYaw = 0;
    private float bridgeYaw = 0;
    private int placeCooldown = 0;
    
    // bridge settings
    private static final int BRIDGE_BLOCK = 46; // stone by default
    private boolean autoBridge = false;

    public TelleyBridge() {
        // register keybind - 'B' key for toggling auto-bridge
        KeyBinding kb = new KeyBinding("autoBridge", GLFW_KEY_B, "key.categories.movement");
        ClientRegistry.registerKeyBinding(kb);
        KeyBinding.setKeyBindingState(kb, false);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null) return;

        // check if key pressed
        if (KeyBinding.isKeyPressed()) {
            autoBridge = !autoBridge;
            KeyBinding.setKeyBindingState(KeyBinding.getKeyBinding("autoBridge"), false);
        }

        if (!autoBridge) return;

        // check if player is on ground and not already jumping
        if (mc.player.onGround && !isJumping) {
            // check if looking at diagonal face (activation logic simplified)
            if (canPlaceBridge()) {
                placeBridgeBlock();
            }
        }

        // track rotation for bridge
        if (mc.player.isInAir()) {
            isJumping = true;
            bridgeYaw = mc.player.rotationYaw;
        }

        if (mc.player.onGround && isJumping) {
            isJumping = false;
            // reset after landing
        }
    }

    private boolean canPlaceBridge() {
        // simplified: check if player is looking at a replaceable block below
        Minecraft mc = Minecraft.getMinecraft();
        RayTraceResult ray = mc.objectMouseOver;
        if (ray == null || ray.typeOfHit != RayTraceResult.Type.BLOCK) return false;
        
        BlockPos pos = ray.getBlockPos();
        Block block = mc.world.getBlockState(pos).getBlock();
        return block.isReplaceable(mc.world, pos);
    }

    private void placeBridgeBlock() {
        Minecraft mc = Minecraft.getMinecraft();
        if (placeCooldown > 0) {
            placeCooldown--;
            return;
        }

        // get player inventory for stone/selected block
        ItemStack stack = mc.player.inventory.getStackInSlot(0);
        if (stack.isEmpty()) return;
        
        // try to place block below player forward
        BlockPos pos = new BlockPos(mc.player.posX, mc.player.posY - 1, mc.player.posZ);
        if (mc.world.getBlockState(pos).isAir()) {
            // place block
            mc.world.setBlockState(pos, mc.world.getBlockState(pos).getBlock().getDefaultState());
            placeCooldown = 5; // prevent spamming
        }
    }

    // key handler implementation
    @Override
    public void keyPressed(int keyCode, int scanCode, int modifiers) {
        // handled in onClientTick
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        return false;
    }
}
