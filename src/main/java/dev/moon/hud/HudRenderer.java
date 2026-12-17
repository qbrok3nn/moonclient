package dev.moon.hud;

import dev.moon.Module;
import dev.moon.MoonClient;
import dev.moon.modules.Hud;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HudRenderer {
    public static int rainbow(int offset) {
        float hue = (((System.currentTimeMillis() / 20L) + offset) % 360L) / 360f;
        return 0xFF000000 | MathHelper.hsvToRgb(hue, 0.55f, 1.0f);
    }

    public static void render(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;

        Hud hud = MoonClient.get(Hud.class);
        if (hud == null || !hud.isEnabled()) return;

        TextRenderer tr = mc.textRenderer;
        int y = 4;

        if (hud.watermark.value) {
            ctx.drawTextWithShadow(tr, "Moon", 4, y, rainbow(0));
            ctx.drawTextWithShadow(tr, " Client", 4 + tr.getWidth("Moon"), y, 0xFFFFFFFF);
            y += 11;
        }
        if (hud.fps.value) {
            ctx.drawTextWithShadow(tr, "FPS " + mc.getCurrentFps(), 4, y, 0xFFCCCCCC);
            y += 11;
        }
        if (hud.coords.value) {
            String xyz = String.format(Locale.ROOT, "XYZ %.1f %.1f %.1f",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ());
            ctx.drawTextWithShadow(tr, xyz, 4, y, 0xFFCCCCCC);
        }

        if (hud.moduleList.value) {
            List<Module> active = new ArrayList<>();
            for (Module m : MoonClient.MODULES) {
                if (m.isEnabled() && m != hud) active.add(m);
            }
            active.sort((a, b) -> tr.getWidth(b.name) - tr.getWidth(a.name));

            int right = ctx.getScaledWindowWidth() - 4;
            int ly = 4;
            int i = 0;
            for (Module m : active) {
                int w = tr.getWidth(m.name);
                int color = rainbow(i * 25);
                ctx.fill(right - w - 3, ly - 1, right + 1, ly + 10, 0x90000000);
                ctx.fill(right + 1, ly - 1, right + 3, ly + 10, color);
                ctx.drawTextWithShadow(tr, m.name, right - w, ly, color);
                ly += 11;
                i++;
            }
        }
    }
}
