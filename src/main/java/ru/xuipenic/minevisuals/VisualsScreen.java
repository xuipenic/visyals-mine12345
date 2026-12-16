
package ru.xuipenic.minevisuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class VisualsScreen extends Screen {

    private static final int EMERALD = 0xFF35D07F;
    private static final int MUTED = 0xFF9BB9A8;
    private static final int PANEL = 0xF012211A;

    public VisualsScreen() {
        super(Text.literal("MINE VISUALS 100"));
    }

    @Override
    protected void init() {
        int panelWidth = 350;
        int panelHeight = 260;

        int left = (width - panelWidth) / 2;
        int top = (height - panelHeight) / 2;

        int buttonWidth = 155;
        int leftX = left + 15;
        int rightX = left + 180;
        int startY = top + 48;

        addToggle("FPS HUD", VisualSettings::showFps,
                v -> VisualSettings.showFps = v, leftX, startY);

        addToggle("Координаты", () -> VisualSettings.showCoordinates,
                v -> VisualSettings.showCoordinates = v, rightX, startY);

        addToggle("Часы", () -> VisualSettings.showClock,
                v -> VisualSettings.showClock = v, leftX, startY + 25);

        addToggle("Здоровье", () -> VisualSettings.showHealth,
                v -> VisualSettings.showHealth = v, rightX, startY + 25);

        addToggle("Броня", () -> VisualSettings.showArmor,
                v -> VisualSettings.showArmor = v, leftX, startY + 50);

        addToggle("Голод", () -> VisualSettings.showHunger,
                v -> VisualSettings.showHunger = v, rightX, startY + 50);

        addToggle("Опыт", () -> VisualSettings.showExperience,
                v -> VisualSettings.showExperience = v, leftX, startY + 75);

        addToggle("Компас", () -> VisualSettings.showDirection,
                v -> VisualSettings.showDirection = v, rightX, startY + 75);

        addToggle("Биом", () -> VisualSettings.showBiome,
                v -> VisualSettings.showBiome = v, leftX, startY + 100);

        addToggle("Погода", () -> VisualSettings.showWeather,
                v -> VisualSettings.showWeather = v, rightX, startY + 100);

        addToggle("Время мира", () -> VisualSettings.showWorldTime,
                v -> VisualSettings.showWorldTime = v, leftX, startY + 125);

        addDrawableChild(
                ButtonWidget.builder(Text.literal("ЗАКРЫТЬ"), button -> close())
                        .dimensions(left + 15, top + 205, 320, 22)
                        .build()
        );
    }

    private void addToggle(
            String name,
            Supplier<Boolean> getter,
            Consumer<Boolean> setter,
            int x,
            int y
    ) {
        ButtonWidget button = ButtonWidget.builder(
                toggleText(name, getter.get()),
                b -> {
                    boolean newValue = !getter.get();
                    setter.accept(newValue);
                    VisualSettings.save();
                    b.setMessage(toggleText(name, newValue));
                }
        ).dimensions(x, y, 155, 20).build();

        addDrawableChild(button);
    }

    private Text toggleText(String name, boolean enabled) {
        return Text.literal(name + "  " + (enabled ? "§aON" : "§cOFF"));
    }

    @Override
    public void render(
            DrawContext context,
            int mouseX,
            int mouseY,
            float delta
    ) {
        this.renderBackground(context, mouseX, mouseY, delta);

        context.fill(0, 0, width, height, 0xB908120D);

        int panelWidth = 350;
        int panelHeight = 260;

        int left = (width - panelWidth) / 2;
        int top = (height - panelHeight) / 2;

        context.fill(left, top, left + panelWidth,
                top + panelHeight, PANEL);

        context.fill(left, top, left + panelWidth,
                top + 3, EMERALD);

        context.drawCenteredTextWithShadow(
                textRenderer,
                "MINE VISUALS 100",
                width / 2,
                top + 12,
                EMERALD
        );

        context.drawCenteredTextWithShadow(
                textRenderer,
                "EMERALD EDITION",
                width / 2,
                top + 29,
                MUTED
        );

        context.drawCenteredTextWithShadow(
                textRenderer,
                "RIGHT SHIFT - OPEN / CLOSE",
                width / 2,
                top + 238,
                MUTED
        );

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
