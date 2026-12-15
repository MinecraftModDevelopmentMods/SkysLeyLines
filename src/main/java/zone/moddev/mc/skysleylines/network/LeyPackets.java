package zone.moddev.mc.skysleylines.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import zone.moddev.mc.skysleylines.item.LeyMeter;

/** Strictly versioned Forge transport. Readings are clientbound; meter requests carry no coordinates. */
public final class LeyPackets {
    private static final String VERSION = "forge-1.20.1-4";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation("skysleylines", "main"), () -> VERSION, VERSION::equals, VERSION::equals);
    private LeyPackets() {}

    public static void register() {
        client(0, DowsingPayload.class, DowsingPayload.CODEC);
        client(1, VisionPayload.class, VisionPayload.CODEC);
        client(2, LeyMeterPayload.class, LeyMeterPayload.CODEC);
        CHANNEL.messageBuilder(SpectatorMeterRequest.class, 3, NetworkDirection.PLAY_TO_SERVER)
                .encoder((value, buf) -> SpectatorMeterRequest.CODEC.encode(buf, value))
                .decoder(SpectatorMeterRequest.CODEC::decode)
                .consumerMainThread((value, context) -> {
                    ServerPlayer player = context.get().getSender();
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
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }
    public static void sendToPlayersTrackingEntityAndSelf(Entity entity, Object packet) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity), packet);
    }
    public static void sendToServer(Object packet) { CHANNEL.sendToServer(packet); }
}
