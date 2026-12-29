package com.gravedad.mixin;

import com.gravedad.AgujeroNegro;
import com.gravedad.Deformados;
import com.gravedad.Grieta;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public class DeformarMixin {
    @Unique private boolean gravedad$activo;

    @Inject(method = "render", at = @At("HEAD"))
    private <E extends Entity> void gravedad$estirar(E e, double x, double y, double z, float yaw, float parcial,
            PoseStack ps, MultiBufferSource buffers, int light, CallbackInfo ci) {
        gravedad$activo = false;
        if (e instanceof AgujeroNegro || e instanceof Grieta) return;
        Vector3f dir = new Vector3f();
        float ancho = 1, largo = 1;
        Long fin = Deformados.FIN.get(e.getId());
        if (fin != null && fin > System.currentTimeMillis()) {
            dir.set((float) (e.getX() - e.xOld), (float) (e.getY() - e.yOld), (float) (e.getZ() - e.zOld));
            ancho = 0.4f;
            largo = 2.8f;
        } else {
            // espaguetificacion: mas fuerte cuanto mas cerca del agujero
            Deformados.AGUJEROS.removeIf(a -> a.isRemoved() || a.level() != Minecraft.getInstance().level);
            for (Entity a : Deformados.AGUJEROS) {
                double d = a.position().distanceTo(e.position());
                double alcance = 9 + 8 * ((AgujeroNegro) a).tamano();
                if (d > alcance) continue;
                float f = (float) (1 - d / alcance);
                dir.set((float) (a.getX() - e.getX()), (float) (a.getY() - e.getY()), (float) (a.getZ() - e.getZ()));
                ancho = 1 - 0.75f * f;
                largo = 1 + 3 * f;
                break;
            }
        }
        if (largo == 1) return;
        gravedad$activo = true;
        if (dir.lengthSquared() < 0.001f) dir.set(0, 1, 0);
        Quaternionf giro = new Quaternionf().rotationTo(new Vector3f(0, 0, 1), dir.normalize());
        double medio = e.getBbHeight() / 2;
        ps.pushPose();
        ps.translate(x, y + medio, z);
        ps.mulPose(giro);
        ps.scale(ancho, ancho, largo);
        ps.mulPose(new Quaternionf(giro).conjugate());
        ps.translate(-x, -y - medio, -z);
    }

    @Inject(method = "render", at = @At("RETURN"))
    private <E extends Entity> void gravedad$restaurar(E e, double x, double y, double z, float yaw, float parcial,
            PoseStack ps, MultiBufferSource buffers, int light, CallbackInfo ci) {
        if (gravedad$activo) ps.popPose();
        gravedad$activo = false;
    }
}
