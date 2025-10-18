package org.daiyosei.finegrain_permissions;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/**
 * 客户端类
 * Client-side class
 *
 * This class handles client-side initialization and config screen.
 * The main functionality is server-side.
 */
@Mod(value = DaiyoseisFineGrainPermissionsMod.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = DaiyoseisFineGrainPermissionsMod.MODID, value = Dist.CLIENT)
public class DaiyoseisFineGrainPermissionsModClient {

    public DaiyoseisFineGrainPermissionsModClient(ModContainer container) {
        // Register config screen
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

        DaiyoseisFineGrainPermissionsMod.LOGGER.info("Client-side initialized");
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        DaiyoseisFineGrainPermissionsMod.LOGGER.info("Client setup complete");
    }
}
