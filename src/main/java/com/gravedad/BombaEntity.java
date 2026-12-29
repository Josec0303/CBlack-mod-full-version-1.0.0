package com.gravedad;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class BombaEntity extends ThrowableItemProjectile {
    public BombaEntity(EntityType<? extends BombaEntity> t, Level l) { super(t, l); }

    @Override
    protected Item getDefaultItem() { return Gravedad.BOMBA; }

    // al chocar se queda pegada hasta explotar
    @Override
    protected void onHit(HitResult hit) {
        setDeltaMovement(Vec3.ZERO);
        setNoGravity(true);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (tickCount % 6 == 0)
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.LEVER_CLICK, SoundSource.HOSTILE, 1, 1 + tickCount / 30f);
        if (tickCount >= 30) { // 1,5 segundos
            AgujeroNegro a = new AgujeroNegro(Gravedad.AGUJERO_TIPO, level());
            a.setPos(getX(), getY() + 1, getZ());
            level().addFreshEntity(a);
            discard();
        }
    }
}
