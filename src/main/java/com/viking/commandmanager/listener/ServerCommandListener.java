package com.viking.commandmanager.listener;

import com.viking.commandmanager.CommandManager;
import com.viking.commandmanager.command.CommandInterceptor;
import com.viking.commandmanager.command.CommandInterceptor.InterceptResult;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServerCommandEvent;

/**
 * 服务器命令监听器
 * 拦截控制台执行的命令
 */
public class ServerCommandListener implements Listener {

    private final CommandInterceptor interceptor;

    public ServerCommandListener(CommandInterceptor interceptor) {
        this.interceptor = interceptor;
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onServerCommand(ServerCommandEvent event) {
        String command = event.getCommand();

        String message = command.startsWith("/") ? command : "/" + command;

        if (message.toLowerCase().startsWith("/cmdmgr") ||
            message.toLowerCase().startsWith("/commandmanager") ||
            message.toLowerCase().startsWith("/cm ")) {
            return;
        }

        InterceptResult result = interceptor.intercept(event.getSender(), message);

        if (result.isCancelled()) {
            event.setCancelled(true);
            logIntercept("CONSOLE", command, "BLOCKED");
        } else if (result.isRedirected()) {
            String newCmd = result.getNewCommand();
            if (newCmd.startsWith("/")) {
                newCmd = newCmd.substring(1);
            }
            event.setCommand(newCmd);
            logIntercept("CONSOLE", command, "REDIRECTED -> " + newCmd);
        }
    }

    private void logIntercept(String sender, String command, String action) {
        if (CommandManager.getInstance().getConfigManager().isLogIntercepted()) {
            CommandManager.getInstance().getLogger().info(
                    String.format("[拦截] %s: %s (%s)", sender, command, action));
        }
    }
}
