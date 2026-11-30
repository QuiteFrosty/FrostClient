# Changelog

## 1.5.1 (1.8.9)

### Changed
- **AutoGG now says gg when a minigame ends** on Hypixel and similar servers, not only when you die. It watches for the end-of-game summary ("1st Killer -", "Winner:", "Winning Team -" and so on).
- New **Send On** setting: Game End (the default), Death, or Both.
- New **Delay** setting: how long to wait before sending, 1 second by default.
- Sends once per game, even though each summary has several matching lines. Players typing "Winner:" in chat won't set it off either.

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
