package dev.moon.gui;

import dev.moon.Category;
import dev.moon.Module;
import dev.moon.MoonClient;
import dev.moon.hud.HudRenderer;
import dev.moon.setting.BoolSetting;
import dev.moon.setting.NumSetting;
import dev.moon.setting.Setting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ClickGui extends Screen {
    private static final int W = 112, HEAD = 16, ROW = 14, SROW = 12;

    private static final class Panel {
        final Category cat;
        int x, y;
        boolean open = true;

        Panel(Category cat, int x, int y) {
            this.cat = cat;
            this.x = x;
            this.y = y;
        }
    }

    private static final List<Panel> PANELS = new ArrayList<>();

    static {
        int x = 14;
        for (Category c : Category.values()) {
            PANELS.add(new Panel(c, x, 14));
            x += W + 10;
        }
    }

    private Panel dragPanel;
    private int dragX, dragY;
    private NumSetting dragSlider;
    private int sliderX;
    private Module binding;

    public ClickGui() {
        super(Text.literal("Moon Client"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void setSlider(NumSetting s, int x, double mx) {
        double t = Math.max(0, Math.min(1, (mx - x) / W));
        s.set(s.min + t * (s.max - s.min));
    }

    private String keyLabel(Module m) {
        if (m.key == -1) return "";
        return "[" + InputUtil.fromKeyCode(m.key, 0).getLocalizedText().getString() + "]";
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0x88000000);

        for (Panel p : PANELS) {
            int y = p.y;
            ctx.fill(p.x, y, p.x + W, y + HEAD, 0xFF5B3FD6);
            ctx.drawTextWithShadow(textRenderer, p.cat.label, p.x + 5, y + 4, 0xFFFFFFFF);
            ctx.drawTextWithShadow(textRenderer, p.open ? "-" : "+",
                    p.x + W - 10, y + 4, 0xFFFFFFFF);
            y += HEAD;
            if (!p.open) continue;

            for (Module m : MoonClient.inCategory(p.cat)) {
                boolean hover = in(mx, my, p.x, y, W, ROW);
                int bg = m.isEnabled() ? 0xFF3A2F7A : (hover ? 0xFF2A2A33 : 0xFF1B1B22);
                ctx.fill(p.x, y, p.x + W, y + ROW, bg);
                ctx.drawTextWithShadow(textRenderer, m.name, p.x + 5, y + 3,
                        m.isEnabled() ? HudRenderer.rainbow(y * 3) : 0xFFDDDDDD);
                String right = binding == m ? "[...]" : keyLabel(m);
                if (!right.isEmpty()) {
                    ctx.drawTextWithShadow(textRenderer, right,
                            p.x + W - 5 - textRenderer.getWidth(right), y + 3, 0xFF8888AA);
                }
                y += ROW;

                if (m.expanded) {
                    for (Setting s : m.settings) {
                        ctx.fill(p.x, y, p.x + W, y + SROW, 0xFF121217);
                        if (s instanceof BoolSetting b) {
                            ctx.drawTextWithShadow(textRenderer, b.name, p.x + 8, y + 2, 0xFFBBBBBB);
                            String v = b.value ? "ON" : "OFF";
                            ctx.drawTextWithShadow(textRenderer, v,
                                    p.x + W - 5 - textRenderer.getWidth(v), y + 2,
                                    b.value ? 0xFF66FF88 : 0xFFFF6666);
                        } else if (s instanceof NumSetting n) {
                            double t = (n.value - n.min) / (n.max - n.min);
                            ctx.fill(p.x, y, p.x + (int) (W * t), y + SROW, 0xFF3A2F7A);
                            ctx.drawTextWithShadow(textRenderer, n.name, p.x + 8, y + 2, 0xFFDDDDDD);
                            String v = String.format(Locale.ROOT, "%.2f", n.value);
                            ctx.drawTextWithShadow(textRenderer, v,
                                    p.x + W - 5 - textRenderer.getWidth(v), y + 2, 0xFFFFFFFF);
                        }
                        y += SROW;
                    }
                }
            }
        }

        String hint = "LMB toggle | RMB settings | MMB bind (Backspace = unbind) | RShift close";
        ctx.drawTextWithShadow(textRenderer, hint,
                (width - textRenderer.getWidth(hint)) / 2, height - 14, 0xFF9999BB);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (Panel p : PANELS) {
            int y = p.y;
            if (in(mx, my, p.x, y, W, HEAD)) {
                if (button == 0) {
                    dragPanel = p;
                    dragX = (int) mx - p.x;
                    dragY = (int) my - p.y;
                } else if (button == 1) {
                    p.open = !p.open;
                }
                return true;
            }
            y += HEAD;
            if (!p.open) continue;

            for (Module m : MoonClient.inCategory(p.cat)) {
                if (in(mx, my, p.x, y, W, ROW)) {
                    if (button == 0) m.toggle();
                    else if (button == 1) m.expanded = !m.expanded;
                    else if (button == 2) binding = m;
                    return true;
                }
                y += ROW;

                if (m.expanded) {
                    for (Setting s : m.settings) {
                        if (in(mx, my, p.x, y, W, SROW)) {
                            if (button == 0) {
                                if (s instanceof BoolSetting b) {
                                    b.toggle();
                                } else if (s instanceof NumSetting n) {
                                    dragSlider = n;
                                    sliderX = p.x;
                                    setSlider(n, sliderX, mx);
                                }
                            }
                            return true;
                        }
                        y += SROW;
                    }
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragPanel != null) {
            dragPanel.x = (int) mx - dragX;
            dragPanel.y = (int) my - dragY;
            return true;
        }
        if (dragSlider != null) {
            setSlider(dragSlider, sliderX, mx);
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragPanel = null;
        dragSlider = null;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (binding != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                // cancel
            } else if (keyCode == GLFW.GLFW_KEY_BACKSPACE || keyCode == GLFW.GLFW_KEY_DELETE) {
                binding.key = -1;
            } else {
                binding.key = keyCode;
            }
            binding = null;
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
