package zone.moddev.mc.skysleylines.api;

import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.Cancelable;

/** Operator-driven whole-world migration. Same callback restrictions as account transactions. */
public final class RateMigrationEvent {
    private RateMigrationEvent() {}
    @Cancelable
    public static final class Pre extends Event {
        private final RateMigration plan;
        public Pre(RateMigration plan) { this.plan = plan; }
        public RateMigration plan() { return plan; }
    }
    public static final class Post extends Event {
        private final RateMigration plan;
        public Post(RateMigration plan) { this.plan = plan; }
        public RateMigration plan() { return plan; }
    }
}
