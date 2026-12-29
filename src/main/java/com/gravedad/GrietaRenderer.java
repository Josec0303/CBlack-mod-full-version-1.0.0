package com.gravedad;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class GrietaRenderer extends EntityRenderer<Grieta> {
    public GrietaRenderer(EntityRendererProvider.Context c) { super(c); }

    @Override
    public void render(Grieta e, float yaw, float parcial, PoseStack ps, MultiBufferSource buffers, int light) {
        float t = e.tickCount + parcial;
        float pulso = 1 + 0.04f * (float) Math.sin(t * 0.25f);
        ps.pushPose();
        ps.translate(0, 4.5 + 0.2 * Math.sin(t * 0.08), 0);
        ps.mulPose(entityRenderDispatcher.cameraOrientation());
        ps.scale(pulso, pulso, pulso);
        VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucentEmissive(getTextureLocation(e)));
        PoseStack.Pose p = ps.last();
        float r = 6;
        float[][] v = {{-r, -r, 0, 1}, {r, -r, 1, 1}, {r, r, 1, 0}, {-r, r, 0, 0}};
        for (float[] a : v)
            vc.addVertex(p, a[0], a[1], 0).setColor(255, 255, 255, 255).setUv(a[2], a[3])
              .setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(p, 0, 1, 0);
        ps.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(Grieta e) {
        return Gravedad.id("textures/entity/grieta_" + (e.tickCount / 3 % 4) + ".png");
    }
}
