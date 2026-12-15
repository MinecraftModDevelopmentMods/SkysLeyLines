# Local development

**Forge 1.21.1:** KubeJS has no published build for this loader/version. Any KubeJS sections below are reference material for the supported Forge 1.20.1 and NeoForge 1.21.1 branches. This JAR ships no KubeJS plugin. Java APIs, server config, policy datapacks and commands remain available.


Target: Minecraft 1.21.1, Forge 52.1.21, Java 21, ForgeGradle 7.0.34 and Gradle 9.3.1.
The scaffold uses the official Forge 52.1.21 MDK. The source is accepted Forge 1.20.1 commit `374c0684146a503a2291b5641408c0075bb54c2a`,
with native Minecraft API references from NeoForge `dc622e5`.
This first Forge candidate remains local pending a user test.

```powershell
$env:JAVA_HOME='D:\GradleCaches\minecraft-mods-shared\jdks\microsoft-21-amd64-windows.2'
$env:GRADLE_USER_HOME='D:\GradleCaches\minecraft-mods-shared'
.\gradlew.bat clean --no-daemon
.\gradlew.bat build javadoc verifyArtifacts runtimeProbeJar worldgenProbeJar genEclipseRuns eclipse verifyEclipseProductionClasspath --max-workers=2
.\scripts\Verify-EclipseModel.ps1
```

Use your own full Java 21 JDK and cache on another computer. Run one Gradle task at
a time against a checkout/cache. See the repository's [Eclipse guide](../ECLIPSE.md).
The generated launches discover production classes/resources in `bin/main`.
Their explicit runtime entries use Forge's generated Minecraft classpath, keeping
bootstrap and game libraries in one cache even when Buildship refreshes the editor
model from another. Tests and unsupported scripting sources stay out of ordinary runs.
`verifyEclipseProductionClasspath` checks both launches and their bootstrap paths;
`scripts/Invoke-EclipseLaunch.py` exercises those actual Java launch settings in a
disposable directory, independently of Gradle's runClient classpath.
`verifyArtifacts` audits the ordinary JAR and bundled guides; it is
included in `check`. Tests and probe consumers never enter that JAR.

`runtimeProbeJar` builds a separate Java consumer for disposable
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

KubeJS is not published for Forge 1.21.1. The unsupported plugin reference under
`src/unsupportedKubejs` is outside every source set and artifact. No scripting
runtime is resolved, compiled or launched for this target.

Public guides in `docs/` ship at `META-INF/skysleylines/docs/`; this development note
does not. Keep target-specific imports, dependency coordinates, recipe paths and
config locations correct. Historical release pages describe the NeoForge lineage.

Forge 1.21.1 references:

- https://docs.minecraftforge.net/en/1.21.x/gettingstarted/
- https://docs.minecraftforge.net/en/1.21.x/networking/simpleimpl/
- https://docs.minecraftforge.net/en/1.21.x/datastorage/saveddata/
- https://docs.minecraftforge.net/en/1.21.x/misc/config/

The port preserves Java API 2, layout 1 and ledger schemas 1–6. The native Forge
transport uses integer protocol `12101104` (target 1.21.1, payload layout 4) and
requires matching client/server protocol. Forge 52 uses official runtime names;
the ordinary JAR needs no reobfuscation. Tests of ledger compatibility do not
claim compatibility between arbitrary Minecraft world versions. Use disposable
copies for world upgrades and keep the original save untouched.
