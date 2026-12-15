package zone.moddev.mc.skysleylines;

import zone.moddev.mc.skysleylines.integration.kubejs.PackCurrencies;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.TickEvent.ServerTickEvent;
import zone.moddev.mc.skysleylines.server.EnergyOrb;
import zone.moddev.mc.skysleylines.server.PlayerEnergyEvents;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.registries.RegistryObject;

import zone.moddev.mc.skysleylines.core.PlayerEnergyDefaults;
import net.minecraftforge.registries.DeferredRegister;
import zone.moddev.mc.skysleylines.api.LeyLinesApi;
import zone.moddev.mc.skysleylines.item.DowsingRods;
import zone.moddev.mc.skysleylines.item.LeyMeter;
import zone.moddev.mc.skysleylines.network.LeyMeterPayload;
import zone.moddev.mc.skysleylines.network.LeyMeterSignals;
import zone.moddev.mc.skysleylines.network.SpectatorMeterRequest;
import zone.moddev.mc.skysleylines.server.LeyCommands;
import zone.moddev.mc.skysleylines.server.LeyServerContext;
import zone.moddev.mc.skysleylines.server.DowsingUpdates;
import zone.moddev.mc.skysleylines.network.DowsingPayload;
import zone.moddev.mc.skysleylines.network.DowsingSignals;
import zone.moddev.mc.skysleylines.network.VisionPayload;
import zone.moddev.mc.skysleylines.network.VisionSignals;
import zone.moddev.mc.skysleylines.server.VisionUpdates;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.api.distmarker.Dist;
import zone.moddev.mc.skysleylines.network.LeyPackets;

@Mod(SkysLeyLines.MOD_ID)
public final class SkysLeyLines {
    public static final String MOD_ID = "skysleylines";
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, MOD_ID);
    public static final RegistryObject<DowsingRods> DOWSING_RODS = ITEMS.register("dowsing_rods",
            () -> new DowsingRods(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<LeyMeter> LEY_METER = ITEMS.register("ley_meter",
            () -> new LeyMeter(new Item.Properties().stacksTo(1)));

    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, MOD_ID);
    public static final RegistryObject<EntityType<EnergyOrb>> ENERGY_ORB =
            ENTITIES.register("energy_orb", () -> EntityType.Builder.of(EnergyOrb::new, MobCategory.MISC)
                    .sized(0.45F, 0.5F).clientTrackingRange(4).noSummon().noSave().build(MOD_ID + ":energy_orb"));

    public SkysLeyLines(FMLJavaModLoadingContext context) {
        IEventBus bus = context.getModEventBus();
        var container = context;
        LeyPackets.register();
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> zone.moddev.mc.skysleylines.client.DowsingClient.register(bus, context));
        ENTITIES.register(bus);
        ITEMS.register(bus);
        container.registerConfig(ModConfig.Type.COMMON, LeyConfig.SPEC);
        container.registerConfig(ModConfig.Type.SERVER, LeyConfig.SERVER_SPEC);
        bus.addListener(SkysLeyLines::creativeItems);
        bus.addListener((FMLLoadCompleteEvent event) -> event.enqueueWork(() -> {
            PackCurrencies.completeRegistration();
            LeyLinesApi.paradigms().freeze();
            PlayerEnergyDefaults.freeze();
            VisionUpdates.freezeStyles();
        }));
        MinecraftForge.EVENT_BUS.addListener(LeyCommands::register);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, LeyMeter::onBlockUse);
        MinecraftForge.EVENT_BUS.addListener(LeyServerContext::levelLoad);
        MinecraftForge.EVENT_BUS.addListener(LeyServerContext::levelUnload);
        MinecraftForge.EVENT_BUS.addListener(SkysLeyLines::serverStarting);
        MinecraftForge.EVENT_BUS.addListener(SkysLeyLines::serverStopped);
        MinecraftForge.EVENT_BUS.addListener(DowsingUpdates::tick);
        MinecraftForge.EVENT_BUS.addListener(VisionUpdates::tick);
        MinecraftForge.EVENT_BUS.addListener(VisionUpdates::logout);
        MinecraftForge.EVENT_BUS.addListener(VisionUpdates::respawn);
        MinecraftForge.EVENT_BUS.addListener((ServerTickEvent event) -> PlayerEnergyEvents.tick(event));
        MinecraftForge.EVENT_BUS.addListener((LivingDeathEvent event) -> PlayerEnergyEvents.death(event));
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.Clone event) -> PlayerEnergyEvents.clone(event));
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> PlayerEnergyEvents.logout(event));
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent event) -> PlayerEnergyEvents.dimension(event));
        MinecraftForge.EVENT_BUS.addListener((OnDatapackSyncEvent event) -> PlayerEnergyEvents.reload(event));

    }
    private static void creativeItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) event.accept(DOWSING_RODS);
        if (event.getTabKey() == CreativeModeTabs.OP_BLOCKS && event.hasPermissions()) event.accept(LEY_METER);
    }
    private static void serverStarting(ServerStartingEvent event) {
        LeyServerContext.playerEnergy(event.getServer());
    }
    private static void serverStopped(ServerStoppedEvent event) { LeyServerContext.clear(event.getServer()); }
}
