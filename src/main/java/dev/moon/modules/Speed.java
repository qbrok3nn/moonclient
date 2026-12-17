package dev.moon.modules;

import dev.moon.Category;
import dev.moon.Module;
import dev.moon.setting.NumSetting;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class Speed extends Module {
    private final NumSetting multiplier = add(new NumSetting("Multiplier", 1.15, 1.0, 1.6, 0.05));

    public Speed() {
        super("Speed", Category.MOVEMENT, GLFW.GLFW_KEY_V);
    }

    @Override
    public void onTick() {
        var p = mc.player;
        if (p == null || !p.isOnGround() || p.isSneaking()) return;
        if (p.input.movementForward == 0 && p.input.movementSideways == 0) return;

        Vec3d v = p.getVelocity();
        p.setVelocity(v.x * multiplier.value, v.y, v.z * multiplier.value);
    }
}
