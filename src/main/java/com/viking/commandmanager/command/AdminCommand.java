package com.viking.commandmanager.command;

import com.viking.commandmanager.CommandManager;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 管理命令
 * /cmdmgr disable <命令> - 禁用命令
 * /cmdmgr enable <命令> - 启用命令（取消禁用）
 * /cmdmgr redirect <源命令> <目标命令> - 添加重定向
 * /cmdmgr unredirect <命令> - 移除重定向
 * /cmdmgr list [disabled|redirects] - 列出规则
 * /cmdmgr info <命令> - 查看命令信息
 * /cmdmgr search <关键词> - 搜索命令
 * /cmdmgr reload - 重载配置
 * /cmdmgr help - 帮助
 */
public class AdminCommand implements CommandExecutor, TabCompleter {

    private final CommandManager plugin;
    private static final List<String> SUBCOMMANDS = Arrays.asList(
            "disable", "enable", "redirect", "unredirect", "list", "info", "search", "reload", "help"
    );

    public AdminCommand(CommandManager plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("commandmanager.admin")) {
            sender.sendMessage(ChatColor.RED + "你没有权限执行此命令");
            return true;
        }

        if (args.length == 0) {
            showHelp(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "disable":
                handleDisable(sender, args);
                break;
            case "enable":
                handleEnable(sender, args);
                break;
            case "redirect":
                handleRedirect(sender, args);
                break;
            case "unredirect":
                handleUnredirect(sender, args);
                break;
            case "list":
                handleList(sender, args);
                break;
            case "info":
                handleInfo(sender, args);
                break;
            case "search":
                handleSearch(sender, args);
                break;
            case "reload":
                handleReload(sender);
                break;
            case "help":
            default:
                showHelp(sender);
                break;
        }

        return true;
    }

    private void handleDisable(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "用法: /cmdmgr disable <命令>");
            return;
        }

        String cmdName = args[1];
        if (plugin.getConfigManager().addDisabledCommand(cmdName)) {
            sender.sendMessage(ChatColor.GREEN + "已禁用命令: /" + cmdName);
        } else {
            sender.sendMessage(ChatColor.YELLOW + "命令 /" + cmdName + " 已经被禁用");
        }
    }

    private void handleEnable(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "用法: /cmdmgr enable <命令>");
            return;
        }

        String cmdName = args[1];
        if (plugin.getConfigManager().removeDisabledCommand(cmdName)) {
            sender.sendMessage(ChatColor.GREEN + "已启用命令: /" + cmdName);
        } else {
            sender.sendMessage(ChatColor.YELLOW + "命令 /" + cmdName + " 未被禁用");
        }
    }

    private void handleRedirect(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage(ChatColor.RED + "用法: /cmdmgr redirect <源命令> <目标命令>");
            sender.sendMessage(ChatColor.GRAY + "示例: /cmdmgr redirect tp essentials:tp");
            return;
        }

        String source = args[1];
        String target = args[2];
        plugin.getConfigManager().addRedirect(source, target);
        sender.sendMessage(ChatColor.GREEN + "已添加重定向: /" + source + " -> /" + target);
    }

    private void handleUnredirect(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "用法: /cmdmgr unredirect <命令>");
            return;
        }

        String cmdName = args[1];
        if (plugin.getConfigManager().removeRedirect(cmdName)) {
            sender.sendMessage(ChatColor.GREEN + "已移除重定向: /" + cmdName);
        } else {
            sender.sendMessage(ChatColor.YELLOW + "命令 /" + cmdName + " 没有重定向规则");
        }
    }

    private void handleList(CommandSender sender, String[] args) {
        String type = args.length >= 2 ? args[1].toLowerCase() : "all";

        if (type.equals("all") || type.equals("disabled")) {
            Set<String> disabled = plugin.getConfigManager().getDisabledCommands();
            sender.sendMessage(ChatColor.GOLD + "=== 禁用的命令 (" + disabled.size() + ") ===");
            if (disabled.isEmpty()) {
                sender.sendMessage(ChatColor.GRAY + "  (无)");
            } else {
                for (String cmd : disabled) {
                    sender.sendMessage(ChatColor.RED + "  - /" + cmd);
                }
            }
        }

        if (type.equals("all") || type.equals("redirects")) {
            Map<String, String> redirects = plugin.getConfigManager().getRedirects();
            sender.sendMessage(ChatColor.GOLD + "=== 重定向规则 (" + redirects.size() + ") ===");
            if (redirects.isEmpty()) {
                sender.sendMessage(ChatColor.GRAY + "  (无)");
            } else {
                redirects.forEach((src, tgt) -> {
                    sender.sendMessage(ChatColor.YELLOW + "  /" + src +
                            ChatColor.WHITE + " -> " +
                            ChatColor.GREEN + "/" + tgt);
                });
            }
        }
    }

    private void handleInfo(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "用法: /cmdmgr info <命令名>");
            return;
        }

        String cmdName = args[1].toLowerCase();
        if (cmdName.startsWith("/")) {
            cmdName = cmdName.substring(1);
        }

        sender.sendMessage(ChatColor.GOLD + "=== 命令信息: /" + cmdName + " ===");

        boolean disabled = plugin.getConfigManager().isCommandDisabled(cmdName);
        sender.sendMessage(ChatColor.WHITE + "禁用状态: " +
                (disabled ? ChatColor.RED + "已禁用" : ChatColor.GREEN + "正常"));

        String redirect = plugin.getConfigManager().getRedirectTarget(cmdName);
        if (redirect != null) {
            sender.sendMessage(ChatColor.WHITE + "重定向到: " + ChatColor.YELLOW + "/" + redirect);
        }

        String info = plugin.getCommandRegistry().getCommandInfo(cmdName);
        if (info != null) {
            sender.sendMessage(ChatColor.WHITE + "--- 注册信息 ---");
            sender.sendMessage(ChatColor.GRAY + info);
        } else {
            sender.sendMessage(ChatColor.GRAY + "(命令未在 Bukkit 注册表中找到)");
        }
    }

    private void handleSearch(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "用法: /cmdmgr search <关键词>");
            return;
        }

        String keyword = args[1];
        List<String> results = plugin.getCommandRegistry().searchCommands(keyword);

        sender.sendMessage(ChatColor.GOLD + "=== 搜索结果: \"" + keyword + "\" (" + results.size() + ") ===");
        if (results.isEmpty()) {
            sender.sendMessage(ChatColor.GRAY + "  未找到匹配的命令");
        } else {
            int limit = Math.min(results.size(), 20);
            for (int i = 0; i < limit; i++) {
                sender.sendMessage(ChatColor.YELLOW + "  - /" + results.get(i));
            }
            if (results.size() > 20) {
                sender.sendMessage(ChatColor.GRAY + "  ... 还有 " + (results.size() - 20) + " 个结果");
            }
        }
    }

    private void handleReload(CommandSender sender) {
        plugin.reload();
        sender.sendMessage(ChatColor.GREEN + "配置已重新加载！");
    }

    private void showHelp(CommandSender sender) {
        sender.sendMessage(ChatColor.GOLD + "=== CommandManager 帮助 ===");
        sender.sendMessage(ChatColor.YELLOW + "/cmdmgr disable <命令>" + ChatColor.WHITE + " - 禁用指定命令");
        sender.sendMessage(ChatColor.YELLOW + "/cmdmgr enable <命令>" + ChatColor.WHITE + " - 启用指定命令");
        sender.sendMessage(ChatColor.YELLOW + "/cmdmgr redirect <源> <目标>" + ChatColor.WHITE + " - 添加重定向");
        sender.sendMessage(ChatColor.YELLOW + "/cmdmgr unredirect <命令>" + ChatColor.WHITE + " - 移除重定向");
        sender.sendMessage(ChatColor.YELLOW + "/cmdmgr list [disabled|redirects]" + ChatColor.WHITE + " - 列出规则");
        sender.sendMessage(ChatColor.YELLOW + "/cmdmgr info <命令>" + ChatColor.WHITE + " - 查看命令信息");
        sender.sendMessage(ChatColor.YELLOW + "/cmdmgr search <关键词>" + ChatColor.WHITE + " - 搜索命令");
        sender.sendMessage(ChatColor.YELLOW + "/cmdmgr reload" + ChatColor.WHITE + " - 重新加载配置");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("commandmanager.admin")) {
            return new ArrayList<>();
        }

        if (args.length == 1) {
            return SUBCOMMANDS.stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }

        if (args.length == 2) {
            String sub = args[0].toLowerCase();

            if (sub.equals("enable")) {
                return plugin.getConfigManager().getDisabledCommands().stream()
                        .filter(s -> s.startsWith(args[1].toLowerCase()))
                        .collect(Collectors.toList());
            }

            if (sub.equals("unredirect")) {
                return plugin.getConfigManager().getRedirects().keySet().stream()
                        .filter(s -> s.startsWith(args[1].toLowerCase()))
                        .collect(Collectors.toList());
            }

            if (sub.equals("list")) {
                return Arrays.asList("disabled", "redirects").stream()
                        .filter(s -> s.startsWith(args[1].toLowerCase()))
                        .collect(Collectors.toList());
            }

            if (sub.equals("disable") || sub.equals("info") || sub.equals("redirect")) {
                return plugin.getCommandRegistry().searchCommands(args[1]).stream()
                        .limit(20)
                        .collect(Collectors.toList());
            }
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("redirect")) {
            return plugin.getCommandRegistry().searchCommands(args[2]).stream()
                    .limit(20)
                    .collect(Collectors.toList());
        }

        return new ArrayList<>();
    }
}
