package zone.moddev.mc.skysleylines;

import static org.junit.jupiter.api.Assertions.*;
import io.netty.buffer.Unpooled;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import org.junit.jupiter.api.Test;
import zone.moddev.mc.skysleylines.item.DowsingReading;
import zone.moddev.mc.skysleylines.network.DowsingPayload;
import zone.moddev.mc.skysleylines.network.SpectatorMeterRequest;

/** Forge transport round trips preserve holder identity and the server-controlled reading. */
class ForgePacketTest {
    @Test void allDowsingModesRoundTripAndMalformedHintsAreRejected() {
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            var player = UUID.randomUUID();
            var dimension = ResourceLocation.parse("minecraft:overworld");
            for (int mode = 0; mode <= 2; mode++) for (float bearing : new float[]{-180, -0.5f, 0, 180}) {
                var payload = new DowsingPayload(player, dimension, new DowsingReading(mode, bearing));
                DowsingPayload.CODEC.encode(buffer, payload);
                assertEquals(payload, DowsingPayload.CODEC.decode(buffer));
                assertFalse(buffer.isReadable());
            }
            buffer.clear();
            buffer.writeUUID(player).writeResourceLocation(dimension).writeByte(3).writeFloat(0);
            assertThrows(IllegalArgumentException.class, () -> DowsingPayload.CODEC.decode(buffer));
        } finally { buffer.release(); }
    }

    @Test void spectatorRequestCarriesOnlyTheHand() {
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            for (var hand : InteractionHand.values()) {
                var request = new SpectatorMeterRequest(hand);
                SpectatorMeterRequest.CODEC.encode(buffer, request);
                assertEquals(1, buffer.readableBytes());
                assertEquals(request, SpectatorMeterRequest.CODEC.decode(buffer));
                assertFalse(buffer.isReadable());
            }
        } finally { buffer.release(); }
    }
}
