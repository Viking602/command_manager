package com.viking.commandmanager.config;

import com.viking.commandmanager.CommandManager;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.logging.Level;

/**
 * 配置管理器
 * 管理禁用命令和重定向规则，数据持久化到文件但通过游戏内指令配置
 */
public class ConfigManager {

    private final CommandManager plugin;
    private final File dataFile;
    private FileConfiguration data;

    private final Set<String> disabledCommands;
    private final Map<String, String> redirects;

    private String disabledMessage;
    private boolean logIntercepted;

    public ConfigManager(CommandManager plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "data.yml");
        this.disabledCommands = new HashSet<>();
        this.redirects = new HashMap<>();
    }

    public void load() {
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }

        if (!dataFile.exists()) {
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().log(Level.SEVERE, "无法创建数据文件", e);
            }
        }

        data = YamlConfiguration.loadConfiguration(dataFile);

        disabledCommands.clear();
        List<String> disabled = data.getStringList("disabled-commands");
        for (String cmd : disabled) {
            disabledCommands.add(normalizeCommand(cmd));
        }

        redirects.clear();
        if (data.isConfigurationSection("redirects")) {
            for (String source : data.getConfigurationSection("redirects").getKeys(false)) {
                String target = data.getString("redirects." + source);
                if (target != null && !target.isEmpty()) {
                    redirects.put(normalizeCommand(source), target);
                }
            }
        }

        disabledMessage = data.getString("settings.disabled-message", "&c该命令已被服务器禁用");
        logIntercepted = data.getBoolean("settings.log-intercepted", true);
    }

    public void save() {
        data.set("disabled-commands", new ArrayList<>(disabledCommands));

        data.set("redirects", null);
        for (Map.Entry<String, String> entry : redirects.entrySet()) {
            data.set("redirects." + entry.getKey(), entry.getValue());
        }

        data.set("settings.disabled-message", disabledMessage);
        data.set("settings.log-intercepted", logIntercepted);

        try {
            data.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "无法保存数据文件", e);
        }
    }

    private String normalizeCommand(String command) {
        String normalized = command.toLowerCase(Locale.ROOT).trim();
        if (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        return normalized;
    }

    public boolean addDisabledCommand(String command) {
        String normalized = normalizeCommand(command);
        if (disabledCommands.add(normalized)) {
            save();
            return true;
        }
        return false;
    }

    public boolean removeDisabledCommand(String command) {
        String normalized = normalizeCommand(command);
        if (disabledCommands.remove(normalized)) {
            save();
            return true;
        }
        return false;
    }

    public boolean addRedirect(String source, String target) {
        String normalizedSource = normalizeCommand(source);
        redirects.put(normalizedSource, target);
        save();
        return true;
    }

    public boolean removeRedirect(String source) {
        String normalized = normalizeCommand(source);
        if (redirects.remove(normalized) != null) {
            save();
            return true;
        }
        return false;
    }

    public boolean isCommandDisabled(String command) {
        String normalized = normalizeCommand(command);
        String cmdName = normalized.split(" ")[0];
        return disabledCommands.contains(cmdName);
    }

    public String getRedirectTarget(String command) {
        String normalized = normalizeCommand(command);
        String cmdName = normalized.split(" ")[0];
        return redirects.get(cmdName);
    }

    public Set<String> getDisabledCommands() {
        return Collections.unmodifiableSet(disabledCommands);
    }

    public Map<String, String> getRedirects() {
        return Collections.unmodifiableMap(redirects);
    }

    public String getDisabledMessage() {
        return disabledMessage;
    }

    public void setDisabledMessage(String message) {
        this.disabledMessage = message;
        save();
    }

    public boolean isLogIntercepted() {
        return logIntercepted;
    }

    public void setLogIntercepted(boolean log) {
        this.logIntercepted = log;
        save();
    }
}
