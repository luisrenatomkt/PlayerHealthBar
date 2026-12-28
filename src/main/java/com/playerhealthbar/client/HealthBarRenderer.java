package com.playerhealthbar.client;

import com.playerhealthbar.logic.HealthRules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

final class HealthBarRenderer {
    private static final int HEART_W = 13, HEART_H = 11, GAP = 1;

    void render(Minecraft mc, PlayerData data, float partial) {
        EntityPlayer p = data.player;
        RenderManager manager = mc.getRenderManager();
        double x = p.lastTickPosX + (p.posX - p.lastTickPosX) * partial - manager.viewerPosX;
        double y = p.lastTickPosY + (p.posY - p.lastTickPosY) * partial - manager.viewerPosY;
        double z = p.lastTickPosZ + (p.posZ - p.lastTickPosZ) * partial - manager.viewerPosZ;

        // acima da NameTag (e da linha extra "below name" do scoreboard)
        y += p.height + 0.85 + HealthBarConfig.heightOffset - (p.isSneaking() ? 0.25 : 0.0);
        if (p.worldObj.getScoreboard().getObjectiveInDisplaySlot(2) != null
                && mc.thePlayer.getDistanceSqToEntity(p) < 100.0) {
            y += 0.28;
        }

        float alpha = data.animation.alpha() * HealthBarConfig.opacity;
        float scale = 0.02666667F * HealthBarConfig.scale;
        int width = HealthBarConfig.width;
        int height = HealthBarConfig.height;
        int heartSpace = HealthBarConfig.showHeart ? HEART_W + GAP : 0;
        float left = -(width + heartSpace) / 2.0F;
        float barLeft = left + heartSpace;

        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        GlStateManager.rotate(-manager.playerViewY, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(mc.gameSettings.thirdPersonView == 2 ? -manager.playerViewX : manager.playerViewX,
                1.0F, 0.0F, 0.0F);
        GlStateManager.scale(-scale, -scale, scale);
        GlStateManager.disableLighting();
        GlStateManager.enableDepth();
        GlStateManager.depthMask(false);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.alphaFunc(GL11.GL_GREATER, 0.0F);

        float fill = (width - 2) * data.animation.shown();
        if (!data.unknown && data.health > 0.0F && fill > 0.0F) {
            // cor baseada no HP real: nao oscila durante a animacao
            int color = HealthRules.color(HealthRules.ratio(data.health, data.maxHealth));
            quad(mc, HealthBarTexture.FILL, barLeft + 1, 1, fill, height - 2, 0, 0, 1, 1, color, alpha);
        }
        frame(mc, barLeft, width, height, alpha);
        if (HealthBarConfig.showHeart) {
            quad(mc, HealthBarTexture.HEART, left, (height - HEART_H) / 2.0F, HEART_W, HEART_H,
                    0, 0, 1, 1, 0xFFFFFF, alpha);
        }

        int textAlpha = (int) (alpha * 255.0F);
        if (HealthBarConfig.showNumbers && textAlpha >= 8) {
            float textX = -mc.fontRendererObj.getStringWidth(data.text) / 2.0F;
            mc.fontRendererObj.drawString(data.text, textX, -11.0F, (textAlpha << 24) | 0xFFFFFF, true);
        }

        GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1F);
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
    }

    /** Contorno de 1px: quatro faixas, sem distorcer em qualquer tamanho. */
    private void frame(Minecraft mc, float x, int w, int h, float alpha) {
        ResourceLocation t = HealthBarTexture.FRAME;
        quad(mc, t, x, 0, w, 1, 0, 0, 1, 1, 0xFFFFFF, alpha);
        quad(mc, t, x, h - 1, w, 1, 0, 0, 1, 1, 0xFFFFFF, alpha);
        quad(mc, t, x, 1, 1, h - 2, 0, 0, 1, 1, 0xFFFFFF, alpha);
        quad(mc, t, x + w - 1, 1, 1, h - 2, 0, 0, 1, 1, 0xFFFFFF, alpha);
    }

    private void quad(Minecraft mc, ResourceLocation texture, float x, float y, float w, float h,
                      float u0, float v0, float u1, float v1, int rgb, float alpha) {
        mc.getTextureManager().bindTexture(texture); // o TextureManager mantem cache
        float r = ((rgb >> 16) & 255) / 255.0F;
        float g = ((rgb >> 8) & 255) / 255.0F;
        float b = (rgb & 255) / 255.0F;
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer buffer = tessellator.getWorldRenderer();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
        buffer.pos(x, y + h, 0).tex(u0, v1).color(r, g, b, alpha).endVertex();
        buffer.pos(x + w, y + h, 0).tex(u1, v1).color(r, g, b, alpha).endVertex();
        buffer.pos(x + w, y, 0).tex(u1, v0).color(r, g, b, alpha).endVertex();
        buffer.pos(x, y, 0).tex(u0, v0).color(r, g, b, alpha).endVertex();
        tessellator.draw();
    }
}
