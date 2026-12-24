# F30 配置、服务端指令与计分板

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
