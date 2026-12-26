package com.example.myvisuals;
import java.util.*;
public class AuraConfig {
    public static boolean nearEnabled = true, wingsEnabled = true;
    public static float nearRadius = 100.0f;
    public static final List<String> friends = new ArrayList<>();
    public static boolean noFriendDamage = true;
    public static boolean notifyFriendJoin = true;
    public static boolean fakeNickEnabled = false;
    public static String fakeNick = "AuraPlayer";
    public static float swordScale = 0.85f, axeScale = 0.85f, shieldScale = 0.80f, totemScale = 0.75f;
    public static float itemX = 0.0f, itemY = 0.0f, itemZ = 0.0f;
    public static float swingSpeedMultiplier = 1.0f;
    public static int currentTheme = 0;
    public static final String[] THEME_NAMES = {"Фиолетовая","Оранжевая","Синяя","Холодная","Красная","Зелёная","Тёмная"};
    public static final int[] THEME_ACCENT = {0xFF7B2CBF,0xFFFF6D00,0xFF0077B6,0xFF00B4D8,0xFFD90429,0xFF2B9348,0xFF495057};
    public static final int[] THEME_BG = {0xDD1A0B2E,0xDD2B1200,0xDD031926,0xDD0A2533,0xDD2B050B,0xDD082411,0xDD18191C};
    public static int getModifiedSwingDuration(int base) { return Math.max(1, Math.round(base / swingSpeedMultiplier)); }
    public static boolean isFriend(String n) { return n != null && friends.stream().anyMatch(f -> f.equalsIgnoreCase(n)); }
}
