
package ru.xuipenic.minevisuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class VisualsScreen extends Screen {
    private static final int EMERALD = 0xFF35D07F;
    private static final int MUTED = 0xFF9BB9A8;

    public VisualsScreen() {
        super(Text.literal("MINE VISUALS 100"));
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        int top = Math.max(48, this.height / 2 - 65);
        int buttonWidth = 230;
        int x = center - buttonWidth / 2;

        addDrawableChild(ButtonWidget.builder(toggleText("FPS HUD", VisualSettings.showFps), button -> {
            VisualSettings.showFps = !VisualSettings.showFps;
            VisualSettings.save();
            button.setMessage(toggleText("FPS HUD", VisualSettings.showFps));
        }).dimensions(x, top, buttonWidth, 20).build());

        addDrawableChild(ButtonWidget.builder(toggleText("Координаты", VisualSettings.showCoordinates), button -> {
            VisualSettings.showCoordinates = !VisualSettings.showCoordinates;
            VisualSettings.save();
            button.setMessage(toggleText("Координаты", VisualSettings.showCoordinates));
        }).dimensions(x, top + 25, buttonWidth, 20).build());

        addDrawableChild(ButtonWidget.builder(toggleText("Часы", VisualSettings.showClock), button -> {
            VisualSettings.showClock = !VisualSettings.showClock;
            VisualSettings.save();
            button.setMessage(toggleText("Часы", VisualSettings.showClock));
        }).dimensions(x, top + 50, buttonWidth, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), button -> close())
                .dimensions(x, top + 82, buttonWidth, 20).build());
    }

    private Text toggleText(String name, boolean enabled) {
        return Text.literal(name + ": " + (enabled ? "ВКЛ" : "ВЫКЛ"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);

        context.fill(0, 0, this.width, this.height, 0xB908120D);

        int panelWidth = 300;
        int panelHeight = 225;
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;

        context.fill(left, top, left + panelWidth, top + panelHeight, 0xF012211A);
        context.fill(left, top, left + panelWidth, top + 2, EMERALD);

        context.drawCenteredTextWithShadow(
                this.textRenderer, "MINE VISUALS 100",
                this.width / 2, top + 13, EMERALD
        );

        context.drawCenteredTextWithShadow(
                this.textRenderer, "EMERALD EDITION  •  COSMETIC HUD",
                this.width / 2, top + 29, MUTED
        );

        context.drawCenteredTextWithShadow(
                this.textRenderer, "Right Shift — открыть / закрыть",
                this.width / 2, top + panelHeight - 19, MUTED
        );

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
