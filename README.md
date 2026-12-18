<p align="center">
  <img src="screenshots/FrostLogoV2.png" alt="FrostClient logo" width="200" height="200">
</p>

<h1 align="center">FrostClient</h1>

<p align="center">
  <b>A free, open-source Minecraft 1.8.9 PvP client: lightweight, no telemetry, and built as a Forge mod.</b>
</p>

<p align="center">
  <a href="https://modrinth.com/mod/frost"><img src="https://img.shields.io/modrinth/dt/frost?logo=modrinth&label=Modrinth%20downloads&color=00AF5C" alt="Modrinth downloads"></a>
  <a href="https://modrinth.com/mod/frost"><img src="https://img.shields.io/modrinth/v/frost?logo=modrinth&label=latest" alt="Latest version"></a>
  <a href="https://github.com/QuiteFrosty/FrostClient/actions/workflows/build.yml"><img src="https://github.com/QuiteFrosty/FrostClient/actions/workflows/build.yml/badge.svg" alt="Build status"></a>
  <img src="https://img.shields.io/badge/Minecraft-1.8.9-62B47A" alt="Minecraft 1.8.9">
  <img src="https://img.shields.io/badge/Forge-11.15.1.2318-E04E14" alt="Forge">
  <a href="LESSER.LICENSE"><img src="https://img.shields.io/badge/license-LGPL--3.0-blue" alt="License: LGPL-3.0"></a>
</p>

FrostClient is an open-source **Minecraft PvP client for 1.8.9**, made for Hypixel, Bedwars, Skywars, Duels and other PvP servers. It runs as a normal **Forge mod**, so there's no separate launcher, no account, and no tracking. Drop the jar into your mods folder and play. It's a free, transparent alternative to closed-source clients like Lunar Client and Badlion. It started as a fork of [CloudClient](https://github.com/cloudclientdev/cloudclient).

## Download

- **[Modrinth](https://modrinth.com/mod/frost)** (recommended)
- **[GitHub Releases](https://github.com/QuiteFrosty/FrostClient/releases)**

**Install:** install [Forge 1.8.9](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.8.9.html), put `frostclient-<version>.jar` in your `.minecraft/mods` folder, and launch. In-game, press **Right Shift** (rebindable) or use the pause menu to open the mod menu. FrostClient also works with launchers like Prism and MultiMC.

> ⚠️ Only download FrostClient from the links above. It's always free, and anything sold as "FrostClient premium" is not from this project.

## Features

**PvP & HUD**
Keystrokes · CPS counter · Reach display · Armor status · Potion status · FPS · Ping · Coordinates · Direction · Speed indicator · Server address · Time · Day counter · Scoreboard tweaks · Bossbar · Block info · Toggle Sprint · Toggle Sneak

**Visuals**
Custom crosshair · Motion blur · Fullbright · Zoom · Freelook · Snaplook · Hit color · NoHurtCam · Block overlay · Name tags · 1.7 animations · Particle multiplier · Time changer · Nick hider

**Performance**
**ParticleCulling** skips rendering particles you can't see, for higher FPS in big fights.

**Quality of life**
**AutoGG** says gg automatically when a Hypixel game ends · **Screenshot to clipboard** (F4) · Scroll tooltips · GUI tweaks

**Client**
Dark grid mod menu with search · drag-and-drop **HUD editor** with snapping · all settings saved locally in `.minecraft/frostclient/`

See the [CHANGELOG](CHANGELOG.md) for what's new, and the [ROADMAP](ROADMAP.md) for what's planned.

## Screenshots

| Title screen | In-game HUD |
| --- | --- |
| ![FrostClient title screen](screenshots/title-screen.png) | ![FrostClient in-game HUD with FPS, CPS, ping, coordinates, compass and keystrokes](screenshots/in-game-hud.png) |
| **Mod menu** | **HUD editor** |
| ![FrostClient mod menu](screenshots/mod-menu.png) | ![FrostClient HUD editor](screenshots/hud-editor.png) |

## Version status

| Minecraft | Status |
| --- | --- |
| **1.8.9** | ✅ Active and playable. This is the one to use. |
| 1.7.10 | 🚧 Not ported yet (still stock CloudClient code) |
| 1.12.2 | 🚧 Not ported yet (still stock CloudClient code) |

Help porting 1.7.10 and 1.12.2 is very welcome. See [CONTRIBUTING.md](CONTRIBUTING.md).

## Building from source

You need **JDK 8**.

```
cd 1.8.9/cloudclient
gradlew build
```

The jar is written to `1.8.9/cloudclient/build/libs/`. Every push and pull request is also built automatically by [GitHub Actions](https://github.com/QuiteFrosty/FrostClient/actions/workflows/build.yml), so you can download a jar from any run's **Artifacts**.

### Workspace setup

1. Clone the repository and open `1.8.9/cloudclient` (or another version folder) in a terminal.
2. Generate the IDE workspace:
   - IntelliJ IDEA: `gradlew setupDecompWorkspace idea`
   - Eclipse: `gradlew setupDecompWorkspace eclipse`
3. Open the project in your IDE. Don't import it as a Gradle project.
4. To run with Mixins in the dev environment, add these program arguments:
   ```
   --tweakClass org.spongepowered.asm.launch.MixinTweaker --mixin mixins.frostclient.json
   ```

## Contributing

Bug reports, ideas and pull requests are all welcome. Read [CONTRIBUTING.md](CONTRIBUTING.md) to get started, and report security issues privately as described in [SECURITY.md](SECURITY.md).

## License

FrostClient is licensed under the [GNU Lesser General Public License v3.0](LESSER.LICENSE).

It's a fork of [CloudClient](https://github.com/cloudclientdev/cloudclient) by DupliCAT and includes code from:
- [superblaubeere27](https://github.com/superblaubeere27) (font renderer)
- [LaVache-FR](https://github.com/LaVache-FR) (AnimationUtil)
- [Moulberry](https://github.com/Moulberry) (motion blur)

<sub>Keywords: Minecraft PvP client, 1.8.9 client, Forge mod, Hypixel client, Bedwars, Skywars, Lunar Client alternative, Badlion alternative, open-source Minecraft client, FPS boost, keystrokes, CPS counter.</sub>
