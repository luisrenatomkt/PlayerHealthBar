package com.playerhealthbar.client;

import com.playerhealthbar.logic.CombatTracker;
import com.playerhealthbar.logic.HealthAnimation;
import net.minecraft.entity.player.EntityPlayer;

final class PlayerData {
    final EntityPlayer player;
    final CombatTracker combat = new CombatTracker();
    final HealthAnimation animation = new HealthAnimation();

    boolean valid;
    boolean unknown;
    int hitsAtFull;
    String source = "entidade";
    float health = -1.0F;
    float maxHealth = -1.0F;
    String text = "";
    float textHealth = -1.0F;
    float textMax = -1.0F;

    int previousHurtTime;
    int previousSwingProgress;
    boolean wasSwinging;
    boolean seen;

    PlayerData(EntityPlayer player) {
        this.player = player;
        this.previousHurtTime = player.hurtTime;
    }
}
