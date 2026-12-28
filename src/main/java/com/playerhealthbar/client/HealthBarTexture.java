package com.playerhealthbar.client;

import com.playerhealthbar.PlayerHealthBar;
import net.minecraft.util.ResourceLocation;

final class HealthBarTexture {
    static final ResourceLocation HEART = load("heart");
    static final ResourceLocation FRAME = load("frame");
    static final ResourceLocation FILL = load("fill");

    private HealthBarTexture() {}

    private static ResourceLocation load(String name) {
        return new ResourceLocation(PlayerHealthBar.MODID, "textures/gui/" + name + ".png");
    }
}
