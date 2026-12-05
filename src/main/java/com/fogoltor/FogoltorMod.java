package com.fogoltor;

import com.fogoltor.core.Fogoltor;
import com.fogoltor.render.ClientSetup;
import com.mojang.logging.LogUtils;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.IExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

/** Клієнтський мод: не потребує встановлення на сервері. */
@Mod(FogoltorMod.MODID)
public class FogoltorMod {
    public static final String MODID = "fogoltor";
    public static final Logger LOGGER = LogUtils.getLogger();

    public FogoltorMod() {
        ModLoadingContext.get().registerExtensionPoint(IExtensionPoint.DisplayTest.class,
                () -> new IExtensionPoint.DisplayTest(() -> IExtensionPoint.DisplayTest.IGNORESERVERONLY, (remote, isServer) -> true));
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(this::onClientSetup);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientSetup.register(modBus);
        }
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> Fogoltor.getInstance().init());
    }
}
