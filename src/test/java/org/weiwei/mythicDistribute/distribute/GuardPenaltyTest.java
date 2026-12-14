package org.weiwei.mythicDistribute.distribute;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GuardPenaltyTest {

    private static final List<String> P = GuardPenalty.DEFAULT_LOOT_PREFIXES;

    @Test
    void lootCommandsAreCut() {
        assertTrue(GuardPenalty.isLoot("mm items give -sd %player% st魔帝鳴骨 2", P));
        assertTrue(GuardPenalty.isLoot("money give %player% 400", P));
        assertTrue(GuardPenalty.isLoot("dungeoncoin give %player% 5", P));
        assertTrue(GuardPenalty.isLoot("points give %player% 8", P));
        assertTrue(GuardPenalty.isLoot("minecraft:give %player% minecraft:amethyst_shard[minecraft:custom_model_data={floats:[2021f]}] 2", P));
        assertTrue(GuardPenalty.isLoot("crazycrates give v LotteryKit 1 %player%", P));
    }

    @Test
    void executeRunLooksAtTheTail() {
        assertTrue(GuardPenalty.isLoot("execute if predicate {condition:\"minecraft:random_chance\",chance:0.5} run mm items give -sd %player% crystal雷鵿水晶 1", P));
        assertFalse(GuardPenalty.isLoot("execute if predicate {condition:\"minecraft:random_chance\",chance:0.5} run guild exp %player% 2 BOSS", P));
        assertFalse(GuardPenalty.isLoot("execute if entity @a", P));
    }

    @Test
    void progressAndExpAreKept() {
        assertFalse(GuardPenalty.isLoot("guild exp %player% 2 BOSS", P));
        assertFalse(GuardPenalty.isLoot("sx tt exp %player% 60 BOSS", P));
        assertFalse(GuardPenalty.isLoot("pass grant %player% daily_first stst01", P));
        assertFalse(GuardPenalty.isLoot("wl addExp 5 TASK 每日首殺:stst01 %player%", P));
        assertFalse(GuardPenalty.isLoot("tags give %player% wb_xuanyue_first", P));
        assertFalse(GuardPenalty.isLoot("exp give %player% 800", P));
        assertFalse(GuardPenalty.isLoot("minecraft:tellraw %player% [{\"text\":\"參與獎已入帳\"}]", P));
        assertFalse(GuardPenalty.isLoot("task credit MYTH_KILL_MOB PARTY_FOREST 1 %players%", P));
    }

    @Test
    void caseAndSpacesDoNotMatter() {
        assertTrue(GuardPenalty.isLoot("  MM Items Give %player% x 1", P));
        assertTrue(GuardPenalty.isLoot("/money give %player% 1", P));
        assertFalse(GuardPenalty.isLoot(null, P));
    }
}
