# F34 Bukkit / MythicMobs / PlaceholderAPI 集成

> 状态：✅ 已完成（2026-12-24，分支 `feat/bukkit-integration`）

## 功能

- Bukkit hybrid 服务器适配：`BukkitForge`、`BukkitHelper` 探测 Bukkit/Spigot 环境并提供平台桥接。
- MythicMobs 集成：`MythicMobsForge`（反射调用 MythicMobs API）、`MythicMobsHelper`，供 `MythicMobsSkill` 技能动作（F14）调用外部 MythicMobs 技能。
- PlaceholderAPI 集成：`PlaceholderAPIForge`、`PlaceholderAPIHelper` 反射调用 PAPI 解析占位符；客户端 `MixinPapiManager`（F24）在变量替换中使用。
- 所有集成均为可选/反射方式，不引入编译期依赖。

## TaCZ Arcana 源码

- `0server-bukkit/src/main/kotlin/group/taczexpands/server/bukkit/BukkitForge.kt`、`BukkitHelper.kt`。
- `0server-bukkit/src/main/kotlin/group/taczexpands/server/mythicmobs/MythicMobsForge.kt`、`MythicMobsHelper.kt`。
- `0server-bukkit/src/main/kotlin/group/taczexpands/server/placeholderapi/PlaceholderAPIForge.kt`、`PlaceholderAPIHelper.kt`。
- `server/src/main/kotlin/group/taczexpands/server/config/action/MythicMobsSkill.kt`。
- `client/src/main/java/group/taczexpands/client/mixin/MixinPapiManager.java`。

## 当前状态

- 上游已实现；通过反射探测与调用外部插件类，仅在存在对应插件/混合端环境时生效。
- MythicMobs/PlaceholderAPI 通常存在于 Bukkit/Spigot/Paper 服务器或 Mohist/Arclight 等混合端；纯 Forge 服务器上这些类不存在。
- 与 F14（`MythicMobsSkill` 动作）、F24（变量替换）联动。

## 能否接到 CGC

**结论：CGC 具备对应结构，可接入（待办），但仅在 Bukkit 混合端或对应插件存在时生效，且需保留反射/可选依赖方式。**

依据：

- 这些集成本质是反射调用外部插件，不依赖 CGC 内部结构，可直接迁移为 Overrider 的兼容模块；CGC 侧的兼容判定可使用 `ModCompat` / `IMcRegistry.isModLoaded`（`core/src/main/java/dev/xcolorful/customgun/core/compat/ModCompat.java`）以及平台侧模组/插件检测。
- `MythicMobsSkill` 可作为 Overrider 技能动作库（F14）的一个可选动作实现；`PlaceholderAPI` 解析可作为 Overrider 变量替换（F24）的变量源之一。
- 注意：CGC 的 `core/text/placeholder/`（`PlaceholderManager`、`IPlaceholderParser`）是 CGC 物品/枪械文本占位符，不等同于 Bukkit PlaceholderAPI；接入 PAPI 应作为独立可选模块，避免混用。
- 遵循 CGC 兼容依赖原则：不引入编译期依赖，检测走 `isModLoaded`/反射，运行时缺失时优雅禁用。
- 不确定性：CGC 是 Forge 1.20.1 模组，Overrider 单独运行在 Bukkit 混合端（如 Mohist/Arclight）时的线程/类加载环境未验证；PlaceholderAPI 在客户端 `MixinPapiManager` 的替换机制可能需要改写为服务端解析后同步。未做运行时验证。

## Overrider 实现（2026-12-24）

- 状态：✅ 已完成（分支 `feat/bukkit-integration`）。
- 代码位置：
  - `core/src/main/java/dev/xcolorful/cgcmixin/overrider/core/compat/bukkit/IBukkitPlatform.java`、`BukkitHelper.java`、`BukkitForge.java`：平台探测接口、Bukkit 环境/插件检测入口、Bukkit↔Forge 实体桥接与权限检查。
  - `core/src/main/java/dev/xcolorful/cgcmixin/overrider/core/compat/mythicmobs/MythicMobsHelper.java`、`MythicMobsForge.java`：MythicMobs 5.x 技能反射调用 `callSkill`。
  - `core/src/main/java/dev/xcolorful/cgcmixin/overrider/core/compat/placeholderapi/PlaceholderAPIHelper.java`、`PlaceholderAPIForge.java`：PlaceholderAPI 占位符反射解析 `setPlaceholders`。
  - `forge-compat/src/main/java/dev/xcolorful/cgcmixin/overrider/forge/compat/bukkit/ForgeBukkitPlatform.java`：Forge 侧通过反射探测 `org.bukkit.Bukkit`、`PluginManager` 与插件类加载器，并在 `CgcmOverriderForge` 构造时注册到 `BukkitHelper`。
  - `core/src/main/java/dev/xcolorful/cgcmixin/overrider/core/command/OverriderDebugCommand.java`、`forge-compat/src/main/java/dev/xcolorful/cgcmixin/overrider/forge/ForgeCommandRegistry.java`：最小调试状态指令 `/cgcmoverrider debug status`。
- 适配与限制：
  - 所有 Bukkit / MythicMobs / PlaceholderAPI 调用均通过反射 + 字符串类名完成，无编译期依赖；`core` 不 import 平台类或 `net.minecraftforge.*`，插件探测与类加载器获取放在 `forge-compat` 适配层。
  - 未引入 Mixin，不修改 CGC 类；不实现 F14 技能动作与 F24 变量替换，仅提供后续功能可调用的辅助 API。
  - 与上游差异：`MythicMobsForge.callSkill` 返回 `boolean`（上游为 Unit）；参数 Map 复制为 `HashMap` 后再写入 `SkillMetadataImpl#parameters`；`PlaceholderAPIForge.setPlaceholders` 在插件不可用或反射失败时返回原文本（上游直接调用）；`MythicMobsHelper` / `PlaceholderAPIHelper` 状态实时查询而非 `by lazy` 缓存；跳过上游 `callSkill1`（仅静态编译调用便利重载）；实体桥接 `getHandle` / `getBukkitEntity` 向上查找继承方法以适配实体子类。
  - 检测通过 `Bukkit.getPluginManager().isPluginEnabled(...)` 与插件类加载器完成，不使用 CGC `IMcRegistry.isModLoaded`（其只覆盖 Forge 模组，Bukkit 插件不是 Forge 模组）；保持与 CGC 兼容模式一致的安装检测与失败降级。
  - 已知限制：Bukkit 混合端（Mohist/Arclight 等）的类加载器/线程环境未做运行时验证；PlaceholderAPI 解析当前仅面向服务端 Bukkit 插件，上游客户端 `MixinPapiManager` 场景需后续在 F24 中改写为服务端解析后同步；未做游戏内或 Bukkit 运行时测试，手动验证项见根目录 `TESTING.md`。
