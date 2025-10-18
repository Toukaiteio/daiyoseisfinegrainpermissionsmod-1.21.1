package org.daiyosei.finegrain_permissions;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

/**
 * 配置重载命令
 * Configuration reload command
 */
public class ReloadCommand {

    /**
     * 注册重载命令
     * Register reload command
     */
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("daiyoseipermreload")
                .requires(source -> source.hasPermission(2)) // Requires OP level 2
                .executes(ReloadCommand::execute)
        );

        // Alternative command name
        dispatcher.register(
            Commands.literal("dpr")
                .requires(source -> source.hasPermission(2))
                .executes(ReloadCommand::execute)
        );
    }

    /**
     * 执行重载命令
     * Execute reload command
     */
    private static int execute(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();

        try {
            // Reload permission manager
            CommandPermissionManager.getInstance().reload();

            // Clear all cooldowns on reload
            CooldownTracker.getInstance().clearAllCooldowns();

            String message = Config.MESSAGE_RELOAD_SUCCESS.get();
            source.sendSuccess(
                () -> Component.literal(Config.getMessageWithPrefix(message)),
                true
            );

            DaiyoseisFineGrainPermissionsMod.LOGGER.info(
                "Configuration reloaded by {}",
                source.getTextName()
            );

            return 1; // Success
        } catch (Exception e) {
            String message = Config.MESSAGE_RELOAD_FAILED.get();
            source.sendFailure(
                Component.literal(Config.getMessageWithPrefix(message))
            );

            DaiyoseisFineGrainPermissionsMod.LOGGER.error(
                "Failed to reload configuration",
                e
            );

            return 0; // Failure
        }
    }
}
