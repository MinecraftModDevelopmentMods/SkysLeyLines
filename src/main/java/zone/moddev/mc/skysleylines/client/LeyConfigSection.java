package zone.moddev.mc.skysleylines.client;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.ForgeConfigSpec;
import zone.moddev.mc.skysleylines.LeyConfig;

/** Paged Forge config editor. Changes are staged; only an integrated server can be edited. */
final class LeyConfigSection extends Screen {
    private record Row(String key, ForgeConfigSpec.ConfigValue<?> value, ForgeConfigSpec.ValueSpec spec) {}
    private final Screen parent;
    private final Map<String, String> edits = new LinkedHashMap<>();
    private final List<Row> visible = new ArrayList<>();
    private boolean server;
    private int page;
    private Button apply;

    LeyConfigSection(Screen parent) {
        super(Component.translatable("skysleylines.configuration.title"));
        this.parent = parent;
    }
    private boolean localServer() { return minecraft.hasSingleplayerServer() && LeyConfig.SERVER_SPEC.isLoaded(); }
    private int rowsPerPage() { return Math.max(1, (height - 110) / 32); }
    private static List<Row> rows(boolean server) {
        var spec = server ? LeyConfig.SERVER_SPEC : LeyConfig.SPEC;
        List<Row> rows = new ArrayList<>();
        spec.getValues().valueMap().forEach((key, value) -> rows.add(new Row(key,
                (ForgeConfigSpec.ConfigValue<?>) value, spec.getSpec().get(key))));
        return rows;
    }
    @Override protected void init() {
        var all = rows(server);
        int size = rowsPerPage();
        page = Math.min(page, (all.size() - 1) / size);
        visible.clear();
        visible.addAll(all.subList(page * size, Math.min(all.size(), (page + 1) * size)));
        addRenderableWidget(Button.builder(section(false), button -> { server = false; page = 0; rebuildWidgets(); })
                .bounds(width / 2 - 154, 28, 152, 20).build());
        var serverButton = addRenderableWidget(Button.builder(section(true), button -> { server = true; page = 0; rebuildWidgets(); })
                .bounds(width / 2 + 2, 28, 152, 20).build());
        serverButton.active = localServer();
        if (!serverButton.active) serverButton.setTooltip(Tooltip.create(Component.translatable("config.skysleylines.local_server")));
        for (int index = 0; index < visible.size(); index++) {
            Row row = visible.get(index);
            String key = (server ? "server:" : "common:") + row.key();
            String value = edits.computeIfAbsent(key, unused -> String.valueOf(row.value().get()));
            int y = 62 + index * 32;
            var tooltip = Tooltip.create(Component.translatable("config.skysleylines." + row.key() + ".tooltip"));
            if (row.key().equals(LeyConfig.VISION_STYLE_KEY)) {
                var button = Button.builder(style(value), pressed -> {
                    int next = (LeyConfig.VISION_STYLES.indexOf(edits.get(key)) + 1) % LeyConfig.VISION_STYLES.size();
                    edits.put(key, LeyConfig.VISION_STYLES.get(next));
                    pressed.setMessage(style(edits.get(key)));
                    validate();
                }).bounds(width / 2 + 36, y, 118, 20).build();
                button.setTooltip(tooltip);
                addRenderableWidget(button);
            } else {
                var input = new EditBox(font, width / 2 + 36, y, 118, 20, Component.translatable("config.skysleylines." + row.key()));
                input.setMaxLength(32);
                input.setValue(value);
                input.setTooltip(tooltip);
                input.setResponder(text -> { edits.put(key, text); input.setTextColor(valid(row, text) ? 0xffffff : 0xff7777); validate(); });
                addRenderableWidget(input);
            }
        }
        var previous = addRenderableWidget(Button.builder(Component.literal("<"), button -> { page--; rebuildWidgets(); })
                .bounds(width / 2 - 154, height - 31, 24, 20).build());
        previous.active = page > 0;
        var next = addRenderableWidget(Button.builder(Component.literal(">"), button -> { page++; rebuildWidgets(); })
                .bounds(width / 2 - 126, height - 31, 24, 20).build());
        next.active = (page + 1) * size < all.size();
        apply = addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> save())
                .bounds(width / 2 - 72, height - 31, 106, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), button -> onClose())
                .bounds(width / 2 + 40, height - 31, 114, 20).build());
        validate();
    }
    private static Component style(String value) { return Component.translatable("config.skysleylines.style." + value); }
    private static Component section(boolean server) {
        return Component.translatable("skysleylines.configuration.section.skysleylines." + (server ? "server" : "common") + ".toml");
    }
    private static Object parse(Row row, String text) {
        if (row.key().equals(LeyConfig.RECHARGE_OVERRIDE_KEY) || row.value().getDefault() instanceof Integer) return Integer.valueOf(text);
        if (row.value().getDefault() instanceof Double) return Double.valueOf(text);
        return text;
    }
    private static boolean valid(Row row, String text) {
        try {
            Object value = parse(row, text);
            if (row.key().equals(LeyConfig.RECHARGE_OVERRIDE_KEY)) return LeyConfig.validRechargeOverride((Integer) value);
            if (row.key().equals(LeyConfig.CAPACITY_MULTIPLIER_KEY)) return LeyConfig.validCapacityMultiplier((Double) value);
            return row.spec().test(value);
        } catch (NumberFormatException invalid) { return false; }
    }
    private boolean validAll() {
        for (boolean type : new boolean[]{false, true}) for (Row row : rows(type)) {
            String text = edits.get((type ? "server:" : "common:") + row.key());
            if (text != null && !valid(row, text)) return false;
        }
        return true;
    }
    private void validate() { if (apply != null) apply.active = validAll(); }
    @SuppressWarnings("unchecked")
    private void save() {
        if (!validAll()) return;
        for (boolean type : new boolean[]{false, true}) {
            if (type && !localServer()) continue;
            var spec = type ? LeyConfig.SERVER_SPEC : LeyConfig.SPEC;
            for (Row row : rows(type)) {
                String text = edits.get((type ? "server:" : "common:") + row.key());
                if (text != null) ((ForgeConfigSpec.ConfigValue<Object>) row.value()).set(parse(row, text));
            }
            spec.save();
        }
        onClose();
    }
    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partial) {
        renderBackground(graphics);
        graphics.drawCenteredString(font, title, width / 2, 10, 0xffffff);
        for (int index = 0; index < visible.size(); index++) graphics.drawString(font,
                Component.translatable("config.skysleylines." + visible.get(index).key()), width / 2 - 154, 68 + index * 32, 0xffffff);
        super.render(graphics, mouseX, mouseY, partial);
    }
    @Override public void onClose() { minecraft.setScreen(parent); }
}
