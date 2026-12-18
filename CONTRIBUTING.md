# Contributing to FrostClient

Thanks for helping out! FrostClient is a free, open-source Minecraft 1.8.9 PvP client, and contributions of any size are welcome: bug reports, new mods, fixes, and ports.

## Ways to help

- **Report a bug or crash.** [Open an issue](https://github.com/QuiteFrosty/FrostClient/issues/new/choose) and attach your `latest.log` or crash report.
- **Suggest a feature.** Use the feature request template. [ROADMAP.md](ROADMAP.md) lists what's already planned.
- **Send code.** See below. Porting the **1.7.10** and **1.12.2** folders to match the 1.8.9 FrostClient code is one of the biggest ways to help right now.

## Making a change

1. Fork the repo and create a branch from `develop`.
2. Set up the workspace (see [Workspace Setup](README.md#workspace-setup)). You need **JDK 8**.
3. Make your change in `1.8.9/cloudclient` unless you're working on a port.
4. Build with `gradlew build`, then test the jar in a real Minecraft 1.8.9 + Forge instance. A passing build doesn't prove a mixin applies, so the game has to actually launch.
5. Open a pull request into **`develop`** and fill in the template.

CI builds every pull request automatically. It has to pass before merging.

## Code guidelines

These keep FrostClient compatible with other Forge mods (see the [Mixin rules in the roadmap](ROADMAP.md#4-mixin-architecture--mod-compatibility-standards)):

- **Don't use `@Overwrite`.** Use `@Inject` or `@Redirect` hooks instead.
- **Guard every hook behind its mod's toggle**, so turning a mod off fully disables its code.
- **Only `@Shadow` fields declared on the target class itself.** For inherited fields such as `Entity.posX` on `EntityFX`, cast to the superclass instead. Shadowing an inherited field compiles, but crashes at launch.
- New mods go in `feature/mod/impl/` and get registered in `ModManager`. Give each one an icon at `assets/frostclient/icon/button/button/<modname>.png`.
- Settings are saved by name, so renaming a mod or setting resets it for existing users. Avoid renaming unless you have to.
- Follow the existing code style, and keep each pull request focused on one change.

## Releasing (maintainers)

Releases are automatic:

1. Bump `version` in `1.8.9/cloudclient/build.gradle` and `modVersion` in `Frost.java`.
2. Add a `## X.Y.Z (1.8.9)` section at the top of [CHANGELOG.md](CHANGELOG.md).
3. Merge into `develop`.

The **Release FrostClient** workflow then builds the jar, tags `vX.Y.Z`, and publishes a GitHub Release with the jar attached and that changelog section as the notes. A version with a suffix, like `1.6.0-beta.1`, is published as a pre-release. To release an **older** commit, push its tag yourself first (`git tag vX.Y.Z <commit>` and `git push origin vX.Y.Z`), then run **Actions → Release FrostClient → Run workflow** with that tag. GitHub won't let the workflow create tags on older commits itself, because their workflow files differ from today's. Releases are immutable, so don't publish one by hand without its jar: no file can be attached once it's published.

## License

By contributing, you agree your contribution is licensed under the [GNU LGPL v3.0](LESSER.LICENSE), the same as the rest of the project.
