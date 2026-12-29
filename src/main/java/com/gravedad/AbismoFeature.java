package com.gravedad;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

public class AbismoFeature extends Feature<NoneFeatureConfiguration> {
    private static final SimplexNoise RUIDO = new SimplexNoise(RandomSource.create(909L));

    public AbismoFeature() { super(NoneFeatureConfiguration.CODEC); }

    static int altura(int x, int z) {
        double cresta = 1 - Math.abs(RUIDO.getValue(x / 80.0, z / 80.0));
        return 40 + (int) (cresta * cresta * cresta * 45 + RUIDO.getValue(x / 40.0, z / 40.0) * 12
                + RUIDO.getValue(x / 12.0, z / 12.0) * 3);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        int x0 = ctx.origin().getX() & ~15, z0 = ctx.origin().getZ() & ~15;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = x0; x < x0 + 16; x++)
            for (int z = z0; z < z0 + 16; z++) {
                int techo = altura(x, z);
                for (int y = 0; y <= techo; y++)
                    ctx.level().setBlock(pos.set(x, y, z),
                            (y == 0 ? Blocks.BEDROCK : Gravedad.PIEDRA).defaultBlockState(), 2);
            }
        return true;
    }
}
