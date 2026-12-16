
package ru.xuipenic.minevisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class MineVisualsClient implements ClientModInitializer {

    private static KeyBinding openMenuKey;

    private static final DateTimeFormatter CLOCK_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    private static final int GREEN = 0xFF55FF99;
    private static final int WHITE = 0xFFFFFFFF;

    @Override
    public void onInitializeClient() {

        VisualSettings.load();

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.minevisuals.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.minevisuals"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen instanceof VisualsScreen) {
                    client.setScreen(null);
                } else {
                    client.setScreen(new VisualsScreen());
                }
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickDelta) -> {

            MinecraftClient client = MinecraftClient.getInstance();

            if (client.player == null || client.world == null) {
                return;
            }

            int y = 8;

            if (VisualSettings.showFps) {
                drawLine(client, drawContext,
                        "FPS: " + client.getCurrentFps(), y);
                y += 12;
            }

            if (VisualSettings.showCoordinates) {
                String coords = String.format(
                        Locale.ROOT,
                        "XYZ: %d  %d  %d",
                        client.player.getBlockX(),
                        client.player.getBlockY(),
                        client.player.getBlockZ()
                );

                drawLine(client, drawContext, coords, y);
                y += 12;
            }

            if (VisualSettings.showClock) {
                drawLine(client, drawContext,
                        "CLOCK: " + LocalTime.now().format(CLOCK_FORMAT), y);
                y += 12;
            }

            if (VisualSettings.showHealth) {
                drawLine(client, drawContext,
                        String.format(Locale.ROOT, "HEALTH: %.1f / %.1f",
                                client.player.getHealth(),
                                client.player.getMaxHealth()), y);
                y += 12;
            }

            if (VisualSettings.showArmor) {
                drawLine(client, drawContext,
                        "ARMOR: " + client.player.getArmor(), y);
                y += 12;
            }

            if (VisualSettings.showHunger) {
                drawLine(client, drawContext,
                        "HUNGER: " +
                                client.player.getHungerManager().getFoodLevel()
                                + " / 20", y);
                y += 12;
            }

            if (VisualSettings.showExperience) {
                drawLine(client, drawContext,
                        String.format(Locale.ROOT,
                                "LEVEL: %d  XP: %.0f%%",
                                client.player.experienceLevel,
                                client.player.experienceProgress * 100),
                        y);
                y += 12;
            }

            if (VisualSettings.showDirection) {
                String direction = client.player
                        .getHorizontalFacing()
                        .getName()
                        .toUpperCase(Locale.ROOT);

                drawLine(client, drawContext,
                        "DIRECTION: " + direction, y);
                y += 12;
            }

            if (VisualSettings.showBiome) {
                String biome = client.world
                        .getBiome(client.player.getBlockPos())
                        .getKey()
                        .map(key -> key.getValue().getPath())
                        .orElse("unknown");

                drawLine(client, drawContext,
                        "BIOME: " + biome.toUpperCase(Locale.ROOT), y);
                y += 12;
            }

            if (VisualSettings.showWeather) {
                String weather;

                if (client.world.isThundering()) {
                    weather = "THUNDER";
                } else if (client.world.isRaining()) {
                    weather = "RAIN";
                } else {
                    weather = "CLEAR";
                }

                drawLine(client, drawContext,
                        "WEATHER: " + weather, y);
                y += 12;
            }

            if (VisualSettings.showWorldTime) {
                drawLine(client, drawContext,
                        "WORLD TIME: " +
                                formatWorldTime(client.world.getTimeOfDay()),
                        y);
            }
        });
    }

    private static void drawLine(
            MinecraftClient client,
            net.minecraft.client.gui.DrawContext context,
            String text,
            int y
    ) {
        context.drawTextWithShadow(
                client.textRenderer,
                Text.literal(text),
                8,
                y,
                GREEN
        );
    }

    private static String formatWorldTime(long ticks) {
        long time = Math.floorMod(ticks, 24000L);

        long hours = (time / 1000 + 6) % 24;
        long minutes = (time % 1000) * 60 / 1000;

        return String.format(Locale.ROOT, "%02d:%02d", hours, minutes);
    }
}
