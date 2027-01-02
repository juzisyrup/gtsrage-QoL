package com.aimc.gtsrage.config;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class RageConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.DoubleValue MAX_RAGE;
    public static final ForgeConfigSpec.BooleanValue AFFECT_TAMED;

    public static final ForgeConfigSpec.DoubleValue PLAYER_HIT_GAIN;
    public static final ForgeConfigSpec.IntValue HIT_COOLDOWN_TICKS;
    public static final ForgeConfigSpec.DoubleValue LOW_HP_THRESHOLD;
    public static final ForgeConfigSpec.DoubleValue LOW_HP_GAIN_AT_THRESHOLD;
    public static final ForgeConfigSpec.DoubleValue LOW_HP_GAIN_AT_ZERO;
    public static final ForgeConfigSpec.DoubleValue DECAY_PER_SECOND;

    public static final ForgeConfigSpec.DoubleValue RANK1_MAX_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue RANK2_MAX_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue RANK3_MAX_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue RANK4_MAX_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue RANK1_RAGE_COST;
    public static final ForgeConfigSpec.DoubleValue RANK2_RAGE_COST;
    public static final ForgeConfigSpec.DoubleValue RANK3_RAGE_COST;
    public static final ForgeConfigSpec.DoubleValue RANK4_RAGE_COST;

    public static final ForgeConfigSpec.BooleanValue HUD_ENABLED;
    public static final ForgeConfigSpec.DoubleValue HUD_RANGE;
    public static final ForgeConfigSpec.IntValue HUD_OFFSET_X;
    public static final ForgeConfigSpec.IntValue HUD_OFFSET_Y;

    public static final ForgeConfigSpec.DoubleValue GLOBAL_DAMAGE_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue GLOBAL_RANGE_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue GLOBAL_KB_H_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue GLOBAL_KB_V_MULTIPLIER;
    public static final ForgeConfigSpec.BooleanValue SCALE_KB_V_WITH_SIZE;
    public static final ForgeConfigSpec.BooleanValue RADIAL_KNOCKBACK;
    public static final ForgeConfigSpec.BooleanValue MULTI_TICK_KNOCKBACK;
    public static final ForgeConfigSpec.DoubleValue MAX_KNOCKBACK_PER_TICK;
    public static final ForgeConfigSpec.DoubleValue SHOCKWAVE_KB_UP;
    public static final ForgeConfigSpec.BooleanValue SHOCKWAVE_SCALE_UP_WITH_SIZE;

    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> DAMAGE_OVERRIDES;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> RANGE_OVERRIDES;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> KB_H_VALUES;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> KB_V_VALUES;

    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> BASE_DAMAGES;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> WINDUP_VALUES;
    public static final ForgeConfigSpec.BooleanValue UNCAP_SIZE16;
    public static final ForgeConfigSpec.DoubleValue HEAVY_STEP_STICK_CHANCE;

    private static volatile List<? extends String> cachedSource = null;
    private static volatile Map<String, Double> cachedDamages = Collections.emptyMap();
    private static volatile List<? extends String> cachedWindupSrc = null;
    private static volatile Map<String, Double> cachedWindup = Collections.emptyMap();

    private static volatile List<? extends String> cachedDmgOvSrc = null;
    private static volatile Map<String, Double> cachedDmgOv = Collections.emptyMap();
    private static volatile List<? extends String> cachedRngOvSrc = null;
    private static volatile Map<String, Double> cachedRngOv = Collections.emptyMap();
    private static volatile List<? extends String> cachedKbHSrc = null;
    private static volatile Map<String, Double> cachedKbH = Collections.emptyMap();
    private static volatile List<? extends String> cachedKbVSrc = null;
    private static volatile Map<String, Double> cachedKbV = Collections.emptyMap();

    /**
     * Default horizontal knockback values baked from the user's tuned config (2026-12-30).
     * Includes 0.0 knockback melee moves so they can be directly edited.
     * Format: "definitionId:attackId=value"
     */
    private static final List<String> DEFAULT_KB_H_VALUES = Arrays.asList(
            // Toki (toki)
            "toki:kick=1.0",
            "toki:sweep_kick=0.6",
            "toki:stepping=0.3",
            "toki:sitting=1.0",
            "toki:stomp_squeeze=0.0",
            "toki:shoe_capture=0.0",
            "toki:shoe_stomp=0.0",
            "toki:gun_slap=0.6",
            "toki:gun_smash=0.6",
            "toki:throw=0.0",
            "toki:kiss=0.0",
            "toki:vore=0.0",

            // Ara (ara)
            "ara:tail_swipe=1.0",
            "ara:tail_slap=1.0",
            "ara:stepping=0.4",
            "ara:tail_squeeze=0.0",
            "ara:low_grab=0.0",
            "ara:waist_grab=0.0",
            "ara:chomp=0.0",
            "ara:above_attack=0.6",
            "ara:vore=0.0",

            // Candy (candy)
            "candy:kick=1.0",
            "candy:backflip=0.6",
            "candy:stepping=0.0",
            "candy:shockwave=1.0",
            "candy:swipe=0.6",
            "candy:smash=0.6",
            "candy:vore=0.0",

            // FireFly (firefly)
            "firefly:kicking=1.0",
            "firefly:sword_swing=0.6",
            "firefly:waist_slash=0.6",
            "firefly:head_slash=0.6",
            "firefly:rising_slash=0.6",
            "firefly:stepping=0.3",
            "firefly:stomp_barrage=0.0",
            "firefly:tripping=0.3",
            "firefly:waist_stab=0.6",
            "firefly:dive_slash=0.6",
            "firefly:vore=0.0",
            // Added for GTS 4.3.0 new attacks
            "toki:pin_stomp=0.0",
            "toki:swim_punch=0.6",
            "toki:swim_gun_swipe=0.4",
            "candy:swim_smash=0.2",
            "candy:swim_double_swipe=0.2",
            "firefly:heavy_step=0.0",
            "firefly:swim_stab=0.0",
            "firefly:swim_slash=0.4"
    );

    /**
     * Default vertical knockback (knockbackUp) values baked from the user's tuned config (2026-12-30).
     * Includes 0.0 knockback melee moves so they can be directly edited.
     * Format: "definitionId:attackId=value"
     */
    private static final List<String> DEFAULT_KB_V_VALUES = Arrays.asList(
            // Toki (toki)
            "toki:kick=0.6",
            "toki:sweep_kick=0.4",
            "toki:stepping=0.1",
            "toki:sitting=0.1",
            "toki:stomp_squeeze=0.0",
            "toki:shoe_capture=0.0",
            "toki:shoe_stomp=0.0",
            "toki:gun_slap=0.3",
            "toki:gun_smash=0.1",
            "toki:throw=0.0",
            "toki:kiss=0.0",
            "toki:vore=0.0",

            // Ara (ara)
            "ara:tail_swipe=0.5",
            "ara:tail_slap=0.5",
            "ara:stepping=0.1",
            "ara:tail_squeeze=0.0",
            "ara:low_grab=0.0",
            "ara:waist_grab=0.0",
            "ara:chomp=0.0",
            "ara:above_attack=0.3",
            "ara:vore=0.0",

            // Candy (candy)
            "candy:kick=0.6",
            "candy:backflip=0.9",
            "candy:stepping=0.0",
            "candy:shockwave=0.1",
            "candy:swipe=0.3",
            "candy:smash=0.1",
            "candy:vore=0.0",

            // FireFly (firefly)
            "firefly:kicking=0.6",
            "firefly:sword_swing=0.3",
            "firefly:waist_slash=0.3",
            "firefly:head_slash=0.3",
            "firefly:rising_slash=0.9",
            "firefly:stepping=0.1",
            "firefly:stomp_barrage=0.0",
            "firefly:tripping=0.1",
            "firefly:waist_stab=0.3",
            "firefly:dive_slash=0.3",
            "firefly:vore=0.0",
            // Added for GTS 4.3.0 new attacks
            "toki:pin_stomp=0.0",
            "toki:swim_punch=0.1",
            "toki:swim_gun_swipe=0.1",
            "candy:swim_smash=-0.3",
            "candy:swim_double_swipe=0.1",
            "firefly:heavy_step=0.0",
            "firefly:swim_stab=0.0",
            "firefly:swim_slash=0.1"
    );

    /**
     * Total base damage per full cast for GTS 4.3.0 melee attacks, summed over every damage
     * segment of the attack (multi-hit moves, grab ticks, shockwave core that also hits the
     * main target). Values are before the xS scale and before any multipliers.
     * Both wild and tamed definitions are listed explicitly so tamed-only differences
     * (firefly stepping 4x1.5=6.0, tamed dive_slash 6.0, ...) are never inherited by mistake.
     * Format: "definitionId:attackId=totalDamage"
     */
    private static final List<String> DEFAULT_BASE_DAMAGES = Arrays.asList(
            // Toki (toki)
            "toki:stepping=3.0",
            "toki:kick=2.5",
            "toki:sweep_kick=4.0",
            "toki:sitting=6.75",          // seat 4.0 + shockwave core 2.75
            "toki:stomp_squeeze=8.0",     // 4 segments x 2.0
            "toki:pin_stomp=5.0",         // 2.0 + 3 x 1.0
            "toki:shoe_capture=5.0",      // stomp 2.5 + shockwave core 2.5
            "toki:swim_punch=3.0",
            "toki:swim_gun_swipe=3.0",
            "toki:gun_slap=3.0",
            "toki:gun_smash=3.0",
            "toki:throw=0.0",
            "toki:shoe_stomp=0.0",
            "toki:kiss=0.0",
            "toki:vore=0.0",
            "toki:puke=0.0",
            "toki:sniper=0.0",
            "toki:spit=0.0",
            "toki:drone_release=0.0",
            "toki:leap=0.0",
            "toki:trapped_breach=0.0",
            "toki:lower_breach=0.0",

            // Tamed Toki (tamed_toki)
            "tamed_toki:stepping=3.0",
            "tamed_toki:kick=2.5",
            "tamed_toki:sweep_kick=4.0",
            "tamed_toki:sitting=6.75",
            "tamed_toki:stomp_squeeze=8.0",
            "tamed_toki:pin_stomp=5.0",
            "tamed_toki:shoe_capture=5.0",
            "tamed_toki:swim_punch=3.0",
            "tamed_toki:swim_gun_swipe=3.0",
            "tamed_toki:gun_slap=3.0",
            "tamed_toki:gun_smash=3.0",
            "tamed_toki:throw=0.0",
            "tamed_toki:shoe_stomp=0.0",
            "tamed_toki:vore=0.0",
            "tamed_toki:puke=0.0",
            "tamed_toki:sniper=0.0",
            "tamed_toki:spit=0.0",
            "tamed_toki:leap=0.0",
            "tamed_toki:trapped_breach=0.0",
            "tamed_toki:lower_breach=0.0",

            // Ara (ara)
            "ara:stepping=3.5",
            "ara:tail_swipe=3.0",
            "ara:tail_squeeze=9.0",       // 3 damage flags x 3.0 (held)
            "ara:low_grab=6.0",           // 2 damage flags x 3.0 (held)
            "ara:tail_slap=3.0",
            "ara:waist_grab=6.0",         // 2 damage flags x 3.0 (held)
            "ara:chomp=4.0",
            "ara:above_attack=3.0",
            "ara:bullet=0.0",
            "ara:orbs=0.0",
            "ara:teleport=0.0",
            "ara:vore=0.0",
            "ara:taming=0.0",
            "ara:puke=0.0",
            "ara:leap=0.0",
            "ara:breach=0.0",

            // Tamed Ara (tamed_ara)
            "tamed_ara:stepping=3.5",
            "tamed_ara:tail_swipe=3.0",
            "tamed_ara:tail_squeeze=9.0",
            "tamed_ara:low_grab=6.0",
            "tamed_ara:tail_slap=3.0",
            "tamed_ara:waist_grab=6.0",
            "tamed_ara:chomp=4.0",
            "tamed_ara:above_attack=3.0",
            "tamed_ara:bullet=0.0",
            "tamed_ara:orbs=0.0",
            "tamed_ara:teleport=0.0",
            "tamed_ara:vore=0.0",
            "tamed_ara:puke=0.0",
            "tamed_ara:leap=0.0",
            "tamed_ara:breach=0.0",

            // Candy (candy)
            "candy:stepping=7.0",         // 2 damage flags x 3.5
            "candy:kick=3.0",
            "candy:shockwave=7.5",        // slam 4.5 + shockwave core 3.0
            "candy:swipe=3.5",
            "candy:smash=3.5",
            "candy:backflip=3.0",
            "candy:swim_smash=4.0",
            "candy:swim_double_swipe=4.0",// 2 damage flags x 2.0
            "candy:heart_bullets=0.0",
            "candy:spit=0.0",
            "candy:thunder=0.0",
            "candy:vore=0.0",
            "candy:taming=0.0",
            "candy:puke=0.0",
            "candy:leap=0.0",
            "candy:breach=0.0",

            // Tamed Candy (tamed_candy)
            "tamed_candy:stepping=7.0",
            "tamed_candy:kick=3.0",
            "tamed_candy:shockwave=7.5",
            "tamed_candy:swipe=3.5",
            "tamed_candy:smash=3.5",
            "tamed_candy:backflip=3.0",
            "tamed_candy:swim_smash=4.0",
            "tamed_candy:swim_double_swipe=4.0",
            "tamed_candy:heart_bullets=0.0",
            "tamed_candy:spit=0.0",
            "tamed_candy:thunder=0.0",
            "tamed_candy:vore=0.0",
            "tamed_candy:puke=0.0",
            "tamed_candy:leap=0.0",
            "tamed_candy:breach=0.0",

            // FireFly wild (firefly)
            "firefly:stepping=3.0",
            "firefly:kicking=2.5",
            "firefly:stomp_barrage=15.0", // 3.0 x 3 + 1.5 x 4
            "firefly:sword_swing=3.5",
            "firefly:waist_slash=3.5",
            "firefly:waist_stab=4.5",
            "firefly:dive_slash=4.0",
            "firefly:head_slash=3.5",
            "firefly:rising_slash=4.0",
            "firefly:tripping=6.0",
            "firefly:heavy_step=8.5",     // 4.0 + 3 x 1.5
            "firefly:swim_stab=4.5",
            "firefly:swim_slash=3.5",
            "firefly:vore=0.0",
            "firefly:taming=0.0",
            "firefly:spit=0.0",
            "firefly:sword_waves=0.0",
            "firefly:fire_portal=0.0",
            "firefly:puke=0.0",
            "firefly:leap=0.0",
            "firefly:breach=0.0",

            // Tamed FireFly (tamed_firefly)
            "tamed_firefly:stepping=6.0", // 4 damage flags x 1.5
            "tamed_firefly:kicking=2.5",
            "tamed_firefly:stomp_barrage=15.0",
            "tamed_firefly:waist_slash=3.5",
            "tamed_firefly:waist_stab=4.5",
            "tamed_firefly:dive_slash=6.0", // tamed-only 6.0 tweak
            "tamed_firefly:head_slash=3.5",
            "tamed_firefly:rising_slash=4.0",
            "tamed_firefly:heavy_step=8.5",
            "tamed_firefly:swim_stab=4.5",
            "tamed_firefly:swim_slash=3.5",
            "tamed_firefly:vore=0.0",
            "tamed_firefly:spit=0.0",
            "tamed_firefly:sword_waves=0.0",
            "tamed_firefly:fire_portal=0.0",
            "tamed_firefly:puke=0.0",
            "tamed_firefly:leap=0.0",
            "tamed_firefly:breach=0.0"
    );

    /**
     * Extra windup (in ticks at bigness = 1, i.e. S = 16) per attack, replacing the value baked
     * into GTS. Only applies to wild giantesses, exactly like the vanilla GTS windup rule.
     * Set an attack to 0 to disable its extra windup; remove an entry to fall back to GTS.
     * Format: "definitionId:attackId=ticks"
     */
    private static final List<String> DEFAULT_WINDUP_VALUES = Arrays.asList(
            // Toki
            "toki:stepping=9",
            "toki:kick=6",
            "toki:sweep_kick=6",
            "toki:stomp_squeeze=4",
            "toki:pin_stomp=6",
            "toki:swim_punch=6",
            "toki:swim_gun_swipe=6",
            "toki:gun_slap=10",
            "toki:gun_smash=5",
            // Ara
            "ara:stepping=6",
            "ara:tail_swipe=10",
            "ara:tail_slap=7",
            // Candy
            "candy:stepping=4",
            "candy:kick=4",
            "candy:shockwave=8",
            "candy:swipe=7",
            "candy:smash=7",
            "candy:backflip=8",
            "candy:swim_smash=6",
            "candy:swim_double_swipe=6",
            // FireFly
            "firefly:stepping=4",
            "firefly:kicking=6",
            "firefly:sword_swing=14",
            "firefly:stomp_barrage=12",
            "firefly:waist_slash=16",
            "firefly:waist_stab=8",
            "firefly:dive_slash=8",
            "firefly:head_slash=8",
            "firefly:rising_slash=8",
            "firefly:heavy_step=4",
            "firefly:swim_stab=8",
            "firefly:swim_slash=8"
    );

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.push("general");
        MAX_RAGE = b.comment("Maximum rage value (minimum is always 0).")
                .defineInRange("maxRage", 100.0, 1.0, 10000.0);
        AFFECT_TAMED = b.comment("Whether tamed giantesses are also affected by the rage system.")
                .define("affectTamed", false);
        b.pop();

        b.push("gain_and_decay");
        PLAYER_HIT_GAIN = b.comment("Rage gained when a player attacks the giantess.")
                .defineInRange("playerHitGain", 10.0, 0.0, 1000.0);
        HIT_COOLDOWN_TICKS = b.comment("Cooldown in ticks between player-hit rage gains (20 ticks = 1 second).")
                .defineInRange("hitCooldownTicks", 10, 0, 1200);
        LOW_HP_THRESHOLD = b.comment("HP ratio threshold below which the giantess automatically gains rage (0.5 = 50%).")
                .defineInRange("lowHpThreshold", 0.5, 0.0, 1.0);
        LOW_HP_GAIN_AT_THRESHOLD = b.comment("Rage gained per second just below lowHpThreshold (linearly interpolated to lowHpGainAtZero at 0% HP).")
                .defineInRange("lowHpGainAtThreshold", 1.0, 0.0, 100.0);
        LOW_HP_GAIN_AT_ZERO = b.comment("Rage gained per second when HP approaches 0% (linearly interpolated from lowHpGainAtThreshold).")
                .defineInRange("lowHpGainAtZero", 5.0, 0.0, 100.0);
        DECAY_PER_SECOND = b.comment("Rage automatically lost per second.")
                .defineInRange("decayPerSecond", 1.0, 0.0, 100.0);
        b.pop();

        b.push("weight_scaling");
        RANK1_MAX_MULTIPLIER = b.comment("Weight multiplier at full rage for the highest-damage melee move(s) in the current height band (linearly interpolated from 1.0 at rage 0).")
                .defineInRange("rank1MaxMultiplier", 3.0, 1.0, 100.0);
        RANK2_MAX_MULTIPLIER = b.comment("Weight multiplier at full rage for the 2nd highest-damage melee move(s) in the current height band (linearly interpolated from 1.0 at rage 0).")
                .defineInRange("rank2MaxMultiplier", 2.0, 1.0, 100.0);
        RANK3_MAX_MULTIPLIER = b.comment("Weight multiplier at full rage for the 3rd highest-damage melee move(s) in the current height band (linearly interpolated from 1.0 at rage 0).")
                .defineInRange("rank3MaxMultiplier", 1.5, 1.0, 100.0);
        RANK4_MAX_MULTIPLIER = b.comment("Weight multiplier at full rage for the 4th highest-damage melee move(s) in the current height band (linearly interpolated from 1.0 at rage 0).")
                .defineInRange("rank4MaxMultiplier", 1.25, 1.0, 100.0);
        b.pop();

        b.push("attack_cost");
        RANK1_RAGE_COST = b.comment("Rage deducted after completing a highest-damage (rank 1) melee attack.")
                .defineInRange("rank1RageCost", 20.0, 0.0, 1000.0);
        RANK2_RAGE_COST = b.comment("Rage deducted after completing a 2nd highest-damage (rank 2) melee attack.")
                .defineInRange("rank2RageCost", 10.0, 0.0, 1000.0);
        RANK3_RAGE_COST = b.comment("Rage deducted after completing a 3rd highest-damage (rank 3) melee attack.")
                .defineInRange("rank3RageCost", 0.0, 0.0, 1000.0);
        RANK4_RAGE_COST = b.comment("Rage deducted after completing a 4th highest-damage (rank 4) melee attack.")
                .defineInRange("rank4RageCost", 0.0, 0.0, 1000.0);
        b.pop();

        b.push("hud");
        HUD_ENABLED = b.comment("Show the nearest giantess's rage bar in the bottom-right corner of the HUD.")
                .define("enabled", true);
        HUD_RANGE = b.comment("Maximum distance (blocks) to detect and display the nearest giantess on the HUD.")
                .defineInRange("range", 256.0, 4.0, 256.0);
        HUD_OFFSET_X = b.comment("Horizontal margin in pixels from the right edge of the screen.")
                .defineInRange("offsetX", 10, 0, 1000);
        HUD_OFFSET_Y = b.comment("Vertical margin in pixels from the bottom edge of the screen.")
                .defineInRange("offsetY", 10, 0, 1000);
        b.pop();

        b.push("combat_overrides");
        GLOBAL_DAMAGE_MULTIPLIER = b.comment("Global damage multiplier applied to all melee attacks (1.0 = default).")
                .defineInRange("globalDamageMultiplier", 1.0, 0.0, 100.0);
        GLOBAL_RANGE_MULTIPLIER = b.comment("Global hitbox & trigger range multiplier applied to all melee attacks (1.0 = default).")
                .defineInRange("globalRangeMultiplier", 1.0, 0.1, 20.0);
        GLOBAL_KB_H_MULTIPLIER = b.comment("Global horizontal knockback multiplier applied to all melee Hit attacks (1.0 = default).")
                .defineInRange("globalHorizontalKnockbackMultiplier", 1.0, 0.0, 20.0);
        GLOBAL_KB_V_MULTIPLIER = b.comment("Global vertical knockback multiplier applied to all melee Hit attacks (1.0 = default).")
                .defineInRange("globalVerticalKnockbackMultiplier", 1.5, 0.0, 20.0);
        SCALE_KB_V_WITH_SIZE = b.comment("If true, melee Hit vertical knockback is also multiplied by the giantess's scale (matching horizontal knockback).")
                .define("scaleVerticalKnockbackWithSize", false);
        RADIAL_KNOCKBACK = b.comment("If true, melee Hit knockback pushes victims radially away from the giantess (straight back) instead of along her body yaw.")
                .define("radialKnockback", false);
        MULTI_TICK_KNOCKBACK = b.comment("If true, melee Hit knockback that exceeds maxKnockbackPerTick is split into multiple ticks so its direction is not distorted by the vanilla 3.9 per-axis clamp.")
                .define("multiTickKnockback", true);
        MAX_KNOCKBACK_PER_TICK = b.comment("Maximum horizontal knockback speed per axis applied per tick when multiTickKnockback is enabled. Keep below the vanilla 3.9 clamp (3.5 recommended).")
                .defineInRange("maxKnockbackPerTick", 3.5, 0.5, 3.9);
        SHOCKWAVE_KB_UP = b.comment("Extra upward knockback velocity applied when a target is hit by a shockwave (0.0 = disabled / vanilla gts behavior).")
                .defineInRange("shockwaveKnockbackUp", 0.0, 0.0, 10.0);
        SHOCKWAVE_SCALE_UP_WITH_SIZE = b.comment("If true, shockwaveKnockbackUp is multiplied by the giantess's scale (bigger giantess = higher launch).")
                .define("shockwaveScaleUpWithSize", true);
        DAMAGE_OVERRIDES = b.comment("Per-attack melee damage multiplier overrides. Format: \"definitionId:attackId=multiplier\".")
                .defineListAllowEmpty(Collections.singletonList("damageOverrides"), Collections::emptyList, RageConfig::isValidEntry);
        RANGE_OVERRIDES = b.comment("Per-attack melee hitbox (Hit area) size multiplier overrides. Format: \"definitionId:attackId=multiplier\". Only scales the hitbox of that attack; attack/trigger range is controlled solely by globalRangeMultiplier.")
                .defineListAllowEmpty(Collections.singletonList("rangeOverrides"), Collections::emptyList, RageConfig::isValidEntry);
        KB_H_VALUES = b.comment("Base horizontal knockback values for ALL melee attacks (including 0.0 moves). Format: \"definitionId:attackId=value\". Multiplied by globalHorizontalKnockbackMultiplier.")
                .defineListAllowEmpty(Collections.singletonList("horizontalKnockbackValues"), () -> DEFAULT_KB_H_VALUES, RageConfig::isValidEntry);
        KB_V_VALUES = b.comment("Base vertical knockback (knockbackUp) values for ALL melee attacks (including 0.0 moves). Format: \"definitionId:attackId=value\". Multiplied by globalVerticalKnockbackMultiplier.")
                .defineListAllowEmpty(Collections.singletonList("verticalKnockbackValues"), () -> DEFAULT_KB_V_VALUES, RageConfig::isValidEntry);
        b.pop();

        b.push("damages");
        BASE_DAMAGES = b.comment("Total damage table for melee attacks: sum of all damage segments of one full cast, before the xS scale and multipliers. Format: \"definitionId:attackId=totalDamage\".")
                .defineListAllowEmpty(
                        Collections.singletonList("baseDamages"),
                        () -> DEFAULT_BASE_DAMAGES,
                        o -> o instanceof String s && s.contains(":") && s.contains("=")
                );
        b.pop();

        b.push("windup");
        WINDUP_VALUES = b.comment("Extra windup (ticks at S=16, scaled by bigness) per attack for wild giantesses. Set 0 to disable. Format: \"definitionId:attackId=ticks\".")
                .defineListAllowEmpty(
                        Collections.singletonList("windupValues"),
                        () -> DEFAULT_WINDUP_VALUES,
                        o -> o instanceof String s && s.contains(":") && s.contains("=")
                );
        b.pop();

        b.push("tweaks");
        UNCAP_SIZE16 = b.comment("If true, removes the S=16 cap from both windup and horizontal knockback: AttackArea.bigness() is no longer clamped to 1 (windup keeps growing past S=16) and Hit knockback scales with the full S instead of min(S, 16). Set false to restore GTS 4.3.0 behavior.")
                .define("uncapSize16", true);
        HEAVY_STEP_STICK_CHANCE = b.comment("Chance (0.0 - 1.0) that FireFly's Heavy Step sticks a victim to her sole. Applies to all valid targets uniformly. 1.0 = always (GTS default), 0.0 = never stick.")
                .defineInRange("heavyStepStickChance", 1.0, 0.0, 1.0);
        b.pop();

        SPEC = b.build();
    }

    private RageConfig() {
    }

    private static boolean isValidEntry(Object o) {
        return o instanceof String s && s.contains(":") && s.contains("=");
    }

    public static double getDamageMultiplier(String definitionId, String attackId) {
        List<? extends String> src = DAMAGE_OVERRIDES.get();
        if (src != cachedDmgOvSrc) {
            cachedDmgOv = parseMap(src);
            cachedDmgOvSrc = src;
        }
        return lookupWithFallback(cachedDmgOv, definitionId, attackId, GLOBAL_DAMAGE_MULTIPLIER.get());
    }

    public static double getRangeMultiplier(String definitionId, String attackId) {
        List<? extends String> src = RANGE_OVERRIDES.get();
        if (src != cachedRngOvSrc) {
            cachedRngOv = parseMap(src);
            cachedRngOvSrc = src;
        }
        return lookupWithFallback(cachedRngOv, definitionId, attackId, GLOBAL_RANGE_MULTIPLIER.get());
    }

    public static Double getHorizontalKnockbackOverride(String definitionId, String attackId) {
        List<? extends String> src = KB_H_VALUES.get();
        if (src != cachedKbHSrc) {
            cachedKbH = parseMap(src);
            cachedKbHSrc = src;
        }
        return lookupNullable(cachedKbH, definitionId, attackId);
    }

    public static Double getVerticalKnockbackOverride(String definitionId, String attackId) {
        List<? extends String> src = KB_V_VALUES.get();
        if (src != cachedKbVSrc) {
            cachedKbV = parseMap(src);
            cachedKbVSrc = src;
        }
        return lookupNullable(cachedKbV, definitionId, attackId);
    }

    private static Double lookupNullable(Map<String, Double> map, String definitionId, String attackId) {
        Double v = map.get(definitionId + ":" + attackId);
        if (v != null) return v;
        if (definitionId.startsWith("tamed_")) {
            return map.get(definitionId.substring("tamed_".length()) + ":" + attackId);
        }
        return null;
    }

    private static double lookupWithFallback(Map<String, Double> map, String definitionId, String attackId, double defaultVal) {
        Double v = map.get(definitionId + ":" + attackId);
        if (v != null) return v;
        if (definitionId.startsWith("tamed_")) {
            v = map.get(definitionId.substring("tamed_".length()) + ":" + attackId);
            if (v != null) return v;
        }
        return defaultVal;
    }

    public static double getBaseDamage(String definitionId, String attackId) {
        Map<String, Double> map = getDamageMap();
        double base = lookupWithFallback(map, definitionId, attackId, 0.0);
        return base * getDamageMultiplier(definitionId, attackId);
    }

    public static Integer getWindupOverride(String definitionId, String attackId) {
        List<? extends String> src = WINDUP_VALUES.get();
        if (src != cachedWindupSrc) {
            cachedWindup = parseMap(src);
            cachedWindupSrc = src;
        }
        Double v = lookupNullable(cachedWindup, definitionId, attackId);
        return v == null ? null : (int) Math.round(v);
    }

    private static Map<String, Double> getDamageMap() {
        List<? extends String> src = BASE_DAMAGES.get();
        if (src != cachedSource) {
            cachedDamages = parseMap(src);
            cachedSource = src;
        }
        return cachedDamages;
    }

    private static Map<String, Double> parseMap(List<? extends String> src) {
        Map<String, Double> next = new HashMap<>();
        for (String entry : src) {
            int eq = entry.indexOf('=');
            if (eq <= 0 || eq >= entry.length() - 1) continue;
            String k = entry.substring(0, eq).trim();
            String valStr = entry.substring(eq + 1).trim();
            try {
                next.put(k, Double.parseDouble(valStr));
            } catch (NumberFormatException ignored) {
            }
        }
        return next;
    }
}
