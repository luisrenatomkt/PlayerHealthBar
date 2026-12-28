package com.playerhealthbar.client;

import com.playerhealthbar.logic.HealthRules;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

final class HealthTracker {
    private static final double REACH = 6.0;

    private final Map<UUID, PlayerData> players = new HashMap<UUID, PlayerData>();
    private World world;
    private int previousLocalHurtTime;
    private long localHurtAt = Long.MIN_VALUE / 2;

    Map<UUID, PlayerData> players() {
        return players;
    }

    PlayerData data(EntityPlayer player) {
        PlayerData data = players.get(player.getUniqueID());
        if (data == null || data.player != player) {
            data = new PlayerData(player);
            players.put(player.getUniqueID(), data);
        }
        return data;
    }

    void clear() {
        players.clear();
        world = null;
        previousLocalHurtTime = 0;
        localHurtAt = Long.MIN_VALUE / 2;
    }

    void tick(Minecraft mc) {
        if (mc.theWorld == null || mc.thePlayer == null) {
            clear();
            return;
        }
        if (world != mc.theWorld) {
            clear();
            world = mc.theWorld;
        }
        long now = Minecraft.getSystemTime();
        EntityPlayer self = mc.thePlayer;
        if (self.hurtTime > previousLocalHurtTime) {
            localHurtAt = now;
        }
        previousLocalHurtTime = self.hurtTime;

        for (PlayerData data : players.values()) {
            data.seen = false;
        }
        for (EntityPlayer player : mc.theWorld.playerEntities) {
            if (player != self) {
                update(data(player), self, now);
            }
        }
        for (Iterator<PlayerData> it = players.values().iterator(); it.hasNext();) {
            if (!it.next().seen) {
                it.remove();
            }
        }
    }

    private void update(PlayerData data, EntityPlayer self, long now) {
        EntityPlayer player = data.player;
        data.seen = true;

        float health = player.getHealth();
        float max = player.getMaxHealth();
        boolean valid = HealthRules.isValid(health, max);
        boolean dropped = valid && data.valid && health < data.health;
        if (valid && (health != data.health || max != data.maxHealth)) {
            data.text = HealthRules.text(Math.min(health, max), max);
        }
        data.valid = valid;
        if (valid) {
            data.health = health;
            data.maxHealth = max;
        }

        if (player.hurtTime > data.previousHurtTime || dropped) {
            data.combat.targetDamaged(now);
        }
        data.previousHurtTime = player.hurtTime;

        boolean newSwing = player.isSwingInProgress
                && (!data.wasSwinging || player.swingProgressInt < data.previousSwingProgress);
        data.wasSwinging = player.isSwingInProgress;
        data.previousSwingProgress = player.swingProgressInt;
        if (newSwing && isAimingAt(player, self)) {
            data.combat.aimedSwing(now);
        }
        data.combat.correlateLocalDamage(localHurtAt);
    }

    private static boolean isAimingAt(EntityPlayer attacker, EntityPlayer target) {
        if (attacker.getDistanceSqToEntity(target) > REACH * REACH) {
            return false;
        }
        Vec3 eyes = attacker.getPositionEyes(1.0F);
        Vec3 look = attacker.getLook(1.0F);
        Vec3 end = eyes.addVector(look.xCoord * REACH, look.yCoord * REACH, look.zCoord * REACH);
        AxisAlignedBB box = target.getEntityBoundingBox().expand(0.5, 0.5, 0.5);
        return box.isVecInside(eyes) || box.calculateIntercept(eyes, end) != null;
    }
}
