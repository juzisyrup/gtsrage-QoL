package com.aimc.gtsrage.tweaks;

/**
 * Carries the current "flag damage" occurrence index from AnimatedAttack.damageFlag()
 * down to Hit.hurtArea(), so per-segment damage tables (firefly stomp_barrage) can be
 * resolved without touching GTS classes.
 */
public final class SegmentContext {
    private static final double[] STOMP_BARRAGE = {3.0, 3.0, 3.0, 1.5, 1.5, 1.5, 1.5};
    private static final ThreadLocal<Integer> OCCURRENCE = new ThreadLocal<>();

    private SegmentContext() {
    }

    public static void begin(int occurrence) {
        OCCURRENCE.set(occurrence);
    }

    public static int occurrence() {
        Integer v = OCCURRENCE.get();
        return v == null ? -1 : v;
    }

    public static void end() {
        OCCURRENCE.remove();
    }

    /**
     * @return the base per-hit damage override for the given attack/occurrence, or NaN when none applies.
     */
    public static double overrideFor(String attackId, int occurrence) {
        if (!"stomp_barrage".equals(attackId) || occurrence < 0) return Double.NaN;
        return STOMP_BARRAGE[Math.min(occurrence, STOMP_BARRAGE.length - 1)];
    }
}
