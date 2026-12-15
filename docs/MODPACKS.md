# Pack maker guide — Forge 1.21.1

Ship `config/skysleylines-common.toml` for new-world layout, base capacity and base recharge. Ship `defaultconfigs/skysleylines-server.toml` for the default vision style, recharge override and nexus capacity multiplier. Put a copy in `<world>/serverconfig/` to tune one world. Reopen the world to apply capacity and recharge changes. The Ley Meter shows the effective capacity and refill time; `/skysleylines profile` shows the saved and effective settings.

Use the player-energy policy files to layer server defaults, datapack rules and world overrides. Child mods decide which players unlock each pool. See [configuration](CONFIGURATION.md), [player energy](PLAYER_ENERGY.md) and [operator commands](SERVER_GUIDE.md).

## Scripting availability

KubeJS has no published Forge 1.21.1 build. This artifact contains no KubeJS plugin or dependency. For scripted packs use the supported Forge 1.20.1 or NeoForge 1.21.1 branch and matching KubeJS version. The [other-loader scripting reference](reference/KUBEJS-OTHER-LOADERS.md) documents that integration; those scripts do not run on this branch.

The Java event API remains available for protection, pool-change and job-completion handlers. A child mod can implement progression and commands without scripting. See the [Java quick start](INTEGRATION.md).

## Recipes and quests

The dowsing rod recipe is `skysleylines:dowsing_rods`. A data pack can replace `data/skysleylines/recipe/dowsing_rods.json`. This target uses the singular `recipe` directory and the `id` key in recipe results. Give rods as a quest reward with `/give @s skysleylines:dowsing_rods`; unlock vision or pools through a matching child mod. The operator-only meter is `/give @s skysleylines:ley_meter` and has no crafting recipe.

Claims and quest integrations should use the existing cancellable transaction events and server-thread APIs. Inspection is read-only and does not create an account or load chunks. Test balance, capacity, recovery and restart changes on a copy of the pack world before distributing defaults.
