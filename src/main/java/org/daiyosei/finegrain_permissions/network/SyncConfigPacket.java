package org.daiyosei.finegrain_permissions.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.daiyosei.finegrain_permissions.Config;
import org.daiyosei.finegrain_permissions.DaiyoseisFineGrainPermissionsMod;

import java.util.List;

/**
 * 配置同步数据包
 * Configuration sync packet
 */
public record SyncConfigPacket(
    String modVersion,
    List<String> disabledCommands,
    List<String> cooldownCommands,
    boolean deepDisableMode
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SyncConfigPacket> TYPE =
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(
            DaiyoseisFineGrainPermissionsMod.MODID,
            "sync_config"
        ));

    public static final StreamCodec<ByteBuf, SyncConfigPacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.STRING_UTF8,
        SyncConfigPacket::modVersion,
        ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()),
        SyncConfigPacket::disabledCommands,
        ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()),
        SyncConfigPacket::cooldownCommands,
        ByteBufCodecs.BOOL,
        SyncConfigPacket::deepDisableMode,
        SyncConfigPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /**
     * 处理数据包
     * Handle packet
     */
    public static void handle(SyncConfigPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            // Verify version match
            String serverVersion = packet.modVersion();
            String clientVersion = getClientVersion();

            if (!serverVersion.equals(clientVersion)) {
                DaiyoseisFineGrainPermissionsMod.LOGGER.warn(
                    "Mod version mismatch! Server: {}, Client: {}",
                    serverVersion,
                    clientVersion
                );

                // Disconnect player with message
                String message = Config.MESSAGE_VERSION_MISMATCH.get()
                    .replace("{server_version}", serverVersion)
                    .replace("{client_version}", clientVersion);

                context.disconnect(Component.literal(Config.getMessageWithPrefix(message)));
                return;
            }

            DaiyoseisFineGrainPermissionsMod.LOGGER.info(
                "Received config sync from server. Version: {}, Disabled commands: {}, Cooldown commands: {}",
                serverVersion,
                packet.disabledCommands().size(),
                packet.cooldownCommands().size()
            );
        });
    }

    /**
     * 获取客户端模组版本
     * Get client mod version
     */
    private static String getClientVersion() {
        // This would be read from gradle.properties or build info
        return "1.0.0"; // TODO: Make this dynamic
    }
}
