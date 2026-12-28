package com.playerhealthbar.logic;

/** Interpolacao apenas visual; o numero de HP usa sempre o valor real. */
public final class HealthAnimation {
    private float shown = -1.0F;
    private float alpha;

    public void update(float target, boolean visible, float seconds, boolean animate) {
        if (!animate) {
            shown = target;
            alpha = visible ? 1.0F : 0.0F;
            return;
        }
        if (shown < 0.0F || alpha <= 0.0F) {
            shown = target;
        } else {
            shown += (target - shown) * (float) (1.0 - Math.exp(-12.0 * seconds));
        }
        alpha = visible ? Math.min(1.0F, alpha + seconds / 0.2F) : Math.max(0.0F, alpha - seconds / 0.4F);
    }

    public float shown() {
        return Math.max(0.0F, Math.min(1.0F, shown));
    }

    public float alpha() {
        return alpha;
    }

    public void reset() {
        shown = -1.0F;
        alpha = 0.0F;
    }
}
