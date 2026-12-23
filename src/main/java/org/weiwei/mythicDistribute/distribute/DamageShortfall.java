package org.weiwei.mythicDistribute.distribute;

import java.util.Optional;

/**
 * 傷害沒達參與門檻時要告訴玩家的數字（docs/SPEC.md「傷害沒達標的提示」）。
 *
 * @param dealt   打出的傷害（無條件捨去）
 * @param need    參與門檻
 * @param missing 還差多少
 */
public record DamageShortfall(long dealt, long need, long missing) {

    /** 達標，或門檻 ≤1（打到就算）就是空的 */
    public static Optional<DamageShortfall> of(double totalDamage, int minDamage) {
        if (minDamage <= 1 || totalDamage >= minDamage) return Optional.empty();
        long dealt = (long) Math.floor(Math.max(0, totalDamage));
        return Optional.of(new DamageShortfall(dealt, minDamage, minDamage - dealt));
    }
}
