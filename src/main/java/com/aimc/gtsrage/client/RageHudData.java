package com.aimc.gtsrage.client;

public final class RageHudData {
    private static boolean hasTarget = false;
    private static String name = "";
    private static double rage = 0.0;
    private static double maxRage = 100.0;
    private static float distance = 0.0F;

    private RageHudData() {
    }

    public static void update(boolean hasTarget, String name, double rage, double maxRage, float distance) {
        RageHudData.hasTarget = hasTarget;
        RageHudData.name = name == null ? "" : name;
        RageHudData.rage = rage;
        RageHudData.maxRage = Math.max(1.0, maxRage);
        RageHudData.distance = distance;
    }

    public static void clear() {
        hasTarget = false;
        name = "";
        rage = 0.0;
        distance = 0.0F;
    }

    public static boolean hasTarget() {
        return hasTarget;
    }

    public static String name() {
        return name;
    }

    public static double rage() {
        return rage;
    }

    public static double maxRage() {
        return maxRage;
    }

    public static float distance() {
        return distance;
    }
}
