package com.gravedad;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class CoheteRenderer extends EntityRenderer<CoheteEntity> {
    private final ItemRenderer items;

    public CoheteRenderer(EntityRendererProvider.Context c) {
        super(c);
        items = c.getItemRenderer();
    }

    @Override
    public void render(CoheteEntity e, float yaw, float parcial, PoseStack ps, MultiBufferSource buffers, int light) {
        ps.pushPose();
        ps.translate(0, 1.5, 0);
        ps.scale(3, 3, 3);
        items.renderStatic(new ItemStack(Gravedad.COHETE), ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY,
                ps, buffers, e.level(), e.getId());
        ps.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(CoheteEntity e) { return AgujeroRenderer.BLANCO; }
}
