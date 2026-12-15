# Local development

Target: Minecraft 1.20.1, Forge 47.4.10, Java 17, ForgeGradle 6.0.54 and Gradle 8.8.
The scaffold uses the official Forge 47.4.10 MDK. The feature source is the accepted
NeoForge 0.5.6 release, MMD commit `dc622e5a922122b09fd09e83b74d565db5f41b36`.
This first Forge candidate remains local pending a user test.

```powershell
$env:JAVA_HOME='D:\GradleCaches\minecraft-mods-shared\jdks\eclipse_adoptium-17-amd64-windows.2'
$env:GRADLE_USER_HOME='D:\GradleCaches\skysleylines-1201'
.\gradlew.bat clean --no-daemon
.\gradlew.bat build javadoc verifyArtifacts runtimeProbeJar worldgenProbeJar genEclipseRuns eclipse verifyEclipseProductionClasspath --max-workers=2
.\scripts\Verify-EclipseModel.ps1
```

Use your own full Java 17 JDK and cache on another computer. Run one Gradle task at
a time against a checkout/cache. See the repository's [Eclipse guide](../ECLIPSE.md).
The generated launches discover production classes/resources in `bin/main`.
Their explicit runtime entries use Forge's generated Minecraft classpath, keeping
bootstrap and game libraries in one cache even when Buildship refreshes the editor
model from another. Compile-only KubeJS/Rhino libraries stay out of ordinary runs.
`verifyEclipseProductionClasspath` checks both launches and their bootstrap paths;
`scripts/Invoke-EclipseLaunch.py` exercises those actual Java launch settings in a
disposable directory, independently of Gradle's runClient classpath.
`verifyArtifacts` audits the ordinary reobfuscated JAR and bundled guides; it is
included in `check`. Tests and probe consumers never enter that JAR.

`runtimeProbeJar` builds a separate, reobfuscated Java consumer for disposable
servers. It tests transactions, cancellation, reentrancy, independent paradigms,
read-only inspection, persistence and retained sampler worker reads. The optional
`worldgenProbeJar` registers actual structure placement/start callbacks and a placed
feature. It also runs without Ley Lines. Both are explicitly labelled test mods;
ordinary packaged acceptance must run with only the intended production mods.

The structure consumer supports `ley.structure.mode=export` to save a site oracle,
`ley.structure.mode=control` for precomputed sites, and `ley.structure.mode=both`
for the live API. `ley.structure.bench=true` records state lookup, chunk query, cold
and warm columns, allocations and sampled blocked counts during real generation.
Use fresh worlds with matching seeds, configs, sites and JVM settings. Preserve
failed receipts. Compare structure-start outputs before performance results.

Optional KubeJS uses Forge build `2001.6.5-build.26`, Rhino `2001.2.2-build.17` and
Architectury `9.1.12`. Compile-time dependencies remain optional at runtime. Test
the packaged JAR both without the scripting stack and with startup/server scripts.

Public guides in `docs/` ship at `META-INF/skysleylines/docs/`; this development note
does not. Keep target-specific imports, dependency coordinates, recipe paths and
config locations correct. Historical release pages describe the NeoForge lineage.

Forge 1.20.1 references:

- https://docs.minecraftforge.net/en/1.20.1/gettingstarted/
- https://docs.minecraftforge.net/en/1.20.1/networking/simpleimpl/
- https://docs.minecraftforge.net/en/1.20.1/datastorage/saveddata/
- https://docs.minecraftforge.net/en/1.20.1/misc/config/

The port preserves Java API 2, layout 1 and ledger schemas 1–6. The native Forge
transport uses `forge-1.20.1-4` and checks matching client/server versions. Minecraft
world formats differ: ledger-format tests do not establish that a 1.21 save can be
downgraded to 1.20.1. Always use disposable saves for qualification.
