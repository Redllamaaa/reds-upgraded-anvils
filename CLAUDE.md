# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

A Fabric-only Minecraft mod (MC `26.3`, Java 25) that merges two mods into one jar under mod id `easyanvils`:

- **Easy Anvils** (`fuzs.easyanvils`, by Fuzs): anvils that store items, fairer costs, formatted renames. Built on Puzzles Lib.
- **RP Renames** (`com.hiword9.rprenames`): client-side anvil UI listing resource-pack renames (CIT / CEM / item-model `select` cases) as clickable buttons, plus a creative tab.

Versions of MC, loader, Fabric API, Puzzles Lib and optional deps live in `gradle.properties`; `mod.version` there is the release version.

## Commands

```bash
./gradlew build          # compile + jar (build/libs/)
./gradlew runClient      # dev client (run dir: ./run)
./gradlew runServer
```

There is no test suite. Verify changes by building and running the client.

## Architecture

### Entry points (`src/main/resources/fabric.mod.json`)
- `main`: `fuzs.easyanvils.fabric.EasyAnvilsFabric` → Puzzles Lib `ModConstructor.construct(..., EasyAnvils::new)`.
- `client`: `EasyAnvilsFabricClient` constructs `EasyAnvilsClient` **and** manually calls `new RPRenamesFabric().onInitializeClient()`. RP Renames has no entrypoint of its own; its init runs from here.
- `modmenu`: RP Renames' config screen (YACL, optional / `compileOnly`).

### Easy Anvils (`fuzs.easyanvils`)
- Nearly everything lives in `common/`; `fabric/` holds only the entrypoints. The mod is Fabric-only, so don't reintroduce a loader-abstraction layer.
- Configs (`ClientConfig`, `ServerConfig`) are Puzzles Lib / Forge Config API Port configs.
- Anvil logic: `ModAnvilMenu` replaces vanilla's menu; `world/inventory/state/` abstracts built-in vs vanilla anvil behaviour. `AnvilWithInventoryBlock` + `AnvilRenderer` store and render items on the block.
- Client UI: `client/gui/screens/inventory/ModAnvilScreen` with `FormattableEditBox` for formatted names. Rename and repair results are synced via `network/` messages.
- Access widening: `src/main/resources/easyanvils.classtweaker`.

### RP Renames (`com.hiword9.rprenames`)
- `api/core` and `api/ext`: `Rename`, the `Parser` interface, rename capability interfaces and renderers.
- `mod/impl`: concrete renames (`CITRename`, `CEMRename`, `ItemModelRename`) and `UpdatableRenamesManager` (the single rename store; it holds the parsers), registered as a client resource reload listener (runs after vanilla) to rebuild the rename list when packs reload.
- `mod/gui` + `mod/mixin`: the rename panel is injected into anvil screens by mixins. `AnvilScreenMixin` implements `RPRAnvilScreen`; `EasyAnvilsModAnvilScreenMixin` hooks Easy Anvils' `ModAnvilScreen` (`subInit`, `onNameChanged`, `slotChanged`). **Renaming or changing those `ModAnvilScreen` methods breaks the integration.** Mixins use `defaultRequire: 1`, so a missed target crashes at startup.
- The built-in resource packs under `src/main/resources/resourcepacks/` (vanillish, default_dark_mode, high_contrasted) are registered against the `easyanvils` mod container.
- `MergedItemModelsIntegration` targets the optional `mim` mod (`compileOnly`).

### Resources
- `src/generated/resources` is added as a resource source dir and committed (`en_us.json` for `easyanvils`). There is no datagen; edit it by hand like the other translations and `rprenames` assets under `src/main/resources`.
- `fabric.mod.json` gets `${version}` / `${minecraft_version}` expanded by `processResources`.

## Releases

`CHANGELOG.md` follows Keep a Changelog with headings like `## [v26.3.1-mc26.3.x] - YYYY-MM-DD`; release commits are `release vX.Y.Z` and bump `mod.version` in `gradle.properties`.
