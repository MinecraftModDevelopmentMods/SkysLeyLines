package zone.moddev.mc.skysleylines.client;

import net.minecraft.client.Minecraft;
import zone.moddev.mc.skysleylines.network.*;

/** Client-only main-thread dispatch, isolated from the dedicated server's class path. */
public final class LeyClientPackets {
    private LeyClientPackets() {}
    public static void receive(Object value) {
        var client = Minecraft.getInstance();
        if (client.level == null || client.player == null) return;
        if (value instanceof DowsingPayload dowsing) DowsingSignals.receive(dowsing, client.level.getGameTime());
        else if (value instanceof VisionPayload vision) VisionSignals.receive(client.level, vision);
        else if (value instanceof LeyMeterPayload meter) LeyMeterSignals.receive(client.player, meter);
    }
}
