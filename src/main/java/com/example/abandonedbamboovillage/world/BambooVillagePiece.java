package com.example.abandonedbamboovillage.world;

import com.example.abandonedbamboovillage.init.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureManager;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.chunk.ChunkGenerator;

public class BambooVillagePiece extends StructurePiece {

    private final int houseType; // 0=ana(yılan spawn), 1=orta boy, 2=harabe

    public static final StructurePieceType BAMBOO_HOUSE =
            (ctx, tag) -> new BambooVillagePiece(ctx, tag);

    public BambooVillagePiece(BlockPos pos, RandomSource rng, int houseType) {
        super(BAMBOO_HOUSE, 0, makeBB(pos, houseType));
        this.houseType = houseType;
    }

    public BambooVillagePiece(StructurePieceSerializationContext ctx, CompoundTag tag) {
        super(BAMBOO_HOUSE, tag);
        this.houseType = tag.getInt("HouseType");
    }

    private static BoundingBox makeBB(BlockPos pos, int type) {
        int s = type == 1 ? 10 : 8;
        return new BoundingBox(
                pos.getX() - s/2, pos.getY() - 1, pos.getZ() - s/2,
                pos.getX() + s/2, pos.getY() + 6,  pos.getZ() + s/2);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext ctx, CompoundTag tag) {
        tag.putInt("HouseType", houseType);
    }

    @Override
    public void postProcess(ServerLevelAccessor level, StructureManager sm,
                            ChunkGenerator gen, RandomSource rng,
                            BoundingBox box, net.minecraft.world.level.ChunkPos cp, BlockPos pivot) {

        int minX = boundingBox.minX(), maxX = boundingBox.maxX();
        int minY = boundingBox.minY();
        int minZ = boundingBox.minZ(), maxZ = boundingBox.maxZ();
        int wallH = houseType == 1 ? 5 : 4;

        // Zemin
        for (int x = minX; x <= maxX; x++)
            for (int z = minZ; z <= maxZ; z++)
                placeBlock(level, floorBlock(rng), x, minY, z, box);

        // Duvarlar (içi boş)
        for (int y = minY+1; y <= minY+wallH; y++)
            for (int x = minX; x <= maxX; x++)
                for (int z = minZ; z <= maxZ; z++) {
                    boolean edge = x==minX || x==maxX || z==minZ || z==maxZ;
                    if (edge) {
                        // Harabe evlerde duvarlar rastgele eksik
                        boolean broken = houseType == 2 && rng.nextFloat() < 0.28f;
                        placeBlock(level, broken ? Blocks.AIR.defaultBlockState() : wallBlock(rng), x, y, z, box);
                    } else {
                        placeBlock(level, Blocks.AIR.defaultBlockState(), x, y, z, box);
                    }
                }

        // Kapı açıklığı (güney duvarı ortası)
        int dx = (minX + maxX) / 2;
        placeBlock(level, Blocks.AIR.defaultBlockState(), dx, minY+1, minZ, box);
        placeBlock(level, Blocks.AIR.defaultBlockState(), dx, minY+2, minZ, box);

        // Çatı — bambu slab
        int roofY = minY + wallH + 1;
        for (int x = minX; x <= maxX; x++)
            for (int z = minZ; z <= maxZ; z++)
                placeBlock(level, Blocks.BAMBOO_SLAB.defaultBlockState(), x, roofY, z, box);

        // Köşe sütunları — bambu tahtası
        for (int y = minY+1; y <= roofY; y++) {
            placeBlock(level, Blocks.BAMBOO_PLANKS.defaultBlockState(), minX, y, minZ, box);
            placeBlock(level, Blocks.BAMBOO_PLANKS.defaultBlockState(), maxX, y, minZ, box);
            placeBlock(level, Blocks.BAMBOO_PLANKS.defaultBlockState(), minX, y, maxZ, box);
            placeBlock(level, Blocks.BAMBOO_PLANKS.defaultBlockState(), maxX, y, maxZ, box);
        }

        placeDetails(level, rng, box, minX, minY, minZ, maxX, maxZ);

        // Ana ev: Bampython spawn
        if (houseType == 0) spawnBampython(level, rng, box);
    }

    private void placeDetails(ServerLevelAccessor level, RandomSource rng, BoundingBox box,
                               int minX, int minY, int minZ, int maxX, int maxZ) {
        // Söndürülmüş kamp ateşi
        int cx = (minX+maxX)/2, cz = (minZ+maxZ)/2;
        placeBlock(level, Blocks.CAMPFIRE.defaultBlockState()
                .setValue(CampfireBlock.LIT, false), cx, minY+1, cz, box);

        // Dağılmış bambu sapları
        for (int i = 0; i < 5; i++) {
            int rx = minX+1+rng.nextInt(Math.max(1, maxX-minX-1));
            int rz = minZ+1+rng.nextInt(Math.max(1, maxZ-minZ-1));
            placeBlock(level, Blocks.BAMBOO.defaultBlockState(), rx, minY+1, rz, box);
            if (rng.nextBoolean())
                placeBlock(level, Blocks.BAMBOO.defaultBlockState(), rx, minY+2, rz, box);
        }

        // Sarmaşıklar
        for (int v = 0; v < 6; v++) {
            int vx = minX+rng.nextInt(Math.max(1, maxX-minX));
            int vz = minZ+rng.nextInt(Math.max(1, maxZ-minZ));
            placeBlock(level, Blocks.VINE.defaultBlockState()
                    .setValue(VineBlock.SOUTH, true), vx, minY+2, vz, box);
        }

        // Yosun halı parçaları
        for (int i = 0; i < 4; i++) {
            int rx = minX+1+rng.nextInt(Math.max(1, maxX-minX-1));
            int rz = minZ+1+rng.nextInt(Math.max(1, maxZ-minZ-1));
            placeBlock(level, Blocks.MOSS_CARPET.defaultBlockState(), rx, minY+1, rz, box);
        }
    }

    private void spawnBampython(ServerLevelAccessor level, RandomSource rng, BoundingBox box) {
        BlockPos sp = new BlockPos(
                (boundingBox.minX() + boundingBox.maxX()) / 2,
                boundingBox.minY() + 1,
                (boundingBox.minZ() + boundingBox.maxZ()) / 2);
        if (!box.isInside(sp)) return;

        var bampython = ModEntities.BAMPYTHON.get().create(level.getLevel());
        if (bampython != null) {
            bampython.moveTo(sp, rng.nextFloat() * 360f, 0f);
            bampython.finalizeSpawn(level, level.getCurrentDifficultyAt(sp),
                    MobSpawnType.STRUCTURE, null);
            level.addFreshEntityWithPassengers(bampython);
        }
    }

    private BlockState wallBlock(RandomSource r) {
        return switch (r.nextInt(4)) {
            case 0  -> Blocks.BAMBOO_PLANKS.defaultBlockState();
            case 1  -> Blocks.MOSSY_COBBLESTONE.defaultBlockState();
            case 2  -> Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
            default -> Blocks.COBBLESTONE.defaultBlockState();
        };
    }

    private BlockState floorBlock(RandomSource r) {
        return switch (r.nextInt(3)) {
            case 0  -> Blocks.BAMBOO_PLANKS.defaultBlockState();
            case 1  -> Blocks.DIRT.defaultBlockState();
            default -> Blocks.COARSE_DIRT.defaultBlockState();
        };
    }
}
