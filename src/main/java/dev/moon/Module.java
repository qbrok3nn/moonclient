package dev.moon;

import dev.moon.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    protected static final MinecraftClient mc = MinecraftClient.getInstance();

    public final String name;
    public final Category category;
    public final List<Setting> settings = new ArrayList<>();

    public int key;               // GLFW key code, -1 = unbound
    public boolean expanded;      // settings opened in ClickGUI
    public boolean keyWasDown;    // edge detection for hotkeys
    private boolean enabled;

    protected Module(String name, Category category, int key) {
        this.name = name;
        this.category = category;
        this.key = key;
    }

    protected <T extends Setting> T add(T setting) {
        settings.add(setting);
        return setting;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean value) {
        if (value == enabled) return;
        enabled = value;
        if (value) onEnable(); else onDisable();
    }

    public void toggle() {
        setEnabled(!enabled);
        if (mc.player != null && category != Category.CLIENT) {
            mc.player.sendMessage(Text.literal(
                    "\u00a7b[Moon] \u00a7f" + name + (enabled ? " \u00a7aON" : " \u00a7cOFF")), true);
        }
    }

    protected void onEnable() {}
    protected void onDisable() {}
    public void onTick() {}
}
