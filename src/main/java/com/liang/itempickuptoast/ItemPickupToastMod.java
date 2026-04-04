package com.liang.itempickuptoast;

import com.liang.itempickuptoast.config.ConfigScreen;
import com.liang.itempickuptoast.config.ModConfig;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory;

@Mod(ItemPickupToastMod.MOD_ID)
public class ItemPickupToastMod {
    public static final String MOD_ID = "itempickuptoast";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public ItemPickupToastMod(FMLJavaModLoadingContext context) {
        context.registerConfig(
                net.minecraftforge.fml.config.ModConfig.Type.CLIENT,
                ModConfig.SPEC
        );

        context.getModEventBus().addListener((FMLClientSetupEvent event) -> {
            ModList.get().getModContainerById(MOD_ID).ifPresent(container -> {
                container.registerExtensionPoint(
                        ConfigScreenFactory.class,
                        () -> new ConfigScreenFactory(
                                (mc, screen) -> new ConfigScreen(screen)
                        )
                );
            });
        });
        LOGGER.info("Item Pickup Toast initialized!");
    }
}