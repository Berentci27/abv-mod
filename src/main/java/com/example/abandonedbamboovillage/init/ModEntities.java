package com.example.abandonedbamboovillage.init;

import com.example.abandonedbamboovillage.AbandonedBambooVillageMod;
import com.example.abandonedbamboovillage.entity.BampythonEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ModEntities {

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, AbandonedBambooVillageMod.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<BampythonEntity>> BAMPYTHON =
            ENTITIES.register("bampython",
                    () -> EntityType.Builder.<BampythonEntity>of(BampythonEntity::new, MobCategory.MONSTER)
                            .sized(1.9f, 2.9f)
                            .clientTrackingRange(16)
                            .updateInterval(3)
                            .build("abandonedbamboovillage:bampython"));
}
