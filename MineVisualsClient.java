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

public class MineVisualsClient implements ClientModInitializer {
    private static KeyBinding openMenuKey;
    private static final DateTimeFormatter CLOCK_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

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
            if (client.player == null || client.world == null) return;

            int y = 8;
            int green = 0x55FF99;
            if (VisualSettings.showFps) {
                drawContext.drawTextWithShadow(client.textRenderer,
                        Text.literal("FPS: " + client.getCurrentFps()), 8, y, green);
                y += 11;
            }
            if (VisualSettings.showCoordinates) {
                String coords = String.format("XYZ: %d  %d  %d",
                        client.player.getBlockX(), client.player.getBlockY(), client.player.getBlockZ());
                drawContext.drawTextWithShadow(client.textRenderer, Text.literal(coords), 8, y, green);
                y += 11;
            }
            if (VisualSettings.showClock) {
                drawContext.drawTextWithShadow(client.textRenderer,
                        Text.literal("TIME: " + LocalTime.now().format(CLOCK_FORMAT)), 8, y, green);
            }
        });
    }
}
