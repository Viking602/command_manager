package com.viking.commandmanager.listener;

import com.viking.commandmanager.CommandManager;
import com.viking.commandmanager.command.CommandInterceptor;
import com.viking.commandmanager.command.CommandInterceptor.InterceptResult;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

/**
 * 玩家命令监听器
 * 拦截玩家执行的命令
 */
public class PlayerCommandListener implements Listener {

    private final CommandInterceptor interceptor;

    public PlayerCommandListener(CommandInterceptor interceptor) {
        this.interceptor = interceptor;
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onPlayerCommand(PlayerCommandPreprocessEvent event) {
        String message = event.getMessage();

        if (message.toLowerCase().startsWith("/cmdmgr") ||
            message.toLowerCase().startsWith("/commandmanager") ||
            message.toLowerCase().startsWith("/cm ")) {
            return;
        }

        InterceptResult result = interceptor.intercept(event.getPlayer(), message);

        if (result.isCancelled()) {
            event.setCancelled(true);
            logIntercept(event.getPlayer().getName(), message, "BLOCKED");
        } else if (result.isRedirected()) {
            event.setMessage(result.getNewCommand());
            logIntercept(event.getPlayer().getName(), message, "REDIRECTED -> " + result.getNewCommand());
        }
    }

    private void logIntercept(String player, String command, String action) {
        if (CommandManager.getInstance().getConfigManager().isLogIntercepted()) {
            CommandManager.getInstance().getLogger().info(
                    String.format("[拦截] %s: %s (%s)", player, command, action));
        }
    }
}
