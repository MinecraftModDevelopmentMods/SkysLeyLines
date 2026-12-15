# KubeJS reference for other loader branches

This page describes the supported Forge **1.20.1** integration. The NeoForge 1.21.1 branch supports KubeJS 2101. It is not available in Forge 1.21.1. Use the matching loader branch and its matching JAR.

# Pack maker guide

For Forge 1.20.1, ship `config/skysleylines-common.toml` for new-world layout, base capacity, and base recharge. Ship `defaultconfigs/skysleylines-server.toml` for the default vision style, recharge override, and nexus capacity multiplier. An operator can place a copy in `<world>/serverconfig/` to tune one world. Reopen the world to apply capacity and recharge changes. The Ley Meter shows the effective capacity and refill time for the nexus you inspect. Use `/skysleylines profile` to check the world settings. See [configuration and save compatibility](CONFIGURATION.md).

From 0.5.5 you can configure player pools and react to balance and job events. See the [player energy guide](PLAYER_ENERGY.md) for examples and policy files.

## KubeJS

The optional scripting bridge uses the Forge 1.20.1 stack. See [the release guide](RELEASE-0.5.6.md) for tested KubeJS and Rhino builds. Put these scripts on the server, or in the instance for single-player packs.

Save this as `kubejs/startup_scripts/ley_currency.js` and restart the game or dedicated server.

```js
StartupEvents.init(() => {
  LeyLines.registerCurrency('kubejs:survey_aether', '1000')
})
```

Save this as `kubejs/server_scripts/ley_survey.js`. Aim into the air near a nexus and right-click with an amethyst shard in your main hand to convert raw magic. Right-click with a spyglass to spend the currency on a minute of Crackle vision.

```js
ItemEvents.rightClicked('minecraft:amethyst_shard', event => {
  if (event.hand.name() !== 'MAIN_HAND') return
  const player = event.player
  const pos = player.blockPosition()
  const result = LeyLines.convertAt(player.serverLevel(), pos.x, pos.y, pos.z,
    'kubejs:survey_aether', '5', 'kubejs:survey_converter', player)
  player.tell('Ley conversion: ' + result.get('status'))
})

ItemEvents.rightClicked('minecraft:spyglass', event => {
  if (event.hand.name() !== 'MAIN_HAND') return
  const player = event.player
  const pos = player.blockPosition()
  const result = LeyLines.spendAt(player.serverLevel(), pos.x, pos.y, pos.z,
    'kubejs:survey_aether', '1000', 'kubejs:survey_vision', player)
  if (result.get('succeeded')) {
    LeyLines.grantVision(player, 'kubejs:survey_vision', 20 * 60, 'skysleylines:crackle')
    event.cancel()
  } else {
    player.tell('Ley payment: ' + result.get('status'))
  }
})
```

| Scope | Method |
| --- | --- |
| Startup | `registerCurrency(id, unitsPerRaw)` |
| Server | `inspectAt(level, x, y, z)` |
| Server | `convertAt(level, x, y, z, currency, raw, consumer[, actor])` |
| Server | `spendAt(level, x, y, z, currency, units, consumer[, actor])` |
| Server | `returnToRawAt(level, x, y, z, currency, units, consumer[, actor])` |
| Server | `grantVision(player, source, durationTicks[, style])` |
| Server | `revokeVision(player, source)` |

Startup registration takes a unique `kubejs:` currency ID and a positive exact rate string. For a transaction, use a namespaced consumer ID and pass the responsible player when there is one. The script owns gameplay permissions and should apply rewards only after payment succeeds. Omit the vision style to use the server default. See the [public API reference](API.md#convert-spend-and-return) for transaction result codes.

Inspection is read-only. The result has the sample’s `dimension`, `x`, `y`, `z`, and `active` flag, plus `naturalStrength`, `lineStrength`, `nexusStrength`, `verticalFactor`, and `dimensionalResistance`. An active field can have no eligible nexus, in which case `account` is null.

The account has `nexus` (its stable ID), `strength` (its intrinsic strength), `rechargeTicks` (effective full refill time), and `balance`. Since 0.5.6 it also gives the nexus centre as `x` and `z`. If the account belongs to an active [authored pin](WORLDGEN_AND_PINS.md), it includes `pinId` and `authoredY`. For a seeded nexus those keys are absent, so `account.get('pinId')` returns null.

A balance has `raw`, `total`, `capacity` (after applying the world’s multiplier), `tick`, and a `currencies` map keyed by ID. Each currency row has `units`, `unitsPerRaw`, and `active`. Transactions return `succeeded` and `status`. Success adds `nexus`, `revision`, `before`, and `after`. Use map `get` calls to read fields. Balances, ticks and revisions that can exceed JavaScript integer precision are strings. Supply amounts as strings, for example `"1000"` or `"3/2"` for raw magic or rates.

Use `/reload` for server script changes. Restart the entire process for startup definitions. A world keeps its saved rates when a pack changes a definition. Use the [rate migration commands](CONFIGURATION.md) to apply changed rates. Removing a definition or the KubeJS mod marks the retained currency inactive until the same ID returns.

## Recipes and quests

The dowsing rod recipe ID and item ID are both `skysleylines:dowsing_rods`. To put rods behind a pack milestone, replace the standard recipe using one of these approaches.

```js
ServerEvents.recipes(event => {
  event.remove({ id: 'skysleylines:dowsing_rods' })
  event.shapeless('skysleylines:dowsing_rods', [
    'minecraft:copper_ingot', 'minecraft:copper_ingot',
    'minecraft:stick', 'minecraft:stick', 'minecraft:amethyst_shard'
  ]).id('kubejs:dowsing_rods')
})
```

```zenscript
craftingTable.removeByName(["skysleylines:dowsing_rods"]);
craftingTable.addShapeless("pack_dowsing_rods", <item:skysleylines:dowsing_rods>,
    [<item:minecraft:copper_ingot>, <item:minecraft:copper_ingot>,
     <item:minecraft:stick>, <item:minecraft:stick>, <item:minecraft:amethyst_shard>]);
```

For an FTB Quests discovery quest, use the rod item as an item task or reward. Pair the reward with a short instruction to leave the other hand empty and follow the turning rods. The Ley Meter is a separate operator tool.

[KubeJS recipe guide](https://kubejs.com/wiki/tutorials/recipes/) · [CraftTweaker 1.20.1 crafting table API](https://docs.blamejared.com/1.20.1/en/vanilla/api/recipe/manager/CraftingTableRecipeManager/) · [FTB documentation](https://docs.feed-the-beast.com/)
