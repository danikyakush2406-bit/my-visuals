package com.example.myvisuals;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.*;
import net.minecraft.text.Text;
public class AuraMenuScreen extends Screen {
    private TextFieldWidget friendIn, nickIn;
    public AuraMenuScreen() { super(Text.literal("AuraVisuals")); }
    @Override protected void init() {
        int cx = width / 2, y = 42;
        friendIn = new TextFieldWidget(textRenderer, cx - 175, y, 105, 18, Text.literal("Друг"));
        friendIn.setPlaceholder(Text.literal("Ник друга...")); addDrawableChild(friendIn);
        addDrawableChild(ButtonWidget.builder(Text.literal("+ Друг"), b -> { String n = friendIn.getText().trim(); if (!n.isEmpty() && !AuraConfig.isFriend(n)) { AuraConfig.friends.add(n); friendIn.setText(""); } }).dimensions(cx - 65, y, 55, 18).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Анти-удар: " + (AuraConfig.noFriendDamage ? "ВКЛ" : "ВЫКЛ")), b -> { AuraConfig.noFriendDamage = !AuraConfig.noFriendDamage; b.setMessage(Text.literal("Анти-удар: " + (AuraConfig.noFriendDamage ? "ВКЛ" : "ВЫКЛ"))); }).dimensions(cx - 5, y, 90, 18).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Near: " + (AuraConfig.nearEnabled ? "ВКЛ" : "ВЫКЛ")), b -> { AuraConfig.nearEnabled = !AuraConfig.nearEnabled; b.setMessage(Text.literal("Near: " + (AuraConfig.nearEnabled ? "ВКЛ" : "ВЫКЛ"))); }).dimensions(cx + 90, y, 85, 18).build());
        y += 24;
        nickIn = new TextFieldWidget(textRenderer, cx - 175, y, 105, 18, Text.literal("Ник")); nickIn.setText(AuraConfig.fakeNick); addDrawableChild(nickIn);
        addDrawableChild(ButtonWidget.builder(Text.literal("FakeNick: " + (AuraConfig.fakeNickEnabled ? "ВКЛ" : "ВЫКЛ")), b -> { AuraConfig.fakeNick = nickIn.getText().trim(); AuraConfig.fakeNickEnabled = !AuraConfig.fakeNickEnabled; b.setMessage(Text.literal("FakeNick: " + (AuraConfig.fakeNickEnabled ? "ВКЛ" : "ВЫКЛ"))); }).dimensions(cx - 65, y, 115, 18).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Тема: " + AuraConfig.THEME_NAMES[AuraConfig.currentTheme]), b -> { AuraConfig.currentTheme = (AuraConfig.currentTheme + 1) % 7; b.setMessage(Text.literal("Тема: " + AuraConfig.THEME_NAMES[AuraConfig.currentTheme])); }).dimensions(cx + 55, y, 120, 18).build());
        y += 24;
        addDrawableChild(ButtonWidget.builder(Text.literal("Меч/Топор: " + String.format("%.2f", AuraConfig.swordScale)), b -> { AuraConfig.swordScale = AuraConfig.swordScale <= 0.5f ? 1.0f : AuraConfig.swordScale - 0.1f; AuraConfig.axeScale = AuraConfig.swordScale; b.setMessage(Text.literal("Меч/Топор: " + String.format("%.2f", AuraConfig.swordScale))); }).dimensions(cx - 175, y, 115, 18).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Щит/Тотем: " + String.format("%.2f", AuraConfig.shieldScale)), b -> { AuraConfig.shieldScale = AuraConfig.shieldScale <= 0.5f ? 1.0f : AuraConfig.shieldScale - 0.1f; AuraConfig.totemScale = AuraConfig.shieldScale; b.setMessage(Text.literal("Щит/Тотем: " + String.format("%.2f", AuraConfig.shieldScale))); }).dimensions(cx - 55, y, 115, 18).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Удар: " + String.format("%.1fx", AuraConfig.swingSpeedMultiplier)), b -> { AuraConfig.swingSpeedMultiplier = AuraConfig.swingSpeedMultiplier >= 4.0f ? 0.5f : AuraConfig.swingSpeedMultiplier + 0.5f; b.setMessage(Text.literal("Удар: " + String.format("%.1fx", AuraConfig.swingSpeedMultiplier))); }).dimensions(cx + 65, y, 110, 18).build());
        y += 24;
        addDrawableChild(ButtonWidget.builder(Text.literal("Позиция X: " + String.format("%.1f", AuraConfig.itemX)), b -> { AuraConfig.itemX = AuraConfig.itemX >= 0.4f ? -0.4f : AuraConfig.itemX + 0.1f; b.setMessage(Text.literal("Позиция X: " + String.format("%.1f", AuraConfig.itemX))); }).dimensions(cx - 175, y, 115, 18).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Позиция Y: " + String.format("%.1f", AuraConfig.itemY)), b -> { AuraConfig.itemY = AuraConfig.itemY >= 0.4f ? -0.4f : AuraConfig.itemY + 0.1f; b.setMessage(Text.literal("Позиция Y: " + String.format("%.1f", AuraConfig.itemY))); }).dimensions(cx - 55, y, 115, 18).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Позиция Z: " + String.format("%.1f", AuraConfig.itemZ)), b -> { AuraConfig.itemZ = AuraConfig.itemZ >= 0.4f ? -0.4f : AuraConfig.itemZ + 0.1f; b.setMessage(Text.literal("Позиция Z: " + String.format("%.1f", AuraConfig.itemZ))); }).dimensions(cx + 65, y, 110, 18).build());
    }
    @Override public void render(DrawContext ctx, int mx, int my, float d) {
        int cx = width / 2, bg = AuraConfig.THEME_BG[AuraConfig.currentTheme], acc = AuraConfig.THEME_ACCENT[AuraConfig.currentTheme];
        ctx.fill(cx - 185, 15, cx + 185, 235, bg); ctx.fill(cx - 185, 15, cx + 185, 34, acc);
        ctx.drawCenteredTextWithShadow(textRenderer, "§lAuraVisuals §r| Меню", cx, 21, 0xFFFFFFFF);
        boolean of = FabricLoader.getInstance().isModLoaded("optifabric") || FabricLoader.getInstance().isModLoaded("optifine");
        ctx.drawTextWithShadow(textRenderer, of ? "OptiFine: §aON" : "OptiFine: §7OFF", cx + 105, 21, 0xFFFFFFFF);
        super.render(ctx, mx, my, d);
        int ly = 145; ctx.drawTextWithShadow(textRenderer, "§lДрузья в панели:", cx - 175, ly, acc); ly += 13;
        if (AuraConfig.friends.isEmpty()) ctx.drawTextWithShadow(textRenderer, "§7Список пуст — введи ник выше", cx - 175, ly, 0xFFAAAAAA);
        else for (String f : AuraConfig.friends) { ctx.drawTextWithShadow(textRenderer, f + " — " + (AuraHudAndLogic.isFriendOnline(f) ? "§a● В сети" : "§7○ Не в сети"), cx - 175, ly, 0xFFFFFFFF); ly += 11; }
    }
    @Override public boolean shouldPause() { return false; }
}
