# Sky's Ley Lines 0.5.6 — Forge 1.21.1

Version `0.5.6.121011` targets Minecraft 1.21.1, Forge 52.1.21 and Java 21. This port stays local pending a test of the exact candidate. Future publication is at Release level.

The Java API stays at 2, the seeded layout at 1 and ledger schemas at 1–6. Matching Forge clients and servers use native protocol integer `12101104`, representing this target and payload layout 4. Use this branch's ordinary JAR on both sides; a NeoForge JAR is a separate loader build.

The field, shared nexus currencies, personal pools, timed conversions and transfers, recovery, staged nexus pins, operator meter, paired dowsing and four vision styles carry across. Config and layered player-energy policy files remain available. Neither example gameplay mod is included or ported by this library artifact.

KubeJS has no published Forge 1.21.1 build. The KubeJS plugin is excluded from this target. The matching Forge 1.20.1 and NeoForge 1.21.1 branches continue to offer that integration; see the [scripting reference](reference/KUBEJS-OTHER-LOADERS.md).

See the [server guide](SERVER_GUIDE.md), [Java quick start](INTEGRATION.md), [worldgen and pins](WORLDGEN_AND_PINS.md), [player energy](PLAYER_ENERGY.md) and [pack maker guide](MODPACKS.md). The public guides are bundled in the ordinary JAR at `META-INF/skysleylines/docs/`.
