package com.aimc.gtsrage;

import com.aimc.gtsrage.command.RageCommand;
import com.aimc.gtsrage.config.RageConfig;
import com.aimc.gtsrage.event.RageEvents;
import com.aimc.gtsrage.network.RageNetwork;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(GtsRageMod.MODID)
public class GtsRageMod {
    public static final String MODID = "gtsrage";
    public static final Logger LOGGER = LogUtils.getLogger();

    public GtsRageMod() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, RageConfig.SPEC, "gtsrage-common.toml");
        RageNetwork.register();
        MinecraftForge.EVENT_BUS.register(RageEvents.class);
        MinecraftForge.EVENT_BUS.register(this);
        LOGGER.info("GTS Rage System loaded.");
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        RageCommand.register(event.getDispatcher());
    }
}
