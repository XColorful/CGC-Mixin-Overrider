# 分支处理记录：feature/config-commands-scoreboard

> 本文件保存 `feature/config-commands-scoreboard` 分支的处理记录、待测试项、测试状态与 PR 进度。
> 后续测试与 PR 进展请直接更新本文件，不要只留在对话记录中。
> 游戏内测试主清单见根目录 [TESTING.md](../../../TESTING.md)（可直接勾选）；本文件的测试项为分支备份记录。
> Wiki 位于 `docs/wiki/` 并已同步到本地 `../CGC-Mixin-Overrider.wiki/`（CC-BY-SA-4.0）。

## 基本信息

- 分支：`feature/config-commands-scoreboard`
- 基线：`5327dff Merge pull request #1 from XColorful/feat/bukkit-integration`（已包含 F34）
- 范围：`TODO.md` 中 F30 配置、服务端指令与计分板（不含 F11 脚本 API 与 F14 技能动作；F20/F22/F23/F25/F26 等配置消费待后续功能接入）
- 提交数：1 个（当前提交，功能与文档同一 commit）
- 编译验证：提交前执行 `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`，`BUILD SUCCESSFUL`
- 运行时验证：未执行（未启动服务端/客户端，未做游戏内验证）
- 新增 AI 标记：`@PureAiGenerated` 151 处、`@NeedHumanReview` 151 处（覆盖 34 个新类型与 117 个新方法，其中 34 个类型与 116 个方法来自新文件，另 1 个方法为 `OverriderDebugCommand.debug()`；构造器受注解 Target 限制未标注）
- 修改已有代码：`CgcmOverrider.java`（init 调用 `PlayerExtrasServer.init()`）、`CgcmOverriderClient.java`（init 调用 `PlayerExtrasClient.init()`）、`OverriderDebugCommand.java`（根注册重构为 `debug()` 子节点并保留状态逻辑）、`CgcmOverriderForge.java`（构造器注册配置）、`ForgeCommandRegistry.java`（改为注册统一根指令）；属既有代码修补，未添加新标记
- 依赖变更：无新增编译期/运行时依赖，复用已有 `customgun_maven`（`dev.xcolorful.customgun.core.api.config.*`、`dev.xcolorful.customgun.core.api.event.*`、`dev.xcolorful.customgun.core.api.network.*`、`dev.xcolorful.customgun.forge.CustomGunForge`）
- 待审查平台 API：Forge `ModList`（版本信息）、`ModConfigEvent.Loading/Reloading`（配置重载广播）、`ClientPlayerNetworkEvent.LoggingOut`（客户端清理）、`ServerStoppingEvent`（信号清理）、`PlayerEvent.PlayerLoggedInEvent`；CGC `CustomGunForge.networkAdapter` 字段（CGC 暂无扩展模组消息注册 API）
- 推送状态：已推送 `origin/feature/config-commands-scoreboard`
- PR 状态：https://github.com/XColorful/CGC-Mixin-Overrider/pull/2（待审查）

## 提交记录

| 顺序 | commit | 编号 | 功能 | 主要新增/修改 |
| --- | --- | --- | --- | --- |
| 1 | 本次提交 | F30 | 配置、服务端指令与计分板 | `ServerConfig`、`ClientConfig`、`PreLoadConfig`、`PaintUiConfig`、`ScopeShaderConfig`、`RuntimeConfig`、`DataStorage` / `DataType` / `ScoreData` / 三种计分数据、`PlayerExtras` / `PlayerExtrasServer` / `PlayerExtrasClient`、`S2CMessageConfig` / `S2CMessageSyncPlayerStorage`、`OverriderSyncService`、`SignalManager`、`OverriderEventHandlers`、`OverriderCommands` 及 `VersionCommand` / `DumpCommand` / `SignalCommand` / `ScoreCommand`、`OverriderVersion`、`ForgeOverriderConfig` / `ForgeNetworkRegistry` / `ForgeOverriderSetup` / `ForgeOverriderEvents` / `ForgeOverriderConfigEvents` / `ForgeClientOverriderEvents`、lang；更新 `CgcmOverrider` / `CgcmOverriderClient` / `OverriderDebugCommand` / `CgcmOverriderForge` / `ForgeCommandRegistry` |

## 实现摘要

- 配置：服务端 9 项、客户端 9 项 + 预加载 1 项 + 涂装 UI 2 枚举 + 瞄具 shader 2 项，均复用 CGC `IModConfigSpecBuilder` / `IModConfigSpec` / `ModConfigType`；列表与枚举使用 CGC 专用重载避免 Forge 配置回写循环；注册于 `CgcmOverriderForge` 构造阶段（`SERVER` 全端、`CLIENT` 仅客户端）。
- 指令：根 `/cgcmoverrider`（权限 2）统一挂载 F34 `debug status` 与 F30 `version` / `dump` / `signal <name> <duration>` / `score string|float create|remove|set|get|unset`；`version` 读取 ModList 版本，`dump` 写入 `cgcmoverrider_dump.txt` 并记录 `[cgcmoverrider-debug]` 日志，`signal` 记录过期 tick，`score` 读写 `DataStorage`；反馈使用双语 lang（`assets/cgcmoverrider/lang/`）。
- 数据与同步：`DataStorage` 复用原版 `SavedData`（主世界存储 ID `cgcmoverrider`），包含 `floatScores` / `stringScores` / `compoundTagScores` 三类；`PlayerExtrasServer` 将玩家扩展数据存入内置 `__BUILTIN_PLAYER_EXTRA__` CompoundTag 计分板并通过 `S2CMessageSyncPlayerStorage` 下发；`S2CMessageConfig` 下发 `defaultBlockAimWhileReloading`；客户端处理类更新 `RuntimeConfig` / `PlayerExtrasClient`。
- 生命周期：Forge 登录事件下发配置与已有玩家扩展数据；CGC `PLAYER_RESPAWN_EVENT` 与 `ENTITY_TRAVEL_DIMENSION_EVENT` 重新下发；服务端配置重载广播 S2CConfig；客户端断开世界重置缓存；服务端停止清理 `SignalManager`。持久化玩家扩展数据按上游行为在登出后保留。
- 网络接入适配：CGC 未公开扩展模组消息注册 API，使用 CGC Forge 入口 `CustomGunForge.networkAdapter` 注册到既有通道，消息 ID 1000/1001 避开 CGC 自增 ID；`core` 不 import 平台类。
- 范围边界：未添加 Mixin、未修改 CGC 类、未实现 F11/F12/F14；配置项对应功能与 `signal` 技能触发按文档标记为待后续接入；与 F34 `debug status` 共存于同一根指令。

## 待测试项与测试状态

> 状态说明：`[ ]` 未测试 / 待测试；`[x]` 已测试通过；`[!]` 测试失败（请在条目下附现象）。
> 以下为分支创建时的原始测试清单备份；通过项请从根目录 `TESTING.md` 移出并归档到本节。

### 配置生成与重载

- [ ] 纯 Forge 服务端启动后生成 `config/cgcmoverrider-server.toml`，包含 Bullet Settings / Missile Settings / Other Settings 下的 9 项配置；启动后文件不被反复改写（无回写循环）；服务端日志无配置错误
- [ ] 客户端启动后生成 `config/cgcmoverrider-client.toml`，包含 Visual Settings / Other Settings / PreLoad Settings / Paint Editor Settings（枚举 `WORKSHOP`/`TACZ`、`LEFT`/`RIGHT`）/ Scope Shader Settings；修改枚举与列表项后重启或触发配置重载，值正确保留且无回写循环
- [ ] 服务端运行中修改 `config/cgcmoverrider-server.toml` 触发配置重载：在线客户端不报错，服务端日志无异常；`/cgcmoverrider version` 仍正常

### 指令

- [ ] 权限等级 2 执行 `/cgcmoverrider version`：返回带 `[CGC Mixin Overrider]` 前缀的 `CGC Mixin Overrider: v...`；权限等级 0/1 无法执行该根指令下任何子指令
- [ ] `/cgcmoverrider debug status` 仍正常输出 F34 集成状态并写入 `[cgcmoverrider-debug]` 日志
- [ ] `score string create/remove/set/get/unset`：创建、重复创建提示已存在、设置/读取、取消设置后 get 返回空串、移除、对不存在计分板 get/remove/set/unset 提示不存在；中文/英文客户端反馈正确
- [ ] `score float create/remove/set/get/unset`：创建、重复创建提示已存在、设置浮点值（如 `1.5`）后 get 显示 `1.5`、unset 后 get 显示 `0.0`、移除后提示不存在
- [ ] `/cgcmoverrider signal test_sig 40` 返回成功；立刻 `/cgcmoverrider dump` 生成服务端工作目录 `cgcmoverrider_dump.txt`，`signals:` 下出现 `test_sig remainingTicks<=40`；等待超过 40 tick 后再次 dump 不再出现；日志含 `[cgcmoverrider-debug] dump written to ...`
- [ ] `/cgcmoverrider dump` 的 `floatScores:` / `stringScores:` / `compoundTagScores:` 列出已创建的计分板及玩家数据；`compoundTagScores` 含 `__BUILTIN_PLAYER_EXTRA__`

### 持久化与同步生命周期

- [ ] 设置字符串与浮点计分板值后重启服务端/重新进入世界，`score ... get` 仍能读回原值（SavedData 持久化）
- [ ] 服务端在线时客户端登录/登出/重新进入世界、玩家死亡重生、切换下界/末地维度：服务端日志无异常，客户端无未知消息/解码错误，`/cgcmoverrider debug status` 与 `version` 仍正常；客户端断开世界后缓存被重置（后续 F11 接入后可进一步验证同步值）
- [ ] 服务端设置 `defaultBlockAimWhileReloading=true` 并触发配置重载后，在线客户端不报错；具体瞄准行为需待 F11/F14 接入后验证
