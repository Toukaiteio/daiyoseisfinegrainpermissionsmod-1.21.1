package org.daiyosei.finegrain_permissions;

/**
 * 命令冷却配置类
 * Command cooldown configuration class
 */
public class CommandCooldownConfig {
    private final String commandName;
    private final int maxTimes;
    private final int seconds;

    public CommandCooldownConfig(String commandName, int maxTimes, int seconds) {
        this.commandName = commandName;
        this.maxTimes = maxTimes;
        this.seconds = seconds;
    }

    /**
     * 从配置字符串解析冷却配置
     * Parse cooldown config from config string
     * Format: "command:times:seconds"
     */
    public static CommandCooldownConfig parse(String configStr) {
        String[] parts = configStr.split(":");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Invalid cooldown config format: " + configStr);
        }
        try {
            String cmd = parts[0].trim();
            int times = Integer.parseInt(parts[1].trim());
            int secs = Integer.parseInt(parts[2].trim());
            return new CommandCooldownConfig(cmd, times, secs);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid cooldown config format: " + configStr, e);
        }
    }

    public String getCommandName() {
        return commandName;
    }

    public int getMaxTimes() {
        return maxTimes;
    }

    public int getSeconds() {
        return seconds;
    }

    @Override
    public String toString() {
        return commandName + ":" + maxTimes + ":" + seconds;
    }
}
