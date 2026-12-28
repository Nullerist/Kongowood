# Credits & Attribution

## Project Maintainer

- **Nullerist** — Project direction, design decisions, review, and in-game acceptance testing.

## AI Collaboration Disclosure

This project was developed with transparent AI-assisted collaboration:
- **ChatGPT** — Technical review, compatibility auditing, release-readiness checks, and planning.
- **Antigravity** — Code implementation, procedural asset scripting, offline verification scripts, and documentation drafting.

Final decisions, licensing stance, and in-game validation belong to **Nullerist**.

## Upstream Projects & Dependencies

No third-party source code, models, textures, sounds, JSON definitions, or compiled JARs are redistributed inside this repository or its built JAR. All upstream dependencies are referenced strictly by public API / mod ID at runtime.

| Project | Authors / Credits (from upstream `mods.toml`) | Verified `mods.toml` License | Official Links |
| --- | --- | --- | --- |
| **SlashBlade: Resharped** (`slashblade`) | Furia, NyMmd-MIT:nyatla, ObjModelImporter:forge, Resharped Code: MMF-Group | `MIT License, Art Resources: All Rights Reserved.` | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/slashblade-resharped) · [Modrinth](https://modrinth.com/mod/slashblade-resharped) · [GitHub](https://github.com/0999312/SlashBlade_Resharped) |
| **The Last Smith: Resharpened** (`last_smith`) | MMF-Group | `MIT License` | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/the-last-smith) · [Modrinth](https://modrinth.com/mod/the-last-smith) · [GitHub](https://github.com/0999312/The-Last-Smith-Resharpened) |
| **Mysterious Mountain Lib** (`mysterious_mountain_lib`) | Syameimaru Zheng | `MIT License` | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/mysterious-mountain-lib) · [Modrinth](https://modrinth.com/mod/mysterious-mountain-lib) |

## Build Tooling (Not Redistributed)

- **Eclipse Compiler for Java (`ecj`) `3.26.0`** (`org.eclipse.jdt:ecj:3.26.0`, Eclipse.org) — fetched externally by users when building locally: `https://repo1.maven.org/maven2/org/eclipse/jdt/ecj/3.26.0/ecj-3.26.0.jar` (verified SHA-256: `AC0BA5876EAF7EBB47749A0D1BE179C51F194B9DD0B875D1C09E1B530F5A2DB5`).
- **Minecraft Forge `47.4.32`** (Minecraft `1.20.1`) — https://files.minecraftforge.net/net/minecraftforge/forge/.

## Original Assets & Code Provenance

- `src/dev/sblegends/*.java`: Original Java code authored for this addon.
- `model.js`, `preview.js`: Original procedural geometry, texture, and rasterization scripts authored for this addon.
- `res/assets/sblegends/model/kongowood.obj`, `res/assets/sblegends/model/kongowood.png`, `res/logo.png`: Generated procedurally from `model.js`; no external meshes or textures were copied.
- `res/data/sblegends/**`: Original recipe, named-blade, and advancement JSONs referencing `last_smith:sagequoia`, `last_smith:slashblade`, and `slashblade:proudsoul_trapezohedron` by ID only.

## Disclaimer

This is an unofficial fan-made expansion and is not affiliated with, endorsed by, or maintained by the *SlashBlade: Resharped*, *The Last Smith*, or *Mysterious Mountain Lib* teams.
