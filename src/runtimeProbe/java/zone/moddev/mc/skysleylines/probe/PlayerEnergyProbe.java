package zone.moddev.mc.skysleylines.probe;

import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartedEvent;
import zone.moddev.mc.skysleylines.api.*;
import zone.moddev.mc.skysleylines.api.PlayerPowerService.Settings;

final class PlayerEnergyProbe {
    private static final ResourceLocation AETHER = ResourceLocation.parse("leyruntimeprobe:aether");
    private static final PowerRequest.Consumer ACCEPT = source("player_probe");
    private static final PowerRequest.Consumer DENY = source("deny_player_probe");

    private PlayerEnergyProbe() {}
    private static PlayerPowerService timed;
    private static UUID timedId;
    private static int elapsed;
    private static net.minecraft.core.BlockPos anchor;
    private static long beforeUnits;
    private static int finished;

    static void tick(net.minecraftforge.event.TickEvent.ServerTickEvent.Post event) {
        if (timed == null) return;
        if (++elapsed > 60) throw new IllegalStateException("Timed conversion never completed on native server ticks");
        var job = timed.job(timedId);
        if (job.isPresent() && job.get().status() == PlayerPowerService.Status.RUNNING) return;
        require(job.isPresent() && job.get().status() == PlayerPowerService.Status.SUCCESS, "Native job did not succeed: " + job);
        var node = LeyLinesApi.forLevel(event.getServer().overworld()).power();
        long after = node.quoteAt(anchor.getX(), anchor.getY(), anchor.getZ()).orElseThrow().account().currencies().get(AETHER);
        require(after - beforeUnits == 1000 && finished == 1, "Timed conversion amount or completion event differs");
        System.out.println("PLAYER_ENERGY_NATIVE_TICKS_PASS elapsed=" + elapsed + " units=" + (after-beforeUnits));
        timed = null;
        event.getServer().halt(false);
    }

    static void run(ServerStartedEvent event) {
        if (!Boolean.getBoolean("skysleylines.playerEnergyProbe")) return;
        var server = event.getServer();
        var field = LeyLinesApi.forLevel(server.overworld());
        var nexus = field.field().nearestNexus(0, 0, 4096).orElseThrow();
        int x = (int) Math.round(nexus.x()), z = (int) Math.round(nexus.z());
        int y = field.field().sampleColumn(x, z).naturalSurfaceY();
        var node = field.power();
        var power = LeyLinesApi.playerPower(server);
        var player = UUID.randomUUID();
        int[] checks = {0};
        MinecraftForge.EVENT_BUS.addListener((PlayerPowerEvent.Pre pre) -> {
            if (!pre.receipt().consumer().equals(DENY)) return;
            require(node.convertAt(x, y, z, AETHER, MagicAmount.ONE, ACCEPT).status()
                    == PowerResult.Status.REENTRANT, "Nested node write from wallet Pre");
            require(power.setBalance(player, AETHER, 1, ACCEPT).status()
                    == PlayerPowerService.Status.REENTRANT, "Nested wallet write from wallet Pre");
            checks[0]++;
            pre.setCanceled(true);
        });
        MinecraftForge.EVENT_BUS.addListener((NexusTransactionEvent.Pre pre) -> {
            if (!pre.proposed().request().consumer().equals(ACCEPT)) return;
            require(power.setBalance(player, AETHER, 1, ACCEPT).status()
                    == PlayerPowerService.Status.REENTRANT, "Nested wallet write from nexus Pre");
            checks[0]++;
        });
        require(power.configure(player, AETHER, new Settings(true, 4, null), ACCEPT).succeeded(), "Pool configure failed");
        require(power.setBalance(player, AETHER, 4, ACCEPT).succeeded(), "Pool credit failed");
        var before = node.quoteAt(x, y, z).orElseThrow().account();
        require(power.spend(player, AETHER, 4, DENY).status() == PlayerPowerService.Status.CANCELLED, "Pool Pre cancellation ignored");
        require(power.inspect(player).pools().get(AETHER).balance() == 4, "Cancelled spend changed the pool");
        require(node.quoteAt(x, y, z).orElseThrow().account().equals(before), "Nested write changed nexus");
        require(node.convertAt(x, y, z, AETHER, MagicAmount.ONE, ACCEPT).succeeded(), "Outer nexus write failed");
        require(power.inspect(player).pools().get(AETHER).balance() == 4 && checks[0] == 2, "Protection checks were skipped");
        System.out.println("PLAYER_ENERGY_JAVA_PROTECTION_PASS");
        var level = server.overworld();
        level.getChunk(x >> 4, z >> 4);
        level.setChunkForced(x >> 4, z >> 4, true);
        anchor = new net.minecraft.core.BlockPos(x, y, z);
        beforeUnits = node.quoteAt(x,y,z).orElseThrow().account().currencies().get(AETHER);
        MinecraftForge.EVENT_BUS.addListener((PlayerPowerEvent.JobFinished done) -> {
            if (done.job().consumer().equals(ACCEPT) && done.job().operation() == PlayerPowerService.Operation.CONVERT) finished++;
        });
        var submission = power.convert(level, anchor, AETHER, MagicAmount.ONE,
                PlayerPowerService.Timing.duration(10), ACCEPT);
        require(submission.status() == PlayerPowerService.Status.RUNNING, "Native timed conversion rejected: " + submission.status());
        timed = power;
        timedId = submission.jobId().orElseThrow();
    }

    private static PowerRequest.Consumer source(String path) {
        return new PowerRequest.Consumer(ResourceLocation.fromNamespaceAndPath("leyruntimeprobe", path));
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }
}
