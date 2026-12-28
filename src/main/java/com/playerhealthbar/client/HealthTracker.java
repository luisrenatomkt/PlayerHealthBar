package com.playerhealthbar.client;

import com.playerhealthbar.logic.HealthRules;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

final class HealthTracker {
    private static final double REACH = 6.0;
    private static final int[] SLOTS = {2, 0};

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
        data.source = "entidade";
        float shared = scoreboardHealth(player);
        // O placar de vida e usado quando a entidade fica parada no maximo
        if (shared >= 0.0F && health >= max && max > 0.0F && shared <= max + 20.0F) {
            health = Math.min(shared, max); // pode incluir absorcao
            data.source = "placar";
        }
        boolean valid = HealthRules.isValid(health, max);
        boolean dropped = valid && data.valid && health < data.health;
        data.valid = valid;
        if (valid) {
            data.health = health;
            data.maxHealth = max;
        }

        boolean hurt = player.hurtTime > data.previousHurtTime;
        if (hurt || dropped) {
            data.combat.targetDamaged(now);
        }
        // Varios golpes sem o HP sair do maximo: o dado nao e confiavel
        if (!valid || health < max || "placar".equals(data.source)) {
            data.hitsAtFull = 0;
        } else if (hurt && data.hitsAtFull < 3) {
            data.hitsAtFull++;
        }
        data.unknown = data.hitsAtFull >= 3;
        if (valid) {
            if (data.unknown) {
                data.text = "HP ?";
                data.textHealth = -1.0F;
            } else if (health != data.textHealth || max != data.textMax) {
                data.text = HealthRules.text(Math.min(health, max), max);
                data.textHealth = health;
                data.textMax = max;
            }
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

    /** Vida publicada pelo proprio servidor no placar (abaixo do nome ou Tab); -1 se nao houver. */
    static float scoreboardHealth(EntityPlayer player) {
        Scoreboard board = player.worldObj.getScoreboard();
        for (int slot : SLOTS) {
            ScoreObjective objective = board.getObjectiveInDisplaySlot(slot);
            if (objective != null && isHealth(objective)
                    && board.entityHasObjective(player.getName(), objective)) {
                return board.getValueFromObjective(player.getName(), objective).getScorePoints();
            }
        }
        return -1.0F;
    }

    private static boolean isHealth(ScoreObjective objective) {
        if (objective.getRenderType() == IScoreObjectiveCriteria.EnumRenderType.HEARTS) {
            return true;
        }
        String title = EnumChatFormatting.getTextWithoutFormattingCodes(objective.getDisplayName())
                .toLowerCase(Locale.ROOT);
        return title.contains("\u2764") || title.contains("\u2665") || title.contains("health")
                || title.equals("hp") || title.contains("vida");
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
