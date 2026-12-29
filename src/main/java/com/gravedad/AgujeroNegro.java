package com.gravedad;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// No desaparece solo: crece hasta que la pistola dimensional lo destruye
public class AgujeroNegro extends Entity {
    private static final EntityDataAccessor<Float> TAM = SynchedEntityData.defineId(AgujeroNegro.class, EntityDataSerializers.FLOAT);
    private int edad;

    public AgujeroNegro(EntityType<? extends AgujeroNegro> t, Level l) {
        super(t, l);
        noPhysics = true;
    }

    public float tamano() { return entityData.get(TAM); }
    public float radioNucleo() { return 2.85f * tamano(); }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) Deformados.AGUJEROS.add(this);
        if (!(level() instanceof ServerLevel w)) return;
        edad++;
        float tam = Math.min(3, 1 + edad / 900f); // tamano maximo a los 90 s
        entityData.set(TAM, tam);
        if (edad % 40 == 1) sonar(w, SoundEvents.BEACON_AMBIENT, 0.5f);

        double alcance = 18 + 10 * tam;
        for (Entity e : w.getEntities(this, getBoundingBox().inflate(alcance))) {
            if (e instanceof Player p && (p.isCreative() || p.isSpectator())) continue;
            if (e instanceof Grieta || e instanceof AgujeroNegro || e instanceof CoheteEntity) continue;
            Vec3 d = position().subtract(e.position());
            double dist = d.length();
            if (e instanceof FallingBlockEntity f) {
                f.time = 1;
                f.noPhysics = true;
                if (dist < radioNucleo()) { f.discard(); continue; }
            }
            double fuerza = 0.12 * tam + Math.max(0, 1 - dist / alcance) * 0.35;
            e.setDeltaMovement(e.getDeltaMovement().scale(0.9).add(d.normalize().scale(fuerza)));
            e.hurtMarked = true;
            e.hasImpulse = true;
            if (dist < radioNucleo() && edad % 10 == 0) e.hurt(w.damageSources().magic(), 10);
        }

        // destruccion: la mayoria desaparece y unos pocos vuelan (para no causar lag)
        int radio = (int) (5 + 4 * tam), volando = 0;
        for (int i = 0; i < (int) (60 * tam); i++) {
            BlockPos p = blockPosition().offset(random.nextInt(radio * 2 + 1) - radio,
                    random.nextInt(radio * 2 + 1) - radio, random.nextInt(radio * 2 + 1) - radio);
            if (p.distSqr(blockPosition()) > radio * radio) continue;
            BlockState s = w.getBlockState(p);
            float dureza = s.getDestroySpeed(w, p);
            if (s.isAir() || s.hasBlockEntity() || dureza < 0 || dureza >= 50) continue;
            if (volando < 2 && s.getFluidState().isEmpty()) {
                FallingBlockEntity f = FallingBlockEntity.fall(w, p, s);
                f.setNoGravity(true);
                f.noPhysics = true;
                volando++;
            } else {
                w.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
            }
        }
    }

    public void destruir(ServerLevel w) {
        w.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY(), getZ(), 8, 3, 3, 3, 0);
        w.sendParticles(ParticleTypes.END_ROD, getX(), getY(), getZ(), 300, 1, 1, 1, 0.8);
        sonar(w, SoundEvents.WARDEN_SONIC_BOOM, 0.5f);
        w.getEntitiesOfClass(FallingBlockEntity.class, getBoundingBox().inflate(50), Entity::isNoGravity)
                .forEach(f -> f.setNoGravity(false));
        discard();
    }

    private void sonar(ServerLevel w, SoundEvent s, float tono) {
        w.playSound(null, getX(), getY(), getZ(), s, SoundSource.HOSTILE, 4, tono);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { b.define(TAM, 1f); }
    @Override protected void readAdditionalSaveData(CompoundTag t) { edad = t.getInt("edad"); }
    @Override protected void addAdditionalSaveData(CompoundTag t) { t.putInt("edad", edad); }
}
