package org.daiyosei.finegrain_permissions;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 命令权限管理器
 * Command permission manager
 */
public class CommandPermissionManager {
    private static CommandPermissionManager instance;

    private Set<String> disabledCommands;
    private Map<String, CommandCooldownConfig> cooldownCommands;
    private Set<String> permissionOverrideCommands;
    private boolean deepDisableMode;

    private CommandPermissionManager() {
        reload();
    }

    public static CommandPermissionManager getInstance() {
        if (instance == null) {
            instance = new CommandPermissionManager();
        }
        return instance;
    }

    /**
     * 重新加载配置
     * Reload configuration
     */
    public void reload() {
        // Load disabled commands
        disabledCommands = new HashSet<>(Config.DISABLED_COMMANDS.get());

        // Load cooldown commands
        cooldownCommands = new HashMap<>();
        for (String configStr : Config.COOLDOWN_COMMANDS.get()) {
            try {
                CommandCooldownConfig config = CommandCooldownConfig.parse(configStr);
                cooldownCommands.put(config.getCommandName(), config);
            } catch (IllegalArgumentException e) {
                DaiyoseisFineGrainPermissionsMod.LOGGER.error("Failed to parse cooldown config: {}", configStr, e);
            }
        }

        // Load permission override commands
        permissionOverrideCommands = new HashSet<>(Config.PERMISSION_OVERRIDE_COMMANDS.get());

        // Load deep disable mode
        deepDisableMode = Config.DEEP_DISABLE_MODE.get();

        DaiyoseisFineGrainPermissionsMod.LOGGER.info("Command permissions reloaded:");
        DaiyoseisFineGrainPermissionsMod.LOGGER.info("  Disabled commands: {}", disabledCommands);
        DaiyoseisFineGrainPermissionsMod.LOGGER.info("  Cooldown commands: {}", cooldownCommands.keySet());
        DaiyoseisFineGrainPermissionsMod.LOGGER.info("  Permission override commands: {}", permissionOverrideCommands);
        DaiyoseisFineGrainPermissionsMod.LOGGER.info("  Deep disable mode: {}", deepDisableMode);
    }

    /**
     * 检查命令是否被禁用
     * Check if command is disabled
     */
    public boolean isCommandDisabled(String commandName) {
        return disabledCommands.contains(commandName);
    }

    /**
     * 获取命令的冷却配置
     * Get cooldown config for command
     */
    public CommandCooldownConfig getCooldownConfig(String commandName) {
        return cooldownCommands.get(commandName);
    }

    /**
     * 检查命令是否有冷却限制
     * Check if command has cooldown restriction
     */
    public boolean hasCooldown(String commandName) {
        return cooldownCommands.containsKey(commandName);
    }

    /**
     * 检查命令是否允许非管理员执行
     * Check if command allows non-admin execution
     */
    public boolean hasPermissionOverride(String commandName) {
        return permissionOverrideCommands.contains(commandName);
    }

    /**
     * 是否为深度禁用模式
     * Check if deep disable mode is enabled
     */
    public boolean isDeepDisableMode() {
        return deepDisableMode;
    }

    /**
     * 获取禁用的命令列表
     * Get list of disabled commands
     */
    public Set<String> getDisabledCommands() {
        return Collections.unmodifiableSet(disabledCommands);
    }

    /**
     * 获取冷却命令映射
     * Get cooldown commands map
     */
    public Map<String, CommandCooldownConfig> getCooldownCommands() {
        return Collections.unmodifiableMap(cooldownCommands);
    }

    /**
     * 获取权限覆盖命令列表
     * Get permission override commands
     */
    public Set<String> getPermissionOverrideCommands() {
        return Collections.unmodifiableSet(permissionOverrideCommands);
    }
}
