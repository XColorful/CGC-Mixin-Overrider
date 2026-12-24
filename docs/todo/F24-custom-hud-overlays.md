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
