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
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;

public class MyVisualsClient implements ClientModInitializer {

    public static boolean showMyArmor = true;
    public static boolean showTargetHud = true;
    public static boolean showPotions = true;
    public static boolean fullBright = false;
    public static boolean autoClicker = false;
    public static int clickDelayTicks = 2;
    public static boolean chatHelper = true;
    public static boolean pvpSafe = true;

    private static int clickTimer = 0;
    private static long lastExitAttempt = 0;
    private static double savedFov = -1;

    private static KeyBinding openMenuKey;
    private static KeyBinding zoomKey;
    private static KeyBinding clickerKey;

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
                mc.player.sendMessage(Text.literal("§b[MyVisuals] §fАвтокликер: " + (autoClicker ? "§aВКЛ" : "§cВЫКЛ")), true);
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
                ctx.fill(bx - 4, by - 4, bx + 95, by + 45, 0x90000000);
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
                int py = h / 2 - 40;
                for (StatusEffectInstance eff : mc.player.getStatusEffects()) {
                    int sec = eff.getDuration() / 20;
                    ctx.drawTextWithShadow(mc.textRenderer, eff.getEffectType().value().getName().getString() + String.format(" [%d:%02d]", sec / 60, sec % 60), 8, py, 0x55FFFF);
                    py += 12;
                }
            }
        });
    }

    private static String fixRussianLayout(String input) {
        String ru = "йцукенгшщзхъфывапролджэячсмитьбю.", en = "qwertyuiop[]asdfghjkl;'zxcvbnm,./";
        StringBuilder sb = new StringBuilder();
        for (char c : input.toCharArray()) {
            int idx = ru.indexOf(Character.toLowerCase(c));
            if (idx != -1) { char m = en.charAt(idx); sb.append(Character.isUpperCase(c) ? Character.toUpperCase(m) : m); }
            else sb.append(c);
        }
        return sb.toString();
    }

    public static class VisualsMenuScreen extends Screen {
        protected VisualsMenuScreen() { super(Text.literal("MyVisuals Panel")); }

        @Override
        protected void init() {
            int l = this.width / 2 - 165, r = this.width / 2 + 5, y = this.height / 2 - 45;
            this.addDrawableChild(ButtonWidget.builder(Text.literal("Моя броня: " + (showMyArmor ? "§aВКЛ" : "§cВЫКЛ")), b -> { showMyArmor = !showMyArmor; b.setMessage(Text.literal("Моя броня: " + (showMyArmor ? "§aВКЛ" : "§cВЫКЛ"))); }).dimensions(l, y, 160, 20).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal("Target HUD: " + (showTargetHud ? "§aВКЛ" : "§cВЫКЛ")), b -> { showTargetHud = !showTargetHud; b.setMessage(Text.literal("Target HUD: " + (showTargetHud ? "§aВКЛ" : "§cВЫКЛ"))); }).dimensions(l, y + 25, 160, 20).build());

            this.addDrawableChild(ButtonWidget.builder(Text.literal("Эффекты: " + (showPotions ? "§aВКЛ" : "§cВЫКЛ")), b -> { showPotions = !showPotions; b.setMessage(Text.literal("Эффекты: " + (showPotions ? "§aВКЛ" : "§cВЫКЛ"))); }).dimensions(l, y + 50, 160, 20).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal("FullBright: " + (fullBright ? "§aВКЛ" : "§cВЫКЛ")), b -> { fullBright = !fullBright; b.setMessage(Text.literal("FullBright: " + (fullBright ? "§aВКЛ" : "§cВЫКЛ"))); }).dimensions(l, y + 75, 160, 20).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal("Автокликер (R): " + (autoClicker ? "§aВКЛ" : "§cВЫКЛ")), b -> { autoClicker = !autoClicker; b.setMessage(Text.literal("Автокликер (R): " + (autoClicker ? "§aВКЛ" : "§cВЫКЛ"))); }).dimensions(r, y, 160, 20).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal("Скорость: " + (20 / clickDelayTicks) + " CPS"), b -> { clickDelayTicks = (clickDelayTicks == 1) ? 2 : (clickDelayTicks == 2 ? 4 : 1); b.setMessage(Text.literal("Скорость: " + (20 / clickDelayTicks) + " CPS")); }).dimensions(r, y + 25, 160,20).build());

            this.addDrawableChild(ButtonWidget.builder(Text.literal("ChatHelper: " + (chatHelper ? "§aВКЛ" : "§cВЫКЛ")), b -> { chatHelper = !chatHelper; b.setMessage(Text.literal("ChatHelper: " + (chatHelper ? "§aВКЛ" : "§cВЫКЛ"))); }).dimensions(r, y + 50, 160, 20).build());
            this.addDrawableChild(ButtonWidget.builder(Text.literal("PvP Safe: " + (pvpSafe ? "§aВКЛ" : "§cВЫКЛ")), b -> { pvpSafe = !pvpSafe; b.setMessage(Text.literal("PvP Safe: " + (pvpSafe ? "§aВКЛ" : "§cВЫКЛ"))); }).dimensions(r, y + 75, 160, 20).build());
        }

        @Override
        public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
            ctx.fill(this.width / 2 - 175, this.height / 2 - 75, this.width / 2 + 175, this.height / 2 + 65, 0xA0000000);
            ctx.drawCenteredTextWithShadow(this.textRenderer, "§bMyVisuals §f| RShift - Меню | C - Зум | R - Кликер", this.width / 2, this.height / 2 - 65, 0xFFFFFF);
            super.render(ctx, mouseX, mouseY, delta);
        }
    }
}
