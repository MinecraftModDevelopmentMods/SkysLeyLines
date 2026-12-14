package zone.moddev.mc.skysleylines.api;

import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.Cancelable;
import net.minecraft.server.level.ServerLevel;

/** Fired synchronously on MinecraftForge.EVENT_BUS on the server thread. Queries are allowed; nested mutations are rejected. */
public final class NexusTransactionEvent {
    private NexusTransactionEvent() {}
    @Cancelable
    public static final class Pre extends Event {
        private final ServerLevel level;
        private final PowerResult.Receipt proposed;
        public Pre(ServerLevel level, PowerResult.Receipt proposed) { this.level = level; this.proposed = proposed; }
        public ServerLevel level() { return level; }
        public PowerResult.Receipt proposed() { return proposed; }
    }
    public static final class Post extends Event {
        private final ServerLevel level;
        private final PowerResult.Receipt receipt;
        public Post(ServerLevel level, PowerResult.Receipt receipt) { this.level = level; this.receipt = receipt; }
        public ServerLevel level() { return level; }
        public PowerResult.Receipt receipt() { return receipt; }
    }
}
