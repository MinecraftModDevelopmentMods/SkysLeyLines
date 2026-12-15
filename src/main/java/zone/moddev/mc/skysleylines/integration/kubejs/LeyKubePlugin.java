package zone.moddev.mc.skysleylines.integration.kubejs;

import dev.latvian.mods.kubejs.KubeJSPlugin;

import net.minecraftforge.common.MinecraftForge;
import dev.latvian.mods.kubejs.script.BindingsEvent;

/** Loaded by KubeJS when present. The ordinary mod entry point does not link to this class. */
public final class LeyKubePlugin extends KubeJSPlugin {
    @Override
    public void init() {
        MinecraftForge.EVENT_BUS.addListener(LeyKubeEvents::changed);
        MinecraftForge.EVENT_BUS.addListener(LeyKubeEvents::finished);
    }

    @Override
    public void registerEvents() {
        LeyKubeEvents.GROUP.register();
    }

    @Override
    public void registerBindings(BindingsEvent bindings) {
        switch (bindings.getType()) {
            case STARTUP -> bindings.add("LeyLines", new PackCurrencies());
            case SERVER -> bindings.add("LeyLines", new LeyServerScripts());
            default -> { }
        }
    }
}
