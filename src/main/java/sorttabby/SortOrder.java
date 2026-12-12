package sorttabby;

import java.util.Comparator;

import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;

public enum SortOrder {
    A_Z("az"),
    Z_A("za"),
    PING("ping"),
    ORIGINAL("original");

    private static final Comparator<PlayerInfo> NAME = Comparator.comparing(
        player -> player.getProfile().name(), String.CASE_INSENSITIVE_ORDER
    );

    private final String translationSuffix;

    SortOrder(String translationSuffix) {
        this.translationSuffix = translationSuffix;
    }

    Component label() {
        return Component.translatable("sorttabby.order." + translationSuffix);
    }

    public Comparator<PlayerInfo> comparator(Comparator<PlayerInfo> original) {
        return switch (this) {
            case A_Z -> NAME.thenComparing(original);
            case Z_A -> NAME.reversed().thenComparing(original);
            case PING -> Comparator.comparingInt(SortOrder::ping).thenComparing(NAME).thenComparing(original);
            case ORIGINAL -> original;
        };
    }

    private static int ping(PlayerInfo player) {
        int latency = player.getLatency();
        return latency < 0 ? Integer.MAX_VALUE : latency;
    }
}
