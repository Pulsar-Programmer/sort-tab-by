package sorttabby;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SortTabBy implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("Sort Tab By");
    private static final Path CONFIG = FabricLoader.getInstance().getConfigDir().resolve("sorttabby.txt");
    private static SortOrder order = SortOrder.A_Z;

    @Override
    public void onInitializeClient() {
        if (Files.exists(CONFIG)) {
            try {
                order = SortOrder.valueOf(Files.readString(CONFIG).strip());
            } catch (IOException | IllegalArgumentException exception) {
                LOGGER.warn("Could not read tab sort order, using A–Z", exception);
            }
        }

        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof PauseScreen pause && pause.showsPauseMenu()) {
                var buttons = Screens.getButtons(screen);
                int belowMenu = buttons.stream()
                    .mapToInt(button -> button.getY() + button.getHeight())
                    .max().orElse(0) + 4;
                if (belowMenu + 20 <= height) {
                    buttons.add(Button.builder(SortSettingsScreen.TITLE,
                            button -> client.setScreen(new SortSettingsScreen(screen)))
                        .bounds((width - 204) / 2, belowMenu, 204, 20).build());
                }
            }
        });

        KeyMapping settings = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.sorttabby.settings", GLFW.GLFW_KEY_F8, KeyMapping.Category.MULTIPLAYER
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (settings.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new SortSettingsScreen(null));
                }
            }
        });
    }

    public static SortOrder order() {
        return order;
    }

    static void save(SortOrder newOrder) throws IOException {
        Path directory = Files.createDirectories(CONFIG.getParent());
        Path temporary = Files.createTempFile(directory, "sorttabby-", ".tmp");
        try {
            Files.writeString(temporary, newOrder.name() + "\n");
            Files.move(temporary, CONFIG, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            order = newOrder;
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
