package com.gravedad;

import java.util.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;

public class Pistola {
    // tecla E: cliente -> servidor
    public record Lanzar() implements CustomPacketPayload {
        public static final Type<Lanzar> TIPO = new Type<>(Gravedad.id("lanzar"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Lanzar> CODEC = StreamCodec.unit(new Lanzar());
        public Type<Lanzar> type() { return TIPO; }
    }
    public record Agarrando(boolean si) implements CustomPacketPayload {
        public static final Type<Agarrando> TIPO = new Type<>(Gravedad.id("agarrando"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Agarrando> CODEC =
                StreamCodec.composite(ByteBufCodecs.BOOL, Agarrando::si, Agarrando::new);
        public Type<Agarrando> type() { return TIPO; }
    }
    public record Deformar(int id) implements CustomPacketPayload {
        public static final Type<Deformar> TIPO = new Type<>(Gravedad.id("deformar"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Deformar> CODEC =
                StreamCodec.composite(ByteBufCodecs.VAR_INT, Deformar::id, Deformar::new);
        public Type<Deformar> type() { return TIPO; }
    }

    private static final Map<ServerPlayer, Entity> AGARRADOS = new HashMap<>();

    static void registrar() {
        PayloadTypeRegistry.playC2S().register(Lanzar.TIPO, Lanzar.CODEC);
        PayloadTypeRegistry.playS2C().register(Agarrando.TIPO, Agarrando.CODEC);
        PayloadTypeRegistry.playS2C().register(Deformar.TIPO, Deformar.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Lanzar.TIPO, (payload, ctx) -> lanzar(ctx.player()));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> soltar(handler.player));
        ServerTickEvents.END_SERVER_TICK.register(server -> new ArrayList<>(AGARRADOS.keySet()).forEach(Pistola::sostener));
    }

    static void usar(ServerPlayer p) {
        if (AGARRADOS.containsKey(p)) { soltar(p); return; }
        ServerLevel w = p.serverLevel();
        Vec3 ojo = p.getEyePosition(), fin = ojo.add(p.getLookAngle().scale(16));
        HitResult bloque = p.pick(16, 1, false);
        double limite = bloque.getType() == HitResult.Type.MISS ? 256 : bloque.getLocation().distanceToSqr(ojo);
        EntityHitResult ent = ProjectileUtil.getEntityHitResult(p, ojo, fin, p.getBoundingBox().inflate(16),
                e -> !(e instanceof Player) && !(e instanceof Grieta) && !(e instanceof AgujeroNegro) && !(e instanceof CoheteEntity) && !e.isSpectator(), limite);
        Entity objetivo = ent == null ? null : ent.getEntity();
        if (objetivo == null && bloque instanceof BlockHitResult b && b.getType() == HitResult.Type.BLOCK) {
            BlockState s = w.getBlockState(b.getBlockPos());
            float dureza = s.getDestroySpeed(w, b.getBlockPos());
            if (!s.hasBlockEntity() && s.getFluidState().isEmpty() && dureza >= 0 && dureza < 50 && w.mayInteract(p, b.getBlockPos()))
                objetivo = FallingBlockEntity.fall(w, b.getBlockPos(), s);
        }
        if (objetivo == null) return;
        objetivo.stopRiding();
        objetivo.setNoGravity(true);
        AGARRADOS.put(p, objetivo);
        ServerPlayNetworking.send(p, new Agarrando(true));
    }

    private static void sostener(ServerPlayer p) {
        Entity e = AGARRADOS.get(p);
        if (e.isRemoved() || !p.isAlive() || e.level() != p.level() || !p.getMainHandItem().is(Gravedad.CANON)
                && !p.getOffhandItem().is(Gravedad.CANON)) {
            soltar(p);
            return;
        }
        Vec3 d = p.getEyePosition().add(p.getLookAngle().scale(3.5 + e.getBbWidth()));
        if (e instanceof FallingBlockEntity f) f.time = 1;
        e.setPos(d.x, d.y - e.getBbHeight() / 2, d.z);
        e.setDeltaMovement(Vec3.ZERO);
        e.resetFallDistance();
        e.hasImpulse = true;
    }

    private static void soltar(ServerPlayer p) {
        Entity e = AGARRADOS.remove(p);
        if (e == null) return;
        e.setNoGravity(false);
        if (ServerPlayNetworking.canSend(p, Agarrando.TIPO)) ServerPlayNetworking.send(p, new Agarrando(false));
    }

    private static void lanzar(ServerPlayer p) {
        Entity e = AGARRADOS.get(p);
        if (e == null) return;
        soltar(p);
        for (ServerPlayer o : p.serverLevel().players()) ServerPlayNetworking.send(o, new Deformar(e.getId()));
        if (e instanceof LivingEntity l) l.hurt(p.damageSources().playerAttack(p), 8);
        e.setDeltaMovement(p.getLookAngle().scale(3.8));
        e.hurtMarked = true;
        e.hasImpulse = true;
    }
}
