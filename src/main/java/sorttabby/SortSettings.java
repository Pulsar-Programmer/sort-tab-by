package sorttabby;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import main.walksy.lib.api.WalksyLibApi;
import main.walksy.lib.api.config.Config;
import main.walksy.lib.api.config.PathUtils;
import main.walksy.lib.api.config.option.Category;
import main.walksy.lib.api.config.option.Options;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SortSettings implements WalksyLibApi {
    private static final Logger LOGGER = LoggerFactory.getLogger("Sort Tab By");
    private static SortOrder order = SortOrder.A_Z;
    private static SortOrder previousOrder = SortOrder.ORIGINAL;
    private static boolean showIndicator;

    @Override
    public Config define() {
        Path path = PathUtils.ofConfigDir("sorttabby");
        if (Files.notExists(path)) {
            readLegacySettings(path.resolveSibling("sorttabby.txt"));
        }
        return Config.builder()
            .path(path)
            .category(Category.builder("General")
                .option(Options.ofEnum("Sort Order", SortSettings::order, SortOrder.A_Z,
                    SortSettings::setOrder, SortOrder.class).build())
                .option(Options.ofBoolean("Show Indicator", SortSettings::showIndicator, false,
                    value -> showIndicator = value)
                    .description("Shows the active tab sort mode in the top-left corner.").build())
                .option(Options.ofEnum("Previous Order", () -> previousOrder, SortOrder.ORIGINAL,
                    SortSettings::setPreviousOrder, SortOrder.class).visibility(() -> false).build())
                .build())
            .build();
    }

    static SortOrder order() {
        return order;
    }

    static boolean showIndicator() {
        return showIndicator;
    }

    static void toggleOrder() {
        setOrder(previousOrder);
        new SortSettings().getConfig().save();
    }

    private static void setOrder(SortOrder selected) {
        if (selected != order) {
            previousOrder = order;
            order = selected;
        }
    }

    private static void setPreviousOrder(SortOrder previous) {
        previousOrder = previous != order ? previous
            : order == SortOrder.ORIGINAL ? SortOrder.A_Z : SortOrder.ORIGINAL;
    }

    private static void readLegacySettings(Path path) {
        if (Files.notExists(path)) {
            return;
        }
        try {
            String[] savedOrders = Files.readString(path).strip().split("\\R", 2);
            order = SortOrder.valueOf(savedOrders[0].strip());
            setPreviousOrder(order);
            if (savedOrders.length == 2) {
                setPreviousOrder(SortOrder.valueOf(savedOrders[1].strip()));
            }
        } catch (IOException | IllegalArgumentException exception) {
            LOGGER.warn("Could not read legacy tab sort settings, using available defaults", exception);
        }
    }
}
