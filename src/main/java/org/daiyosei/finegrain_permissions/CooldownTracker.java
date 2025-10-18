package org.daiyosei.finegrain_permissions;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 命令冷却追踪器
 * Command cooldown tracker
 */
public class CooldownTracker {
    private static CooldownTracker instance;

    // Map: Player UUID -> Command Name -> List of timestamps
    private final Map<UUID, Map<String, LinkedList<Long>>> playerCommandHistory;

    private CooldownTracker() {
        this.playerCommandHistory = new ConcurrentHashMap<>();
    }

    public static CooldownTracker getInstance() {
        if (instance == null) {
            instance = new CooldownTracker();
        }
        return instance;
    }

    /**
     * 检查玩家是否可以执行命令（冷却检查）
     * Check if player can execute command (cooldown check)
     *
     * @return 剩余冷却时间（秒），0表示可以执行
     */
    public int checkCooldown(UUID playerUUID, String commandName, CommandCooldownConfig config) {
        if (config == null) {
            return 0; // No cooldown restriction
        }

        long currentTime = System.currentTimeMillis();
        long windowMillis = config.getSeconds() * 1000L;

        // Get or create player's command history
        Map<String, LinkedList<Long>> commandHistory = playerCommandHistory.computeIfAbsent(
            playerUUID,
            k -> new ConcurrentHashMap<>()
        );

        // Get or create history for this specific command
        LinkedList<Long> timestamps = commandHistory.computeIfAbsent(
            commandName,
            k -> new LinkedList<>()
        );

        // Remove expired timestamps
        timestamps.removeIf(timestamp -> currentTime - timestamp > windowMillis);

        // Check if limit is reached
        if (timestamps.size() >= config.getMaxTimes()) {
            // Calculate remaining cooldown time
            long oldestTimestamp = timestamps.getFirst();
            long remainingMillis = windowMillis - (currentTime - oldestTimestamp);
            return (int) Math.ceil(remainingMillis / 1000.0);
        }

        return 0; // Can execute
    }

    /**
     * 记录命令执行
     * Record command execution
     */
    public void recordExecution(UUID playerUUID, String commandName) {
        long currentTime = System.currentTimeMillis();

        Map<String, LinkedList<Long>> commandHistory = playerCommandHistory.computeIfAbsent(
            playerUUID,
            k -> new ConcurrentHashMap<>()
        );

        LinkedList<Long> timestamps = commandHistory.computeIfAbsent(
            commandName,
            k -> new LinkedList<>()
        );

        timestamps.add(currentTime);
    }

    /**
     * 清理玩家的冷却记录
     * Clear player's cooldown records
     */
    public void clearPlayerCooldowns(UUID playerUUID) {
        playerCommandHistory.remove(playerUUID);
    }

    /**
     * 清理所有冷却记录
     * Clear all cooldown records
     */
    public void clearAllCooldowns() {
        playerCommandHistory.clear();
    }

    /**
     * 获取玩家在时间窗口内的命令使用次数
     * Get player's command usage count in time window
     */
    public int getUsageCount(UUID playerUUID, String commandName, int seconds) {
        Map<String, LinkedList<Long>> commandHistory = playerCommandHistory.get(playerUUID);
        if (commandHistory == null) {
            return 0;
        }

        LinkedList<Long> timestamps = commandHistory.get(commandName);
        if (timestamps == null) {
            return 0;
        }

        long currentTime = System.currentTimeMillis();
        long windowMillis = seconds * 1000L;

        // Count timestamps within window
        return (int) timestamps.stream()
            .filter(timestamp -> currentTime - timestamp <= windowMillis)
            .count();
    }
}
