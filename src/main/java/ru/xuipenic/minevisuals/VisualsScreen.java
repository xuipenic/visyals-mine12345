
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

    private static final int GREEN = 0xFF39E58C;
    private static final int DARK = 0xFF07130E;
    private static final int PANEL = 0xFF10251A;
    private static final int MUTED = 0xFF91B5A0;

    private final List<ButtonWidget> categoryButtons = new ArrayList<>();
    private final List<ButtonWidget> featureButtons = new ArrayList<>();

    private String selectedCategory = "HUD";
    private TextFieldWidget search;

    public VisualsScreen() {
        super(Text.literal("MINE VISUALS 100"));
    }

    @Override
    protected void init() {
        categoryButtons.clear();
        featureButtons.clear();

        int center = width / 2;
        int left = center - 210;
        int top = height / 2 - 140;

        search = new TextFieldWidget(
                textRenderer, left + 145, top + 42,
                260, 22, Text.literal("Поиск")
        );
        search.setPlaceholder(Text.literal("Найти функцию..."));
        addDrawableChild(search);

        String[] categories = {
                "HUD", "Интерфейс", "Инвентарь",
                "Анимации", "Частицы", "Мир",
                "Звук", "Эффекты"
        };

        for (int i = 0; i < categories.length; i++) {
            String category = categories[i];
            ButtonWidget button = ButtonWidget.builder(
                    Text.literal(category),
                    b -> {
                        selectedCategory = category;
                        init();
                    }
            ).dimensions(left - 5, top + 45 + i * 27, 130, 22).build();

            categoryButtons.add(button);
            addDrawableChild(button);
        }

        addFeature("FPS HUD", "HUD",
                () -> VisualSettings.showFps,
                v -> VisualSettings.showFps = v);

        addFeature("Координаты", "HUD",
                () -> VisualSettings.showCoordinates,
                v -> VisualSettings.showCoordinates = v);

        addFeature("Часы", "HUD",
                () -> VisualSettings.showClock,
                v -> VisualSettings.showClock = v);

        addFeature("Здоровье", "HUD",
                () -> VisualSettings.showHealth,
                v -> VisualSettings.showHealth = v);

        addFeature("Броня", "HUD",
                () -> VisualSettings.showArmor,
                v -> VisualSettings.showArmor = v);

        addFeature("Голод", "HUD",
                () -> VisualSettings.showHunger,
                v -> VisualSettings.showHunger = v);

        addFeature("Опыт", "HUD",
                () -> VisualSettings.showExperience,
                v -> VisualSettings.showExperience = v);

        addFeature("Компас", "HUD",
                () -> VisualSettings.showDirection,
                v -> VisualSettings.showDirection = v);

        addFeature("Биом", "HUD",
                () -> VisualSettings.showBiome,
                v -> VisualSettings.showBiome = v);

        addFeature("Погода", "HUD",
                () -> VisualSettings.showWeather,
                v -> VisualSettings.showWeather = v);

        addFeature("Время мира", "HUD",
                () -> VisualSettings.showWorldTime,
                v -> VisualSettings.showWorldTime = v);

        addDrawableChild(
                ButtonWidget.builder(Text.literal("ЗАКРЫТЬ"), b -> close())
                        .dimensions(left + 145, top + 230, 260, 22)
                        .build()
        );

        refreshFeatures();
    }

    private void addFeature(
            String name,
            String category,
            Supplier<Boolean> getter,
            Consumer<Boolean> setter
    ) {
        if (!category.equals(selectedCategory)) return;

        ButtonWidget button = ButtonWidget.builder(
                featureText(name, getter.get()),
                b -> {
                    boolean value = !getter.get();
                    setter.accept(value);
                    VisualSettings.save();
                    b.setMessage(featureText(name, value));
                }
        ).dimensions(0, 0, 125, 24).build();

        featureButtons.add(button);
        addDrawableChild(button);
    }

    private Text featureText(String name, boolean enabled) {
        return Text.literal(name + "  " + (enabled ? "§a● ON" : "§7○ OFF"));
    }

    private void refreshFeatures() {
        int left = width / 2 - 210;
        int top = height / 2 - 140;

        for (int i = 0; i < featureButtons.size(); i++) {
            ButtonWidget button = featureButtons.get(i);

            int column = i % 2;
            int row = i / 2;

            button.setX(left + 145 + column * 135);
            button.setY(top + 78 + row * 31);
        }
    }

    @Override
    public void render(
            DrawContext context,
            int mouseX,
            int mouseY,
            float delta
    ) {
        context.fill(0, 0, width, height, 0xD9000804);

        int left = width / 2 - 210;
        int top = height / 2 - 140;

        context.fill(left, top, left + 420, top + 280, DARK);
        context.fill(left, top, left + 420, top + 3, GREEN);

        context.fill(left + 135, top + 35,
                left + 410, top + 270, PANEL);

        context.drawTextWithShadow(
                textRenderer,
                "MINE VISUALS 100",
                left + 12, top + 12, GREEN
        );

        context.drawTextWithShadow(
                textRenderer,
                "EMERALD PREMIUM",
                left + 145, top + 28, MUTED
        );

        context.drawTextWithShadow(
                textRenderer,
                "Категория: " + selectedCategory,
                left + 145, top + 68, GREEN
        );

        context.drawTextWithShadow(
                textRenderer,
                "RIGHT SHIFT  •  OPEN MENU",
                left + 145, top + 258, MUTED
        );

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
