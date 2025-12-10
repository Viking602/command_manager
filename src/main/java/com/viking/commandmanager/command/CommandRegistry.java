package com.viking.commandmanager.command;

import com.viking.commandmanager.CommandManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandMap;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.SimpleCommandMap;

import java.lang.reflect.Field;
import java.util.*;
import java.util.logging.Level;

/**
 * 命令注册表操作类
 * 通过反射访问 Bukkit 内部命令注册表
 */
public class CommandRegistry {

    private final CommandManager plugin;
    private CommandMap commandMap;
    private Map<String, Command> knownCommands;

    public CommandRegistry(CommandManager plugin) {
        this.plugin = plugin;
        initializeCommandMap();
    }

    @SuppressWarnings("unchecked")
    private void initializeCommandMap() {
        try {
            Field commandMapField = Bukkit.getServer().getClass().getDeclaredField("commandMap");
            commandMapField.setAccessible(true);
            commandMap = (CommandMap) commandMapField.get(Bukkit.getServer());

            if (commandMap instanceof SimpleCommandMap) {
                Field knownCommandsField = SimpleCommandMap.class.getDeclaredField("knownCommands");
                knownCommandsField.setAccessible(true);
                knownCommands = (Map<String, Command>) knownCommandsField.get(commandMap);
                plugin.getLogger().info("成功初始化命令注册表");
            }
        } catch (Exception e) {
            plugin.getLogger().log(Level.WARNING, "无法初始化命令注册表，部分功能可能不可用", e);
        }
    }

    /**
     * 获取指定名称的命令
     */
    public Command getCommand(String name) {
        if (commandMap != null) {
            return commandMap.getCommand(name);
        }
        return null;
    }

    /**
     * 列出所有已注册的命令
     */
    public Set<String> listCommands() {
        if (knownCommands != null) {
            return new HashSet<>(knownCommands.keySet());
        }
        return Set.of();
    }

    /**
     * 获取命令的详细信息
     */
    public String getCommandInfo(String name) {
        Command cmd = getCommand(name);
        if (cmd == null) {
            return null;
        }

        StringBuilder info = new StringBuilder();
        info.append("命令: /").append(cmd.getName()).append("\n");
        info.append("描述: ").append(cmd.getDescription()).append("\n");
        info.append("用法: ").append(cmd.getUsage()).append("\n");

        if (!cmd.getAliases().isEmpty()) {
            info.append("别名: ").append(String.join(", ", cmd.getAliases())).append("\n");
        }

        if (cmd.getPermission() != null) {
            info.append("权限: ").append(cmd.getPermission()).append("\n");
        }

        if (cmd instanceof PluginCommand) {
            PluginCommand pc = (PluginCommand) cmd;
            info.append("插件: ").append(pc.getPlugin().getName());
        }

        return info.toString();
    }

    /**
     * 查找包含指定关键词的命令
     */
    public List<String> searchCommands(String keyword) {
        List<String> results = new ArrayList<>();
        String lowerKeyword = keyword.toLowerCase(Locale.ROOT);

        for (String cmdName : listCommands()) {
            if (cmdName.toLowerCase(Locale.ROOT).contains(lowerKeyword)) {
                results.add(cmdName);
            }
        }

        Collections.sort(results);
        return results;
    }

    /**
     * 获取指定插件的所有命令
     */
    public List<String> getPluginCommands(String pluginName) {
        List<String> results = new ArrayList<>();
        String lowerPluginName = pluginName.toLowerCase(Locale.ROOT);

        if (knownCommands == null) {
            return results;
        }

        for (Map.Entry<String, Command> entry : knownCommands.entrySet()) {
            Command cmd = entry.getValue();
            if (cmd instanceof PluginCommand) {
                PluginCommand pc = (PluginCommand) cmd;
                if (pc.getPlugin().getName().toLowerCase(Locale.ROOT).equals(lowerPluginName)) {
                    if (!results.contains(cmd.getName())) {
                        results.add(cmd.getName());
                    }
                }
            }
        }

        Collections.sort(results);
        return results;
    }
}
