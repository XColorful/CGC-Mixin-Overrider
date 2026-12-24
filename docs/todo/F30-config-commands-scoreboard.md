# F30 配置、服务端指令与计分板

> 状态：✅ 已完成（2026-12-24，分支 `feature/config-commands-scoreboard`）

## 功能

- 配置项：`ClientConfig`（`enableRenderFunc`、`enableAdvancedRenderingByDefault`、`defaultFovControl`、`hudAmmoFadeOut`、`enableAdvancedBeamRendering`、`showOverheatBarByDefault`、`coplanarFaceSeparation`、`coplanarFaceSeparationNamespaces`、`enableModsCompatibilityCheck`）、`PreLoadConfig`、`RuntimeConfig`、`PaintUiConfig`、`ScopeShaderConfig`；服务端 `ServerConfig`（`shouldDestroyBlock`、`blockResistanceTable`、`jammingCheckDelay`、`jammingEntities`、`radarCheckDelay`、`rayTraceDistance`、`defaultLaserState`、`defaultBlockAimWhileReloading`、`returnAmmoAllTypeCreativeAmmoBox`）。
- 服务端指令族：`version`、`dump`、`signal`、`score string|float ... create/remove/set/get/unset`（`DataStorage` / `PlayerExtrasServer`）。
- 重载与配置下发：`S2CConfig` 同步、客户端 `PlayerExtrasClient` 存储、登出清理与数据生命周期。
- 与 F11（脚本 API/计分板）、F12/F14（技能/动作）、F20/F22/F23/F26（配置项对应功能）联动。

## TaCZ Arcana 源码

- `client/src/main/java/group/taczexpands/client/config/ClientConfig.java`、`PreLoadConfig.java`、`ScopeShaderConfig.java`、`RuntimeConfig.java`、`PaintUiConfig.java`。
- `server/src/main/kotlin/group/taczexpands/server/config/ServerConfig.kt`。
- `server/src/main/kotlin/group/taczexpands/server/TACZExpandsServer.kt`（配置、tick、指令、重载监听注册）。
- `server/src/main/kotlin/group/taczexpands/server/commands/`（`version`、`dump`、`signal`、`score` 指令族）。
- `server/src/main/kotlin/group/taczexpands/server/nbt/DataStorage.kt`、`server/.../PlayerExtrasServer.kt`、`client/.../nbt/PlayerExtrasClient.kt`、`server/.../listener/PlayerListener.kt`。
- `0common/src/main/kotlin/group/taczexpands/common/network/v2/s2c/S2CConfig.kt`、`S2CSyncPlayerStorage.kt`。

## 当前状态

- 上游已实现；配置分为客户端/预加载/运行时/服务端多组，部分配置项直接控制 F20/F22/F23/F26 的渲染行为。
- 指令与计分板属于服务端数据系统，`DataStorage` 支持字符串/浮点计分板项与信号触发。
- 与 F11 的 `GunScriptAPIServer` 交叉。

## 能否接到 CGC

**结论：CGC 具备对应结构，可接入（待办）。**

依据：

- CGC 有配置封装 `core/src/main/java/dev/xcolorful/customgun/core/api/config/`（`IModConfigSpec`、`IModConfigSpecBuilder`、`ModConfigType`）和现有配置类（`core/config/*`、`client/config/*`），可作为 Overrider 配置注册的参考/封装；`IModConfigSpecBuilder` 支持 `COMMON/CLIENT/SERVER`，注意枚举/列表必须走专用重载避免 Forge 配置回写循环（见 CGC 既有经验）。
- CGC 的服务端指令可基于 Forge/平台指令注册实现；玩家 tick 可用 `IServerPlayerTickEvent` / `IServerTickEvent`；数据存储/同步可使用 CGC 的 `INetworkAdapter` 或平台数据附加（Overrider 自定义 `DataStorage`）。
- `S2CConfig` 配置下发与 `PlayerExtras` 生命周期为 Overrider 自有逻辑，可直接迁移；若 CGC 已有等价数据（如脚本变量）可复用 CGC API。
- 风险：CGC 的配置系统为内部封装，Overrider 是否应复用 CGC 配置类还是自建 Forge 配置需确认；客户端/服务端配置项与各玩法模块强绑定，需随 F20–F26 同步；未做运行时验证。

## Overrider 实现（2026-12-24）

- 状态：✅ 已完成（分支 `feature/config-commands-scoreboard`）；F30 自身基础设施已实现，部分配置项对应功能与技能触发联动仍待后续功能接入。
- 代码位置：
  - `core/src/main/java/dev/xcolorful/cgcmixin/overrider/core/config/ServerConfig.java`：服务端配置定义（9 项），`getDefaultBlockAimWhileReloading()` 提供未加载回退。
  - `core/src/main/java/dev/xcolorful/cgcmixin/overrider/client/config/ClientConfig.java`、`PreLoadConfig.java`、`PaintUiConfig.java`、`ScopeShaderConfig.java`、`RuntimeConfig.java`：客户端配置定义与运行时状态；枚举走 `addConfig(path, enum)`、列表走 `addConfig(path, List)` 专用重载，避免 Forge 配置回写循环。
  - `forge-compat/src/main/java/dev/xcolorful/cgcmixin/overrider/forge/ForgeOverriderConfig.java`：复用 CGC `CustomGun.getModConfigSpecBuilder()` / `IModConfigSpecBuilder` / `ModConfigType` 注册 `SERVER` 与（客户端侧）`CLIENT` 配置。
  - `core/src/main/java/dev/xcolorful/cgcmixin/overrider/core/storage/`：`DataStorage`（SavedData）、`DataType`、`ScoreData`、`FloatScoreData`、`StringScoreData`、`CompoundTagScoreData`、`PlayerExtras`、`PlayerExtrasServer`；`client/.../storage/PlayerExtrasClient.java` 为客户端缓存。
  - `core/src/main/java/dev/xcolorful/cgcmixin/overrider/core/network/`：`S2CMessageConfig`、`S2CMessageSyncPlayerStorage`（实现 CGC `IMessage`）、`OverriderSyncService`（通过 `SendUtils` 发送）；客户端处理类位于 `client/.../network/message/`。
  - `forge-compat/src/main/java/dev/xcolorful/cgcmixin/overrider/forge/ForgeNetworkRegistry.java`：在 `FMLCommonSetupEvent` 通过 CGC `INetworkAdapter`（`CustomGunForge.networkAdapter`）注册两个 S2C 消息，ID 1000/1001 避开 CGC 内部自增 ID。
  - `core/src/main/java/dev/xcolorful/cgcmixin/overrider/core/command/OverriderCommands.java` 及 `command/sub/VersionCommand.java`、`DumpCommand.java`、`SignalCommand.java`、`ScoreCommand.java`：统一根指令 `/cgcmoverrider`（权限等级 2），复用 F34 `OverriderDebugCommand` 的 `debug` 节点；`OverriderDebugCommand.register` 重构为返回 `debug()` 子节点。
  - `core/src/main/java/dev/xcolorful/cgcmixin/overrider/core/signal/SignalManager.java`：信号过期时间记录与查询（无技能触发器消费者，待 F12）。
  - `core/src/main/java/dev/xcolorful/cgcmixin/overrider/core/event/OverriderEventHandlers.java`：通过 CGC `IEventRegister` 注册 `SERVER_TICK_EVENT`（信号清理）、`PLAYER_RESPAWN_EVENT`、`ENTITY_TRAVEL_DIMENSION_EVENT`（重新下发配置与玩家扩展数据）。
  - `forge-compat/.../ForgeOverriderSetup.java`：CommonSetup 写入版本、注册网络消息与 CGC 事件处理器；`ForgeOverriderEvents.java`：登录下发与 ServerStopping 清理信号；`ForgeOverriderConfigEvents.java`：服务端配置加载/重载后广播 S2CConfig；`forgeclient/ForgeClientOverriderEvents.java`：客户端断开世界（`LoggingOut`）重置 `PlayerExtrasClient` 与 `RuntimeConfig`。
  - `core/src/main/resources/assets/cgcmoverrider/lang/en_us.json`、`zh_cn.json`：指令反馈双语 lang。
- 适配与限制：
  - 指令根名称由上游 `/taczexpands` 适配为 `/cgcmoverrider`，与 F34 调试指令共享根节点；保留 `debug status`，新增 `version` / `dump` / `signal` / `score`；根权限统一为等级 2。
  - 配置分类适配：CGC 仅提供 `SERVER/CLIENT/COMMON` 三类，上游 `PreLoadConfig` 的独立预加载文件改为 `CLIENT` 配置的 `PreLoad Settings` 分组；`ServerConfig` 使用 `ModConfigType.SERVER`（上游为 `COMMON`）；CGC 配置接口无 `worldRestart()` 标记，`ScopeShaderConfig` 仅在注释保留需重启说明。
  - 网络注册：CGC 当前没有公开扩展模组消息注册 API，`ForgeNetworkRegistry` 直接使用 CGC Forge 入口公开的 `CustomGunForge.networkAdapter` 字段注册到 CGC 既有通道；待 CGC 提供公开注册入口后应切换。
  - `DataStorage` 复用原版 `SavedData`，以 `MinecraftServer` 参数或 CGC `CustomGun.getMinecraftServer()` 替代上游 Forge `ServerLifecycleHooks`，保持 core 无平台 import。
  - `dump` 上游导出技能触发/变量目录（F12/F13），当前改为导出 `cgcmoverrider_dump.txt`（版本、活动信号、计分板分类与数据），并写入 `[cgcmoverrider-debug]` 日志；技能系统接入后再补充定义目录。
  - `signal` 仅记录/过期信号状态，尚无 F12 技能触发消费者；`score` / `PlayerExtras` 已可供后续 F11 脚本 API 复用。
  - 配置项对应功能尚未实现时仅定义字段：`ClientConfig` / `PaintUiConfig` / `ScopeShaderConfig` / `PreLoadConfig` 消费待 F20/F22/F23/F25/F26，`ServerConfig` 的方块破坏/导弹干扰/雷达/激光/归零等消费待 F08/F09/F15 等；`enableModsCompatibilityCheck` 的上游兼容性检查与 F34/F33 关系待后续决定。
  - 生命周期：登录（Forge 事件）、重生与切换维度（CGC 事件）重新下发 S2CConfig 与已有玩家扩展数据；服务端配置重载广播 S2CConfig；客户端断开世界时重置 `PlayerExtrasClient` 与 `RuntimeConfig`；服务端停止时清理 `SignalManager`。与上游一致，持久化的 `DataStorage`（含玩家扩展数据）在登出后保留，不随登出删除。
  - 已知限制：未做游戏内或服务端运行时测试，手动验证项见根目录 `TESTING.md`；`ForgeNetworkRegistry` 直接引用 CGC Forge 类，需在 CGC 版本升级时确认字段兼容。
