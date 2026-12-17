package dev.moon.modules;

import dev.moon.Category;
import dev.moon.Module;
import dev.moon.setting.BoolSetting;

public class Hud extends Module {
    public final BoolSetting watermark = add(new BoolSetting("Watermark", true));
    public final BoolSetting fps = add(new BoolSetting("FPS", true));
    public final BoolSetting coords = add(new BoolSetting("Coordinates", true));
    public final BoolSetting moduleList = add(new BoolSetting("Module list", true));

    public Hud() {
        super("HUD", Category.CLIENT, -1);
    }
}
