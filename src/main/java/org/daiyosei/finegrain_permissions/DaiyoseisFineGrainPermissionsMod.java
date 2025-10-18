package org.daiyosei.finegrain_permissions;

import org.slf4j.Logger;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * 大妖精的细粒度权限控制模组
 * Daiyosei's Fine-Grain Permissions Mod
 *
 * 主要功能 / Main Features:
 * - 命令禁用 / Command Disabling (Deep/Shallow mode)
 * - 命令频率限制 / Command Cooldown
 * - 权限覆盖 / Permission Override
 * - 配置热重载 / Hot Reload Configuration
 * - 客户端-服务端同步 / Client-Server Sync
 */
@Mod(DaiyoseisFineGrainPermissionsMod.MODID)
public class DaiyoseisFineGrainPermissionsMod {
    public static final String MODID = "daiyoseisfinegrainpermissionsmod";
    public static final Logger LOGGER = LogUtils.getLogger();

    public DaiyoseisFineGrainPermissionsMod(IEventBus modEventBus, ModContainer modContainer) {
        LOGGER.info("Initializing Daiyosei's Fine-Grain Permissions Mod");
        LOGGER.info("初始化大妖精的细粒度权限控制模组");

        // Register the commonSetup method for mod loading
        modEventBus.addListener(this::commonSetup);

        // Register ourselves for server and other game events
        NeoForge.EVENT_BUS.register(this);

        // Register our mod's config
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        LOGGER.info("Mod initialization complete");
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("Common setup started");

        // Initialize the permission manager
        event.enqueueWork(() -> {
            CommandPermissionManager.getInstance().reload();
            LOGGER.info("Permission manager initialized");
        });

        LOGGER.info("Common setup complete");
    }

    /**
     * 注册命令
     * Register commands
     */
    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        ReloadCommand.register(event.getDispatcher());
        LOGGER.info("Commands registered");
    }
}
