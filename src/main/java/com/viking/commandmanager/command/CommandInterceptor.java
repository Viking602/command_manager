package com.viking.commandmanager.command;

import com.viking.commandmanager.config.ConfigManager;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

import java.util.Locale;

/**
 * 命令拦截器
 * 负责判断命令是否需要禁用或重定向
 */
public class CommandInterceptor {

    private ConfigManager config;

    public CommandInterceptor(ConfigManager config) {
        this.config = config;
    }

    public void updateConfig(ConfigManager config) {
        this.config = config;
    }

    /**
     * 处理命令拦截
     * @param sender 命令发送者
     * @param message 原始命令消息（带 / 前缀）
     * @return InterceptResult 包含是否取消和新命令
     */
    public InterceptResult intercept(CommandSender sender, String message) {
        String command = message.startsWith("/") ? message.substring(1) : message;
        String cmdName = command.split(" ")[0].toLowerCase(Locale.ROOT);

        if (sender.hasPermission("commandmanager.bypass")) {
            return InterceptResult.passthrough();
        }

        if (config.isCommandDisabled(cmdName)) {
            String msg = ChatColor.translateAlternateColorCodes('&', config.getDisabledMessage());
            sender.sendMessage(msg);
            return InterceptResult.cancelled();
        }

        String redirectTarget = config.getRedirectTarget(cmdName);
        if (redirectTarget != null) {
            String args = command.length() > cmdName.length()
                    ? command.substring(cmdName.length())
                    : "";
            String newCommand = "/" + redirectTarget + args;
            return InterceptResult.redirect(newCommand);
        }

        return InterceptResult.passthrough();
    }

    /**
     * 拦截结果封装类
     */
    public static class InterceptResult {
        private final boolean cancelled;
        private final boolean redirected;
        private final String newCommand;

        private InterceptResult(boolean cancelled, boolean redirected, String newCommand) {
            this.cancelled = cancelled;
            this.redirected = redirected;
            this.newCommand = newCommand;
        }

        public static InterceptResult cancelled() {
            return new InterceptResult(true, false, null);
        }

        public static InterceptResult redirect(String newCommand) {
            return new InterceptResult(false, true, newCommand);
        }

        public static InterceptResult passthrough() {
            return new InterceptResult(false, false, null);
        }

        public boolean isCancelled() {
            return cancelled;
        }

        public boolean isRedirected() {
            return redirected;
        }

        public String getNewCommand() {
            return newCommand;
        }
    }
}
