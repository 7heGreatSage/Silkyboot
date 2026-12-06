# SilkyBoot (Fabric 1.21.11)

SilkyBoot prevents Minecraft 1.21.11 from saturating all CPU cores at normal OS priority during startup, eliminating whole-PC micro-stutters, mouse hitching, and audio crackle while the game boots.

## How It Works

1. **Pre-Launch Thread Cap (`max.bg.threads`)**: Before Minecraft initializes its `ForkJoinPool` worker executors, SilkyBoot caps `max.bg.threads` (default: half your logical CPU cores) so the OS, audio drivers, and desktop apps always keep headroom.
2. **Background Worker Priority Lowering**: A zero-overhead boot tuner lowers the priority of `Worker-Main-*`, `Worker-Bootstrap-*`, `IO-Worker-*`, and `Download-*` threads so the OS scheduler preempts them whenever your desktop or audio needs CPU time.
3. **Render Thread Boot Pacing**: Slightly yields the `Render thread` during the splash screen, then restores normal priority as soon as the title screen finishes loading—and shuts down the boot tuner so there is zero in-game overhead.

## Building the Mod JAR

Requires **Java 21** and **Gradle** (or IntelliJ IDEA).

1. Extract this archive and open a terminal inside the folder.
2. If you don't have the Gradle wrapper JAR locally, run `gradle wrapper` (if Gradle is installed) or open the folder in IntelliJ IDEA (it will import `build.gradle` automatically).
3. Run:
   ```bash
   ./gradlew build
   ```
   *(On Windows: `gradlew.bat build`)*
4. Grab the compiled JAR from `build/libs/silkyboot-1.0.0+1.21.11.jar` and drop it into `.minecraft/mods/` alongside Fabric API `0.141.5+1.21.11`.

## Configuration

After first launch, edit `config/silkyboot.json` in your Minecraft folder:

- `maxBackgroundThreads`: Max `Worker-Main` threads (default: half of available CPU cores).
- `workerThreadPriority`: Priority `1..10` for `Worker-Main` / `Worker-Bootstrap` (default: `2`).
- `ioThreadPriority`: Priority `1..10` for `IO-Worker` / `Download` (default: `2`).
- `bootMainThreadPriority`: `Render thread` priority while booting (default: `4`).
- `inGameMainThreadPriority`: `Render thread` priority after title screen loads (default: `5`).
- `bootTunerDurationSeconds`: Maximum seconds the boot tuner stays active (default: `45`).
