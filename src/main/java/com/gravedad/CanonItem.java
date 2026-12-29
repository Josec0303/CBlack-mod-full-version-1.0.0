package com.gravedad;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

public class CanonItem extends Item {
    public CanonItem(Properties p) { super(p); }

    // Clic derecho: agarra o suelta. E: lanza.
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer sp) {
            Pistola.usar(sp);
            sp.getCooldowns().addCooldown(this, 5);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
