# Kongowood — SlashBlade Legends

*An unofficial SlashBlade expansion for **Minecraft 1.20.1 (Forge)** featuring **Kongowood**, a defensive endgame blade forged from **Sagequoia** with a unique four-stage Slash Art.*

> **Version**: `1.1.5-alpha` *(candidate — offline-verified; minimal-dependency in-game verification pending)*  
> **Maintainer**: Nullerist  
> **Mod ID**: `sblegends`  
> **License**: All Rights Reserved *(source visibility on GitHub does **not** grant an open-source license; see [LICENSE](LICENSE))*

---

## English

### Overview

**Kongowood** (`sblegends:kongowood`) is a defensive counter-attack endgame katana extending *The Last Smith*'s **Sagequoia** progression line.

- **Base Attack**: `48`
- **Max Durability**: `2031`
- **Innate Enchantments**: `Sharpness VII`, `Smite X`, `Bane of Arthropods VIII`, `Unbreaking XII`
- **Passive Effect**: Grants **Resistance IV** while held unbroken in the **main hand**
- **Slash Art — A Thousand Forgings (`sblegends:thousand_forgings`)**:
  - Proud Soul Cost: `80`
  - Four-stage combo: three knockback-cancelling setup cuts (`0.55×`, `0.65×`, `0.80×`) followed by a smashing finisher (`1.65×`)
  - Raises main-hand Resistance from **IV** to **V** for **2.5 s (50 ticks)** starting on tick 2
- **Dedicated Shaped Recipe (`sblegends:kongowood_shaped`)**: Subclasses `SlashBladeShapedRecipe` and reuses `SlashBladeShapedRecipeSerializer` so Kongowood's four innate enchantment floors are preserved even without third-party enchantment-merge mods
- **Challenge Advancement**: Gold-titled advancement **A Thousand Forgings** branching from `last_smith:sagequoia`
- **Original Assets**: Procedurally generated 3D model (`kongowood.obj`), wood-grain texture (`kongowood.png`), and icon (`logo.png`) via `model.js`

*Promotional in-game screenshots are temporarily deferred.*

### Crafting Recipe

Standard 3×3 crafting table (`data/sblegends/recipes/kongowood.json`):

```text
D  N  D
S  B  S
A  N  A
```

- `D` = Diamond Block (`minecraft:diamond_block`) ×2
- `N` = Netherite Ingot (`minecraft:netherite_ingot`) ×2
- `A` = Ancient Debris (`minecraft:ancient_debris`) ×2
- `S` = Proud Soul Trapezohedron (`slashblade:proudsoul_trapezohedron`) ×2
- `B` = **Sagequoia** (`last_smith:sagequoia`) with at least `5,000` Kill Count, `50,000` Proud Soul, and `50` Refine

### Required Runtime Dependencies

Both client and server require:

- **Minecraft**: `1.20.1`
- **Minecraft Forge**: `47.4.32` (`[47.4.32,48)`) — https://files.minecraftforge.net/net/minecraftforge/forge/
- **SlashBlade: Resharped**: `1.9.67` — [CurseForge](https://www.curseforge.com/minecraft/mc-mods/slashblade-resharped) · [Modrinth](https://modrinth.com/mod/slashblade-resharped)
- **The Last Smith**: `1.1.9-1.20.1` — [CurseForge](https://www.curseforge.com/minecraft/mc-mods/the-last-smith) · [Modrinth](https://modrinth.com/mod/the-last-smith)
- **Mysterious Mountain Lib** *(required by The Last Smith, tested with `1.6.30-1.20.1`)* — [CurseForge](https://www.curseforge.com/minecraft/mc-mods/mysterious-mountain-lib) · [Modrinth](https://modrinth.com/mod/mysterious-mountain-lib)

No optional mods (such as *SlashBlade Useful Addon* or *LegendRelicLib*) are required.

### Installation (Players)

1. Install **Minecraft 1.20.1** with **Forge 47.4.32**.
2. Install **SlashBlade: Resharped (`1.9.67`)**, **Mysterious Mountain Lib**, and **The Last Smith (`1.1.9-1.20.1`)**.
3. Place the built `Kongowood-1.1.5-alpha.jar` into your instance's `mods/` folder (on both client and server for multiplayer).

### Build & Offline Verification

> **Verified environment**: Windows PowerShell 5.1 + Java 17. Cross-platform shell execution has **not** been tested. Prebuilt JARs and third-party libraries are intentionally **not** committed to this repository, and the scripts never download dependencies automatically.

#### Prerequisites

1. **Java 17** runtime (`java` executable).
2. **Eclipse Compiler for Java (`ecj`) `3.26.0`**:
   - Official Maven Central URL: `https://repo1.maven.org/maven2/org/eclipse/jdt/ecj/3.26.0/ecj-3.26.0.jar`
   - Verified SHA-256: `AC0BA5876EAF7EBB47749A0D1BE179C51F194B9DD0B875D1C09E1B530F5A2DB5`
   - Pass via `-EcjJar` or place locally at `tools\ecj-3.26.0.jar` (git-ignored).
3. Local **Minecraft `1.20.1` + Forge `47.4.32`** `libraries` directory (from your launcher installation).
4. Local **`SlashBladeResharped-1.20.1-1.9.67.jar`** (downloaded from CurseForge/Modrinth above).
5. *(Optional)* **Node.js** only if regenerating `res/` assets from `model.js` with `-Generate`.

#### Example Commands

```powershell
# Build (outputs dist\Kongowood-1.1.5-alpha.jar)
.\build.ps1 `
  -Java "<PATH_TO_JAVA17>\bin\java.exe" `
  -EcjJar "<PATH_TO_ECJ>\ecj-3.26.0.jar" `
  -LibrariesDir "<MINECRAFT_LIBRARIES_DIR>" `
  -SlashBladeJar "<PATH_TO>\SlashBladeResharped-1.20.1-1.9.67.jar"

# Verify JAR structure, static resource hashes, bytecode refs, and 42 offline unit tests
.\verify.ps1 `
  -Java "<PATH_TO_JAVA17>\bin\java.exe" `
  -EcjJar "<PATH_TO_ECJ>\ecj-3.26.0.jar" `
  -LibrariesDir "<MINECRAFT_LIBRARIES_DIR>" `
  -SlashBladeJar "<PATH_TO>\SlashBladeResharped-1.20.1-1.9.67.jar"
```

You can also pass `-ModsDir "<PATH_TO_MODS_DIR>"` instead of `-SlashBladeJar`, and customize `-OutDir` / `-BuildDir`. To regenerate resources from `model.js` (requires Node.js on `PATH`), add `-Generate` to `build.ps1`.

> *Future maintenance note*: Migrating the build from direct SRG + ECJ compilation to **ForgeGradle** is a potential future task and is intentionally outside the scope of `1.1.5-alpha`.

### Known Limitations

- **Minimal-dependency in-game testing is still pending**: Offline checks (42/42 tests passing) verify rule logic, bytecode structure, class hierarchy, and `FriendlyByteBuf` tail round-tripping, but **offline tests do not replace real in-game verification**. A clean 4-mod Forge `47.4.32` test (`SlashBlade: Resharped 1.9.67` + `The Last Smith 1.1.9-1.20.1` + `Mysterious Mountain Lib 1.6.30-1.20.1` + `Kongowood 1.1.5-alpha`) and full modpack regression testing remain pending.
- **Pinned upstream versions**: `META-INF/mods.toml` currently requires exact tested versions `slashblade [1.9.67]` and `last_smith [1.1.9-1.20.1]`.
- **Optional generator run**: Live execution of `model.js` via Node.js (`-Generate`) was not run in the latest verification environment; pre-generated assets matching `1.1.5-alpha` are committed directly in `res/`.
- **Promotional screenshots**: Deferred for now.

### Credits & AI Transparency

See [CREDITS.md](CREDITS.md). This project is maintained by **Nullerist**, who directs design, approves changes, and conducts in-game testing. Code implementation, procedural asset scripting, static audits, and documentation were developed with AI-assisted collaboration (**ChatGPT** and **Antigravity**).

### License

**All Rights Reserved** — see [LICENSE](LICENSE). Viewing this repository does **not** grant permission to redistribute, modify, or republish its code or assets.

---

## 中文说明

### 简介

**金刚木 — 拔刀剑传说** 是面向 **Minecraft 1.20.1（Forge）** 的非官方拔刀剑拓展，以《最后的太刀匠人》名刀「将军木（Sagequoia）」为前置，新增防守反击型毕业名刀 **「金刚木」**（`sblegends:kongowood`）。

- **基础攻击**：`48`｜**最大耐久**：`2031`
- **固有附魔**：锋利 `VII`、亡灵杀手 `X`、节肢杀手 `VIII`、耐久 `XII`
- **防守被动**：主手持握且未折断时给予 **抗性提升 IV**
- **专属四段 SA「千锤百炼」（`sblegends:thousand_forgings`）**：消耗 `80` 耀魂；前三斩抑制击退（`0.55× / 0.65× / 0.80×`），第四击重击震退（`1.65×`），自第 2 tick 起主手抗性提升至 **V**，持续 **2.5 秒（50 ticks）**
- **专用合成配方（`sblegends:kongowood_shaped`）**：继承 `SlashBladeShapedRecipe` 并复用 `SlashBladeShapedRecipeSerializer`，用于在不含第三方附魔合并附属的最小依赖环境中保障四项固有附魔下限
- **挑战进度**：在 `last_smith:sagequoia` 下新增金色标题挑战进度「千锤百炼」
- **原创资源**：`kongowood.obj`、`kongowood.png`、`logo.png` 均由 `model.js` 程序化生成

### 合成配方与前置

- **配方**：`DND / SBS / ANA`（`D`=钻石块、`N`=下界合金锭、`A`=远古残骸、`S`=耀偏十二面体、`B`=将军木 `5,000` 杀敌 / `50,000` 耀魂 / `50` 精炼）。
- **必要前置（双端均需安装）**：Minecraft `1.20.1`、Forge `47.4.32`、`SlashBlade: Resharped 1.9.67`、`The Last Smith 1.1.9-1.20.1`（及其前置 `Mysterious Mountain Lib`）。无需安装实用附属或 `LegendRelicLib`。

### 本地构建与离线验证

- **已验证环境**：Windows PowerShell 5.1 + Java 17（未声称跨平台可用）；脚本**不会**自动下载依赖，本仓库**不**包含预构建 JAR 或第三方库。
- 需自备：Java 17、Eclipse ECJ `3.26.0`（官方 Maven Central 链接及 SHA-256 见上文英文部分）、本机 MC `1.20.1` / Forge `47.4.32` 的 `libraries` 目录、以及 `SlashBladeResharped-1.20.1-1.9.67.jar`。
- 通过 `-Java`、`-EcjJar`、`-LibrariesDir`、`-SlashBladeJar`（或 `-ModsDir`）参数传入路径即可运行 `.\build.ps1` 与 `.\verify.ps1`（完整示例见上文英文部分）。
- 仅在传入 `-Generate` 重新执行 `model.js` 时需要本机安装 Node.js；迁移至 ForgeGradle 属于后续可选维护任务。

### 已知局限与许可

- **最小依赖实机验收待完成**：离线检查（42/42 通过）**不等同于**游戏实机验收；4 模组最小环境与完整整合包复测仍待完成。
- **版本锁定**：目前精确锁定 `slashblade [1.9.67]` 与 `last_smith [1.1.9-1.20.1]`。
- **宣传截图**：暂缓准备。
- **AI 协作透明披露**：项目由 **Nullerist** 主持设计与实机验收，代码实现、程序资源脚本、静态审计与文档由 **ChatGPT** 与 **Antigravity** 协助完成。
- **许可**：**All Rights Reserved**（详见 [LICENSE](LICENSE)）；源代码在 GitHub 可见不等于开放开源许可。
