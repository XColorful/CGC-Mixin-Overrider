# F34 Bukkit / MythicMobs / PlaceholderAPI 集成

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
