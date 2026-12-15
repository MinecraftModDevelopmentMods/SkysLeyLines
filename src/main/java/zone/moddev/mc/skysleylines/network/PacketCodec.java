package zone.moddev.mc.skysleylines.network;

import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.network.FriendlyByteBuf;

/** Packet serialization used by Forge's SimpleChannel and the payload round-trip tests. */
public record PacketCodec<T>(BiConsumer<FriendlyByteBuf, T> writer, Function<FriendlyByteBuf, T> reader) {
    public static <T> PacketCodec<T> of(BiConsumer<FriendlyByteBuf, T> writer, Function<FriendlyByteBuf, T> reader) {
        return new PacketCodec<>(writer, reader);
    }
    public void encode(FriendlyByteBuf buffer, T value) { writer.accept(buffer, value); }
    public T decode(FriendlyByteBuf buffer) { return reader.apply(buffer); }
}
