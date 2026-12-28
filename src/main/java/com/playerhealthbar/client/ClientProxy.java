package com.playerhealthbar.client;

import com.playerhealthbar.CommonProxy;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

public class ClientProxy extends CommonProxy {
    @Override
    public void preInit(FMLPreInitializationEvent event) {
        HealthBarConfig.load(event.getSuggestedConfigurationFile());
    }

    @Override
    public void init() {
        MinecraftForge.EVENT_BUS.register(new RenderHandler());
    }
}
