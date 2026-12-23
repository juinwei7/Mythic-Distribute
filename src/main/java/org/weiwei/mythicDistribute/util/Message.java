package org.weiwei.mythicDistribute.util;


import lombok.Getter;

import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.weiwei.mythicDistribute.Main;

import java.io.File;
import java.text.MessageFormat;
import java.util.List;

public enum Message {

    MESSAGE__PREFIX,
    MESSAGE__RELOAD,
    MESSAGE__SUB_NOT_FOUND,
    MESSAGE__NO_PERMISSION,
    MESSAGE__UNKNOWN_COMMAND,


    SUB_COMMAND__RELOAD,
    SUB_COMMAND__TOMB,

    SEND_PRIZES__PLAYER__TOP,
    SEND_PRIZES__PLAYER__PARTICIPANTS,
    SEND_PRIZES__PLAYER__NOT_ENOUGH,
    SEND_PRIZES__BROADCAST__KILL,

    ;


    @Getter
    private static YamlConfiguration messages;

    private static Tool tool = new Tool();

    /**
     * 加載Message類
     */
    public static void loadMessage() {
        File file = new File(Main.getInst().getDataFolder(), "Message.yml");

        if (!file.exists()) {
            Main.getInst().getLogger().info("Create Message.yml");
            Main.getInst().saveResource("Message.yml", true);
        }
        messages = YamlConfiguration.loadConfiguration(file);
        tool.setConfig(messages);
    }

    /**
     * 讀取訊息
     */
    public static String getMsg(Message loc, Object... args) {
        return tool.getString(loc.toString(), args);
    }
    /**
     * 讀取List
     */
    public static List<String> getStringList(Message loc, Object... args) {
        return tool.getStringList(loc.toString(), args);
    }


    /**
     * Message.yml 有沒有這個清單（伺服器上的舊檔可能還沒有新的鍵）
     */
    public static boolean hasList(Message loc) {
        return !messages.getStringList(loc.toString().replace("__", ".")).isEmpty();
    }

    /**
     * 發送訊息給玩家(帶前綴)
     */
    public static void sendWithPrefix(CommandSender entity, Message loc, Object... args) {
        String prefix = getMsg(MESSAGE__PREFIX);
        String message = getMsg(loc, args);
        entity.sendMessage(ColorConversion.translateHexCodes(prefix + message));
    }

    public static void send(CommandSender entity, Message loc, Object... args) {
        String message = getMsg(loc, args);
        entity.sendMessage(ColorConversion.translateHexCodes(message));
    }


    public static class Tool {
        YamlConfiguration configuration;

        // 加載設定
        public void setConfig(YamlConfiguration configuration) {
            this.configuration = configuration;
        }

        // 讀取訊息
        public String getString(String loc, Object... args) {
            String path = getStringLoc(loc);
            String raw = configuration.getString(path);
            if (raw == null) return "§c" + loc + " §7is not found";
            return ColorConversion.translateHexCodes(MessageFormat.format(raw, args));
        }

        // 讀取List
        public List<String> getStringList(String loc, Object... args) {
            String path = getStringLoc(loc);
            List<String> raw = configuration.getStringList(path);
            if (raw == null || raw.isEmpty()) return List.of("§c" + loc + " §7is not found");
            return raw.stream()
                    .map(s -> ColorConversion.translateHexCodes(MessageFormat.format(s, args)))
                    .toList();
        }

        private String getStringLoc(String loc) {
            return loc.replaceAll("__", ".");
        }


    }
}
