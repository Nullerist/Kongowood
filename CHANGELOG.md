# Changelog

All notable changes to **Kongowood — SlashBlade Legends** (`sblegends`) are documented here.

## `1.1.5-alpha` (Candidate — Minimal-Install Real-Machine Verification Pending)

### English
- **Changed**: Switched Kongowood's crafting recipe from `slashblade:shaped_blade` to a dedicated subclass `sblegends:kongowood_shaped` (`KongowoodRecipe` + `KongowoodRecipeRules`, reusing `SlashBladeShapedRecipeSerializer`).
- **Goal**: Preserve Kongowood's four innate enchantment floors (`Sharpness VII`, `Smite X`, `Bane of Arthropods VIII`, `Unbreaking XII`) during survival crafting even in minimal installs without *SlashBlade Useful Addon*. Does not lower valid higher levels, modify other enchantments, alter ingredient stacks, or affect other blades.
- **Fixed (Generator)**: Synced `model.js` and `preview.js` with `1.1.5-alpha`, recipe type `sblegends:kongowood_shaped`, and `Sharpness VII / Smite X / Bane of Arthropods VIII / Unbreaking XII` (including advancement icon NBT).
- **Build & Tooling**: Parameterized `build.ps1` and `verify.ps1` for public source distribution (removed all machine-specific paths and added static SHA-256 baseline verification + 42 offline tests).
- **Unchanged**: `pack.mcmeta`, `logo.png`, model/texture, language files, named blade stats (`48` base attack, `2031` durability), passive Resistance IV, four-stage Slash Art `A Thousand Forgings` (80 Proud Soul, Resistance V for 2.5 s), advancement definition, crafting ingredients, and `All Rights Reserved` license.
- **Verification Note**: Offline verification passed (`42/42`). Minimal 4-mod Forge `47.4.32` in-game verification and full modpack regression testing remain **pending**.

### 中文
- **变更**：将金刚木配方由 `slashblade:shaped_blade` 切换为专用子类 `sblegends:kongowood_shaped`（`KongowoodRecipe` + `KongowoodRecipeRules`，复用 `SlashBladeShapedRecipeSerializer`）。
- **目标**：在不含 *SlashBlade Useful Addon* 的最小依赖环境中生存合成也能保持四项固有附魔下限（锋利 VII / 亡灵 X / 节肢 VIII / 耐久 XII）；不降低合法更高等级、不改写其他附魔、不污染输入栈、不影响其他拔刀剑。
- **修复（生成器）**：将 `model.js` 与 `preview.js` 同步至 `1.1.5-alpha`、`sblegends:kongowood_shaped` 及 `7/10/8/12` 附魔（含进度图标 NBT）。
- **构建与校验**：公开源码目录中的 `build.ps1` 与 `verify.ps1` 完成参数化改造（移除全部本机硬编码路径，改为静态 SHA-256 资源清单校验并保留 42 项离线测试）。
- **保持不变**：`pack.mcmeta`、`logo.png`、模型贴图、语言、命名刀数值（基础攻击 `48`、耐久 `2031`）、抗性 IV/V、四段 SA「千锤百炼」（80 耀魂）、进度、合成材料与 `All Rights Reserved` 许可。
- **验证说明**：离线校验已通过（`42/42`）；4 模组最小依赖实机验收与完整整合包复测**待完成**。

---

## `1.1.4-alpha` (Prior Internal Baseline)

- Fixed innate enchantment profile to `Sharpness VII`, `Smite X`, `Bane of Arthropods VIII`, `Unbreaking XII` (Plan B balance).
- Kept base attack `48`, durability `2031`, main-hand Resistance IV, Slash Art `A Thousand Forgings` (Resistance V for 2.5 s), challenge advancement under `last_smith:sagequoia`, and procedural 3D/texture/logo assets.
- Used upstream `slashblade:shaped_blade` recipe serializer directly (subject to upstream `updateEnchantment` clamping `Unbreaking XII → III` on minimal installs without *SlashBlade Useful Addon*).
