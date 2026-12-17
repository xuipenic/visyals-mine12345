
package ru.xuipenic.minevisuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class VisualsScreen extends Screen {

    private static final int GREEN = 0xFF43E59A;
    private static final int BACKGROUND = 0xF00A0B10;
    private static final int PANEL = 0xFF11131C;
    private static final int CARD = 0xFF171923;
    private static final int CARD_HOVER = 0xFF202331;
    private static final int MUTED = 0xFF85899B;
    private static final int WHITE = 0xFFF0F1F7;

    private String selectedTab = "HUD";
    private TextFieldWidget search;

    private final List<Feature> features = new ArrayList<>();

    private int panelX;
    private int panelY;
    private int panelWidth = 760;
    private int panelHeight = 510;

    private int mouseX;
    private int mouseY;

    public VisualsScreen() {
        super(Text.literal("MINE VISUALS 100"));
        createFeatures();
    }

    private void createFeatures() {
        features.clear();

        add("FPS HUD", "HUD",
                () -> VisualSettings.showFps,
                v -> VisualSettings.showFps = v);

        add("Coordinates", "HUD",
                () -> VisualSettings.showCoordinates,
                v -> VisualSettings.showCoordinates = v);

        add("Clock", "HUD",
                () -> VisualSettings.showClock,
                v -> VisualSettings.showClock = v);

        add("Health", "HUD",
                () -> VisualSettings.showHealth,
                v -> VisualSettings.showHealth = v);

        add("Armor", "HUD",
                () -> VisualSettings.showArmor,
                v -> VisualSettings.showArmor = v);

        add("Hunger", "HUD",
                () -> VisualSettings.showHunger,
                v -> VisualSettings.showHunger = v);

        add("Experience", "HUD",
                () -> VisualSettings.showExperience,
                v -> VisualSettings.showExperience = v);

        add("Direction", "HUD",
                () -> VisualSettings.showDirection,
                v -> VisualSettings.showDirection = v);

        add("Biome", "HUD",
                () -> VisualSettings.showBiome,
                v -> VisualSettings.showBiome = v);

        add("Weather", "HUD",
                () -> VisualSettings.showWeather,
                v -> VisualSettings.showWeather = v);

        add("World Time", "HUD",
                () -> VisualSettings.showWorldTime,
                v -> VisualSettings.showWorldTime = v);
    }

    private void add(
            String name,
            String category,
            Supplier<Boolean> getter,
            Consumer<Boolean> setter
    ) {
        features.add(new Feature(name, category, getter, setter));
    }

    @Override
    protected void init() {
        panelWidth = Math.min(760, width - 30);
        panelHeight = Math.min(510, height - 30);

        panelX = (width - panelWidth) / 2;
        panelY = (height - panelHeight) / 2;

        search = new TextFieldWidget(
                textRenderer,
                panelX + panelWidth - 245,
                panelY + 68,
                215,
                25,
                Text.literal("Search")
        );

        search.setPlaceholder(Text.literal("Search modules..."));
        search.setMaxLength(40);

        addDrawableChild(search);
    }

    private List<Feature> getVisibleFeatures() {
        List<Feature> result = new ArrayList<>();

        String query = search == null
                ? ""
                : search.getText().toLowerCase();

        for (Feature feature : features) {
            if (!feature.category.equals(selectedTab)) continue;

            if (!feature.name.toLowerCase().contains(query)) continue;

            result.add(feature);
        }

        return result;
    }

    private int getEnabledCount() {
        int count = 0;

        for (Feature feature : features) {
            if (feature.enabled.get()) count++;
        }

        return count;
    }

    @Override
    public void render(
            DrawContext context,
            int mouseX,
            int mouseY,
            float delta
    ) {
        this.mouseX = mouseX;
        this.mouseY = mouseY;

        context.fill(0, 0, width, height, 0xB8000000);

        // Main window
        context.fill(
                panelX - 2, panelY - 2,
                panelX + panelWidth + 2,
                panelY + panelHeight + 2,
                0xFF242936
        );

        context.fill(
                panelX, panelY,
                panelX + panelWidth,
                panelY + panelHeight,
                BACKGROUND
        );

        // Emerald accent
        context.fill(
                panelX, panelY,
                panelX + panelWidth,
                panelY + 3,
                GREEN
        );

        // Header
        context.drawTextWithShadow(
                textRenderer,
                "MINE VISUALS 100",
                panelX + 28,
                panelY + 20,
                GREEN
        );

        context.drawTextWithShadow(
                textRenderer,
                "EMERALD PREMIUM",
                panelX + 28,
                panelY + 39,
                MUTED
        );

        // Tabs
        String[] tabs = {"Visuals", "HUD", "Utilities"};

        int tabX = panelX + 28;
        int tabY = panelY + 75;

        for (int i = 0; i < tabs.length; i++) {
            int x = tabX + i * 105;
            boolean selected = selectedTab.equals(tabs[i]);

            int color = selected ? GREEN : MUTED;

            if (selected) {
                context.fill(
                        x, tabY + 23,
                        x + 65, tabY + 25,
                        GREEN
                );
            }

            context.drawTextWithShadow(
                    textRenderer,
                    tabs[i],
                    x,
                    tabY + 7,
                    color
            );
        }

        // Search label
        context.drawTextWithShadow(
                textRenderer,
                "SEARCH",
                panelX + panelWidth - 245,
                panelY + 51,
                MUTED
        );

        // Separator
        context.fill(
                panelX + 25,
                panelY + 108,
                panelX + panelWidth - 25,
                panelY + 109,
                0xFF292D3A
        );

        // Feature cards
        List<Feature> visible = getVisibleFeatures();

        int cardX = panelX + 28;
        int cardY = panelY + 128;

        int cardWidth = (panelWidth - 85) / 2;
        int cardHeight = 48;
        int gap = 12;

        for (int i = 0; i < visible.size(); i++) {
            Feature feature = visible.get(i);

            int column = i % 2;
            int row = i / 2;

            int x = cardX + column * (cardWidth + 20);
            int y = cardY + row * (cardHeight + gap);

            boolean hovered =
                    mouseX >= x && mouseX <= x + cardWidth
                    && mouseY >= y && mouseY <= y + cardHeight;

            context.fill(
                    x, y,
                    x + cardWidth,
                    y + cardHeight,
                    hovered ? CARD_HOVER : CARD
            );

            // Card accent
            context.fill(
                    x, y,
                    x + 3,
                    y + cardHeight,
                    feature.enabled.get() ? GREEN : 0xFF444957
            );

            context.drawTextWithShadow(
                    textRenderer,
                    feature.name,
                    x + 17,
                    y + 18,
                    WHITE
            );

            drawToggle(
                    context,
                    x + cardWidth - 52,
                    y + 15,
                    feature.enabled.get()
            );
        }

        // Empty categories
        if (visible.isEmpty()) {
            context.drawCenteredTextWithShadow(
                    textRenderer,
                    "NO MODULES FOUND",
                    panelX + panelWidth / 2,
                    panelY + 240,
                    MUTED
            );
        }

        // Footer
        context.fill(
                panelX + 25,
                panelY + panelHeight - 42,
                panelX + panelWidth - 25,
                panelY + panelHeight - 41,
                0xFF292D3A
        );

        context.drawTextWithShadow(
                textRenderer,
                "ACTIVE: " + getEnabledCount() + " / " + features.size(),
                panelX + 28,
                panelY + panelHeight - 27,
                GREEN
        );

        context.drawTextWithShadow(
                textRenderer,
                "RIGHT SHIFT  •  CLOSE",
                panelX + panelWidth - 180,
                panelY + panelHeight - 27,
                MUTED
        );

        // Hotkeys panel
        drawHotkeys(context);

        super.render(context, mouseX, mouseY, delta);
    }

    private void drawToggle(
            DrawContext context,
            int x,
            int y,
            boolean enabled
    ) {
        int track = enabled ? 0xFF286C50 : 0xFF393D49;

        context.fill(
                x, y,
                x + 35, y + 18,
                track
        );

        int circleX = enabled ? x + 19 : x + 3;

        context.fill(
                circleX, y + 3,
                circleX + 12, y + 15,
                enabled ? GREEN : 0xFF9BA0AD
        );
    }

    private void drawHotkeys(DrawContext context) {
        int x = panelX + panelWidth - 185;
        int y = panelY + panelHeight - 145;

        context.fill(
                x, y,
                x + 160, y + 90,
                0xF0141620
        );

        context.drawTextWithShadow(
                textRenderer,
                "⌨ HOT KEYS",
                x + 12, y + 12,
                GREEN
        );

        context.drawTextWithShadow(
                textRenderer,
                "Open Menu",
                x + 12, y + 34,
                WHITE
        );

        context.drawTextWithShadow(
                textRenderer,
                "RIGHT SHIFT",
                x + 92, y + 34,
                MUTED
        );
    }

    @Override
    public boolean mouseClicked(
            double mouseX,
            double mouseY,
            int button
    ) {
        if (button == 0) {
            // Tabs
            int tabX = panelX + 28;
            int tabY = panelY + 75;

            String[] tabs = {"Visuals", "HUD", "Utilities"};

            for (int i = 0; i < tabs.length; i++) {
                int x = tabX + i * 105;

                if (mouseX >= x && mouseX <= x + 75
                        && mouseY >= tabY && mouseY <= tabY + 30) {
                    selectedTab = tabs[i];
                    return true;
                }
            }

            // Feature toggles
            List<Feature> visible = getVisibleFeatures();

            int cardX = panelX + 28;
            int cardY = panelY + 128;

            int cardWidth = (panelWidth - 85) / 2;
            int cardHeight = 48;
            int gap = 12;

            for (int i = 0; i < visible.size(); i++) {
                Feature feature = visible.get(i);

                int column = i % 2;
                int row = i / 2;

                int x = cardX + column * (cardWidth + 20);
                int y = cardY + row * (cardHeight + gap);

                if (mouseX >= x && mouseX <= x + cardWidth
                        && mouseY >= y && mouseY <= y + cardHeight) {

                    boolean value = !feature.enabled.get();

                    feature.setter.accept(value);
                    VisualSettings.save();

                    return true;
                }
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static class Feature {
        final String name;
        final String category;
        final Supplier<Boolean> enabled;
        final Consumer<Boolean> setter;

        Feature(
                String name,
                String category,
                Supplier<Boolean> enabled,
                Consumer<Boolean> setter
        ) {
            this.name = name;
            this.category = category;
            this.enabled = enabled;
            this.setter = setter;
        }
    }
}
