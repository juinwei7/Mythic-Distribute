package org.weiwei.mythicDistribute.distribute;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DamageShortfallTest {

    @Test
    void reachedThresholdIsEmpty() {
        assertTrue(DamageShortfall.of(900, 900).isEmpty());
        assertTrue(DamageShortfall.of(1200.5, 900).isEmpty());
    }

    @Test
    void roundsDownSoItNeverLooksReached() {
        assertEquals(Optional.of(new DamageShortfall(899, 900, 1)), DamageShortfall.of(899.6, 900));
        assertEquals(Optional.of(new DamageShortfall(412, 900, 488)), DamageShortfall.of(412.3, 900));
    }

    @Test
    void anyHitCountsHasNoMessage() {
        assertTrue(DamageShortfall.of(0.4, 1).isEmpty());
        assertTrue(DamageShortfall.of(0, 0).isEmpty());
    }

    @Test
    void zeroOrNegativeDamageShowsZero() {
        assertEquals(Optional.of(new DamageShortfall(0, 180, 180)), DamageShortfall.of(0, 180));
        assertEquals(Optional.of(new DamageShortfall(0, 180, 180)), DamageShortfall.of(-3, 180));
    }
}
