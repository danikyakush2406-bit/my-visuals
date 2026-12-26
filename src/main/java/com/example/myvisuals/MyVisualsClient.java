package com.example.myvisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MyVisualsClient implements ClientModInitializer {

    public static final String MOD_NAME = "AuraVisuals";

    public static boolean showWatermark = true;
    public static boolean showNear = true;
    public static boolean showKeyBinds = true;
    public static boolean showCooldowns = true;
    public static boolean showMyArmor = true;
    public static boolean showTargetHud = true;
    public static boolean showPotions = true;
    public static boolean fullBright = false;
    public static boolean streamerMode = false;
    public static boolean autoClicker = false;
    public static int clickDelayTicks = 2;
    public static boolean chatHelper = true;
    public static boolean pvpSafe = true;
    public static int themeIndex = 0;

    private static final String[] THEME_NAMES = {"Фиолетовый", "Голубой", "Синий", "Красный", "Зелёный", "RGB"};
    private static int clickTimer = 0;
    private static long lastExitAttempt = 0;
    private static double savedFov = -1;

    private static KeyBinding openMenuKey;
    private static KeyBinding zoomKey;
    private static KeyBinding clickerKey;

    public static int getAccentColor() {
        return switch (themeIndex) {
            case 0 -> 0xFFA855F7;
            case 1 -> 0xFF38BDF8;
            case 2 -> 0xFF3B82F6;
            case 3 -> 0xFFEF4444;
            case 4 -> 0xFF22C55E;
            default -> {
                float hue = (System.currentTimeMillis() % 4000L) / 4000.0f;
                yield 0xFF000000 | (Color.HSBtoRGB(hue, 0.8f, 1.0f) & 0x00FFFFFF);
            }
        };
    }

    public static void drawStyledBox(DrawContext ctx, int x, int y, int w, int h, int accent) {
        ctx.fill(x, y, x + w, y + h, 0xCC101018);
        ctx.fill(x, y, x + w, y + 2, accent);
        ctx.fill(x, y + h - 1, x + w, y + h, 0x60FFFFFF);
        ctx.fill(x, y, x + 1, y + h, 0x40FFFFFF);
        ctx.fill(x + w - 1, y, x + w, y + h, 0x40FFFFFF);
    }

    @Override
    public void onInitializeClient() {
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("Меню визуалов", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KeyBinding.Category.MISC));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("Приближение (Zoom)", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, KeyBinding.Category.MISC));
        clickerKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("Автокликер", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, KeyBinding.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null) return;
            while (openMenuKey.wasPressed()) {
                if (mc.currentScreen == null) {
                    mc.setScreen(new VisualsMenuScreen());
                }
            }
            while (clickerKey.wasPressed()) {
                autoClicker = !autoClicker;
                mc.player.sendMessage(Text.literal("§d[" + MOD_NAME + "] §fАвтокликер: " + (autoClicker ? "§aВКЛ" : "§cВЫКЛ")), true);
            }
            if (mc.options != null) {
                mc.options.getGamma().setValue(fullBright ? 100.0 : 1.0);
                if (zoomKey.isPressed()) {
                    if (savedFov < 0) savedFov = mc.options.getFov().getValue();
                    mc.options.getFov().setValue(25);
                } else if (savedFov > 0) {
                    mc.options.getFov().setValue((int) savedFov);
                    savedFov = -1;
                }
            }
            if (autoClicker && mc.currentScreen == null && mc.interactionManager != null) {
                clickTimer++;
                if (clickTimer >= clickDelayTicks) {
                    clickTimer = 0;
                    if (mc.crosshairTarget instanceof EntityHitResult hit) mc.interactionManager.attackEntity(mc.player, hit.getEntity());
                    mc.player.swingHand(Hand.MAIN_HAND);
                }
            }
        });

        ClientSendMessageEvents.ALLOW_COMMAND.register(command -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player != null && pvpSafe && (command.toLowerCase().startsWith("hub") || command.toLowerCase().startsWith("spawn"))) {
                if (mc.player.getHealth() < mc.player.getMaxHealth() && System.currentTimeMillis() - lastExitAttempt > 3000) {
                    lastExitAttempt = System.currentTimeMillis();
                    mc.player.sendMessage(Text.literal("§c[PvP Safe] §fНеполное ХП! Введи ещё раз за 3 сек."), false);
                    return false;
                }
            }
            return true;
        });

        ClientSendMessageEvents.ALLOW_CHAT.register(message -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player != null && chatHelper && message.startsWith(".")) {
                mc.player.networkHandler.sendChatCommand(fixRussianLayout(message.substring(1)));
                return false;
            }
            return true;
        });
        HudRenderCallback.EVENT.register((ctx, tickDelta) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.options.hudHidden) return;
            int w = mc.getWindow().getScaledWidth();
            int h = mc.getWindow().getScaledHeight();
            int accent = getAccentColor();

            if (showWatermark) {
                int ping = 0;
                if (mc.getNetworkHandler() != null) {
                    PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                    if (entry != null) ping = entry.getLatency();
                }
                String nick = streamerMode ? "Protected" : mc.player.getName().getString();
                String wm = MOD_NAME + " §7| §f" + nick + " §7| §f" + mc.getCurrentFps() + " FPS §7| §f" + ping + " ms";
                int wmW = mc.textRenderer.getWidth(MOD_NAME + " | " + nick + " | " + mc.getCurrentFps() + " FPS | " + ping + " ms") + 12;
                drawStyledBox(ctx, 6, 6, wmW, 18, accent);
                ctx.drawTextWithShadow(mc.textRenderer, wm, 12, 11, accent);
            }

            if (showNear && mc.world != null) {
                List<AbstractClientPlayerEntity> near = new ArrayList<>();
                for (AbstractClientPlayerEntity p : mc.world.getPlayers()) {
                    if (p != mc.player && mc.player.distanceTo(p) <= 100.0f) {
                        near.add(p);
                    }
                }
                near.sort(Comparator.comparingDouble(p -> mc.player.distanceTo(p)));
                int count = Math.min(near.size(), 8);
                int boxH = 18 + (count == 0 ? 12 : count * 11);
                drawStyledBox(ctx, 6, 28, 125, boxH, accent);
                ctx.drawTextWithShadow(mc.textRenderer, "Near 100m §7(" + near.size() + ")", 11, 32, accent);
                if (count == 0) {
                    ctx.drawTextWithShadow(mc.textRenderer, "§7Никого нет в 100m", 11, 44, 0xAAAAAA);
                } else {
                    int ny = 44;
                    for (int i = 0; i < count; i++) {
                        AbstractClientPlayerEntity p = near.get(i);
                        int dist = Math.round(mc.player.distanceTo(p));
                        String col = dist <= 15 ? "§c" : (dist <= 40 ? "§e" : (dist <= 70 ? "§a" : "§9"));
                        ctx.drawTextWithShadow(mc.textRenderer, "§f" + p.getName().getString() + " " + col + dist + "m", 11, ny, 0xFFFFFF);
                        ny += 11;
                    }
                }
            }

            if (showKeyBinds) {
                List<String> binds = new ArrayList<>();
                binds.add("§fМеню §7[RShift]");
                if (zoomKey.isPressed()) binds.add("§bZoom §7[C]");
                if (autoClicker) binds.add("§cClicker §7[R]");
                if (fullBright) binds.add("§eFullBright §7[ON]");
                int kbW = 105;
                int kbH = 17 + binds.size() * 11;
                int kbX = w - kbW - 6;
                drawStyledBox(ctx, kbX, 6, kbW, kbH, accent);
                ctx.drawTextWithShadow(mc.textRenderer, "KeyBinds", kbX + 6, 10, accent);
                int ky = 21;
                for (String b : binds) {
                    ctx.drawTextWithShadow(mc.textRenderer, b, kbX + 6, ky, 0xFFFFFF);
                    ky += 11;
                }
            }

            if (showCooldowns) {
                Item[] cdItems = {Items.ENDER_PEARL, Items.CHORUS_FRUIT, Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE, Items.SHIELD};
                int cy = h / 2 + 10;
                for (Item item : cdItems) {
                    ItemStack st = new ItemStack(item);
                    if (mc.player.getItemCooldownManager().isCoolingDown(st)) {
                        int pct = Math.round(mc.player.getItemCooldownManager().getCooldownProgress(st, 0.0f) * 100);
                        drawStyledBox(ctx, 6, cy, 62, 20, accent);
                        ctx.drawItem(st, 9, cy + 2);
                        ctx.drawTextWithShadow(mc.textRenderer, pct + "%", 30, cy + 6, 0xFFFFFF);
                        cy += 23;
                    }
                }
            }

            if (autoClicker) ctx.drawCenteredTextWithShadow(mc.textRenderer, "§c[AUTO-CLICK]", w / 2, h / 2 + 12, 0xFF5555);

            if (showMyArmor) {
                EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
                int x = w / 2 + 10;
                int y = h - 55;
                for (EquipmentSlot s : slots) {
                    ItemStack a = mc.player.getEquippedStack(s);
                    if (!a.isEmpty()) {
                        ctx.drawItem(a, x, y);
                        if (a.isDamageable()) {
                            int max = a.getMaxDamage();
                            ctx.drawTextWithShadow(mc.textRenderer, ((max - a.getDamage()) * 100 / max) + "%", x, y - 10, 0x00FF00);
                        }
                        x += 22;
                    }
                }
            }
            if (showTargetHud && mc.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof PlayerEntity t) {
                int bx = w / 2 + 15, by = h / 2 + 22;
                drawStyledBox(ctx, bx - 4, by - 4, 102, 48, accent);
                ctx.drawTextWithShadow(mc.textRenderer, t.getName().getString(), bx, by, 0xFFFFFF);
                ctx.drawTextWithShadow(mc.textRenderer, String.format("HP: %.1f", t.getHealth() + t.getAbsorptionAmount()), bx, by + 11, 0xFF5555);
                EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
                int ax = bx;
                for (EquipmentSlot s : slots) {
                    ItemStack a = t.getEquippedStack(s);
                    if (!a.isEmpty()) { ctx.drawItem(a, ax, by + 23); ax += 18; }
                }
            }

            if (showPotions) {
                int py = h / 2 - 55;
                for (StatusEffectInstance eff : mc.player.getStatusEffects()) {
                    int sec = eff.getDuration() / 20;
                    ctx.drawTextWithShadow(mc.textRenderer, eff.getEffectType().value().getName().getString() + String.format(" [%d:%02d]", sec / 60, sec % 60), 8, py, accent);
                    py += 12;
                }
            }
        });
    }

    private static String fixRussianLayout(String input) {
        String ru = "йцукенгшщзхъфывапролджэячсмитьбю.";
        String en = "qwertyuiop[]asdfghjkl;'zxcvbnm,./";
        StringBuilder sb = new StringBuilder();
        for (char c : input.toCharArray()) {
            int idx = ru.indexOf(Character.toLowerCase(c));
            if (idx != -1) { char m = en.charAt(idx); sb.append(Character.isUpperCase(c) ? Character.toUpperCase(m) : m); }
            else sb.append(c);
        }
        return sb.toString();
    }

    public static class VisualsMenuScreen extends Screen {
        protected VisualsMenuScreen() { super(Text.literal(MOD_NAME + " Hub")); }

        @Override
        protected void init() {
            int l = this.width / 2 - 165, r = this.width / 2 + 5, y = this.height / 2 - 70;
            this.addDrawableChild(ButtonWidget.builder(Text.literal("Watermark: " + (showWatermark ? "§aВКЛ" : "§cВЫКЛ")), b -> { showWatermark = !showWatermark; b.setMessage(Text.literal("Watermark: " + (showWatermark ? "§aВКЛ" : "§cВЫКЛ"))); }).dimensions(l, y, 160, 20).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal("Near 100m: " + (showNear ? "§aВКЛ" : "§cВЫКЛ")), b -> { showNear = !showNear; b.setMessage(Text.literal("Near 100m: " + (showNear ? "§aВКЛ" : "§cВЫКЛ"))); }).dimensions(l, y + 22, 160, 20).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal("KeyBinds: " + (showKeyBinds ? "§aВКЛ" : "§cВЫКЛ")), b -> { showKeyBinds = !showKeyBinds; b.setMessage(Text.literal("KeyBinds: " + (showKeyBinds ? "§aВКЛ" : "§cВЫКЛ"))); }).dimensions(l, y + 44, 160, 20).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal("Cooldowns: " + (showCooldowns ? "§aВКЛ" : "§cВЫКЛ")), b -> { showCooldowns = !showCooldowns; b.setMessage(Text.literal("Cooldowns: " + (showCooldowns ? "§aВКЛ" : "§cВЫКЛ"))); }).dimensions(l, y + 66, 160, 20).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal("Моя броня: " + (showMyArmor ? "§aВКЛ" : "§cВЫКЛ")), b -> { showMyArmor = !showMyArmor; b.setMessage(Text.literal("Моя броня: " + (showMyArmor ? "§aВКЛ" : "§cВЫКЛ"))); }).dimensions(l, y + 88, 160, 20).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal("Target HUD: " + (showTargetHud ? "§aВКЛ" : "§cВЫКЛ")), b -> { showTargetHud = !showTargetHud; b.setMessage(Text.literal("Target HUD: " + (showTargetHud ? "§aВКЛ" : "§cВЫКЛ"))); }).dimensions(l, y + 110, 160, 20).build());

            this.addDrawableChild(ButtonWidget.builder(Text.literal("Эффекты: " + (showPotions ? "§aВКЛ" : "§cВЫКЛ")), b -> { showPotions = !showPotions; b.setMessage(Text.literal("Эффекты: " + (showPotions ? "§aВКЛ" : "§cВЫКЛ"))); }).dimensions(r, y, 160, 20).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal("FullBright: " + (fullBright ? "§aВКЛ" : "§cВЫКЛ")), b -> { fullBright = !fullBright; b.setMessage(Text.literal("FullBright: " + (fullBright ? "§aВКЛ" : "§cВЫКЛ"))); }).dimensions(r, y + 22, 160, 20).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal("Streamer: " + (streamerMode ? "§aВКЛ" : "§cВЫКЛ")), b -> { streamerMode = !streamerMode; b.setMessage(Text.literal("Streamer: " + (streamerMode ? "§aВКЛ" : "§cВЫКЛ"))); }).dimensions(r, y + 44, 160, 20).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal("ChatHelper: " + (chatHelper ? "§aВКЛ" : "§cВЫКЛ")), b -> { chatHelper = !chatHelper; b.setMessage(Text.literal("ChatHelper: " + (chatHelper ? "§aВКЛ" : "§cВЫКЛ"))); }).dimensions(r, y + 66, 160, 20).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal("PvP Safe: " + (pvpSafe ? "§aВКЛ" : "§cВЫКЛ")), b -> { pvpSafe = !pvpSafe; b.setMessage(Text.literal("PvP Safe: " + (pvpSafe ? "§aВКЛ" : "§cВЫКЛ"))); }).dimensions(r, y + 88, 160, 20).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal("Автокликер (R): " + (autoClicker ? "§aВКЛ" : "§cВЫКЛ")), b -> { autoClicker = !autoClicker; b.setMessage(Text.literal("Автокликер (R): " + (autoClicker ? "§aВКЛ" : "§cВЫКЛ"))); }).dimensions(r, y + 110, 160, 20).build());

            this.addDrawableChild(ButtonWidget.builder(Text.literal("Скорость: " + (20 / clickDelayTicks) + " CPS"), b -> { clickDelayTicks = (clickDelayTicks == 1) ? 2 : (clickDelayTicks == 2 ? 4 : 1); b.setMessage(Text.literal("Скорость: " + (20 / clickDelayTicks) + " CPS")); }).dimensions(l, y + 135, 160, 20).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal("Цвет темы: " + THEME_NAMES[themeIndex]), b -> { themeIndex = (themeIndex + 1) % THEME_NAMES.length; b.setMessage(Text.literal("Цвет темы: " + THEME_NAMES[themeIndex])); }).dimensions(r, y + 135, 160, 20).build());
        }

        @Override
        public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
            int accent = getAccentColor();
            drawStyledBox(ctx, this.width / 2 - 175, this.height / 2 - 95, 350, 195, accent);
            ctx.drawCenteredTextWithShadow(this.textRenderer, MOD_NAME + " Hub §7| §fRShift - Меню | C - Zoom | R - Clicker", this.width / 2, this.height / 2 - 86, accent);
            super.render(ctx, mouseX, mouseY, delta);
        }
    }
}
