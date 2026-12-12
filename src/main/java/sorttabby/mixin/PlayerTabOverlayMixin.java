package sorttabby.mixin;

import java.util.Comparator;

import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import sorttabby.SortTabBy;

@Mixin(PlayerTabOverlay.class)
abstract class PlayerTabOverlayMixin {
    @ModifyArg(method = "getPlayerInfos", at = @At(value = "INVOKE",
        target = "Ljava/util/stream/Stream;sorted(Ljava/util/Comparator;)Ljava/util/stream/Stream;"), index = 0)
    private Comparator<PlayerInfo> selectComparator(Comparator<PlayerInfo> original) {
        return SortTabBy.order().comparator(original);
    }
}
