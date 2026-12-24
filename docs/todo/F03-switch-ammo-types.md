# F03 多弹种与临时切换弹药

## 功能

- 枪械通过 `ammo_types` 支持多种弹药；`switch_ammo_condition` 控制切换条件。
- 临时切弹状态记录在 NBT：`EXTRA_AMMO`、`OVERRIDE_BULLET_AMOUNT`、`USING_UNDER_BARREL` 等键（`GunKeys`）。
- 按键切换弹药、弹出选弹界面（`SelectAmmoScreen`），同步客户端/服务端状态；切弹时控制模型与动画。
- 支持将未使用弹药归还（`returnAmmoAllTypeCreativeAmmoBox` 配置项），以及 `ammo_types` 与下挂枪械（F04）联动。
- 扩展 TaCZ `ModernKineticGunScriptAPI` 读取/消费多弹种弹药、`AttachmentExtra` 上的 `ammo_types` 覆盖。

## TaCZ Arcana 源码

- `0common/src/main/java/group/taczexpands/common/data/GunExtraHolder.java`、`AttachmentExtraHolder.java`、`SwitchAmmoCondition.java`。
- `0common/src/main/kotlin/group/taczexpands/common/nbt/GunKeys.kt`、`GunExtras.kt`。
- `0common/src/main/java/group/taczexpands/common/mixin/MixinModernKineticGunItem.java`、`MixinModernKineticGunScriptAPI.java`。
- `0common/src/main/kotlin/group/taczexpands/common/network/`：v1/v2 切换弹药相关包（`SwitchAmmo`、`ActionKey` 等）。
- `client/src/main/kotlin/group/taczexpands/client/gui/SelectAmmoScreen.kt`、`client/.../input/KeyInputs.kt`。
- `server/src/main/kotlin/group/taczexpands/server/network/c2s/` 与 `server/.../config/ServerConfig.kt`（`returnAmmoAllTypeCreativeAmmoBox`）。

## 当前状态

- 上游已实现，依赖服务端与客户端协同的临时切弹状态与 NBT 同步。
- `GunData` 本身只有单一主弹药（TaCZ 侧），多弹种完全由 Arcana 的 NBT 状态与脚本 API 覆盖实现。
- 与 F04（下挂）、F11（脚本 API）、F24（HUD 显示）交叉。

## 能否接到 CGC

**结论：CGC 具备对应结构，可接入（待办）。**

依据：

- CGC 的 `GunData` 只有单一 `ammoLocation`，弹药匹配/消耗/虚拟备弹/背包直读由 `IGunAmmoDataAccess`（`core/src/main/java/dev/xcolorful/customgun/core/api/item/gun/IGunAmmoDataAccess.java`）提供，没有多弹种列表与临时切换状态。
- 可在 CGC 运行时（`core/src/main/java/dev/xcolorful/customgun/core/api/gun/`、`GunManagerGroup` / `GunManager` / `IGunRuntime`）登记额外运行时状态，或通过 Mixin 在 `GunItem` 的 NBT 中读写切换键；CGC 的 `core/api/gun/*` 与 `IGunExpAccess` 提供扩展访问。
- 选弹界面可基于 CGC 客户端屏幕与 HUD 事件实现；`SelectAmmoScreen` 逻辑可参考但需按 CGC 界面/按键 API 重写，`client/api/input/*` 提供 `CustomInputKey`、`IMouseScrollingEvent` 等。
- 弹药归还与创意模式逻辑需接入 CGC 的 `IGunAmmoDataAccess` 消费/返还流程。
- 风险：CGC 弹药消耗路径集中在 `GunAmmoDataAccess` / `GunItem` 内部，需保证多弹种切换与换弹、开火、卸弹逻辑一致；未做运行时验证。
