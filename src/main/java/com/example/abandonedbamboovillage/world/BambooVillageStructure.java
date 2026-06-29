package com.example.abandonedbamboovillage.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

import java.util.Optional;

public class BambooVillageStructure extends Structure {

    public static final Codec<BambooVillageStructure> CODEC =
            RecordCodecBuilder.<BambooVillageStructure>mapCodec(i ->
                    i.group(settingsCodec(i)).apply(i, BambooVillageStructure::new)).codec();

    public BambooVillageStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext ctx) {
        ChunkPos cp = ctx.chunkPos();
        int x = cp.getMiddleBlockX();
        int z = cp.getMiddleBlockZ();
        int y = ctx.chunkGenerator().getFirstOccupiedHeight(
                x, z, Heightmap.Types.WORLD_SURFACE_WG, ctx.heightAccessor(), ctx.randomState());

        if (y < 58) return Optional.empty();

        BlockPos origin = new BlockPos(x, y, z);
        return Optional.of(new GenerationStub(origin, builder -> generateVillage(builder, ctx, origin)));
    }

    private void generateVillage(StructurePiecesBuilder builder, GenerationContext ctx, BlockPos origin) {
        RandomSource rng = ctx.random();
        int count = 3 + rng.nextInt(3); // 3-5 ev
        for (int i = 0; i < count; i++) {
            int ox = rng.nextInt(50) - 25;
            int oz = rng.nextInt(50) - 25;
            builder.addPiece(new BambooVillagePiece(origin.offset(ox, 0, oz), rng, i % 3));
        }
    }

    @Override
    public StructureType<?> type() {
        return com.example.abandonedbamboovillage.init.ModStructures.BAMBOO_VILLAGE.get();
    }
}
