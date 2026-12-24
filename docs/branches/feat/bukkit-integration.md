# 分支处理记录：feat/bukkit-integration

> 本文件保存 `feat/bukkit-integration` 分支的处理记录、待测试项、测试状态与 PR 进度。
> 后续测试与 PR 进展请直接更新本文件，不要只留在对话记录中。
> 游戏内测试主清单见根目录 [TESTING.md](../../../TESTING.md)（可直接勾选）；本文件的测试项为分支备份记录。
> Wiki 位于 `docs/wiki/` 并已同步到本地 `../CGC-Mixin-Overrider.wiki/`（CC-BY-SA-4.0）。

## 基本信息

- 分支：`feat/bukkit-integration`
- 基线：`65c0c74 docs: clarify agent commit rule in ai-generation skill`
- 范围：`TODO.md` 中 F34 Bukkit / MythicMobs / PlaceholderAPI 集成（不含 F14 技能动作与 F24 变量替换）
- 提交数：1 个（当前提交，功能与文档同一 commit）
- 编译验证：提交前执行 `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`，`BUILD SUCCESSFUL`
- 运行时验证：2026-12-24 完成纯 Forge 服务端启动、客户端连接与服务端 `/cgcmoverrider debug status` 日志验证；混合端插件集成测试暂时搁置
- 新增 AI 标记：`@PureAiGenerated` 50 处、`@NeedHumanReview` 50 处（覆盖 12 个新类型与 38 个新方法；内部类构造器与私有构造器受注解 Target 限制未标注）
- 修改已有代码：`forge-compat/src/main/java/dev/xcolorful/cgcmixin/overrider/forge/CgcmOverriderForge.java` 构造器新增 `BukkitHelper.init(new ForgeBukkitPlatform())` 与 import；属于既有代码修补，按规范未添加新标记
- 依赖变更：无新增编译期/运行时依赖，Bukkit / MythicMobs / PlaceholderAPI 全部反射访问
- 推送状态：已推送 `feat/bukkit-integration`
- PR 状态：已创建 https://github.com/XColorful/CGC-Mixin-Overrider/pull/1（待审查）

## 提交记录

| 顺序 | commit | 编号 | 功能 | 主要新增/修改 |
| --- | --- | --- | --- | --- |
| 1 | 本次提交 | F34 | Bukkit / MythicMobs / PlaceholderAPI 集成 | `IBukkitPlatform`、`BukkitHelper`、`BukkitForge`、`MythicMobsHelper`、`MythicMobsForge`、`PlaceholderAPIHelper`、`PlaceholderAPIForge`、`OverriderDebugCommand`、`ForgeBukkitPlatform`、`ForgeCommandRegistry`；`CgcmOverriderForge` 注册平台探测 |

## 实现摘要

- Bukkit/Spigot 混合端探测：`core` 通过 `IBukkitPlatform` / `BukkitHelper` 获取环境与插件状态，`forge-compat` 的 `ForgeBukkitPlatform` 以反射访问 `org.bukkit.Bukkit`、`PluginManager` 与插件类加载器；纯 Forge 环境返回不可用且不抛异常。
- Bukkit 实体桥接：`BukkitForge` 以反射调用 `getHandle` / `getBukkitEntity` / `hasPermission`，未处于混合端或失败时返回 `null` / `false` 并首次告警。
- MythicMobs：`MythicMobsHelper.hasMythicMobs()` 实时探测插件；`MythicMobsForge.callSkill(...)` 按上游 5.x 反射流程（`MythicBukkit.inst` → `getSkillManager` → `getSkill` / `getCaster` → `BukkitAdapter.adapt` → `SkillMetadataImpl` → `Skill.execute`）触发技能，API 结构不符或链接失败时本次会话禁用。
- PlaceholderAPI：`PlaceholderAPIHelper.hasPlaceholderAPI()` 实时探测插件；`PlaceholderAPIForge.setPlaceholders(player, message)` 反射调用 `PlaceholderAPI.setPlaceholders(Player, String)`，不可用或失败时返回原始文本。
- 调试指令：`/cgcmoverrider debug status`（权限等级 2）输出 `[cgcmoverrider-debug]` 日志与 `compat{bukkit, mythicMobs, mythicMobsUsable, placeholderAPI, placeholderAPIUsable}` 状态。
- 范围边界：未添加 Mixin、未修改 CGC 类、未实现 F14/F24；与其他 CGC Mixin 仓库（Addon / Tweaks / GunLib / Mesh）现有 TODO 无重叠（GunLib F23 为枪械模型客户端占位符，与本模块通用 PAPI 解析不同）。

## 待测试项与测试状态

> 状态说明：`[ ]` 未测试 / 待测试；`[x]` 已测试通过；`[!]` 测试失败（请在条目下附现象）。
> 以下为分支创建时的原始测试清单备份；通过项请从根目录 `TESTING.md` 移出并归档到本节。

### 已完成的验证（2026-12-24，已从 TESTING.md 归档）

- [x] 纯 Forge 服务端启动并执行 `/cgcmoverrider debug status`：`E:\Software\Minecraft\1.20.1test\logs\debug.log` 显示 `cgcmoverrider` 正常加载、`Done (1.846s)!`，执行指令输出 `[cgcmoverrider-debug] cgcmoverrider status compat{bukkit=false, mythicMobs=false, mythicMobsUsable=false, placeholderAPI=false, placeholderAPIUsable=false}`，无崩溃
  - `org.bukkit.Bukkit` 探测产生 `ClassNotFoundException` 堆栈，但已被 `ForgeBukkitPlatform` 反射捕获并降级为 `bukkit=false`，不影响服务端运行
- [x] 纯 Forge 客户端与服务端正常启动：`debug-1.log.gz` 记录客户端成功握手连接（modlist 包含 `cgcmoverrider`）并正常退出，无 Bukkit 相关 `ClassNotFoundException` / `LinkageError` 崩溃

### 搁置测试（混合端插件集成，待后续相关功能接入后再测）

> `callSkill` 与 `setPlaceholders` 的实际调用尚未接入 F14/F24 玩法入口，当前分支无法通过游戏行为触发；待后续功能接入后补测技能触发与占位符解析结果。

- [ ] 混合端（如 Mohist/Arclight，未装 MythicMobs/PlaceholderAPI）执行 status：`bukkit=true`，其余 `false`，无异常
- [ ] 混合端安装并启用 MythicMobs 后执行 status：`mythicMobs=true` 且 `mythicMobsUsable=true`；禁用/卸载插件后恢复 `false` 或优雅降级且不影响服务端
- [ ] 混合端安装并启用 PlaceholderAPI 后执行 status：`placeholderAPI=true` 且 `placeholderAPIUsable=true`；禁用/卸载插件后恢复 `false` 或优雅降级且不影响服务端
