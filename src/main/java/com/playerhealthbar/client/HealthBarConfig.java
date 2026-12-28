package com.playerhealthbar.client;

import java.io.File;
import net.minecraftforge.common.config.Configuration;

public final class HealthBarConfig {
    public static final String CATEGORY = Configuration.CATEGORY_GENERAL;
    private static Configuration config;

    public static boolean enabled, showHeart, showNumbers, animations, hideAllies, hideInvisible, debug;
    public static float scale, heightOffset, maxDistance, combatSeconds, opacity;
    public static int width, height;

    private HealthBarConfig() {}

    public static void load(File file) {
        config = new Configuration(file);
        config.load();
        sync();
    }

    public static Configuration get() {
        return config;
    }

    public static void sync() {
        enabled = bool("enabled", true, "Ativa o mod");
        showHeart = bool("showHeart", true, "Mostra o coracao");
        showNumbers = bool("showNumbers", true, "Mostra o HP numerico");
        animations = bool("animations", true, "Animacoes de HP e fade");
        hideAllies = bool("hideTeammates", false, "Oculta aliados (mesmo time do scoreboard)");
        hideInvisible = bool("hideInvisible", true, "Oculta jogadores invisiveis");
        debug = bool("debug", false, "Mostra no chat o motivo de a barra aparecer ou nao");
        scale = number("scale", 1.0F, 0.5F, 3.0F, "Escala da barra");
        width = integer("width", 40, 20, 100, "Largura em pixels");
        height = integer("height", 7, 4, 16, "Altura em pixels");
        heightOffset = number("heightOffset", 0.0F, -0.5F, 2.0F, "Altura extra acima da cabeca (blocos)");
        maxDistance = number("maxDistance", 30.0F, 4.0F, 64.0F, "Distancia maxima (blocos)");
        combatSeconds = number("combatSeconds", 5.0F, 1.0F, 30.0F, "Duracao do combate (segundos)");
        opacity = number("opacity", 1.0F, 0.1F, 1.0F, "Opacidade");
        if (config.hasChanged()) {
            config.save();
        }
    }

    private static boolean bool(String key, boolean def, String comment) {
        return config.getBoolean(key, CATEGORY, def, comment);
    }

    private static int integer(String key, int def, int min, int max, String comment) {
        return config.getInt(key, CATEGORY, def, min, max, comment);
    }

    private static float number(String key, float def, float min, float max, String comment) {
        return config.getFloat(key, CATEGORY, def, min, max, comment);
    }
}
