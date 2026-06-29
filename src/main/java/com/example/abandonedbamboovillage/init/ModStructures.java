package com.example.abandonedbamboovillage.init;

import com.example.abandonedbamboovillage.AbandonedBambooVillageMod;
import com.example.abandonedbamboovillage.world.BambooVillageStructure;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ModStructures {

    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(BuiltInRegistries.STRUCTURE_TYPE, AbandonedBambooVillageMod.MODID);

    public static final DeferredHolder<StructureType<?>, StructureType<BambooVillageStructure>> BAMBOO_VILLAGE =
            STRUCTURE_TYPES.register("bamboo_village",
                    () -> explicitType(BambooVillageStructure.CODEC));

    private static <S extends Structure> StructureType<S> explicitType(Codec<S> codec) {
        return () -> codec;
    }
}
