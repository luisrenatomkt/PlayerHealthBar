package com.playerhealthbar.client;

import com.playerhealthbar.PlayerHealthBar;
import com.playerhealthbar.logic.HealthRules;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class RenderHandler {
    private final HealthTracker tracker = new HealthTracker();
    private final HealthBarRenderer renderer = new HealthBarRenderer();
    private long lastFrame;

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (HealthBarConfig.enabled) {
            tracker.tick(Minecraft.getMinecraft());
        } else {
            tracker.clear();
        }
    }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (HealthBarConfig.enabled && event.entityPlayer == mc.thePlayer && event.target instanceof EntityPlayer) {
            tracker.data((EntityPlayer) event.target).combat.localAttack(Minecraft.getSystemTime());
        }
    }

    @SubscribeEvent
    public void onRenderWorld(RenderWorldLastEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        long now = Minecraft.getSystemTime();
        float seconds = Math.min(0.1F, Math.max(0L, now - lastFrame) / 1000.0F);
        lastFrame = now;
        if (!HealthBarConfig.enabled || mc.theWorld == null || mc.thePlayer == null || mc.gameSettings.hideGUI) {
            return;
        }
        long duration = (long) (HealthBarConfig.combatSeconds * 1000.0F);
        double maxSq = HealthBarConfig.maxDistance * HealthBarConfig.maxDistance;

        for (PlayerData data : tracker.players().values()) {
            EntityPlayer player = data.player;
            boolean hidden = !data.valid || player.isSpectator()
                    || mc.thePlayer.getDistanceSqToEntity(player) > maxSq
                    || (HealthBarConfig.hideInvisible && player.isInvisible())
                    || (HealthBarConfig.hideAllies && mc.thePlayer.isOnSameTeam(player));
            if (hidden) {
                data.animation.reset();
                continue;
            }
            float ratio = HealthRules.ratio(data.health, data.maxHealth);
            data.animation.update(ratio, data.combat.isActive(now, duration), seconds, HealthBarConfig.animations);
            if (data.animation.alpha() > 0.0F) {
                renderer.render(mc, data, event.partialTicks);
            }
        }
    }

    @SubscribeEvent
    public void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
        if (PlayerHealthBar.MODID.equals(event.modID)) {
            HealthBarConfig.sync();
        }
    }
}
