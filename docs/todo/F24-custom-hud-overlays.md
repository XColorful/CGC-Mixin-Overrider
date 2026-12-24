# F24 附加 HUD 与状态覆盖层

## 功能

- 服务端通过 `S2CAddHUD` / `S2CRemoveHUD` 下发自定义 HUD 项；客户端 `CustomHUDOverlay` 渲染，`VariableManager` / `PapiManager` 支持变量与 PlaceholderAPI 替换。
- 状态覆盖层：`TVOverlay`（导弹 TV 视角，F09）、`FlashOverlay`（闪光/眩目）、`FrostbiteOverlay`（冻伤）、`SelectAmmoScreen`（选弹，F03）。
- 枪械 HUD 开关与样式：`show_hud`、`hudAmmoFadeOut`、`show_overheat_bar`、`show_vanilla_damage_bar`（F05）；`MixinGunHudOverlay` 扩展弹药显示、淡出与附加弹药。
- `GunContextManager`、`ItemPreviewManager`（F27）、`ScopeManager`（F23）等客户端 GUI 管理器。
- 与 F03、F05、F09、F17、F23、F27 联动。

## TaCZ Arcana 源码

- `0common/src/main/kotlin/group/taczexpands/common/network/v2/s2c/S2CAddHUD.kt`、`S2CRemoveHUD.kt`、`S2CConfig.kt`。
- `client/src/main/kotlin/group/taczexpands/client/gui/CustomHUDOverlay.kt`、`TVOverlay.kt`、`FlashOverlay.kt`、`FrostbiteOverlay.kt`、`VariableManager.kt`、`GunContextManager.kt`、`ScopeManager.kt`。
- `client/src/main/java/group/taczexpands/client/mixin/MixinGunHudOverlay.java`。
- `client/src/main/java/group/taczexpands/client/config/ClientConfig.java`（`hudAmmoFadeOut`、`showOverheatBarByDefault`）。
- `client/src/main/java/group/taczexpands/client/mixin/MixinPapiManager.java`（变量替换，F34）。
- `server/src/main/java/group/taczexpands/server/config/action/SetHUD.kt`。

## 当前状态

- 上游已实现；HUD 体系是 Arcana 客户端覆盖层 + 服务端下发配置的组合，`MixinGunHudOverlay` 对 TaCZ 枪械 HUD 做扩展。
- CGC 本体已内置基础枪械 HUD、过热 HUD、操作 HUD 与准心（`DefaultGunHud`、`GunHeatOverlay`、`InteractKeyTextOverlay`、`BuiltinOverlayType`），但不含 Arcana 的自定义 HUD 项、变量替换与 TV/Flash/Frostbite 覆盖层。

## 能否接到 CGC

**结论：CGC 具备对应结构，可接入（待办）；CGC 已内置基础枪械 HUD/过热 HUD，本项聚焦 Arcana 的附加 HUD 与覆盖层。**

依据：

- CGC 覆盖层框架：`ClientOverlayRegistry` / `OverlayManager` / `BuiltinOverlayType`（`CROSSHAIR`、`SHOOTER_HUD`、`GUN_HUD`、`PROJECTILE_HUD`、`SHOOT_FEEDBACK`、`SHOOTER_OPERATION`、`GUN_STATE`、`GUIDE_TIP`、`DEBUG_INFO`）、`IOverlayManager` / `IOverlaySubManager`，以及 `IPrepareRenderOverlayEvent` / `IRenderOverlayEvent` / `IRenderGuiEvent` / `IPrepareRenderGuiEvent`（`client/src/main/java/dev/xcolorful/customgun/client/api/gui/overlay/`、`client/api/event/`）。
- `S2CAddHUD` 类自定义 HUD 项可作为 Overrider 自有覆盖层注册；`DefaultGunHud` / `GunHeatOverlay` 已内置，扩展枪械 HUD 显示（`show_hud`、淡出、附加弹药）可通过 Mixin CGC HUD 或自定义 overlay 实现。
- 变量替换可复用 CGC 的 `core/text/placeholder/`（`PlaceholderManager`、`IPlaceholderParser`、`ZeroingParser`、`GunAmmoParser`）——注意这是 CGC 物品/枪械文本占位符，不等同于 Bukkit PlaceholderAPI（F34）。
- 选弹 UI、TV/Flash/Frostbite 覆盖层分别依赖 F03/F09/F14；客户端配置项由 F30 承载。
- 风险：HUD 渲染事件与 CGC 内置 overlay 的绘制顺序需协调；变量替换机制需要定义作用域；未做运行时验证。

## 实现进度

- 已完成（commit `9a86d29`）：
  - 网络消息（1016–1022）：`S2CAddHUD/S2CRemoveHUD` 对应 `S2CMessageAddHUD`/`S2CMessageRemoveHUD`，`S2CMessageFlash`、`S2CMessageFrostbite`、`S2CMessageTVOverlay`、`C2SMessageGetVariable`、`S2CMessageSendVariable`；经 `ForgeNetworkRegistry` 复用 CGC `INetworkAdapter` 注册。
  - 服务端 `HudManager`（按玩家维护 HUD 元素、登录/重生/切维度重发、登出/停服清理、flash/frostbite/tv 发送）与 `VariableService`（内置变量、F11/F30 `Var_/VarFloat_/VarString_`、玩家扩展数据、可插拔 resolver）。
  - 客户端 `CustomHUDOverlay`（屏幕/世界空间、锚点/缩放/贴图/文本）、`VariableManager`（5 秒缓存、`%VarX$2$(默认值)%` 格式）、`PapiManager`（复用 F34）。
  - `FlashOverlay`、`FrostbiteOverlay`、`TVOverlay`（消息驱动，接口供 F09 使用）。
  - `GunContextManager` 最小实现（`S2CSendVariable` 的 `UTIL_API`/`VOLATILE` 状态、下挂锁定时间、弹药 HUD 淡出）；`CustomGunHudOverlay` 绘制附加弹药图标与过热条，`DefaultGunHudMixin` 在 `show_hud=false` 时隐藏 CGC `DefaultGunHud`；`hudAmmoFadeOut`/`showOverheatBarByDefault` 通过 `ClientConfig` 安全读取；`show_vanilla_damage_bar` 复用 F05，`SelectAmmoScreen` 复用 F03。
  - 调试指令 `/cgcmoverrider hud add|remove|clear|flash|frostbite|tv|tvstop`，日志 `[cgcmoverrider-debug] hud ...`。
- 暂缓/限制：F13 表达式解析器、F23 `ScopeManager`、F27 `ItemPreviewManager` 未实现（F09 导弹 TV 相机与数据源已由 `feature/missile-and-sound-hooks` 接入 `TVOverlay`）；`feed` 表面纹理路由与 F21 联动未接入；`GunContextManager` 模型部件渲染钩子未接入；F25/F26 等不属于 F24；未做运行时验证。详见 `docs/branches/feature/custom-display-and-hud-overlays.md`。
