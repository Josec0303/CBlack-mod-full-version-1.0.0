package com.gravedad;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

public class LunaFeature extends Feature<NoneFeatureConfiguration> {
    private static final int RADIO = 128;
    private static final SimplexNoise RUIDO = new SimplexNoise(RandomSource.create(2027L));
    private static final int[][] CRATERES = {{-45, 30, 18, 7}, {55, -60, 22, 9}, {20, 70, 14, 6}, {-70, -50, 22, 9}, {-20, -85, 16, 6}};
    private static final int[][] MONOLITOS = {{-30, -25}, {25, 55}, {-85, 10}, {70, 65}, {10, -70}};
    private static final int[][] PUESTOS = {{-55, 60}, {65, -35}, {-40, -80}};

    public LunaFeature() { super(NoneFeatureConfiguration.CODEC); }

    static double plano(int x, int z, int cx, int cz, int r) {
        return Math.max(0, Math.min(1, (Math.hypot(x - cx, z - cz) - r) / 20));
    }

    static int altura(int x, int z) {
        double montana = Math.max(0, RUIDO.getValue(x / 70.0, z / 70.0) + 0.15) * 34
                + (1 - Math.abs(RUIDO.getValue(x / 35.0, z / 35.0))) * 9
                + RUIDO.getValue(x / 14.0, z / 14.0) * 3;
        montana *= plano(x, z, 0, 0, 10) * plano(x, z, 48, 0, 22);
        double borde = Math.max(0, Math.min(1, (RADIO - Math.hypot(x, z)) / 25));
        int y = 100 + (int) (montana * borde);
        for (int[] c : CRATERES) {
            double q = Math.hypot(x - c[0], z - c[1]) / c[2];
            if (q < 1) y -= (int) Math.ceil(c[3] * (1 - q * q));
        }
        return y;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        int x0 = ctx.origin().getX() & ~15, z0 = ctx.origin().getZ() & ~15;
        WorldGenLevel w = ctx.level();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = x0; x < x0 + 16; x++)
            for (int z = z0; z < z0 + 16; z++) {
                double d = x * x + z * z;
                if (d > RADIO * RADIO) continue;
                int fondo = 96 - (int) (70 * Math.sqrt(1 - d / (RADIO * RADIO)));
                int techo = altura(x, z);
                for (int y = fondo; y <= techo; y++)
                    w.setBlock(pos.set(x, y, z), Gravedad.ROCA_LUNAR.defaultBlockState(), 2);
            }
        cupula(w, x0, z0);
        for (int[] m : MONOLITOS) monolito(w, x0, z0, m[0], m[1]);
        for (int[] p : PUESTOS) puesto(w, x0, z0, p[0], p[1]);
        return true;
    }

    // solo escribe dentro del chunk que se esta generando
    private static void poner(WorldGenLevel w, int x0, int z0, int x, int y, int z, Block b) {
        if (x >= x0 && x < x0 + 16 && z >= z0 && z < z0 + 16)
            w.setBlock(new BlockPos(x, y, z), b.defaultBlockState(), 2);
    }

    // cupula de cristal en ruinas con escalera hacia la grieta
    private static void cupula(WorldGenLevel w, int x0, int z0) {
        int cx = 48, r = 18;
        for (int dx = -r; dx <= r; dx++)
            for (int dz = -r; dz <= r; dz++) {
                double h = Math.hypot(dx, dz);
                if (h <= r) poner(w, x0, z0, cx + dx, 100, dz, (dx * 7 + dz * 13 & 7) == 0 ? Blocks.CRACKED_DEEPSLATE_BRICKS : Blocks.DEEPSLATE_BRICKS);
                for (int dy = 1; dy <= r; dy++) {
                    double e = Math.sqrt(h * h + dy * dy);
                    if (e > r + 0.5 || e <= r - 0.5) continue;
                    boolean puerta = dx < -r + 4 && Math.abs(dz) < 3 && dy < 5;
                    boolean roto = dy > 13 || RUIDO.getValue(dx / 5.0 + dy / 7.0, dz / 5.0 - dy / 7.0) > 0.35;
                    boolean costilla = dx == 0 || dz == 0 || Math.abs(dx) == Math.abs(dz);
                    if (puerta || (roto && !(costilla && dy < 12))) continue;
                    poner(w, x0, z0, cx + dx, 100 + dy, dz, costilla ? Blocks.POLISHED_DEEPSLATE
                            : (dy % 4 == 0 ? Blocks.PURPLE_STAINED_GLASS : Blocks.GLASS));
                }
            }
        for (int i = 1; i <= 23; i++) {
            double ang = Math.PI + i * 0.27, radio = 9 - Math.max(0, i - 17);
            int x = cx + (int) Math.round(Math.cos(ang) * radio), z = (int) Math.round(Math.sin(ang) * radio);
            for (int a = -1; a <= 1; a++)
                for (int b = -1; b <= 1; b++)
                    poner(w, x0, z0, x + a, 100 + i, z + b, a == 0 && b == 0 ? Blocks.SEA_LANTERN : Blocks.DEEPSLATE_TILES);
        }
    }

    private static void monolito(WorldGenLevel w, int x0, int z0, int cx, int cz) {
        int base = altura(cx, cz);
        for (int y = -3; y < 12; y++)
            for (int a = 0; a < 2; a++)
                poner(w, x0, z0, cx + a, base + y, cz, y % 4 == 3 ? Blocks.CRYING_OBSIDIAN : Blocks.OBSIDIAN);
    }

    private static void puesto(WorldGenLevel w, int x0, int z0, int cx, int cz) {
        int base = altura(cx, cz);
        for (int dx = -5; dx <= 5; dx++)
            for (int dz = -5; dz <= 5; dz++) {
                for (int y = -6; y <= 0; y++) poner(w, x0, z0, cx + dx, base + y, cz + dz, Blocks.SMOOTH_STONE);
                for (int y = 1; y <= 6; y++) poner(w, x0, z0, cx + dx, base + y, cz + dz, Blocks.AIR);
                if (Math.max(Math.abs(dx), Math.abs(dz)) != 5) continue;
                int muro = 1 + Math.floorMod(dx * 5 + dz * 3, 4);
                if (dz == 0 && dx == -5) continue;
                for (int y = 1; y <= muro; y++) poner(w, x0, z0, cx + dx, base + y, cz + dz, Blocks.IRON_BLOCK);
            }
        poner(w, x0, z0, cx, base + 1, cz, Blocks.SEA_LANTERN);
    }
}
