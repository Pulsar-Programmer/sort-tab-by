package sorttabby;

import main.walksy.lib.core.gui.WalksyLibPanelScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class SortTabBy implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HudElementRegistry.attachElementBefore(VanillaHudElements.PLAYER_LIST,
            Identifier.fromNamespaceAndPath("sorttabby", "indicator"), (graphics, deltaTracker) -> {
                Minecraft client = Minecraft.getInstance();
                if (SortSettings.showIndicator() && client.player != null
                    && !client.gui.getDebugOverlay().showDebugScreen()) {
                    graphics.drawString(client.font,
                        Component.translatable("sorttabby.indicator", order().label()),
                        6, 6, 0xFFFFFFFF, true);
                }
            });

        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof PauseScreen pause && pause.showsPauseMenu()) {
                var buttons = Screens.getButtons(screen);
                int belowMenu = buttons.stream()
                    .mapToInt(button -> button.getY() + button.getHeight())
                    .max().orElse(0) + 4;
                if (belowMenu + 20 <= height) {
                    buttons.add(Button.builder(Component.translatable("sorttabby.title"),
                            button -> client.setScreen(new WalksyLibPanelScreen(screen, "Sort Tab By")
                                .preselect("sorttabby")))
                        .bounds((width - 204) / 2, belowMenu, 204, 20).build());
                }
            }
        });

        KeyMapping toggle = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.sorttabby.settings", GLFW.GLFW_KEY_F8, KeyMapping.Category.MULTIPLAYER
        ));
        KeyMapping alternateToggle = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.sorttabby.toggle", GLFW.GLFW_KEY_F9, KeyMapping.Category.MULTIPLAYER
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.consumeClick() || alternateToggle.consumeClick()) {
                if (client.screen == null) {
                    SortSettings.toggleOrder();
                }
            }
        });
    }

    public static SortOrder order() {
        return SortSettings.order();
    }
}
