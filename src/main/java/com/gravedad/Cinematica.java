package com.gravedad;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import net.minecraft.network.chat.Component;

public class Cinematica {
    private static final int DURACION = 260;
    private static int t = -1;
    private static boolean luna;
    private static CameraType camara;

    public static float tiempo(float parcial) { return t < 0 ? -1 : t + parcial; }

    static void iniciar() {
        ClientPlayNetworking.registerGlobalReceiver(CoheteEntity.Viaje.TIPO, (p, ctx) -> {
            t = 0;
            luna = p.luna();
            camara = ctx.client().options.getCameraType();
            ctx.client().options.setCameraType(CameraType.THIRD_PERSON_BACK);
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (t < 0) return;
            if (++t >= DURACION || mc.player == null) {
                t = -1;
                mc.options.setCameraType(camara);
            }
        });
        HudRenderCallback.EVENT.register((g, delta) -> { if (t >= 0) dibujar(g); });
    }

    private static void dibujar(GuiGraphics g) {
        int an = g.guiWidth(), al = g.guiHeight(), barra = al / 8;
        if (t >= 80) {
            int alfa = t < 90 ? (t - 79) * 23 : (t > 240 ? (DURACION - t) * 12 : 255);
            alfa = Math.max(5, Math.min(255, alfa));
            g.fill(0, 0, an, al, alfa << 24 | 0x05040F);
            if (t >= 90 && t <= 240) escena(g, an, al, (t - 90) / 150f);
        }
        g.pose().pushPose();
        g.pose().translate(0, 0, 2000);
        g.fill(0, 0, an, barra, 0xFF000000);
        g.fill(0, al - barra, an, al, 0xFF000000);
        String texto = t < 80 ? "Despegando..." : (luna ? "Rumbo a la Luna" : "Regresando a la Tierra");
        g.drawCenteredString(Minecraft.getInstance().font, Component.literal(texto), an / 2, al - barra / 2 - 4, 0xFFFFFF);
        g.pose().popPose();
    }

    // viaje en 3D: estrellas, dos astros esfericos y el cohete
    private static void escena(GuiGraphics g, int an, int al, float f) {
        for (int i = 0; i < 160; i++) {
            float prof = ((i * 0.6180339f + f * 4) % 1);
            double ang = i * 2.39996, r = prof * prof * an * 0.7;
            int x = (int) (an / 2 + Math.cos(ang) * r), y = (int) (al / 2 + Math.sin(ang) * r), tam = prof > 0.7f ? 2 : 1;
            g.fill(x, y, x + tam, y + tam, 0xFFFFFFFF);
        }
        g.flush();
        float suave = f * f * (3 - 2 * f);
        // origen se aleja y destino se acerca
        esfera(g, an * (0.35f - 0.45f * suave), al * (0.75f + 0.3f * suave), al * (0.55f * (1 - suave) + 0.08f), f, !luna);
        esfera(g, an * (0.78f - 0.25f * suave), al * (0.25f + 0.3f * suave), al * (0.04f + 0.42f * suave), f, luna);

        g.pose().pushPose();
        g.pose().translate(an / 2f + (float) Math.sin(f * 9) * 12, al / 2f + (float) Math.cos(f * 7) * 6, 900);
        g.pose().scale(al * 0.28f, -al * 0.28f, al * 0.28f);
        g.pose().mulPose(Axis.ZP.rotationDegrees(-55));
        g.pose().mulPose(Axis.YP.rotationDegrees(f * 540));
        Minecraft mc = Minecraft.getInstance();
        mc.getItemRenderer().renderStatic(new ItemStack(Gravedad.COHETE), ItemDisplayContext.NONE, 0xF000F0,
                OverlayTexture.NO_OVERLAY, g.pose(), g.bufferSource(), mc.level, 0);
        g.pose().popPose();
        g.flush();
    }

    private static void esfera(GuiGraphics g, float cx, float cy, float r, float giro, boolean esLuna) {
        VertexConsumer vc = g.bufferSource().getBuffer(RenderType.gui());
        Matrix4f m = g.pose().last().pose();
        int anillos = 32, gajos = 48;
        for (int i = 0; i < anillos; i++)
            for (int j = 0; j < gajos; j++) {
                int[][] q = {{i, j}, {i + 1, j}, {i + 1, j + 1}, {i, j + 1}};
                // en los dos sentidos para que ninguna cara se descarte
                for (int k = 0; k < 8; k++) {
                    int[] c = q[k < 4 ? k : 7 - k];
                    double a = Math.PI * c[0] / anillos, b = 2 * Math.PI * c[1] / gajos + giro * 2;
                    double x = Math.sin(a) * Math.cos(b), y = -Math.cos(a), z = Math.sin(a) * Math.sin(b);
                    double u = 2 * Math.PI * c[1] / gajos;
                    double ruido = Math.sin(3 * u + 5 * a) + Math.sin(7 * a - 2 * u) + Math.sin(5 * u) * Math.sin(9 * a);
                    double luz = Math.max(0.15, -0.5 * x - 0.4 * y + 0.75 * z);
                    int cr, cg, cb;
                    if (esLuna) { cr = cg = (int) ((ruido > 0.7 ? 125 : 195) * luz); cb = (int) (cg * 1.05); }
                    else if (ruido > 0.6) { cr = (int) (70 * luz); cg = (int) (170 * luz); cb = (int) (80 * luz); }
                    else { cr = (int) (40 * luz); cg = (int) (110 * luz); cb = (int) (225 * luz); }
                    vc.addVertex(m, cx + (float) x * r, cy + (float) y * r, 300 + (float) z * r)
                      .setColor(Math.min(255, cr), Math.min(255, cg), Math.min(255, cb), 255);
                }
            }
        g.flush();
    }
}
