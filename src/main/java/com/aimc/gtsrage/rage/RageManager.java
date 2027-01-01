package com.aimc.gtsrage.rage;

import com.aimc.gtsrage.config.RageConfig;
import net.mcreator.gts.entity.GiantessEntity;
import net.mcreator.gts.entity.GtsEntity;
import net.mcreator.gts.giantess.attack.GiantessAttack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.PathfinderMob;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class RageManager {
    public static final String KEY_RAGE = "gtsrage:rage";
    public static final String KEY_LAST_HIT_TICK = "gtsrage:last_hit_tick";
    public static final String KEY_PENDING_ATTACK_ID = "gtsrage:pending_attack_id";
    public static final String KEY_PENDING_RANK = "gtsrage:pending_rank";

    private static final double EPS = 1.0E-6;

    private RageManager() {
    }

    public static boolean shouldAffect(GtsEntity giantess) {
        if (giantess == null) return false;
        PathfinderMob mob = giantess.asMob();
        if (mob instanceof GiantessEntity entity) {
            return !entity.isTame() || RageConfig.AFFECT_TAMED.get();
        }
        return RageConfig.AFFECT_TAMED.get();
    }

    public static double getRage(GtsEntity giantess) {
        CompoundTag data = giantess.asMob().getPersistentData();
        double val = data.m_128459_(KEY_RAGE);
        return clamp(val);
    }

    public static void setRage(GtsEntity giantess, double value) {
        CompoundTag data = giantess.asMob().getPersistentData();
        data.m_128347_(KEY_RAGE, clamp(value));
    }

    public static double addRage(GtsEntity giantess, double delta) {
        double next = clamp(getRage(giantess) + delta);
        setRage(giantess, next);
        return next;
    }

    public static boolean tryAddPlayerHitRage(GtsEntity giantess) {
        if (!shouldAffect(giantess)) return false;
        PathfinderMob mob = giantess.asMob();
        long now = mob.m_9236_().m_46467_();
        CompoundTag data = mob.getPersistentData();
        int cooldown = RageConfig.HIT_COOLDOWN_TICKS.get();
        if (data.m_128441_(KEY_LAST_HIT_TICK)) {
            long last = data.m_128454_(KEY_LAST_HIT_TICK);
            if (now - last < cooldown) {
                return false;
            }
        }
        data.m_128356_(KEY_LAST_HIT_TICK, now);
        addRage(giantess, RageConfig.PLAYER_HIT_GAIN.get());
        return true;
    }

    public static void tickPerSecond(GtsEntity giantess) {
        if (!shouldAffect(giantess)) return;
        PathfinderMob mob = giantess.asMob();
        float maxHp = mob.m_21233_();
        double delta = -RageConfig.DECAY_PER_SECOND.get();
        double threshold = RageConfig.LOW_HP_THRESHOLD.get();
        if (maxHp > 0.0F && threshold > 0.0) {
            double hpRatio = mob.m_21223_() / maxHp;
            if (hpRatio < threshold) {
                double t = Math.max(0.0, Math.min(1.0, (threshold - hpRatio) / threshold));
                double minGain = RageConfig.LOW_HP_GAIN_AT_THRESHOLD.get();
                double maxGain = RageConfig.LOW_HP_GAIN_AT_ZERO.get();
                delta += minGain + (maxGain - minGain) * t;
            }
        }
        if (Math.abs(delta) > EPS) {
            addRage(giantess, delta);
        }
    }

    /**
     * Computes dense damage ranks (1 = highest .. 4 = fourth highest, 0 = unchanged)
     * across the currently available melee candidates in the active height band.
     * Ties share the same rank. If size <= 1, all candidates get rank 0.
     */
    public static Map<String, Integer> computeRanks(String definitionId, List<GiantessAttack> candidates) {
        Map<String, Integer> ranks = new HashMap<>();
        if (candidates == null || candidates.size() <= 1) {
            return ranks;
        }

        List<Double> distinctDamages = new ArrayList<>();
        for (GiantessAttack atk : candidates) {
            double dmg = RageConfig.getBaseDamage(definitionId, atk.id());
            boolean exists = false;
            for (double d : distinctDamages) {
                if (Math.abs(d - dmg) < EPS) {
                    exists = true;
                    break;
                }
            }
            if (!exists) {
                distinctDamages.add(dmg);
            }
        }
        distinctDamages.sort(Comparator.reverseOrder());

        int maxRanked = Math.min(4, distinctDamages.size());

        for (GiantessAttack atk : candidates) {
            double dmg = RageConfig.getBaseDamage(definitionId, atk.id());
            int assigned = 0;
            for (int r = 0; r < maxRanked; r++) {
                double targetDmg = distinctDamages.get(r);
                if (targetDmg > 0.0 && Math.abs(dmg - targetDmg) < EPS) {
                    assigned = r + 1;
                    break;
                }
            }
            ranks.put(atk.id(), assigned);
        }
        return ranks;
    }

    /**
     * Scales candidate weights by linear interpolation based on current rage:
     * - Rank 1: 1.0x at rage 0 -> rank1MaxMultiplier (default 3.0x) at maxRage
     * - Rank 2: 1.0x at rage 0 -> rank2MaxMultiplier (default 2.0x) at maxRage
     * - Rank 3: 1.0x at rage 0 -> rank3MaxMultiplier (default 1.5x) at maxRage
     * - Rank 4: 1.0x at rage 0 -> rank4MaxMultiplier (default 1.25x) at maxRage
     * - Rank 0 (rank 5+ or single-candidate height band): unchanged
     */
    public static List<Integer> adjustWeights(GtsEntity giantess, List<GiantessAttack> candidates, List<Integer> baseWeights) {
        if (!shouldAffect(giantess) || candidates == null || candidates.size() <= 1) {
            return baseWeights;
        }

        String defId = giantess.definition().id();
        Map<String, Integer> ranks = computeRanks(defId, candidates);

        double maxRage = RageConfig.MAX_RAGE.get();
        double ratio = maxRage > 0.0 ? clamp(getRage(giantess)) / maxRage : 0.0;
        double rank1Max = RageConfig.RANK1_MAX_MULTIPLIER.get();
        double rank2Max = RageConfig.RANK2_MAX_MULTIPLIER.get();
        double rank3Max = RageConfig.RANK3_MAX_MULTIPLIER.get();
        double rank4Max = RageConfig.RANK4_MAX_MULTIPLIER.get();

        List<Integer> adjusted = new ArrayList<>(baseWeights.size());
        for (int i = 0; i < candidates.size(); i++) {
            int base = baseWeights.get(i);
            if (base <= 0) {
                adjusted.add(0);
                continue;
            }
            int rank = ranks.getOrDefault(candidates.get(i).id(), 0);
            double mult = switch (rank) {
                case 1 -> 1.0 + (rank1Max - 1.0) * ratio;
                case 2 -> 1.0 + (rank2Max - 1.0) * ratio;
                case 3 -> 1.0 + (rank3Max - 1.0) * ratio;
                case 4 -> 1.0 + (rank4Max - 1.0) * ratio;
                default -> 1.0;
            };
            adjusted.add(Math.max(1, (int) Math.round(base * mult)));
        }
        return adjusted;
    }

    public static void recordPendingCost(GtsEntity giantess, GiantessAttack chosen, List<GiantessAttack> candidates) {
        if (!shouldAffect(giantess) || chosen == null) return;
        Map<String, Integer> ranks = computeRanks(giantess.definition().id(), candidates);
        int rank = ranks.getOrDefault(chosen.id(), 0);
        CompoundTag data = giantess.asMob().getPersistentData();
        if (rank >= 1 && rank <= 4) {
            data.m_128359_(KEY_PENDING_ATTACK_ID, chosen.id());
            data.m_128405_(KEY_PENDING_RANK, rank);
        } else {
            clearPendingCost(data);
        }
    }

    public static void consumePendingCost(GtsEntity giantess, GiantessAttack stoppedAttack, boolean interrupted) {
        if (giantess == null) return;
        CompoundTag data = giantess.asMob().getPersistentData();
        if (!data.m_128441_(KEY_PENDING_RANK)) return;

        int rank = data.m_128451_(KEY_PENDING_RANK);
        String pendingId = data.m_128461_(KEY_PENDING_ATTACK_ID);
        clearPendingCost(data);

        if (interrupted || stoppedAttack == null || !shouldAffect(giantess)) {
            return;
        }
        if (!pendingId.equals(stoppedAttack.id())) {
            return;
        }

        double cost = switch (rank) {
            case 1 -> RageConfig.RANK1_RAGE_COST.get();
            case 2 -> RageConfig.RANK2_RAGE_COST.get();
            case 3 -> RageConfig.RANK3_RAGE_COST.get();
            case 4 -> RageConfig.RANK4_RAGE_COST.get();
            default -> 0.0;
        };
        if (cost > 0.0) {
            addRage(giantess, -cost);
        }
    }

    private static void clearPendingCost(CompoundTag data) {
        data.m_128473_(KEY_PENDING_ATTACK_ID);
        data.m_128473_(KEY_PENDING_RANK);
    }

    private static double clamp(double v) {
        double max = RageConfig.MAX_RAGE.get();
        if (v < 0.0) return 0.0;
        return Math.min(v, max);
    }
}
