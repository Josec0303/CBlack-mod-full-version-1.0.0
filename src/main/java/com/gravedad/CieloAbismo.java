package com.gravedad;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;

// Mini agujeros negros y malla del espacio-tiempo (solo decorativos)
public class CieloAbismo {
    private static final int CELDA = 80;

    public static void render(WorldRenderContext ctx) {
        if (!ctx.world().dimension().location().toString().equals("gravedad:abismo")) return;
        PoseStack ps = ctx.matrixStack();
        MultiBufferSource buffers = ctx.consumers();
        if (ps == null || buffers == null) return;
        Vec3 cam = ctx.camera().getPosition();
        float t = (ctx.world().getGameTime() % 24000) + ctx.tickCounter().getGameTimeDeltaPartialTick(false);
        int ci = (int) Math.floor(cam.x / CELDA), cj = (int) Math.floor(cam.z / CELDA);
        for (int i = ci - 2; i <= ci + 2; i++)
            for (int j = cj - 2; j <= cj + 2; j++) {
                int h = Math.floorMod(i * 73428767 ^ j * 91278341, 1000);
                ps.pushPose();
                ps.translate(i * CELDA + h % 50 + 15 - cam.x, 135 + h % 30 - cam.y, j * CELDA + h / 20 + 15 - cam.z);
                float tam = 1.5f + h % 4 * 0.6f;
                malla(ps, buffers.getBuffer(RenderType.lines()), tam);
                AgujeroRenderer.esfera(ps, buffers.getBuffer(RenderType.entitySolid(AgujeroRenderer.BLANCO)), tam);
                ps.mulPose(Axis.ZP.rotationDegrees(h % 40 - 20));
                ps.mulPose(Axis.YP.rotationDegrees(t * 6 + h));
                AgujeroRenderer.cuadro(ps, buffers.getBuffer(RenderType.entityTranslucentEmissive(AgujeroRenderer.DISCO)), tam * 3.5f, true);
                ps.popPose();
            }
    }

    // rejilla que se hunde bajo cada agujero
    private static void malla(PoseStack ps, VertexConsumer vc, float tam) {
        for (int a = -16; a <= 16; a += 4)
            for (int b = -16; b < 16; b += 2) {
                linea(ps, vc, a, b, a, b + 2, tam);
                linea(ps, vc, b, a, b + 2, a, tam);
            }
    }

    private static float pozo(float x, float z, float tam) {
        return -4 - tam * 22 / (3 + (x * x + z * z) / 12);
    }

    private static void linea(PoseStack ps, VertexConsumer vc, float x1, float z1, float x2, float z2, float tam) {
        float y1 = pozo(x1, z1, tam), y2 = pozo(x2, z2, tam);
        float dx = x2 - x1, dy = y2 - y1, dz = z2 - z1, l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        PoseStack.Pose p = ps.last();
        vc.addVertex(p, x1, y1, z1).setColor(120, 170, 255, 255).setNormal(p, dx / l, dy / l, dz / l);
        vc.addVertex(p, x2, y2, z2).setColor(120, 170, 255, 255).setNormal(p, dx / l, dy / l, dz / l);
    }
}
