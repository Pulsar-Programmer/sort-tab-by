package sorttabby;

import java.io.IOException;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class SortSettingsScreen extends Screen {
    public static final Component TITLE = Component.translatable("sorttabby.title");

    private final Screen parent;
    private SortOrder selection = SortTabBy.order();
    private boolean saveFailed;

    public SortSettingsScreen(Screen parent) {
        super(TITLE);
        this.parent = parent;
    }

    @Override
    protected void init() {
        int left = (width - 200) / 2;
        int middle = height / 2;
        addRenderableWidget(CycleButton.builder(SortOrder::label, selection)
            .withValues(SortOrder.values())
            .create(left, middle - 12, 200, 20, Component.translatable("sorttabby.order"),
                (button, selected) -> selection = selected));
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> onClose())
            .bounds(left, middle + 24, 98, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> save())
            .bounds(left + 102, middle + 24, 98, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float tickDelta) {
        super.render(graphics, mouseX, mouseY, tickDelta);
        int middle = height / 2;
        graphics.drawCenteredString(font, title, width / 2, middle - 47, 0xFFFFFFFF);
        graphics.drawCenteredString(font, Component.translatable("sorttabby.hint"), width / 2,
            middle - 32, 0xFFBBBBBB);
        if (saveFailed) {
            graphics.drawCenteredString(font, Component.translatable("sorttabby.save_failed"), width / 2,
                middle + 55, 0xFFFF7777);
        }
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    private void save() {
        try {
            SortTabBy.save(selection);
            onClose();
        } catch (IOException exception) {
            saveFailed = true;
        }
    }
}
