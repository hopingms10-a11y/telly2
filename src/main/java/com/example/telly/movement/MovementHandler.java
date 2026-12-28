package com.example.telly.movement;

import com.example.telly.TellyMod;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.client.*;
import net.minecraft.client.*;
import net.minecraft.util.*;
import org.lwjgl.glfw.*;

public class MovementHandler implements KeyHandler {

    // movement state
    private boolean forward = false;
    private boolean back = false;
    private boolean left = false;
    private boolean right = false;
    private boolean jumping = false;
    private boolean sprinting = false;

    private int phase = 0;
    private final int[] yawCurve = {91, 98, 78, 37, 1, -21, -33, -35, -34, -33, -33, -31, -29, -26, -24, -21, -18, -17, -8, 2, 41};
    private final float[] pitchCurve = {64, 59, 60, 61, 60, 58, 56, 56, 58, 61, 64, 66, 68, 70, 73, 75, 77, 78, 78, 77, 72};

    public MovementHandler() {
        // register movement keybinds
        KeyBinding kbForward = new KeyBinding("moveForward", GLFW_KEY_W, "key.categories.movement");
        KeyBinding kbBack = new KeyBinding("moveBack", GLFW_KEY_S, "key.categories.movement");
        KeyBinding kbLeft = new KeyBinding("moveLeft", GLFW_KEY_A, "key.categories.movement");
        KeyBinding kbRight = new KeyBinding("moveRight", GLFW_KEY_D, "key.categories.movement");
        KeyBinding kbJump = new KeyBinding("jump", GLFW_KEY_SPACE, "key.categories.jump");
        KeyBinding kbSprint = new KeyBinding("sprint", GLFW_KEY_LEFT_SHIFT, "key.categories.sprint");

        ClientRegistry.registerKeyBinding(kbForward);
        ClientRegistry.registerKeyBinding(kbBack);
        ClientRegistry.registerKeyBinding(kbLeft);
        ClientRegistry.registerKeyBinding(kbRight);
        ClientRegistry.registerKeyBinding(kbJump);
        ClientRegistry.registerKeyBinding(kbSprint);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null) return;

        // apply movement inputs based on bridge phase
        applyMovementPhase();

        // smooth rotation updates
        updateSmoothRotation();
    }

    private void applyMovementPhase() {
        // simple phase-based movement for bridging
        // phase 0-1: sprint, phase 2-3: forward, etc.
        // this is a simplified version - real implementation would use curves
        
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world == null) return;

        // set movement based on current bridging phase
        if (phase < 10) {
            // early bridge phase: forward + strafe
            forward = true;
            sprinting = (phase % 2 == 0);
        } else if (phase < 20) {
            // late bridge phase: adjust direction
            forward = (phase % 2 == 0);
            left = !forward;
        } else {
            // reset after long bridge
            forward = false;
            back = false;
            left = false;
            right = false;
            phase = -1; // reset
        }
    }

    private void updateSmoothRotation() {
        // gradual yaw/pitch change for natural bridge movement
        // uses simple interpolation toward target
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null) return;

        // small yaw adjustment to maintain direction
        float targetYaw = mc.player.rotationYaw;
        if (forward) targetYaw += 0.5f;
        if (left) targetYaw -= 0.5f;
        if (right) targetYaw += 0.5f;

        // smooth toward target (simple lerp)
        mc.player.setAngles(
            mc.player.prevRotationYaw + (targetYaw - mc.player.prevRotationYaw) * 0.1f,
            mc.player.rotationPitch
        );
    }

    // key handler
    @Override
    public void keyPressed(int keyCode, int scanCode, int modifiers) {
        // not using direct key events - using state based on phase
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        return false;
    }
}
