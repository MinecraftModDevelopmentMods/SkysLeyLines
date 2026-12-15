package zone.moddev.mc.skysleylines.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
import zone.moddev.mc.skysleylines.item.LeyMeter;

/** Strictly versioned Forge transport. Readings are clientbound; meter requests carry no coordinates. */
public final class LeyPackets {
    // Target-specific native Forge protocol: Minecraft 1.21.1, payload layout 4.
    private static final int VERSION = 12101104;
    private static final SimpleChannel CHANNEL = ChannelBuilder
            .named(ResourceLocation.fromNamespaceAndPath("skysleylines", "main"))
            .networkProtocolVersion(VERSION).simpleChannel();
    private LeyPackets() {}

    public static void register() {
        client(0, DowsingPayload.class, DowsingPayload.CODEC);
        client(1, VisionPayload.class, VisionPayload.CODEC);
        client(2, LeyMeterPayload.class, LeyMeterPayload.CODEC);
        CHANNEL.messageBuilder(SpectatorMeterRequest.class, 3, NetworkDirection.PLAY_TO_SERVER)
                .encoder((value, buf) -> SpectatorMeterRequest.CODEC.encode(buf, value))
                .decoder(SpectatorMeterRequest.CODEC::decode)
                .consumerMainThread((value, context) -> {
                    ServerPlayer player = context.getSender();
                    if (player != null) LeyMeter.spectatorUse(player, value.hand());
                }).add();
    }

    private static <T> void client(int id, Class<T> type, PacketCodec<T> codec) {
        CHANNEL.messageBuilder(type, id, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((value, buf) -> codec.encode(buf, value)).decoder(codec::decode)
                .consumerMainThread((value, context) -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                        () -> () -> zone.moddev.mc.skysleylines.client.LeyClientPackets.receive(value))).add();
    }

    public static void sendToPlayer(ServerPlayer player, Object packet) {
        CHANNEL.send(packet, PacketDistributor.PLAYER.with(player));
    }
    public static void sendToPlayersTrackingEntityAndSelf(Entity entity, Object packet) {
        CHANNEL.send(packet, PacketDistributor.TRACKING_ENTITY_AND_SELF.with(entity));
    }
    public static void sendToServer(Object packet) { CHANNEL.send(packet, PacketDistributor.SERVER.noArg()); }
}
