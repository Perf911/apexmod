package com.town.building;

import com.town.TownMod;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.enums.BedPart;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class TownBuilder {
    public static final BlockPos APT_FLOOR = new BlockPos(0, 14, 0);
    public static final BlockPos ELEV_UP = new BlockPos(6, 15, 10);
    public static final BlockPos ELEV_DOWN = new BlockPos(6, 5, 14);
    private static final BlockPos MARKER = new BlockPos(6, 18, 5);

    public static void ensureBuilt(ServerWorld w) {
        if (w.getBlockState(MARKER).isOf(Blocks.GOLD_BLOCK)) return;
        build(w);
    }

    public static void build(ServerWorld w) {
        for (int x = -2; x <= 15; x++) {
            for (int y = 4; y <= 20; y++) {
                for (int z = -2; z <= 16; z++) {
                    w.setBlockState(new BlockPos(x, y, z), Blocks.AIR.getDefaultState(), 3);
                }
            }
        }

        for (int y = 4; y <= 18; y++) {
            for (int x = -1; x <= 14; x++) {
                for (int z = -1; z <= 12; z++) {
                    boolean border = x == -1 || x == 14 || z == -1 || z == 12;
                    if (border) {
                        w.setBlockState(new BlockPos(x, y, z), Blocks.LIGHT_GRAY_CONCRETE.getDefaultState(), 3);
                    }
                }
            }
            if (y == 4 || y == 7 || y == 10 || y == 13) {
                for (int x = 0; x <= 13; x++) {
                    for (int z = 0; z <= 11; z++) {
                        w.setBlockState(new BlockPos(x, y, z), Blocks.STONE.getDefaultState(), 3);
                    }
                }
            }
        }
        for (int y = 5; y <= 17; y++) {
            if (y == 8 || y == 11 || y == 14) continue;
            for (int x = 2; x <= 11; x += 3) {
                w.setBlockState(new BlockPos(x, y, -1), Blocks.GLASS.getDefaultState(), 3);
                w.setBlockState(new BlockPos(x, y, 12), Blocks.GLASS.getDefaultState(), 3);
            }
        }
        w.setBlockState(new BlockPos(6, 5, 12), Blocks.AIR.getDefaultState(), 3);
        w.setBlockState(new BlockPos(6, 6, 12), Blocks.AIR.getDefaultState(), 3);

        for (int x = 0; x <= 13; x++) {
            for (int z = 0; z <= 11; z++) {
                w.setBlockState(new BlockPos(x, 14, z), Blocks.OAK_PLANKS.getDefaultState(), 3);
            }
        }
        for (int x = 0; x <= 13; x++) {
            for (int z = 0; z <= 11; z++) {
                w.setBlockState(new BlockPos(x, 18, z), Blocks.WHITE_CONCRETE.getDefaultState(), 3);
            }
        }
        for (int y = 15; y <= 17; y++) {
            for (int x = 0; x <= 13; x++) {
                w.setBlockState(new BlockPos(x, y, 0), Blocks.WHITE_CONCRETE.getDefaultState(), 3);
                w.setBlockState(new BlockPos(x, y, 11), Blocks.WHITE_CONCRETE.getDefaultState(), 3);
            }
            for (int z = 0; z <= 11; z++) {
                w.setBlockState(new BlockPos(0, y, z), Blocks.WHITE_CONCRETE.getDefaultState(), 3);
                w.setBlockState(new BlockPos(13, y, z), Blocks.WHITE_CONCRETE.getDefaultState(), 3);
            }
        }
        for (int y = 15; y <= 17; y++) {
            for (int x = 1; x <= 12; x++) {
                if (x == 3 || x == 10) continue;
                w.setBlockState(new BlockPos(x, y, 6), Blocks.WHITE_CONCRETE.getDefaultState(), 3);
            }
        }
        for (int y = 15; y <= 17; y++) {
            for (int z = 1; z <= 5; z++) {
                if (z == 3) continue;
                w.setBlockState(new BlockPos(7, y, z), Blocks.WHITE_CONCRETE.getDefaultState(), 3);
            }
            for (int z = 7; z <= 10; z++) {
                if (z == 8) continue;
                w.setBlockState(new BlockPos(7, y, z), Blocks.WHITE_CONCRETE.getDefaultState(), 3);
            }
        }

        placeBed(w, new BlockPos(2, 15, 2), Direction.SOUTH);
        placeBed(w, new BlockPos(11, 15, 2), Direction.SOUTH);

        w.setBlockState(new BlockPos(4, 15, 1), TownMod.PC_BLOCK.getDefaultState(), 3);
        w.setBlockState(new BlockPos(9, 15, 1), TownMod.PC_BLOCK.getDefaultState(), 3);

        w.setBlockState(new BlockPos(1, 15, 9), TownMod.FRIDGE_BLOCK.getDefaultState(), 3);
        w.setBlockState(new BlockPos(2, 15, 9), TownMod.STOVE_BLOCK.getDefaultState(), 3);
        w.setBlockState(new BlockPos(4, 15, 9), Blocks.OAK_SLAB.getDefaultState(), 3);

        w.setBlockState(new BlockPos(12, 15, 9), Blocks.QUARTZ_BLOCK.getDefaultState(), 3);
        w.setBlockState(new BlockPos(11, 15, 10), Blocks.LIGHT_BLUE_CONCRETE.getDefaultState(), 3);
        w.setBlockState(new BlockPos(12, 15, 8), Blocks.IRON_BLOCK.getDefaultState(), 3);

        w.setBlockState(ELEV_UP, Blocks.LODESTONE.getDefaultState(), 3);
        w.setBlockState(ELEV_DOWN, Blocks.LODESTONE.getDefaultState(), 3);

        for (int x = 3; x <= 11; x += 4) {
            for (int z = 3; z <= 9; z += 3) {
                w.setBlockState(new BlockPos(x, 17, z), Blocks.SEA_LANTERN.getDefaultState(), 3);
            }
        }
        for (int x = 4; x <= 8; x++) {
            for (int z = 13; z <= 16; z++) {
                w.setBlockState(new BlockPos(x, 4, z), Blocks.STONE_BRICKS.getDefaultState(), 3);
            }
        }
        w.setBlockState(ELEV_DOWN, Blocks.LODESTONE.getDefaultState(), 3);
        w.setBlockState(MARKER, Blocks.GOLD_BLOCK.getDefaultState(), 3);
    }

    private static void placeBed(ServerWorld w, BlockPos headPos, Direction facing) {
        BlockPos footPos = headPos.offset(facing.getOpposite());
        w.setBlockState(headPos, Blocks.AIR.getDefaultState(), 3);
        w.setBlockState(footPos, Blocks.AIR.getDefaultState(), 3);
        w.setBlockState(headPos, Blocks.WHITE_BED.getDefaultState()
                .with(HorizontalFacingBlock.FACING, facing)
                .with(BedBlock.PART, BedPart.HEAD), 3);
        w.setBlockState(footPos, Blocks.WHITE_BED.getDefaultState()
                .with(HorizontalFacingBlock.FACING, facing)
                .with(BedBlock.PART, BedPart.FOOT), 3);
    }

    public static void teleportToApartment(ServerPlayerEntity p, ServerWorld w) {
        p.teleport(w, 6.5, 15.0, 8.5, 180f, 0f);
    }
}