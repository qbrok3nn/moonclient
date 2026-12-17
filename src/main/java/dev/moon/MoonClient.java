package dev.moon;

import dev.moon.gui.ClickGui;
import dev.moon.hud.HudRenderer;
import dev.moon.modules.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class MoonClient implements ClientModInitializer {
    public static final String NAME = "Moon Client";
    public static final List<Module> MODULES = new ArrayList<>();

    private KeyBinding guiKey;

    public static List<Module> inCategory(Category category) {
        List<Module> out = new ArrayList<>();
        for (Module m : MODULES) if (m.category == category) out.add(m);
        return out;
    }

    public static <T extends Module> T get(Class<T> type) {
        for (Module m : MODULES) if (type.isInstance(m)) return type.cast(m);
        return null;
    }

    @Override
    public void onInitializeClient() {
        MODULES.add(new Sprint());
        MODULES.add(new Speed());
        MODULES.add(new Fly());
        MODULES.add(new Fullbright());
        MODULES.add(new Hud());

        get(Hud.class).setEnabled(true);

        guiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.moonclient.gui", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT, "category.moonclient"));

        HudRenderCallback.EVENT.register(HudRenderer::render);

        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(MinecraftClient client) {
        while (guiKey.wasPressed()) {
            client.setScreen(new ClickGui());
        }
        if (client.player == null) return;

        long window = client.getWindow().getHandle();
        for (Module m : MODULES) {
            if (client.currentScreen == null && m.key != -1) {
                boolean down = InputUtil.isKeyPressed(window, m.key);
                if (down && !m.keyWasDown) m.toggle();
                m.keyWasDown = down;
            } else {
                m.keyWasDown = m.key != -1 && InputUtil.isKeyPressed(window, m.key);
            }
            if (m.isEnabled()) m.onTick();
        }
    }
}
