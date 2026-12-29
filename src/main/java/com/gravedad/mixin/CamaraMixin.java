package com.gravedad.mixin;

import com.gravedad.Cinematica;
import com.gravedad.CoheteEntity;
import net.minecraft.client.Camera;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// camara de cine que gira alrededor del cohete en el despegue
@Mixin(Camera.class)
public abstract class CamaraMixin {
    @Shadow protected abstract void setPosition(double x, double y, double z);
    @Shadow protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "setup", at = @At("TAIL"))
    private void gravedad$orbitar(BlockGetter level, Entity e, boolean detached, boolean reverse, float parcial, CallbackInfo ci) {
        float t = Cinematica.tiempo(parcial);
        if (t < 0 || t >= 90 || !(e.getVehicle() instanceof CoheteEntity c)) return;
        Vec3 centro = c.getPosition(parcial).add(0, 1.5, 0);
        double ang = t * 0.035, radio = 7 + t * 0.08, alto = -0.5 + t * 0.06;
        double x = centro.x + Math.cos(ang) * radio, y = centro.y + alto, z = centro.z + Math.sin(ang) * radio;
        double dx = centro.x - x, dy = centro.y - y, dz = centro.z - z;
        setPosition(x, y, z);
        setRotation((float) (Mth.atan2(dz, dx) * 180 / Math.PI) - 90,
                (float) (-Mth.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * 180 / Math.PI));
    }
}
