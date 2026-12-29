package com.gravedad;

import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

public class BombaItem extends Item {
    public BombaItem(Properties p) { super(p); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack s = player.getItemInHand(hand);
        if (!level.isClientSide) {
            BombaEntity b = new BombaEntity(Gravedad.BOMBA_TIPO, level);
            b.setOwner(player);
            b.setPos(player.getX(), player.getEyeY() - 0.1, player.getZ());
            b.shootFromRotation(player, player.getXRot(), player.getYRot(), 0, 1.5f, 1);
            level.addFreshEntity(b);
            player.getCooldowns().addCooldown(this, 40);
            s.consume(1, player);
        }
        return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
    }
}
