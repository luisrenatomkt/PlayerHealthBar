package com.playerhealthbar.logic;

/**
 * Estado de combate de UM adversario. So ativa com evidencia combinada:
 * ataque local + dano visto no alvo, ou golpe do alvo mirado em voce + dano em voce.
 */
public final class CombatTracker {
    private static final long ATTACK_WINDOW = 1500L;
    private static final long SWING_WINDOW = 300L;
    private static final long NEVER = Long.MIN_VALUE / 4;

    private long lastAttack = NEVER;
    private long lastSwing = NEVER;
    private long lastCombat = NEVER;

    public void localAttack(long now) {
        lastAttack = now;
    }

    public void targetDamaged(long now) {
        if (now - lastAttack <= ATTACK_WINDOW) {
            lastCombat = now;
            lastAttack = NEVER;
        }
    }

    /** O adversario deu um golpe no ar mirando o jogador local, dentro do alcance. */
    public void aimedSwing(long now) {
        lastSwing = now;
    }

    public void correlateLocalDamage(long localHurtTime) {
        if (Math.abs(localHurtTime - lastSwing) <= SWING_WINDOW) {
            lastCombat = Math.max(localHurtTime, lastSwing);
            lastSwing = NEVER;
        }
    }

    public boolean isActive(long now, long durationMillis) {
        return now - lastCombat < durationMillis;
    }
}
