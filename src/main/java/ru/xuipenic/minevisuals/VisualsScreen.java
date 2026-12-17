
package ru.xuipenic.minevisuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class VisualsScreen extends Screen {

    private static final int GREEN = 0xFF36E58B;
    private static final int DARK = 0xFF07110C;
    private static final int PANEL = 0xFF102019;
    private static final int CARD = 0xFF172B20;
    private static final int MUTED = 0xFF91B5A0;

    private String selectedCategory = "HUD";

    private final List<ButtonWidget> featureButtons = new ArrayList<>();

    public VisualsScreen() {
        super(Text.literal("MINE VISUALS 100"));
    }

    @Override
    protected void init() {
        featureButtons.clear();

        int left = width / 2 - 250;
        int top = height / 2 - 185;

        String[] categories = {
                "HUD", "Интерфейс", "Инвентарь",
                "Анимации", "Частицы", "Мир",
                "Звук", "Эффекты"
        };

        for (int i = 0; i < categories.length; i++) {
            String category = categories[i];

            addDrawableChild(ButtonWidget.builder(
                    Text.literal(
                            (selectedCategory.equals(category) ? "◆  " : "   ")
                                    + category
                    ),
                    button -> {
                        selectedCategory = category;
                        clearAndInit();
                    }
            ).dimensions(left + 15, top + 80 + i * 31, 135, 25).build());
        }

        TextFieldWidget search = new TextFieldWidget(
                textRenderer, left + 170, top + 65,
                310, 25, Text.literal("Поиск")
        );
        search.setPlaceholder(Text.literal("Поиск функций..."));
        addDrawableChild(search);

        addHudFeatures(left, top);

        addDrawableChild(ButtonWidget.builder(
                Text.literal("ЗАКРЫТЬ"),
                button -> close()
        ).dimensions(left + 170, top + 335, 310, 25).build());
    }

    private void addHudFeatures(int left, int top) {
        if (!selectedCategory.equals("HUD")) return;

        addFeature("FPS HUD", () -> VisualSettings.showFps,
                v -> VisualSettings.showFps = v, left, top, 0);

        addFeature("Координаты", () -> VisualSettings.showCoordinates,
                v -> VisualSettings.showCoordinates = v, left, top, 1);

        addFeature("Часы", () -> VisualSettings.showClock,
                v -> VisualSettings.showClock = v, left, top, 2);

        addFeature("Здоровье", () -> VisualSettings.showHealth,
                v -> VisualSettings.showHealth = v, left, top, 3);

        addFeature("Броня", () -> VisualSettings.showArmor,
                v -> VisualSettings.showArmor = v, left, top, 4);

        addFeature("Голод", () -> VisualSettings.showHunger,
                v -> VisualSettings.showHunger = v, left, top, 5);

        addFeature("Опыт", () -> VisualSettings.showExperience,
                v -> VisualSettings.showExperience = v, left, top, 6);

        addFeature("Компас", () -> VisualSettings.showDirection,
                v -> VisualSettings.showDirection = v, left, top, 7);

        addFeature("Биом", () -> VisualSettings.showBiome,
                v -> VisualSettings.showBiome = v, left, top, 8);

        addFeature("Погода", () -> VisualSettings.showWeather,
                v -> VisualSettings.showWeather = v, left, top, 9);

        addFeature("Время мира", () -> VisualSettings.showWorldTime,
                v -> VisualSettings.showWorldTime = v, left, top, 10);
    }

    private void addFeature(
            String name,
            Supplier<Boolean> getter,
            Consumer<Boolean> setter,
            int left,
            int top,
            int index
    ) {
        int column = index % 2;
        int row = index / 2;

        int x = left + 170 + column * 160;
        int y = top + 112 + row * 35;

        ButtonWidget button = ButtonWidget.builder(
                featureText(name, getter.get()),
                b -> {
                    boolean value = !getter.get();
                    setter.accept(value);
                    VisualSettings.save();
                    b.setMessage(featureText(name, value));
                }
        ).dimensions(x, y, 150, 27).build();

        featureButtons.add(button);
        addDrawableChild(button);
    }

    private Text featureText(String name, boolean enabled) {
        return Text.literal(
                name + "   " + (enabled ? "§a● ON" : "§7○ OFF")
        );
    }

    @Override
    public void render(
            DrawContext context,
            int mouseX,
            int mouseY,
            float delta
    ) {
        context.fill(0, 0, width, height, 0xE6000804);

        int left = width / 2 - 250;
        int top = height / 2 - 185;

        // Main window
        context.fill(left, top, left + 500, top + 370, DARK);

        // Emerald borders
        context.fill(left, top, left + 500, top + 3, GREEN);
        context.fill(left, top, left + 3, top + 370, GREEN);

        // Sidebar
        context.fill(
                left + 10, top + 65,
                left + 155, top + 345,
                PANEL
        );

        // Main content
        context.fill(
                left + 165, top + 100,
                left + 490, top + 325,
                PANEL
        );

        // Feature cards
        if (selectedCategory.equals("HUD")) {
            for (int i = 0; i < 11; i++) {
                int column = i % 2;
                int row = i / 2;

                int x = left + 170 + column * 160;
                int y = top + 108 + row * 35;

                context.fill(
                        x - 3, y - 2,
                        x + 153, y + 29,
                        CARD
                );

                context.fill(
                        x - 3, y - 2,
                        x, y + 29,
                        GREEN
                );
            }
        }

        // Header
        context.drawTextWithShadow(
                textRenderer,
                "MINE VISUALS 100",
                left + 17, top + 17,
                GREEN
        );

        context.drawTextWithShadow(
                textRenderer,
                "EMERALD PREMIUM 2.0",
                left + 17, top + 36,
                MUTED
        );

        context.drawTextWithShadow(
                textRenderer,
                "НАСТРОЙКИ",
                left + 170, top + 42,
                GREEN
        );

        context.drawTextWithShadow(
                textRenderer,
                "Категория: " + selectedCategory,
                left + 170, top + 91,
                MUTED
        );

        context.drawTextWithShadow(
                textRenderer,
                "MINE VISUALS  •  EMERALD EDITION",
                left + 170, top + 355,
                MUTED
        );

        if (!selectedCategory.equals("HUD")) {
            context.drawCenteredTextWithShadow(
                    textRenderer,
                    "ФУНКЦИИ ЭТОЙ КАТЕГОРИИ СКОРО ПОЯВЯТСЯ",
                    left + 327,
                    top + 205,
                    MUTED
            );
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
