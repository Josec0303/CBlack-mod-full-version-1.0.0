package com.gravedad;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class CoheteEntity extends Entity {
    public record Viaje(boolean luna) implements CustomPacketPayload {
        public static final Type<Viaje> TIPO = new Type<>(Gravedad.id("viaje"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Viaje> CODEC =
                StreamCodec.composite(ByteBufCodecs.BOOL, Viaje::luna, Viaje::new);
        public Type<Viaje> type() { return TIPO; }
    }

    private ServerPlayer piloto;
    private int vuelo;

    public CoheteEntity(EntityType<? extends CoheteEntity> t, Level l) { super(t, l); }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer sp && piloto == null && sp.startRiding(this, true)) {
            piloto = sp;
            vuelo = 0;
            ServerPlayNetworking.send(sp, new Viaje(level().dimension() == Level.OVERWORLD));
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel w) || piloto == null) return;
        if (piloto.isRemoved() || !piloto.isAlive() || piloto.level() != w) {
            piloto = null;
            return;
        }
        if (piloto.getVehicle() != this) piloto.startRiding(this, true);
        vuelo++;
        if (vuelo > 30) setPos(getX(), getY() + Math.min(1.2, (vuelo - 30) * 0.012), getZ());
        hasImpulse = true;
        w.sendParticles(ParticleTypes.FLAME, getX(), getY(), getZ(), 25, 0.2, 0.3, 0.2, 0.05);
        w.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, getX(), getY() - 0.5, getZ(), 4, 0.4, 0.2, 0.4, 0.02);
        if (vuelo % 10 == 1)
            w.playSound(null, getX(), getY(), getZ(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 2, 0.5f);
        if (vuelo >= 140) {
            ServerPlayer p = piloto;
            piloto = null;
            p.stopRiding();
            p.getInventory().placeItemBackInInventory(new ItemStack(Gravedad.COHETE));
            Viajes.pedir(p, w.dimension() == Level.OVERWORLD ? "orbita" : "tierra");
            discard();
        }
    }

    // golpearlo lo recoge
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!level().isClientSide && !isRemoved() && piloto == null && source.getEntity() instanceof Player) {
            spawnAtLocation(Gravedad.COHETE);
            discard();
        }
        return true;
    }

    @Override public boolean isPickable() { return true; }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dim, float scale) {
        return new Vec3(0, 0.8, 0);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {}
    @Override protected void readAdditionalSaveData(CompoundTag t) {}
    @Override protected void addAdditionalSaveData(CompoundTag t) {}
}
