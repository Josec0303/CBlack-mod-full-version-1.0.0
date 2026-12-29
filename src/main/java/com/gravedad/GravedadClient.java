package com.gravedad;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class GravedadClient implements ClientModInitializer {
    private static boolean agarrando;

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(Pistola.Agarrando.TIPO, (p, ctx) -> agarrando = p.si());
        ClientPlayNetworking.registerGlobalReceiver(Pistola.Deformar.TIPO,
                (p, ctx) -> Deformados.FIN.put(p.id(), System.currentTimeMillis() + 2500));
        // mientras agarras algo, la tecla del inventario (E) lanza
        ClientTickEvents.START_CLIENT_TICK.register(mc -> {
            if (mc.player == null) { agarrando = false; return; }
            if (!agarrando) return;
            while (mc.options.keyInventory.consumeClick()) ClientPlayNetworking.send(new Pistola.Lanzar());
        });
        net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.AFTER_ENTITIES.register(CieloAbismo::render);
        EntityRendererRegistry.register(Gravedad.BOMBA_TIPO, BombaRenderer::new);
        EntityRendererRegistry.register(Gravedad.AGUJERO_TIPO, AgujeroRenderer::new);
        EntityRendererRegistry.register(Gravedad.GRIETA_TIPO, GrietaRenderer::new);
        EntityRendererRegistry.register(Gravedad.COHETE_TIPO, CoheteRenderer::new);
        Cinematica.iniciar();
    }
}
