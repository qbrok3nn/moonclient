package dev.moon.modules;

import dev.moon.Category;
import dev.moon.Module;
import dev.moon.setting.NumSetting;
import org.lwjgl.glfw.GLFW;

public class Fly extends Module {
    private final NumSetting speed = add(new NumSetting("Speed", 2.0, 0.5, 10.0, 0.5));

    public Fly() {
        super("Fly", Category.MOVEMENT, GLFW.GLFW_KEY_R);
    }

    @Override
    public void onTick() {
        var p = mc.player;
        if (p == null) return;
        var abilities = p.getAbilities();
        abilities.allowFlying = true;
        abilities.flying = true;
        abilities.setFlySpeed(0.05f * (float) speed.value);
    }

    @Override
    protected void onDisable() {
        var p = mc.player;
        if (p == null) return;
        var abilities = p.getAbilities();
        abilities.setFlySpeed(0.05f);
        if (!p.isCreative() && !p.isSpectator()) {
            abilities.flying = false;
            abilities.allowFlying = false;
        }
    }
}
