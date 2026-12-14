package org.weiwei.mythicDistribute.distribute;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.weiwei.huapi.HuApi;
import org.weiwei.huapi.service.GuardService;
import org.weiwei.mythicDistribute.Main;
import org.weiwei.mythicDistribute.util.Config;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * 開掛降掉落（docs/SPEC.md「開掛降掉落」）：一隻頭目一份，被 hu_guard 降掉落的人照比例抽一次，
 * 沒抽中就不跑物品、錢類指令（guard.loot_prefixes），其他指令照跑。
 * 掉落比例跟 hu_api 的 GuardService 要；用到 hu_api 類別的程式都在 {@link Impl}，沒啟用 hu_api 時不會被載入。
 */
final class GuardPenalty {

    static final List<String> DEFAULT_LOOT_PREFIXES = List.of(
            "mm items give", "mm i give", "money give", "dungeoncoin give", "points give",
            "minecraft:give", "give ", "sx give", "crazycrates give");

    private final String bossName;
    private final boolean enabled;
    private final List<String> lootPrefixes;
    /** 玩家 → 這隻頭目有沒有被擋（同一隻頭目的排名獎、參加獎、首殺、加成共用一次抽籤） */
    private final Map<UUID, Boolean> decided = new HashMap<>();

    GuardPenalty(String bossName) {
        this.bossName = bossName;
        YamlConfiguration config = Config.getConfig();
        this.enabled = config == null || config.getBoolean("guard.enabled", true);
        List<String> prefixes = config == null ? List.of() : config.getStringList("guard.loot_prefixes");
        this.lootPrefixes = prefixes.isEmpty() ? DEFAULT_LOOT_PREFIXES : prefixes;
    }

    /** 這位玩家打這隻頭目的物品獎勵要不要擋 */
    boolean cut(Player player) {
        return decided.computeIfAbsent(player.getUniqueId(), id -> {
            double rate = enabled ? rate(id) : 1;
            if (rate >= 1) return false;
            boolean cut = Math.random() >= rate;
            if (cut) {
                Main.getInst().getLogger().info("[降掉落] " + player.getName() + " 在 " + bossName
                        + " 的物品獎勵沒發（剩 " + Math.round(rate * 100) + "%）");
            }
            return cut;
        });
    }

    /** 對這位玩家跑一串獎勵指令；被擋時略過物品、錢類 */
    void run(Player player, List<String> commands) {
        boolean cut = cut(player);
        for (String cmd : commands) {
            if (cut && isLoot(cmd, lootPrefixes)) continue;
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd.replace("%player%", player.getName()));
        }
    }

    /** 指令是不是物品、錢類：開頭符合任一前綴；`execute … run ` 看 run 後面那段（不分大小寫） */
    static boolean isLoot(String command, List<String> prefixes) {
        if (command == null) return false;
        String cmd = command.strip().toLowerCase(Locale.ROOT);
        if (cmd.startsWith("/")) cmd = cmd.substring(1);
        if (cmd.startsWith("execute ") || cmd.startsWith("minecraft:execute ")) {
            int run = cmd.lastIndexOf(" run ");
            if (run < 0) return false;
            cmd = cmd.substring(run + 5).strip();
        }
        for (String prefix : prefixes) {
            if (cmd.startsWith(prefix.toLowerCase(Locale.ROOT))) return true;
        }
        return false;
    }

    private static double rate(UUID player) {
        if (!Bukkit.getPluginManager().isPluginEnabled("hu_api")) return 1;
        try {
            return Impl.rate(player);
        } catch (RuntimeException | LinkageError e) {
            return 1;
        }
    }

    private static final class Impl {

        static double rate(UUID player) {
            return HuApi.service(GuardService.class).map(service -> service.dropRate(player)).orElse(1.0);
        }
    }
}
