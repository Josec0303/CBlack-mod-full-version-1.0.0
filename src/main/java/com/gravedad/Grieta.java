package com.gravedad;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class Grieta extends Entity {
    public String destino = ""; // vacio = grieta natural
    private int vida;

    public Grieta(EntityType<? extends Grieta> t, Level l) {
        super(t, l);
        noPhysics = true;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel w)) return;
        // evita grietas duplicadas
        if (!destino.isEmpty() && ++vida > 600) { // las creadas duran 30 s
            discard();
            return;
        }
        if (destino.isEmpty() && !w.getEntitiesOfClass(Grieta.class, getBoundingBox(), o -> o.getId() < getId()).isEmpty()) {
            discard();
            return;
        }
        if (tickCount % 3 == 0)
            w.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 4.5, getZ(), 8, 2, 3, 2, 0.05);
        for (ServerPlayer p : w.getEntitiesOfClass(ServerPlayer.class, getBoundingBox().deflate(1.0))) {
            if (p.isOnPortalCooldown()) {
                p.setPortalCooldown(60);
                continue;
            }
            p.setPortalCooldown(100);
            Viajes.pedir(p, !destino.isEmpty() ? destino : w.dimension().location().getPath().equals("abismo") ? "orbita" : "abismo");
        }
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {}
    @Override protected void readAdditionalSaveData(CompoundTag t) { destino = t.getString("destino"); }
    @Override protected void addAdditionalSaveData(CompoundTag t) { t.putString("destino", destino); }
}
