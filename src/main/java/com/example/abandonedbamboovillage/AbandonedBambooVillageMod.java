package com.example.abandonedbamboovillage;

import com.example.abandonedbamboovillage.init.ModEntities;
import com.example.abandonedbamboovillage.init.ModStructures;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

@Mod(AbandonedBambooVillageMod.MODID)
public class AbandonedBambooVillageMod {

    public static final String MODID = "abandonedbamboovillage";
    public static final Logger LOGGER = LogUtils.getLogger();

    public AbandonedBambooVillageMod(IEventBus modEventBus, ModContainer modContainer) {
        ModEntities.ENTITIES.register(modEventBus);
        ModStructures.STRUCTURE_TYPES.register(modEventBus);
        modEventBus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("[AbandonedBambooVillage] Mod yüklendi — Bampython uyanıyor!");
    }
}
