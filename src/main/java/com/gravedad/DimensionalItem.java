package com.gravedad;

import java.util.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// Clic: destruye un agujero negro o abre una grieta. Agachado + clic: cambia destino.
public class DimensionalItem extends Item {
    private static final Map<UUID, Integer> ELEGIDO = new HashMap<>();

    public DimensionalItem(Properties p) { super(p); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer p) disparar(p);
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    private void disparar(ServerPlayer p) {
        ServerLevel w = p.serverLevel();
        List<ResourceKey<Level>> dims = new ArrayList<>(p.server.levelKeys());
        dims.sort(Comparator.comparing(k -> k.location().toString()));
        int i = ELEGIDO.getOrDefault(p.getUUID(), 0) % dims.size();
        if (p.isShiftKeyDown()) {
            i = (i + 1) % dims.size();
            ELEGIDO.put(p.getUUID(), i);
            p.displayClientMessage(Component.literal("Destino: " + dims.get(i).location()), true);
            return;
        }
        Vec3 ojo = p.getEyePosition(), mira = p.getLookAngle();
        for (AgujeroNegro a : w.getEntitiesOfClass(AgujeroNegro.class, p.getBoundingBox().inflate(64))) {
            Vec3 d = a.position().subtract(ojo);
            double avance = d.dot(mira);
            if (avance > 0 && d.subtract(mira.scale(avance)).length() < a.radioNucleo()) {
                a.destruir(w);
                p.getCooldowns().addCooldown(this, 40);
                return;
            }
        }
        Vec3 plano = new Vec3(mira.x, 0, mira.z).normalize();
        Vec3 sitio = p.position().add(plano.scale(6));
        w.getEntitiesOfClass(Grieta.class, new AABB(sitio, sitio).inflate(8), g -> !g.destino.isEmpty())
                .forEach(Grieta::discard);
        Grieta g = new Grieta(Gravedad.GRIETA_TIPO, w);
        g.destino = dims.get(i).location().toString();
        g.setPos(sitio.x, sitio.y, sitio.z);
        w.addFreshEntity(g);
        p.displayClientMessage(Component.literal("Grieta hacia " + g.destino), true);
        p.getCooldowns().addCooldown(this, 40);
    }
}
