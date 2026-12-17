package dev.moon.modules;

import dev.moon.Category;
import dev.moon.Module;
import dev.moon.setting.BoolSetting;
import org.lwjgl.glfw.GLFW;

public class Sprint extends Module {
    private final BoolSetting omni = add(new BoolSetting("Omni (all directions)", false));

    public Sprint() {
        super("Sprint", Category.MOVEMENT, GLFW.GLFW_KEY_G);
    }

    @Override
    public void onTick() {
        var p = mc.player;
        if (p == null || p.isSneaking() || p.horizontalCollision) return;
        if (p.getHungerManager().getFoodLevel() <= 6) return;

        boolean moving = omni.value
                ? (p.input.movementForward != 0 || p.input.movementSideways != 0)
                : p.input.movementForward > 0;
        if (moving) p.setSprinting(true);
    }
}
