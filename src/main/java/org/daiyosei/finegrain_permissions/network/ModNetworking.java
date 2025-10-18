package org.daiyosei.finegrain_permissions.network;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.daiyosei.finegrain_permissions.DaiyoseisFineGrainPermissionsMod;

/**
 * 网络通信管理器
 * Network communication manager
 */
@EventBusSubscriber(modid = DaiyoseisFineGrainPermissionsMod.MODID, bus = EventBusSubscriber.Bus.MOD)
public class ModNetworking {

    public static final String PROTOCOL_VERSION = "1";

    /**
     * 注册网络包
     * Register network packets
     */
    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);

        // Register packets
        registrar.playToClient(
            SyncConfigPacket.TYPE,
            SyncConfigPacket.STREAM_CODEC,
            SyncConfigPacket::handle
        );

        DaiyoseisFineGrainPermissionsMod.LOGGER.info("Network packets registered");
    }
}
