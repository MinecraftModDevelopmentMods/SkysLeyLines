package zone.moddev.mc.skysleylines.network;

import net.minecraft.network.FriendlyByteBuf;


import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;

/** Spectator mode suppresses vanilla use-in-air. The server samples only the player's own position. */
public record SpectatorMeterRequest(InteractionHand hand) {
    public static final ResourceLocation TYPE =
            ResourceLocation.parse("skysleylines:spectator_meter");
    public static final PacketCodec<SpectatorMeterRequest> CODEC =
            PacketCodec.of((buf, value) -> buf.writeEnum(value.hand),
                    buf -> new SpectatorMeterRequest(buf.readEnum(InteractionHand.class)));
}
