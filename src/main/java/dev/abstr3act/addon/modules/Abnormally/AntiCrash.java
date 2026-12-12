package dev.abstr3act.addon.modules.Abnormally;

import dev.abstr3act.addon.Compassion;
import dev.abstr3act.addon.module.AbnormallyModule;
import meteordevelopment.meteorclient.events.packets.PacketEvent.Receive;
import meteordevelopment.meteorclient.settings.BoolSetting.Builder;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.ParticleS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;

public class AntiCrash extends AbnormallyModule {
    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();
    private final Setting<Boolean> log = this.sgGeneral
        .add(((Builder) ((Builder) ((Builder) new Builder().name("log")).description("Logs when crash packet detected.")).defaultValue(false)).build());

    public AntiCrash() {
        super(Compassion.ABNORMALLY, "AntiCrash", "Attempts to cancel packets that may crash the client.");
    }

    @EventHandler
    private void onPacketReceive(Receive event) {
        if (event.packet instanceof ExplosionS2CPacket packet) {
            if (packet.center().x > 3.0E7
                || packet.center().y > 3.0E7
                || packet.center().z > 3.0E7
                || packet.center().x < -3.0E7
                || packet.center().y < -3.0E7
                || packet.center().z < -3.0E7
                || packet.getRadius() > 1000.0F
                || packet.getAffectedBlocks().size() > 100000
                || packet.playerKnockback().orElse(net.minecraft.util.math.Vec3d.ZERO).x > 3.0E7F
                || packet.playerKnockback().orElse(net.minecraft.util.math.Vec3d.ZERO).y > 3.0E7F
                || packet.playerKnockback().orElse(net.minecraft.util.math.Vec3d.ZERO).z > 3.0E7F
                || packet.playerKnockback().orElse(net.minecraft.util.math.Vec3d.ZERO).x < -3.0E7F
                || packet.playerKnockback().orElse(net.minecraft.util.math.Vec3d.ZERO).y < -3.0E7F
                || packet.playerKnockback().orElse(net.minecraft.util.math.Vec3d.ZERO).z < -3.0E7F) {
                this.cancel(event);
            }
        } else if (event.packet instanceof ParticleS2CPacket packetx) {
            if (packetx.getCount() > 100000) {
                this.cancel(event);
            }
        } else if (event.packet instanceof PlayerPositionLookS2CPacket packetxx) {
            if (packetxx.change().position().x > 3.0E7
                || packetxx.change().position().y > 3.0E7
                || packetxx.change().position().z > 3.0E7
                || packetxx.change().position().x < -3.0E7
                || packetxx.change().position().y < -3.0E7
                || packetxx.change().position().z < -3.0E7) {
                this.cancel(event);
            }
        } else if (event.packet instanceof EntityVelocityUpdateS2CPacket packetxxx
            && (
            packetxxx.getVelocity().x > 3.0E7
                || packetxxx.getVelocity().y > 3.0E7
                || packetxxx.getVelocity().z > 3.0E7
                || packetxxx.getVelocity().x < -3.0E7
                || packetxxx.getVelocity().y < -3.0E7
                || packetxxx.getVelocity().z < -3.0E7
        )) {
            this.cancel(event);
        }
    }

    private void cancel(Receive event) {
        if (this.log.get()) {
            this.warning("Server attempts to crash you", new Object[0]);
        }

        event.cancel();
    }
}
