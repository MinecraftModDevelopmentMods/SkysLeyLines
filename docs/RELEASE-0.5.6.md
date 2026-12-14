# Sky’s Ley Lines 0.5.6.120011 — local Forge candidate

This is the first Forge 1.20.1 port of Sky’s Ley Lines. It carries the 0.5.6 library features across, including player energy pools, timed transfers, nexus pins, the Ley Meter, four vision styles and optional KubeJS scripting. It is local for testing; publication is a separate step.

## Install or upgrade

- Use Minecraft 1.20.1, Forge 47.4.10 or later in the 47.x line, and Java 17. Install the same Ley Lines build on the server and clients.
- The optional scripting stack targets KubeJS Forge `2001.6.5-build.26`, Rhino Forge `2001.2.2-build.17` and Architectury Forge `9.1.12`. These are separate optional mods, not bundled dependencies. See the [pack maker guide](MODPACKS.md).
- Back up your world before upgrading. The seeded layout is version 1, the Java API is version 2, and the Forge network protocol is `forge-1.20.1-4`. This beta reads the same world ledger schemas as 0.5.5. See [configuration and save compatibility](CONFIGURATION.md) before reopening a world from an older beta.

## If you’re coming from 0.5.4

- Mods can give each player personal pools of converted currency and move energy [instantly or over time](PLAYER_ENERGY.md). Pack makers can configure pools and jobs with KubeJS, including what happens to player energy on death.
- Structure mods can [query nexuses in a chunk](WORLDGEN_AND_PINS.md) during world generation. Operators can stage named nexuses and retire or recover old pins.
- Nexus capacity defaults to 1% of its base value. Use the [server capacity multiplier](CONFIGURATION.md) to change it and reopen the world.

See the [documentation index](README.md) and the [list of supported languages](RELEASE-0.5.4.md).

The ley ledger retains schemas 1–6, seeded layout 1 and Java API 2. That does not make Minecraft 1.21 worlds safe to downgrade: create a fresh 1.20.1 world for this port. Back up saves before changing versions.
