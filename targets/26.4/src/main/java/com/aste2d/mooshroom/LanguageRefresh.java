package com.aste2d.mooshroom;
import net.minecraft.server.level.ServerPlayer;
/** Re-send server-translated text after a vanilla client changes its language. */
public final class LanguageRefresh {
    private LanguageRefresh() {}
    public static void refresh(ServerPlayer player) {
        player.inventoryMenu.sendAllDataToRemote();
        if (player.containerMenu != player.inventoryMenu) player.containerMenu.sendAllDataToRemote();
        var tracker=player.getAdvancements();
        // reload reads saved progress: write first so no new acquisitions can be lost.
        tracker.save();
        tracker.reload(player.level().getServer().getAdvancements());
    }
}
