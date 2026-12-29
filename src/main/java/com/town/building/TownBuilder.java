package com.town.building;

import com.town.TownMod;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.enums.BedPart;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class TownBuilder {
    public static final BlockPos APT_FLOOR = new BlockPos(0, 14, 0);
    public static final BlockPos ELEV_UP = new BlockPos(6, 14, 10);
    public static final BlockPos ELEV_DOWN = new BlockPos(6, 3, 14);
    private static final BlockPos MARKER = new BlockPos(0, 250, 0);

    public static void ensureBuilt(ServerWorld w) {
        if (w.getBlockState(MARKER).isOf(Blocks.DIAMOND_BLOCK)) return;
        build(w);
    }

    private static void set(ServerWorld w, int x, int y, int z, BlockState s) {
        w.setBlockState(new BlockPos(x, y, z), s, 2);
    }
    private static void set(ServerWorld w, int x, int y, int z, net.minecraft.block.Block b) {
        set(w, x, y, z, b.getDefaultState());
    }

    public static void build(ServerWorld w) {
        // ---------- КВАРТИРА И ДОМ ----------
        for (int x = -2; x <= 15; x++)
            for (int y = 4; y <= 22; y++)
                for (int z = -2; z <= 17; z++)
                    set(w, x, y, z, Blocks.AIR);

        // Внешний корпус 5-этажки y=4..19
        for (int y = 4; y <= 19; y++) {
            for (int x = -1; x <= 14; x++) {
                for (int z = -1; z <= 12; z++) {
                    boolean border = x == -1 || x == 14 || z == -1 || z == 12;
                    if (border) set(w, x, y, z, Blocks.LIGHT_GRAY_CONCRETE);
                }
            }
            if (y == 4 || y == 7 || y == 10 || y == 13) {
                for (int x = 0; x <= 13; x++)
                    for (int z = 0; z <= 11; z++)
                        set(w, x, y, z, Blocks.STONE);
            }
        }
        // Окна фасада
        for (int y = 5; y <= 18; y++) {
            if (y == 8 || y == 11 || y == 14) continue;
            for (int x = 2; x <= 11; x += 3) {
                set(w, x, y, -1, Blocks.GLASS);
                set(w, x, y, 12, Blocks.GLASS);
            }
        }
        // Крыша
        for (int x = -1; x <= 14; x++)
            for (int z = -1; z <= 12; z++)
                set(w, x, 20, z, Blocks.STONE_BRICKS);

        // Подъезд (снаружи юга: z=12..16, x=4..8)
        for (int x = 4; x <= 8; x++)
            for (int z = 12; z <= 16; z++)
                set(w, x, 3, z, Blocks.STONE_BRICKS);
        for (int y = 4; y <= 7; y++) {
            for (int x = 4; x <= 8; x++) {
                set(w, x, y, 16, (x == 6 && y <= 6) ? Blocks.AIR : Blocks.WHITE_CONCRETE);
                set(w, x, y, 12, (x == 6 && y <= 6) ? Blocks.AIR : Blocks.WHITE_CONCRETE);
            }
            for (int z = 12; z <= 16; z++) {
                set(w, 4, y, z, Blocks.WHITE_CONCRETE);
                set(w, 8, y, z, Blocks.WHITE_CONCRETE);
            }
        }
        for (int x = 4; x <= 8; x++)
            for (int z = 12; z <= 16; z++)
                set(w, x, 8, z, Blocks.STONE_BRICKS);
        // Лифт внизу (в полу подъезда)
        set(w, ELEV_DOWN.getX(), ELEV_DOWN.getY(), ELEV_DOWN.getZ(), Blocks.LODESTONE);

        // Пол квартиры y=14
        for (int x = 0; x <= 13; x++)
            for (int z = 0; z <= 11; z++)
                set(w, x, 14, z, Blocks.OAK_PLANKS);
        // Потолок y=18
        for (int x = 0; x <= 13; x++)
            for (int z = 0; z <= 11; z++)
                set(w, x, 18, z, Blocks.WHITE_CONCRETE);
        // Стены квартиры y=15..17
        for (int y = 15; y <= 17; y++) {
            for (int x = 0; x <= 13; x++) {
                set(w, x, y, 0, Blocks.WHITE_CONCRETE);
                set(w, x, y, 11, Blocks.WHITE_CONCRETE);
            }
            for (int z = 0; z <= 11; z++) {
                set(w, 0, y, z, Blocks.WHITE_CONCRETE);
                set(w, 13, y, z, Blocks.WHITE_CONCRETE);
            }
        }
        // Перегородки
        for (int y = 15; y <= 17; y++) {
            for (int x = 1; x <= 12; x++) {
                if (x == 3 || x == 10) continue;
                set(w, x, y, 6, Blocks.WHITE_CONCRETE);
            }
            for (int z = 1; z <= 5; z++) {
                if (z == 3) continue;
                set(w, 7, y, z, Blocks.WHITE_CONCRETE);
            }
            for (int z = 7; z <= 10; z++) {
                if (z == 8) continue;
                set(w, 7, y, z, Blocks.WHITE_CONCRETE);
            }
        }
        // Кровати, ПК, кухня, санузел, лифт наверху
        placeBed(w, new BlockPos(2, 15, 2), Direction.SOUTH);
        placeBed(w, new BlockPos(11, 15, 2), Direction.SOUTH);
        set(w, 4, 15, 1, TownMod.PC_BLOCK);
        set(w, 9, 15, 1, TownMod.PC_BLOCK);
        set(w, 1, 15, 9, TownMod.FRIDGE_BLOCK);
        set(w, 2, 15, 9, TownMod.STOVE_BLOCK);
        set(w, 4, 15, 9, Blocks.OAK_SLAB);
        set(w, 12, 15, 9, Blocks.QUARTZ_BLOCK);
        set(w, 11, 15, 10, Blocks.LIGHT_BLUE_CONCRETE);
        set(w, 12, 15, 8, Blocks.IRON_BLOCK);
        set(w, ELEV_UP.getX(), ELEV_UP.getY(), ELEV_UP.getZ(), Blocks.LODESTONE);
        // Свет в квартире
        for (int x = 3; x <= 11; x += 4)
            for (int z = 3; z <= 9; z += 3)
                set(w, x, 17, z, Blocks.SEA_LANTERN);

        // ---------- ПАРКОВКА И ПАССАТ ----------
        for (int x = -20; x <= -5; x++)
            for (int z = 2; z <= 20; z++)
                set(w, x, 3, z, Blocks.GRAY_CONCRETE);
        // Разметка
        for (int z = 4; z <= 18; z += 4)
            for (int x = -19; x <= -6; x++)
                set(w, x, 3, z, Blocks.WHITE_CONCRETE);
        // Пассат Б6
        set(w, -10, 4, 8, TownMod.PASSAT_BLOCK);
        // Фонари парковки
        for (int z = 4; z <= 16; z += 6) {
            set(w, -21, 4, z, Blocks.OAK_FENCE);
            set(w, -21, 5, z, Blocks.OAK_FENCE);
            set(w, -21, 6, z, Blocks.SEA_LANTERN);
        }

        // ---------- ПЯТЁРОЧКА ----------
        for (int x = -38; x <= -24; x++)
            for (int z = 4; z <= 18; z++)
                set(w, x, 3, z, Blocks.LIGHT_GRAY_CONCRETE);
        for (int y = 4; y <= 9; y++) {
            for (int x = -38; x <= -24; x++) {
                for (int z = 4; z <= 18; z++) {
                    boolean border = x == -38 || x == -24 || z == 4 || z == 18;
                    if (border) {
                        if (y <= 6 && z == 18 && x >= -32 && x <= -30) set(w, x, y, z, Blocks.AIR);
                        else set(w, x, y, z, Blocks.WHITE_CONCRETE);
                    }
                }
            }
        }
        for (int x = -38; x <= -24; x++)
            for (int z = 4; z <= 18; z++)
                set(w, x, 10, z, Blocks.GREEN_CONCRETE);
        // Вывеска-полоса
        for (int x = -36; x <= -26; x++) {
            set(w, x, 8, 18, Blocks.RED_CONCRETE);
            set(w, x, 9, 18, Blocks.GREEN_CONCRETE);
        }
        set(w, -31, 4, 18, Blocks.LODESTONE); // условный банкомат/вход

        // ---------- СОСЕДНИЕ ДОМА ----------
        buildPanelHouse(w, -65, 30, 14, 10, 18);
        buildPanelHouse(w, 25, 30, 14, 10, 18);
        buildPanelHouse(w, -65, 60, 14, 10, 18);

        // ---------- ДОРОГА ДО СКЛАДА (1250 блоков) ----------
        for (int z = 20; z <= 1270; z++) {
            for (int x = -5; x <= 5; x++) {
                if (x >= -4 && x <= 4) {
                    set(w, x, 3, z, Blocks.GRAY_CONCRETE);
                    if (x == 0 && (z % 10) < 4) set(w, x, 3, z, Blocks.WHITE_CONCRETE);
                } else {
                    set(w, x, 3, z, Blocks.LIGHT_GRAY_CONCRETE);
                }
            }
            if (z % 40 == 0) {
                for (int side : new int[]{-6, 6}) {
                    set(w, side, 4, z, Blocks.OAK_FENCE);
                    set(w, side, 5, z, Blocks.OAK_FENCE);
                    set(w, side, 6, z, Blocks.SEA_LANTERN);
                }
            }
        }

        // ---------- ТЕРРИТОРИЯ СКЛАДА ----------
        // забор
        for (int x = -25; x <= 25; x++) {
            for (int y = 4; y <= 5; y++) {
                set(w, x, y, 1280, (x >= -3 && x <= 3) ? Blocks.AIR : Blocks.IRON_BARS);
                set(w, x, y, 1370, Blocks.IRON_BARS);
            }
        }
        for (int z = 1280; z <= 1370; z++) {
            for (int y = 4; y <= 5; y++) {
                set(w, -25, y, z, Blocks.IRON_BARS);
                set(w, 25, y, z, Blocks.IRON_BARS);
            }
        }
        // КПП
        for (int x = -4; x <= 4; x++)
            for (int z = 1280; z <= 1286; z++)
                set(w, x, 3, z, Blocks.STONE_BRICKS);
        for (int y = 4; y <= 8; y++) {
            for (int x = -4; x <= 4; x++) {
                if (y <= 6 && x >= -1 && x <= 1 && z == 1286) continue;
                set(w, x, y, 1280, (x == -4 || x == 4 || y == 8) ? Blocks.WHITE_CONCRETE : Blocks.AIR);
            }
        }
        // Два склада
        buildWarehouse(w, -22, 1295, -4, 1335);
        buildWarehouse(w, 4, 1295, 22, 1335);
        // Коридор между складами
        for (int x = -3; x <= 3; x++)
            for (int z = 1290; z <= 1340; z++)
                set(w, x, 3, z, Blocks.GRAY_CONCRETE);

        // Маркер
        set(w, MARKER.getX(), MARKER.getY(), MARKER.getZ(), Blocks.DIAMOND_BLOCK);
    }

    private static void buildPanelHouse(ServerWorld w, int x0, int z0, int wd, int dp, int h) {
        for (int y = 4; y <= 4 + h; y++) {
            for (int x = x0; x < x0 + wd; x++) {
                for (int z = z0; z < z0 + dp; z++) {
                    boolean border = x == x0 || x == x0 + wd - 1 || z == z0 || z == z0 + dp - 1;
                    if (border) {
                        boolean window = y % 3 == 1 && ((x - x0) % 3 == 1 || (z - z0) % 3 == 1) && y > 5;
                        set(w, x, y, z, window ? Blocks.GLASS : Blocks.LIGHT_GRAY_CONCRETE);
                    }
                }
            }
        }
        for (int x = x0; x < x0 + wd; x++)
            for (int z = z0; z < z0 + dp; z++)
                set(w, x, 5 + h, z, Blocks.STONE_BRICKS);
    }

    private static void buildWarehouse(ServerWorld w, int x0, int z0, int x1, int z1) {
        for (int y = 4; y <= 12; y++) {
            for (int x = x0; x <= x1; x++) {
                for (int z = z0; z <= z1; z++) {
                    boolean border = x == x0 || x == x1 || z == z0 || z == z1;
                    if (border) {
                        boolean gate = y <= 7 && z == z0 && Math.abs(x - (x0 + x1) / 2) <= 2;
                        set(w, x, y, z, gate ? Blocks.AIR : Blocks.LIGHT_GRAY_CONCRETE);
                    }
                }
            }
        }
        for (int x = x0; x <= x1; x++)
            for (int z = z0; z <= z1; z++)
                set(w, x, 13, z, Blocks.STONE_BRICKS);
    }

    private static void placeBed(ServerWorld w, BlockPos headPos, Direction facing) {
        BlockPos footPos = headPos.offset(facing.getOpposite());
        set(w, headPos.getX(), headPos.getY(), headPos.getZ(), Blocks.AIR);
        set(w, footPos.getX(), footPos.getY(), footPos.getZ(), Blocks.AIR);
        set(w, headPos.getX(), headPos.getY(), headPos.getZ(), Blocks.WHITE_BED.getDefaultState()
                .with(HorizontalFacingBlock.FACING, facing)
                .with(BedBlock.PART, BedPart.HEAD));
        set(w, footPos.getX(), footPos.getY(), footPos.getZ(), Blocks.WHITE_BED.getDefaultState()
                .with(HorizontalFacingBlock.FACING, facing)
                .with(BedBlock.PART, BedPart.FOOT));
    }

    public static void teleportToApartment(ServerPlayerEntity p, ServerWorld w) {
        p.teleport(w, 6.5, 15.0, 8.5, 180f, 0f);
    }
}