package org.daiyosei.finegrain_permissions;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.daiyosei.finegrain_permissions.network.SyncConfigPacket;

import java.util.ArrayList;
import java.util.List;

/**
 * 玩家登录处理器
 * Player login handler
 */
@EventBusSubscriber(modid = DaiyoseisFineGrainPermissionsMod.MODID)
public class PlayerLoginHandler {

    /**
     * 玩家登录时同步配置
     * Sync config when player logs in
     */
    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        // Get current config
        CommandPermissionManager manager = CommandPermissionManager.getInstance();

        // Create sync packet
        SyncConfigPacket packet = new SyncConfigPacket(
            getModVersion(),
            new ArrayList<>(manager.getDisabledCommands()),
            new ArrayList<>(Config.COOLDOWN_COMMANDS.get()),
            manager.isDeepDisableMode()
        );

        // Send to client
        PacketDistributor.sendToPlayer(player, packet);

        DaiyoseisFineGrainPermissionsMod.LOGGER.info(
            "Sent config sync to player: {}",
            player.getName().getString()
        );
    }

    /**
     * 玩家退出时清理冷却记录
     * Clear cooldown records when player logs out
     */
    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        // Clear player's cooldown records
        CooldownTracker.getInstance().clearPlayerCooldowns(player.getUUID());

        DaiyoseisFineGrainPermissionsMod.LOGGER.debug(
            "Cleared cooldown records for player: {}",
            player.getName().getString()
        );
    }

    /**
     * 获取模组版本
     * Get mod version
     */
    private static String getModVersion() {
        // Read from gradle.properties or build info
        return "1.0.0"; // TODO: Make this dynamic from build
    }
}
