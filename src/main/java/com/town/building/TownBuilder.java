package com.town.building;

import com.town.TownMod;
import com.town.entity.KaraEntity;
import com.town.entity.RokhlaEntity;
import com.town.entity.TownNpcEntity;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.enums.BedPart;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class TownBuilder {
    public static final BlockPos APT_FLOOR = new BlockPos(0, 14, 0);
    public static final BlockPos ELEV_UP = new BlockPos(6, 14, 10);
    public static final BlockPos ELEV_DOWN = new BlockPos(6, 3, 14);
    private static final BlockPos MARKER = new BlockPos(0, 250, 2);

    public static void ensureBuilt(ServerWorld w) {
        if (w.getBlockState(MARKER).isOf(Blocks.EMERALD_BLOCK)) return;
        build(w);
    }

    private static void set(ServerWorld w, int x, int y, int z, BlockState s) {
        w.setBlockState(new BlockPos(x, y, z), s, 2);
    }
    private static void set(ServerWorld w, int x, int y, int z, Block b) {
        set(w, x, y, z, b.getDefaultState());
    }

    public static void build(ServerWorld w) {
        // --- Квартира и дом (оставляем как было) ---
        for (int x = -2; x <= 15; x++)
            for (int y = 4; y <= 22; y++)
                for (int z = -2; z <= 17; z++)
                    set(w, x, y, z, Blocks.AIR);

        for (int y = 4; y <= 19; y++) {
            for (int x = -1; x <= 14; x++) {
                for (int z = -1; z <= 12; z++) {
                    if (x == -1 || x == 14 || z == -1 || z == 12)
                        set(w, x, y, z, Blocks.LIGHT_GRAY_CONCRETE);
                }
            }
            if (y == 4 || y == 7 || y == 10 || y == 13)
                for (int x = 0; x <= 13; x++)
                    for (int z = 0; z <= 11; z++)
                        set(w, x, y, z, Blocks.STONE);
        }
        for (int x = -1; x <= 14; x++)
            for (int z = -1; z <= 12; z++)
                set(w, x, 20, z, Blocks.STONE_BRICKS);

        // Подъезд + лифт внизу
        for (int x = 4; x <= 8; x++)
            for (int z = 12; z <= 16; z++)
                set(w, x, 3, z, Blocks.STONE_BRICKS);
        set(w, ELEV_DOWN.getX(), ELEV_DOWN.getY(), ELEV_DOWN.getZ(), Blocks.LODESTONE);

        // Квартира (пол, потолок, стены)
        for (int x = 0; x <= 13; x++)
            for (int z = 0; z <= 11; z++) {
                set(w, x, 14, z, Blocks.OAK_PLANKS);
                set(w, x, 18, z, Blocks.WHITE_CONCRETE);
            }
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
        placeBed(w, new BlockPos(2, 15, 2), Direction.SOUTH);
        placeBed(w, new BlockPos(11, 15, 2), Direction.SOUTH);
        set(w, 4, 15, 1, TownMod.PC_BLOCK);
        set(w, 9, 15, 1, TownMod.PC_BLOCK);
        set(w, 1, 15, 9, TownMod.FRIDGE_BLOCK);
        set(w, 2, 15, 9, TownMod.STOVE_BLOCK);
        set(w, ELEV_UP.getX(), ELEV_UP.getY(), ELEV_UP.getZ(), Blocks.LODESTONE);
        for (int x = 3; x <= 11; x += 4)
            for (int z = 3; z <= 9; z += 3)
                set(w, x, 17, z, Blocks.SEA_LANTERN);

        // Парковка и Пассат
        for (int x = -20; x <= -5; x++)
            for (int z = 2; z <= 20; z++)
                set(w, x, 3, z, Blocks.GRAY_CONCRETE);
        set(w, -10, 4, 8, TownMod.PASSAT_BLOCK);

        // Пятёрочка (коробка)
        for (int x = -38; x <= -24; x++)
            for (int z = 4; z <= 18; z++)
                set(w, x, 3, z, Blocks.LIGHT_GRAY_CONCRETE);
        for (int y = 4; y <= 9; y++)
            for (int x = -38; x <= -24; x++)
                for (int z = 4; z <= 18; z++)
                    if (x == -38 || x == -24 || z == 4 || z == 18)
                        set(w, x, y, z, Blocks.WHITE_CONCRETE);
        for (int x = -38; x <= -24; x++)
            for (int z = 4; z <= 18; z++)
                set(w, x, 10, z, Blocks.GREEN_CONCRETE);

        // Соседние дома
        buildPanelHouse(w, -65, 30, 14, 10, 18);
        buildPanelHouse(w, 25, 30, 14, 10, 18);
        buildPanelHouse(w, -65, 60, 14, 10, 18);

        // Дорога 1250 блоков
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

        // --- ТЕРРИТОРИЯ СКЛАДА (БОЛЬШАЯ, СВЕТЛАЯ) ---
        // Пол территории
        for (int x = -45; x <= 45; x++)
            for (int z = 1280; z <= 1410; z++)
                set(w, x, 3, z, Blocks.STONE);

        // Забор
        for (int x = -45; x <= 45; x++) {
            for (int y = 4; y <= 6; y++) {
                set(w, x, y, 1280, (x >= -2 && x <= 2) ? Blocks.AIR : Blocks.IRON_BARS);
                set(w, x, y, 1410, Blocks.IRON_BARS);
            }
        }
        for (int z = 1280; z <= 1410; z++) {
            for (int y = 4; y <= 6; y++) {
                set(w, -45, y, z, Blocks.IRON_BARS);
                set(w, 45, y, z, Blocks.IRON_BARS);
            }
        }

        // КПП
        for (int x = -3; x <= 3; x++)
            for (int z = 1280; z <= 1285; z++)
                set(w, x, 3, z, Blocks.STONE_BRICKS);
        for (int y = 4; y <= 8; y++) {
            for (int x = -3; x <= 3; x++) {
                if (y <= 6 && x == 0) continue;
                set(w, x, y, 1281, (x == -3 || x == 3 || y == 8) ? Blocks.WHITE_CONCRETE : Blocks.AIR);
            }
        }
        set(w, 0, 4, 1280, Blocks.LODESTONE); // маркер прохода КПП
        set(w, 0, 5, 1280, Blocks.LODESTONE);

        // Два больших склада (размер ~50x70 и высота 16)
        buildBigWarehouse(w, -44, 1295, -5, 1395, true);
        buildBigWarehouse(w, 5, 1295, 44, 1395, false);

        // Коридор между складами
        for (int x = -4; x <= 4; x++)
            for (int z = 1290; z <= 1400; z++) {
                set(w, x, 3, z, Blocks.GRAY_CONCRETE);
                if (z % 12 == 0) set(w, x, 18, z, Blocks.SEA_LANTERN);
            }

        // Будка Михалыча внутри левого склада
        for (int y = 4; y <= 9; y++) {
            for (int x = -40; x <= -32; x++) {
                for (int z = 1300; z <= 1308; z++) {
                    boolean border = x == -40 || x == -32 || z == 1300 || z == 1308;
                    if (border) {
                        if (y <= 6 && z == 1308 && x >= -37 && x <= -35) set(w, x, y, z, Blocks.AIR);
                        else set(w, x, y, z, Blocks.OAK_PLANKS);
                    }
                }
            }
        }
        set(w, -36, 9, 1304, Blocks.SEA_LANTERN);

        // --- СПАВН NPC, КАР, РОХЛ и ПАЛЛЕТ ---
        spawnNpc(w, -4, 4, 1283, "Серега");
        spawnNpc(w, -37, 4, 1305, "Михалыч");

        // Дима за рулём своей кары
        KaraEntity dimaKara = spawnKara(w, 10, 4, 1320, "Кара Димы");
        spawnNpcInside(dimaKara, w, "Дима");

        // Инвалидка (короткие вилы, тяжелое не берет — обозначим именем) и свободная кара
        spawnKara(w, 0, 4, 1335, "Инвалидка");
        spawnKara(w, 15, 4, 1345, "Кара №3");

        // Рохлы и паллеты на складе
        spawnRokhla(w, -10, 4, 1310);
        spawnRokhla(w, 10, 4, 1310);
        for (int i = 0; i < 15; i++) {
            set(w, -20 + i * 2, 4, 1320 + (i % 3) * 4, TownMod.PALLET_BLOCK);
        }

        // Сборщики
        spawnNpc(w, -15, 4, 1330, "Мухамед");
        spawnNpc(w, -25, 4, 1340, "Арминак");
        spawnNpc(w, -20, 4, 1360, "Вова");
        spawnNpc(w, 20, 4, 1330, "Миша");
        spawnNpc(w, 25, 4, 1340, "Вероника");
        spawnNpc(w, 30, 4, 1360, "Надя");
        spawnNpc(w, 5, 4, 1380, "Валера");

        set(w, MARKER.getX(), MARKER.getY(), MARKER.getZ(), Blocks.EMERALD_BLOCK);
    }

    private static void buildBigWarehouse(ServerWorld w, int x0, int z0, int x1, int z1, boolean shelves) {
        for (int y = 4; y <= 20; y++) {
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
                set(w, x, 21, z, Blocks.STONE_BRICKS);

        // Освещение по потолку каждые 8 блоков
        for (int x = x0 + 4; x < x1; x += 8)
            for (int z = z0 + 4; z < z1; z += 8)
                set(w, x, 20, z, Blocks.SEA_LANTERN);

        if (shelves) {
            // Стеллажи с товаром и узкими проходами
            for (int z = z0 + 10; z <= z1 - 10; z += 10) {
                for (int x = x0 + 8; x <= x1 - 8; x++) {
                    if (x == x0 + 18 || x == x0 + 28) continue;
                    for (int y = 4; y <= 16; y += 4) {
                        set(w, x, y, z, Blocks.OAK_PLANKS);
                        if (x % 3 == 0) {
                            set(w, x, y + 1, z, Blocks.BARREL);
                            if (y + 2 <= 18) set(w, x, y + 2, z, Blocks.CHEST);
                        }
                    }
                }
            }
        }
    }

    private static void buildPanelHouse(ServerWorld w, int x0, int z0, int wd, int dp, int h) {
        for (int y = 4; y <= 4 + h; y++)
            for (int x = x0; x < x0 + wd; x++)
                for (int z = z0; z < z0 + dp; z++)
                    if (x == x0 || x == x0 + wd - 1 || z == z0 || z == z0 + dp - 1)
                        set(w, x, y, z, Blocks.LIGHT_GRAY_CONCRETE);
    }

    private static void placeBed(ServerWorld w, BlockPos headPos, Direction facing) {
        BlockPos footPos = headPos.offset(facing.getOpposite());
        set(w, headPos.getX(), headPos.getY(), headPos.getZ(), Blocks.AIR);
        set(w, footPos.getX(), footPos.getY(), footPos.getZ(), Blocks.AIR);
        set(w, headPos.getX(), headPos.getY(), headPos.getZ(), Blocks.WHITE_BED.getDefaultState()
                .with(HorizontalFacingBlock.FACING, facing).with(BedBlock.PART, BedPart.HEAD));
        set(w, footPos.getX(), footPos.getY(), footPos.getZ(), Blocks.WHITE_BED.getDefaultState()
                .with(HorizontalFacingBlock.FACING, facing).with(BedBlock.PART, BedPart.FOOT));
    }

    private static void spawnNpc(ServerWorld w, double x, double y, double z, String name) {
        TownNpcEntity npc = TownMod.NPC_ENTITY.create(w);
        if (npc != null) {
            npc.refreshPositionAndAngles(x, y, z, 180f, 0f);
            npc.setCustomName(Text.literal(name));
            npc.setCustomNameVisible(true);
            npc.setInvulnerable(true);
            npc.setPersistent();
            w.spawnEntity(npc);
        }
    }

    private static void spawnNpcInside(KaraEntity kara, ServerWorld w, String name) {
        TownNpcEntity npc = TownMod.NPC_ENTITY.create(w);
        if (npc != null) {
            npc.setCustomName(Text.literal(name));
            npc.setCustomNameVisible(true);
            npc.setInvulnerable(true);
            npc.startRiding(kara, true);
        }
    }

    private static KaraEntity spawnKara(ServerWorld w, double x, double y, double z, String name) {
        KaraEntity kara = TownMod.KARA_ENTITY.create(w);
        if (kara != null) {
            kara.refreshPositionAndAngles(x, y, z, 180f, 0f);
            kara.setCustomName(Text.literal(name));
            kara.setCustomNameVisible(true);
            kara.setPersistent();
            w.spawnEntity(kara);
        }
        return kara;
    }

    private static void spawnRokhla(ServerWorld w, double x, double y, double z) {
        RokhlaEntity r = TownMod.ROKHLA_ENTITY.create(w);
        if (r != null) {
            r.refreshPositionAndAngles(x, y, z, 0f, 0f);
            r.setPersistent();
            w.spawnEntity(r);
        }
    }

    public static void teleportToApartment(ServerPlayerEntity p, ServerWorld w) {
        p.teleport(w, 6.5, 15.0, 8.5, 180f, 0f);
    }
}