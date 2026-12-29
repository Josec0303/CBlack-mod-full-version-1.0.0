package com.gravedad;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;

public class BombaRenderer extends EntityRenderer<BombaEntity> {
    private final ItemRenderer items;

    public BombaRenderer(EntityRendererProvider.Context c) {
        super(c);
        items = c.getItemRenderer();
    }

    @Override
    public void render(BombaEntity e, float yaw, float parcial, PoseStack ps, MultiBufferSource buffers, int light) {
        float t = e.tickCount + parcial;
        ps.pushPose();
        ps.translate(0, 0.15, 0);
        ps.mulPose(Axis.YP.rotationDegrees(t * 20));
        ps.mulPose(Axis.XP.rotationDegrees(t * 9));
        ps.scale(1.6f, 1.6f, 1.6f);
        items.renderStatic(e.getItem(), ItemDisplayContext.GROUND, light, OverlayTexture.NO_OVERLAY, ps, buffers, e.level(), e.getId());
        ps.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(BombaEntity e) { return AgujeroRenderer.BLANCO; }
}
