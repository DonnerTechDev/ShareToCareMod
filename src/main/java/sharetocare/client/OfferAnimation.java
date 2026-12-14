package sharetocare.client;

import net.minecraft.util.Mth;

/** 0..1 blend for the local first-person offering motion, so the hand glides instead of snapping. */
final class OfferAnimation {
    /** Fraction of the full motion per tick: 4 ticks (0.2 s) from rest to fully held out. */
    private static final float SPEED = 0.25F;

    private static float previous;
    private static float current;

    private OfferAnimation() {}

    static void tick(boolean offering) {
        previous = current;
        float target = offering ? 1.0F : 0.0F;
        current += Math.clamp(target - current, -SPEED, SPEED);
    }

    static void reset() {
        previous = 0.0F;
        current = 0.0F;
    }

    /** Eased progress for this frame. */
    static float progress(float partialTick) {
        float t = Mth.lerp(partialTick, previous, current);
        return t * t * (3.0F - 2.0F * t); // smoothstep
    }
}
