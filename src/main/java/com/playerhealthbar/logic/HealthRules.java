package com.playerhealthbar.logic;

/** Regras puras (sem Minecraft): validacao, cores e texto do HP. */
public final class HealthRules {
    public static final int GREEN = 0x00E834, LIME = 0x7DF700, YELLOW = 0xFFFF00, ORANGE = 0xFF7D00;

    private HealthRules() {}

    public static boolean isValid(float health, float max) {
        return !Float.isNaN(health) && !Float.isNaN(max) && !Float.isInfinite(health)
                && !Float.isInfinite(max) && max > 0.0F && health >= 0.0F && health <= max + 0.001F;
    }

    public static float ratio(float health, float max) {
        return Math.max(0.0F, Math.min(1.0F, health / max));
    }

    public static int color(float ratio) {
        if (ratio >= 0.75F) return GREEN;
        if (ratio >= 0.50F) return LIME;
        if (ratio >= 0.25F) return YELLOW;
        return ORANGE;
    }

    public static String text(float health, float max) {
        return number(health) + "/" + number(max) + " HP";
    }

    /** Arredonda para cima em uma casa, para um jogador vivo nunca aparecer com 0. */
    private static String number(float value) {
        int tenths = (int) Math.ceil(value * 10.0F - 0.001F);
        return tenths % 10 == 0 ? Integer.toString(tenths / 10) : (tenths / 10) + "." + (tenths % 10);
    }
}
