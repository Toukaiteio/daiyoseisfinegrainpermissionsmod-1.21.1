package org.daiyosei.finegrain_permissions;

import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.context.CommandContextBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.CommandEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/**
 * 命令拦截器
 * Command interceptor for permission checking
 */
@EventBusSubscriber(modid = DaiyoseisFineGrainPermissionsMod.MODID)
public class CommandInterceptor {

    /**
     * 拦截命令执行
     * Intercept command execution
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onCommandExecution(CommandEvent event) {
        ParseResults<CommandSourceStack> parseResults = event.getParseResults();
        CommandSourceStack source = parseResults.getContext().getSource();

        // Only process for players
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        // Get the command name
        String commandInput = event.getParseResults().getReader().getString();
        String commandName = getCommandName(commandInput);

        if (commandName.isEmpty()) {
            return;
        }

        CommandPermissionManager manager = CommandPermissionManager.getInstance();

        // Check if command is disabled
        if (manager.isCommandDisabled(commandName)) {
            event.setCanceled(true);
            String message = Config.MESSAGE_COMMAND_DISABLED.get()
                .replace("{command}", commandName);
            player.sendSystemMessage(Component.literal(Config.getMessageWithPrefix(message)));
            DaiyoseisFineGrainPermissionsMod.LOGGER.debug(
                "Player {} tried to use disabled command: {}",
                player.getName().getString(),
                commandName
            );
            return;
        }

        // Check cooldown
        if (manager.hasCooldown(commandName)) {
            CommandCooldownConfig cooldownConfig = manager.getCooldownConfig(commandName);
            CooldownTracker tracker = CooldownTracker.getInstance();

            int remainingCooldown = tracker.checkCooldown(
                player.getUUID(),
                commandName,
                cooldownConfig
            );

            if (remainingCooldown > 0) {
                event.setCanceled(true);
                int currentUsage = tracker.getUsageCount(
                    player.getUUID(),
                    commandName,
                    cooldownConfig.getSeconds()
                );

                String message = Config.MESSAGE_COOLDOWN_EXCEEDED.get()
                    .replace("{command}", commandName)
                    .replace("{times}", String.valueOf(cooldownConfig.getMaxTimes()))
                    .replace("{seconds}", String.valueOf(cooldownConfig.getSeconds()))
                    .replace("{remaining}", String.valueOf(remainingCooldown));

                player.sendSystemMessage(Component.literal(Config.getMessageWithPrefix(message)));
                DaiyoseisFineGrainPermissionsMod.LOGGER.debug(
                    "Player {} command cooldown active for {}: {}s remaining",
                    player.getName().getString(),
                    commandName,
                    remainingCooldown
                );
                return;
            }

            // Record execution if cooldown check passed
            tracker.recordExecution(player.getUUID(), commandName);
        }

        // Check permission override (allow non-admin to execute)
        if (manager.hasPermissionOverride(commandName)) {
            // This would require deeper integration with the command system
            // For now, we log that the command has permission override
            DaiyoseisFineGrainPermissionsMod.LOGGER.debug(
                "Command {} has permission override for player {}",
                commandName,
                player.getName().getString()
            );
        }
    }

    /**
     * 从命令输入中提取命令名
     * Extract command name from command input
     */
    private static String getCommandName(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }

        // Remove leading slash if present
        String cmd = input.startsWith("/") ? input.substring(1) : input;

        // Get first word (command name)
        int spaceIndex = cmd.indexOf(' ');
        if (spaceIndex > 0) {
            cmd = cmd.substring(0, spaceIndex);
        }

        return cmd.trim().toLowerCase();
    }
}
