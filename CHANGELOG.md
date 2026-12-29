# Changelog

All notable changes to **Kongowood — SlashBlade Legends** (`sblegends`) are documented here.

## `1.1.5` (Release Candidate — Dual-Environment In-Game Verification Pending)

### English
- **Added**: Innate **`Power V` (`minecraft:power: 5`)** to Kongowood's named blade definition, advancement icon NBT, procedural generator (`model.js`), and dedicated recipe floor (`KongowoodRecipeRules.FLOOR_POWER = 5`), enabling *SlashBlade: Resharped*'s native middle-click Summoned Sword arts (no custom Summoned Sword implementation added; requires bewitched, unbroken, unsealed blade and sufficient Proud Soul).
- **Fixed (Localization)**: Added `enchantment.level.11` (`XI`) and `enchantment.level.12` (`XII`) to `assets/sblegends/lang/en_us.json` and `zh_cn.json` (without modifying `assets/minecraft/lang/`) so `Unbreaking XII` displays properly even in minimal installs.
- **Version**: Finalized target version from `1.1.5-alpha` to `1.1.5` in `META-INF/mods.toml`, `model.js`, build artifact naming (`Kongowood-1.1.5.jar`), verification manifest, and documentation.
- **Inherited from `1.1.5-alpha`**: Dedicated `sblegends:kongowood_shaped` recipe subclass (`KongowoodRecipe` + `KongowoodRecipeRules`, reusing `SlashBladeShapedRecipeSerializer`) preserving all five innate enchantment floors (`Sharpness VII`, `Smite X`, `Bane of Arthropods VIII`, `Unbreaking XII`, `Power V`) without lowering valid higher levels, altering other enchantments, mutating ingredients, or affecting other blades.
- **Unchanged**: `pack.mcmeta`, `logo.png`, model/texture, base attack (`48`), durability (`2031`), passive Resistance IV, four-stage Slash Art `A Thousand Forgings` (80 Proud Soul, Resistance V for 2.5 s), crafting ingredients, Sagequoia requirement (`5,000 / 50,000 / 50`), dependencies, and `All Rights Reserved` license.
- **Old Blades**: Existing Kongowood blades in older saves are not automatically migrated; apply a `Power V` book on an anvil or craft a new `1.1.5` blade.
- **Verification Status**: `1.1.5-alpha` was confirmed working in-game by the maintainer in a minimal 4-mod Forge `47.4.32` environment (`Unbreaking XII` retained, with only the raw `enchantment.level.12` key noted). `1.1.5` passed expanded offline tests; dual-environment in-game verification (minimal 4-mod + full modpack) remains **pending**.

### 中文
- **新增**：为金刚木增加固有 **`力量 V`（`minecraft:power: 5`）**，同步至命名刀 JSON、进度图标 NBT、`model.js` 与专用配方下限（`KongowoodRecipeRules.FLOOR_POWER = 5`），直接启用重锋原生鼠标中键幻影剑（未开发自定义幻影剑；需满足未折断、未封印妖刀且有足够耀魂）。
- **修复（本地化）**：在 `assets/sblegends/lang/en_us.json` 与 `zh_cn.json` 中补充 `enchantment.level.11`（`XI`）与 `enchantment.level.12`（`XII`），不覆盖 `assets/minecraft/lang/`，解决最小依赖环境显示原始翻译键的问题。
- **版本**：将 `mods.toml`、`model.js`、构建产物（`Kongowood-1.1.5.jar`）、校验清单及文档统一为正式版目标 `1.1.5`。
- **沿用 `1.1.5-alpha`**：专用配方 `sblegends:kongowood_shaped` 保障五项固有附魔下限（锋利 VII / 亡灵 X / 节肢 VIII / 耐久 XII / 力量 V），不降低合法更高等级、不改写其他附魔、不污染输入栈、不影响其他刀。
- **保持不变**：`pack.mcmeta`、`logo.png`、模型贴图、基础攻击 `48`、耐久 `2031`、抗性 IV/V、四段 SA「千锤百炼」（80 耀魂）、配方材料、将军木门槛（`5,000 / 50,000 / 50`）、依赖与 `All Rights Reserved` 许可。
- **旧刀说明**：旧存档已有金刚木不强制自动迁移，可通过铁砧附魔力量 V 附魔书或重新合成取得。
- **验证状态**：`1.1.5-alpha` 已由负责人在最小 4 模组环境实机确认合成正常、耐久 `XII` 保留（仅观察到 `enchantment.level.12` 原始键）。`1.1.5` 已通过扩展离线测试；双环境（最小 4 模组 + 完整整合包）正式实机验收**待完成**。

---

## `1.1.5-alpha` (Prior Alpha Milestone — Confirmed in Minimal 4-Mod Test)

- Switched Kongowood's crafting recipe from `slashblade:shaped_blade` to dedicated `sblegends:kongowood_shaped` subclass preserving `Sharpness VII`, `Smite X`, `Bane of Arthropods VIII`, and `Unbreaking XII` without *SlashBlade Useful Addon*.
- Confirmed in-game by the maintainer in a minimal 4-mod Forge `47.4.32` environment with `Unbreaking XII` retained; observed raw `enchantment.level.12` display key (fixed in `1.1.5`).
- Parameterized `build.ps1` and `verify.ps1` for public source distribution (`42/42` offline tests passed).

---

## `1.1.4-alpha` (Prior Internal Baseline)

- Fixed innate enchantment profile to `Sharpness VII`, `Smite X`, `Bane of Arthropods VIII`, `Unbreaking XII` (Plan B balance).
- Used upstream `slashblade:shaped_blade` recipe serializer directly (subject to upstream `updateEnchantment` clamping `Unbreaking XII → III` on minimal installs without *SlashBlade Useful Addon*).
