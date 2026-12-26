package com.example.myvisuals;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import java.util.*;
public class AuraHudAndLogic {
    private static final Set<String> onlineCache = new HashSet<>();
    public static void onTick(MinecraftClient c) {
        if (c.player == null || c.getNetworkHandler() == null) return;
        Set<String> cur = new HashSet<>();
        for (PlayerListEntry e : c.getNetworkHandler().getPlayerList()) {
            String n = e.getProfile().getName();
            if (AuraConfig.isFriend(n)) {
                cur.add(n);
                if (AuraConfig.notifyFriendJoin && !onlineCache.contains(n))
                    c.player.sendMessage(Text.literal("§a● [AuraVisuals] Друг §f" + n + " §aзашёл на сервер!"), true);
            }
        }
        onlineCache.clear(); onlineCache.addAll(cur);
    }
    public static boolean isFriendOnline(String f) { return onlineCache.stream().anyMatch(n -> n.equalsIgnoreCase(f)); }
    public static void renderNear(DrawContext ctx) {
        MinecraftClient c = MinecraftClient.getInstance();
        if (!AuraConfig.nearEnabled || c.player == null || c.world == null) return;
        int y = 10;
        ctx.drawTextWithShadow(c.textRenderer, "§lAuraVisuals Near (100m):", 10, y, AuraConfig.THEME_ACCENT[AuraConfig.currentTheme]);
        y += 12;
        for (PlayerEntity t : c.world.getPlayers()) {
            if (t == c.player) continue;
            float d = c.player.distanceTo(t);
            if (d > AuraConfig.nearRadius) continue;
            String n = t.getName().getString();
            int col = d <= 20 ? 0xFFFF3B30 : d <= 50 ? 0xFFFF9500 : d <= 80 ? 0xFF34C759 : 0xFF007AFF;
            ctx.drawTextWithShadow(c.textRenderer, (AuraConfig.isFriend(n) ? "§a● §r" : "") + n + " [" + (int)d + "m]", 10, y, col);
            y += 10;
        }
    }
}
