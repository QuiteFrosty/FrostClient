# Changelog

## Unreleased (1.8.9)

### Fixed
- The title screen, HUD editor and mod menu now show the **Frost snowflake logo**. They still showed CloudClient's cloud.
- The **mod menu no longer gets cut off** at larger GUI scales or on smaller windows (for example GUI scale Auto at 854×480 or 1080p). It now shrinks just enough to fit on screen.

## 1.5.1 (1.8.9)

### Changed
- **AutoGG now says gg when a minigame ends** on Hypixel and similar servers, not only when you die. It watches for the end-of-game summary ("1st Killer -", "Winner:", "Winning Team -" and so on).
- New **Send On** setting: Game End (the default), Death, or Both.
- New **Delay** setting: how long to wait before sending, 1 second by default.
- Sends once per game, even though each summary has several matching lines. Players typing "Winner:" in chat won't set it off either.

### Fixed
- **Settings now load more reliably.** They used to be matched by their position in a list, so adding or reordering a mod in an update could apply your settings to the wrong mod, or crash on launch. They're now matched by name. Configs saved by older versions still load.
- AutoGG's custom message (and any other text box setting) is now saved between restarts. Before, it went back to "gg" every launch.

## 1.5.0 (1.8.9)

### New
- **ParticleCulling**: skips rendering particles outside your field of view, with an adjustable cull angle. Helps FPS in particle-heavy fights.
- **AutoGG**: when the death screen opens, sends a chat message (default "gg") and/or respawns you instantly. Both parts can be toggled on their own.
- **Screenshot**: press F4 (rebindable) to copy a screenshot straight to your clipboard.

### Changed
- The mod is now fully FrostClient internally (mod ID `frostclient`, new package names, assets and mixin config). Before this, only a few menu labels said "Frost".
- Settings now live in `.minecraft/frostclient/`. Your old `.minecraft/cloud/config.json` is copied over automatically the first time you launch, so you keep your setup.
- The version number now comes from one place, so the title screen, window title and mod list always match.

### Fixed
- Fixed a crash on launch caused by ParticleCulling.
- AutoGG's Auto Respawn now closes the death screen too, like the vanilla Respawn button does.
- Screenshot now captures the actual game image. Before, it could copy a black or stale image on GPUs that use framebuffers.
- Fixed the `minVersion` error in the launch log.

### Builds
- Every push builds jars automatically on GitHub Actions. The download no longer includes a `-sources.jar`, which Forge warned about when it ended up in the mods folder.
