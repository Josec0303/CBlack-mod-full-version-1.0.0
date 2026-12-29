package com.gravedad;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class Viajes {
    private static final Map<ServerPlayer, String> PENDIENTES = new HashMap<>();

    public static void pedir(ServerPlayer p, String destino) { PENDIENTES.put(p, destino); }

    // jugadores en caida libre sin dano
    private static final Map<ServerPlayer, Integer> CAYENDO = new HashMap<>();

    public static void tick(MinecraftServer server) {
        CAYENDO.entrySet().removeIf(e -> {
            ServerPlayer p = e.getKey();
            p.resetFallDistance();
            e.setValue(e.getValue() + 1);
            return p.isRemoved() || e.getValue() > 20 && (p.onGround() || p.isInWater() || p.getAbilities().flying);
        });
        PENDIENTES.forEach((p, destino) -> viajar(server, p, destino));
        PENDIENTES.clear();
    }

    private static void viajar(MinecraftServer server, ServerPlayer p, String destino) {
        if (destino.equals("gravedad:orbita")) destino = "orbita";
        if (destino.equals("gravedad:abismo")) destino = "abismo";
        if (destino.equals("minecraft:overworld")) destino = "tierra";
        if (destino.contains(":")) { otraDimension(server, p, destino); return; }
        ServerLevel w;
        Vec3 pos;
        if (destino.equals("tierra")) {
            w = server.overworld();
            BlockPos s = w.getSharedSpawnPos();
            w.getChunk(s);
            pos = Vec3.atBottomCenterOf(w.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, s));
        } else {
            w = server.getLevel(ResourceKey.create(Registries.DIMENSION, Gravedad.id(destino)));
            if (w == null) return;
            if (destino.equals("orbita")) {
                w.getChunk(0, 0);
                w.getChunk(3, 0);
                abrirGrieta(w, 48.5, 122, 0.5);
                pos = new Vec3(0.5, 101, 0.5);
            } else {
                w.getChunk(0, 0);
                abrirGrieta(w, 12.5, AbismoFeature.altura(12, 0) + 2, 0.5);
                pos = new Vec3(0.5, 180, 0.5); // caes desde el cielo
                CAYENDO.put(p, 0);
            }
        }
        p.setPortalCooldown(100);
        p.resetFallDistance();
        p.changeDimension(new DimensionTransition(w, pos, Vec3.ZERO, p.getYRot(), p.getXRot(), DimensionTransition.DO_NOTHING));
    }

    // Nether, End o dimensiones de otros mods
    private static void otraDimension(MinecraftServer server, ServerPlayer p, String id) {
        ServerLevel w = server.getLevel(ResourceKey.create(Registries.DIMENSION, net.minecraft.resources.ResourceLocation.parse(id)));
        if (w == null) return;
        BlockPos base = null;
        if (w.dimension() == Level.END) {
            base = new BlockPos(100, 49, 0);
        } else {
            double escala = w.dimension() == Level.NETHER ? 0.125 : 1;
            int x = (int) (p.getX() * escala), z = (int) (p.getZ() * escala);
            w.getChunk(x >> 4, z >> 4);
            for (int y = 35; y < 110 && base == null; y++) {
                BlockPos c = new BlockPos(x, y, z);
                if (w.getBlockState(c.below()).isSolid() && w.getBlockState(c).isAir() && w.getBlockState(c.above()).isAir()) base = c;
            }
            if (base == null) base = new BlockPos(x, 80, z);
        }
        w.getChunk(base);
        // plataforma segura de obsidiana
        for (int dx = -2; dx <= 2; dx++)
            for (int dz = -2; dz <= 2; dz++) {
                w.setBlockAndUpdate(base.offset(dx, -1, dz), Blocks.OBSIDIAN.defaultBlockState());
                for (int dy = 0; dy < 3; dy++) w.setBlockAndUpdate(base.offset(dx, dy, dz), Blocks.AIR.defaultBlockState());
            }
        p.setPortalCooldown(100);
        p.resetFallDistance();
        p.changeDimension(new DimensionTransition(w, Vec3.atBottomCenterOf(base), Vec3.ZERO, p.getYRot(), p.getXRot(), DimensionTransition.DO_NOTHING));
    }

    private static void abrirGrieta(ServerLevel w, double x, double y, double z) {
        if (!w.getEntitiesOfClass(Grieta.class, new AABB(x - 2, y - 2, z - 2, x + 2, y + 4, z + 2)).isEmpty()) return;
        Grieta g = new Grieta(Gravedad.GRIETA_TIPO, w);
        g.setPos(x, y, z);
        w.addFreshEntity(g);
    }
}
