package sorttabby;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

public enum SortOrder {
    A_Z("az"),
    Z_A("za"),
    PING("ping"),
    ORIGINAL("original"),
    COMBINED("combined"),
    CLOSEST("closest");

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
            case COMBINED -> combinedComparator(original);
            case CLOSEST -> closestComparator(original);
        };
    }

    private static Comparator<PlayerInfo> closestComparator(Comparator<PlayerInfo> original) {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer localPlayer = client.player;
        if (localPlayer == null || client.level == null) {
            return NAME.thenComparing(original);
        }

        Map<UUID, Double> distances = new HashMap<>();
        for (Player player : client.level.players()) {
            if (player != localPlayer && !player.isRemoved()) {
                distances.put(player.getUUID(), localPlayer.distanceToSqr(player));
            }
        }
        return Comparator.<PlayerInfo>comparingDouble(player ->
            distances.getOrDefault(player.getProfile().id(), Double.POSITIVE_INFINITY)
        ).thenComparing(NAME).thenComparing(original);
    }

    private static Comparator<PlayerInfo> combinedComparator(Comparator<PlayerInfo> original) {
        LocalPlayer localPlayer = Minecraft.getInstance().player;
        if (localPlayer == null) {
            return NAME.thenComparing(original);
        }

        PlayerInfo first = localPlayer.connection.getListedOnlinePlayers().stream()
            .min(original).orElse(null);
        UUID localId = localPlayer.getUUID();
        return Comparator.<PlayerInfo>comparingInt(player -> {
            if (player == first) {
                return 0;
            }
            return player.getProfile().id().equals(localId) ? 1 : 2;
        }).thenComparing(NAME).thenComparing(original);
    }

    private static int ping(PlayerInfo player) {
        int latency = player.getLatency();
        return latency < 0 ? Integer.MAX_VALUE : latency;
    }
}
