package dev.abstr3act.addon.mixin.accessor;

import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PlayerInteractEntityC2SPacket.class)
public interface IPlayerInteractEntityC2SPacketAccessor {
    @Accessor("entityId")
    int getEntityId();
    default boolean acid$isAttack() {
        boolean[] attack = {false};
        ((PlayerInteractEntityC2SPacket) (Object) this).handle(new PlayerInteractEntityC2SPacket.Handler() {
            @Override
            public void attack() {
                attack[0] = true;
            }

            @Override
            public void interact(net.minecraft.util.Hand hand) {
            }

            @Override
            public void interactAt(net.minecraft.util.Hand hand, net.minecraft.util.math.Vec3d pos) {
            }
        });
        return attack[0];
    }
}
