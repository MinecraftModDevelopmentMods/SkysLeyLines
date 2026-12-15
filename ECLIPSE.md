# Eclipse setup — Forge 1.20.1

Use `D:\MinecraftMineralogy\skysleylines 1201` as the Eclipse workspace and import
its inner `SkysLeyLines` folder as an existing Gradle project. The project name
is **SkysLeyLines**. Keep the NeoForge checkout in its separate workspace.

In **Properties → Gradle**, override workspace settings for this project:

- Gradle wrapper **8.8**.
- Java home: a full **Java 17** JDK.
- Gradle user home: `D:\GradleCaches\skysleylines-1201` for the prepared local build.

The current local JDK is
`D:\GradleCaches\minecraft-mods-shared\jdks\eclipse_adoptium-17-amd64-windows.2`.
Other computers can use their own Java 17 installation and Gradle cache.

Refresh the Gradle project, then run `genEclipseRuns`, `eclipse` and
`verifyEclipseProductionClasspath`. The generated **runClient** and **runServer**
group launches prepare their inputs before launching Forge. The Gradle Tasks view
also provides `runClient` and `runServer`. Do not launch the mod entry-point class.

The ordinary Eclipse model contains `src/main/java` and processed
`build/resources/main`, both compiled into `bin/main`. Tests and the disposable
consumers stay out of ordinary launches. The generated `MOD_CLASSES` retains both
classes and resources roots at that merged output so Forge discovers the mod.
The Windows client launch includes the quoted, verified GLFW runtime path.

The generated Java launches have an explicit runtime classpath. Forge's bootstrap,
game libraries and Mixin all come from the same generated setup. KubeJS and Rhino
remain available to the editor for compiling the optional integration, and stay
out of the ordinary launch. Gradle refresh regenerates the launches as well.

If a launch reports that `fmlloader` reads more than one `org.spongepowered.mixin`
module, regenerate the Eclipse setup with the commands below. This can happen when
an older launch points at one Gradle cache and Eclipse has refreshed its default
project classpath from another. Keep the explicit launch classpath; don't replace
it with the default project classpath or copy an old launch from another checkout.

```powershell
$env:JAVA_HOME='D:\GradleCaches\minecraft-mods-shared\jdks\eclipse_adoptium-17-amd64-windows.2'
$env:GRADLE_USER_HOME='D:\GradleCaches\skysleylines-1201'
.\gradlew.bat genEclipseRuns eclipse verifyEclipseProductionClasspath --max-workers=2
.\scripts\Verify-EclipseModel.ps1
```

If the checkout moves, regenerate the launches. A clean build can remove launch
inputs; the group launch's preparation step recreates them. Keep one Gradle process
at a time against this project and cache, including Eclipse Gradle synchronization.
