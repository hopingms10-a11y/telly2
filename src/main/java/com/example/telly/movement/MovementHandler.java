package com.example.telly.movement;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;

public class MovementHandler {

    // purani telly curves (rotation ke liye reference)
    public static final float[] YAW_CURVE = {
            91.68f, 98.88f, 78.94f, 37.45f, 1.61f, -21.69f, -33.98f,
            -35.80f, -34.64f, -33.85f, -33.06f, -31.55f, -29.26f, -26.65f,
            -24.19f, -21.07f, -18.84f, -17.06f, -8.87f, 2.61f, 41.94f
    };

    public static final float[] PITCH_CURVE = {
            64.31f, 59.95f, 60.57f, 61.46f, 60.64f, 58.89f, 56.91f,
            56.63f, 58.65f, 61.63f, 64.20f, 66.74f, 68.69f, 70.64f,
            73.01f, 75.37f, 77.46f, 78.56f, 78.90f, 77.22f, 72.25f
    };

    // client keybinds ko script se press/release karne ka helper
    public static void applyKeys(MinecraftClient client, float forward, float strafe,
                                 boolean jump, boolean sprint) {
        if (client.options == null) return;

        KeyBinding fwd   = client.options.forwardKey;
        KeyBinding back  = client.options.backKey;
        KeyBinding left  = client.options.leftKey;
        KeyBinding right = client.options.rightKey;
        KeyBinding jmp   = client.options.jumpKey;
        KeyBinding spr   = client.options.sprintKey;

        fwd.setPressed(forward > 0.05f);
        back.setPressed(forward < -0.05f);
        left.setPressed(strafe > 0.05f);
        right.setPressed(strafe < -0.05f);
        jmp.setPressed(jump);
        spr.setPressed(sprint);
    }

    public static void releaseKeys(MinecraftClient client) {
        applyKeys(client, 0f, 0f, false, false);
    }

    public static float curveYaw(int i) {
        return YAW_CURVE[Math.floorMod(i, YAW_CURVE.length)];
    }

    public static float curvePitch(int i) {
        return PITCH_CURVE[Math.floorMod(i, PITCH_CURVE.length)];
    }
}
