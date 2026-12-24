# F05 枪械耐久与损坏

## 功能

- 枪械通过 `durability` 配置拥有耐久与损坏概率 `damage_probability`。
- 损坏时可按 `remove_on_damaged` / `remove_delay` 延迟销毁，并可选显示原版耐久条（`show_vanilla_damage_bar`）。
- 耐久值通过 NBT 键 `DURABILITY_DAMAGE` 存于枪械物品；服务端 `GunDurabilityManager` 管理损坏、概率与延迟移除。
- 枪械物品与索引支持耐久条渲染与 Tooltip 展示。

## TaCZ Arcana 源码

- `0common/src/main/java/group/taczexpands/common/data/GunExtraHolder.java`（`durability`、`damage_probability`、`remove_on_damaged`、`remove_delay`、`show_vanilla_damage_bar`）。
- `0common/src/main/kotlin/group/taczexpands/common/nbt/GunKeys.kt`（`DURABILITY_DAMAGE`）。
- `server/src/main/kotlin/group/taczexpands/server/module/gun_durability/GunDurabilityManager.kt`。
- `0common/src/main/java/group/taczexpands/common/mixin/MixinAbstractGunItem.java`（耐久条/耐久渲染）。
- `server/src/main/kotlin/group/taczexpands/server/TACZExpandsServer.kt`（tick/事件注册）。

## 当前状态

- 上游已实现；服务端在开火/受击等事件中扣减耐久并判定损坏概率，客户端根据 NBT 显示耐久条。
- 依赖 TaCZ 枪械物品的 `isBarVisible` / `getBarWidth` / `getBarColor` 等物品渲染钩子。
- 与 F01（数据）、F14/F12（动作/触发器）关联。

## 能否接到 CGC

**结论：CGC 具备对应结构，可接入（待办）。**

依据：

- CGC 的 `GunItem`（`core/src/main/java/dev/xcolorful/customgun/core/item/gun/GunItem.java`）没有耐久与伤害条实现；但 CGC 有通用物品渲染/界面扩展钩子 `IClientItemExtensionProvider` / `ClientItemExtension`，以及 `BaseTooltip*` 工具提示体系（`client/api/gui/tooltip/*`），可扩展耐久条与提示。
- CGC 事件系统可挂到开火/受击/换弹以触发耐久扣减：`core/src/main/java/dev/xcolorful/customgun/core/api/event/` 下的 `ShooterFireEvent`、`ILivingHurtEvent` 等，以及 `IServerTickEvent` / `IServerPlayerTickEvent`。
- `GunDurabilityManager` 纯服务端逻辑可较直接地迁移为独立 manager，通过 CGC 事件驱动；NBT 键可挂在枪械物品的 `CompoundTag` 上，遵循 CGC NBT 规范。
- 风险：耐久条与 Tooltip 需要适配 CGC 的 `GunTooltip` / `GunBaseInfoPart` 等；`remove_on_damaged` 与 CGC 物品栏/枪械管理器交互需验证；未做运行时验证。
