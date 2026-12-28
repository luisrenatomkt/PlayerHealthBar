package com.playerhealthbar;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = PlayerHealthBar.MODID, name = "Player Health Bar", version = "1.0.1",
        clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]", acceptableRemoteVersions = "*",
        guiFactory = "com.playerhealthbar.client.ConfigGuiFactory")
public class PlayerHealthBar {
    public static final String MODID = "playerhealthbar";

    @SidedProxy(clientSide = "com.playerhealthbar.client.ClientProxy",
            serverSide = "com.playerhealthbar.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init();
    }
}
