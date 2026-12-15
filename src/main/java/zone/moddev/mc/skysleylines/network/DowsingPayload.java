package zone.moddev.mc.skysleylines.network;

import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;


import net.minecraft.resources.ResourceLocation;
import zone.moddev.mc.skysleylines.item.DowsingReading;

/** Server-to-client only. Observer identity/dimension and a bounded qualitative local reading. */
public record DowsingPayload(UUID player, ResourceLocation dimension, DowsingReading reading) {
    public static final ResourceLocation TYPE = ResourceLocation.parse("skysleylines:dowsing");
    public static final PacketCodec<DowsingPayload> CODEC = PacketCodec.of(
            (buffer, value) -> {
                buffer.writeUUID(value.player()); buffer.writeResourceLocation(value.dimension());
                buffer.writeByte(value.reading().mode()); buffer.writeFloat(value.reading().bearing());
            }, buffer -> new DowsingPayload(buffer.readUUID(), buffer.readResourceLocation(),
                    new DowsingReading(buffer.readUnsignedByte(), buffer.readFloat())));
}
