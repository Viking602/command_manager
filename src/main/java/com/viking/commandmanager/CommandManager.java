package com.viking.commandmanager;

import com.viking.commandmanager.command.AdminCommand;
import com.viking.commandmanager.command.CommandInterceptor;
import com.viking.commandmanager.command.CommandRegistry;
import com.viking.commandmanager.config.ConfigManager;
import com.viking.commandmanager.listener.PlayerCommandListener;
import com.viking.commandmanager.listener.ServerCommandListener;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * CommandManager 主插件类
 * 用于管理服务器命令的禁用和重定向
 */
public final class CommandManager extends JavaPlugin {

    private static CommandManager instance;
    private ConfigManager configManager;
    private CommandInterceptor commandInterceptor;
    private CommandRegistry commandRegistry;

    @Override
    public void onEnable() {
        instance = this;

        configManager = new ConfigManager(this);
        configManager.load();

        commandInterceptor = new CommandInterceptor(configManager);

        commandRegistry = new CommandRegistry(this);

        getServer().getPluginManager().registerEvents(
                new PlayerCommandListener(commandInterceptor), this);
        getServer().getPluginManager().registerEvents(
                new ServerCommandListener(commandInterceptor), this);

        AdminCommand adminCommand = new AdminCommand(this);
        getCommand("cmdmgr").setExecutor(adminCommand);
        getCommand("cmdmgr").setTabCompleter(adminCommand);

        getLogger().info("CommandManager 已成功加载！");
        getLogger().info("已禁用 " + configManager.getDisabledCommands().size() + " 个命令");
        getLogger().info("已配置 " + configManager.getRedirects().size() + " 个重定向规则");
    }

    @Override
    public void onDisable() {
        getLogger().info("CommandManager 已卸载");
    }

    public static CommandManager getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public CommandInterceptor getCommandInterceptor() {
        return commandInterceptor;
    }

    public CommandRegistry getCommandRegistry() {
        return commandRegistry;
    }

    public void reload() {
        configManager.load();
        commandInterceptor.updateConfig(configManager);
        getLogger().info("配置已重新加载");
    }
}
