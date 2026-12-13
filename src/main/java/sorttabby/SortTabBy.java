package sorttabby;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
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
