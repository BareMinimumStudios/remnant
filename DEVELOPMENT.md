# Remnant development

Minecraft 1.20.1 supports Fabric and Forge. Minecraft 1.21.1 and the 26.x targets support Fabric and NeoForge.

## Requirements

- Run Gradle with Java 21. Install JDK 17 for 1.20.1, JDK 21 for 1.21.1 and JDK 25 for 26.x.
- Python 3.11 or newer for release staging
- Gradle through the checked-in wrapper
- IntelliJ IDEA for the smoothest multi-loader workflow

## Building Minecraft 1.20.1

Use `./scripts/build.ps1 -Minecraft 1.20.1` or `MINECRAFT_TARGET=1.20.1 bash scripts/build.sh`. Both commands stage Fabric and Forge in `build/release/1.20.1/3.1.0/` and create local Maven modules in `build/repository`.

For Gradle alone, run `./gradlew "-PminecraftTarget=1.20.1" build`. This selects `legacy.gradle.kts`, which adapts saved data and NBT calls from the shared sources under `src/main/kotlin`. Edit the shared files or the Forge entrypoint in `src/forge/1.20.1`. Gradle regenerates `build/legacy/generated` on the next build.

## Common tasks

```bash
./gradlew clean build
./gradlew -p modern -PminecraftTarget=26.4.1 build
python scripts/prepare_release.py --minecraft all
```

MixinMCP's Gradle companion is included in the project for dependency-source indexing:

```bash
./gradlew genDependencySources
```

The first run can take a while because dependencies without published source jars are decompiled and cached. Later runs reuse that cache.

## Modern command checks

Run `./gradlew -p modern "-PminecraftTarget=26.4.1" build commandTest` for each of `26.3`, `26.4` and `26.4.1`. The command tests run separately for the Fabric and NeoForge outputs. They bootstrap the vanilla Minecraft command system, with a simulated server, one online player and one cached player. They check access, subcommands, player names, UUIDs and ledger keys. Minecraft 26.4 and 26.4.1 use the game's suggestion tree.

These checks do not launch either mod loader. For an in-game check, use an operator account to try `/remnant keys` and tab completion after `/remnant list name ` and `/remnant get uuid `. Check a non-operator account as well.

## Gradle compatibility

Use the checked-in Gradle 9.9.4 wrapper. Cloche 0.18.10 registers the loader JARs through the deprecated `archives` configuration, uses an unsupported enum for its `includeState` attribute, and reads an injected `Project` during Fabric dependency resolution. Gradle 10 makes all three warnings errors. Cloche 0.19.14 still contains the archive registration and the unsupported attribute type.

The Kotlin Gradle plugin also calls `Configuration.setVisible(boolean)`, which Gradle schedules for removal in Gradle 11.

## IntelliJ + MixinMCP

For Minecraft-aware MCP tooling, install [MixinMCP](https://github.com/muon-rw/MixinMCP) in IntelliJ IDEA 2026.2 or newer and enable IntelliJ's built-in MCP Server under **Settings → Tools → MCP Server**.

The Gradle side of MixinMCP is already applied by this repository. The project also uses a 4 GB Gradle heap and keeps Gradle parallel execution disabled because large Vineflower decompilation jobs can otherwise become memory-heavy.

MixinMCP 1.5.0 automatically follows the standard `compileClasspath`. Cloche also creates loader-specific target classpaths, so a target-only third-party jar without published sources may need to be added explicitly until MixinMCP gains first-class Cloche discovery:

```bash
./gradlew genDependencySources --jar path/to/mod.jar
```

For a persistent local jar, use MixinMCP's `extraJars` configuration instead of committing decompiled output.

## One working copy

Keep IntelliJ, Codex/ChatGPT desktop, Git, and Gradle pointed at the same local repository. Do not maintain a second mirrored source folder or file-watcher copy. External edits can be picked up by IntelliJ with a VFS refresh or Gradle sync, and MixinMCP exposes project/classpath state directly through the IDE MCP server.

## Before pushing

Run:

```bash
./gradlew clean build --stacktrace --warning-mode all
```

If build scripts or dependencies changed, also run:

```bash
./gradlew genDependencySources
```

Do not commit `.idea`, `.gradle`, `build`, run directories, crash reports, or MixinMCP's generated cache state.
