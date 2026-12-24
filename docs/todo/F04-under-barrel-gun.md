# F04 下挂枪械切换

## 功能

- 通过 `under_barrel` 配置让枪械或配件挂载一把独立的「下挂枪械」。
- 下挂枪械拥有独立状态：NBT 键 `USING_UNDER_BARREL`、独立弹药与弹容量、开火模式、倍镜/瞄具、显示与淡出、切枪/瞄准行为等。
- 按键切换主枪与下挂枪，服务端与客户端同步；下挂枪的弹药、换弹、开火与后坐力独立计算。
- 与 F03（`ammo_types`）、F01（`UnderBarrel` 数据）、F11（脚本 API）联动。

## TaCZ Arcana 源码

- `0common/src/main/java/group/taczexpands/common/data/UnderBarrel.java`、`GunExtraHolder.java`、`AttachmentExtraHolder.java`。
- `0common/src/main/kotlin/group/taczexpands/common/nbt/GunKeys.kt`、`GunExtras.kt`。
- `0common/src/main/java/group/taczexpands/common/mixin/MixinModernKineticGunItem.java`、`MixinModernKineticGunScriptAPI.java`、`MixinLivingEntityAim.java`。
- `server/src/main/kotlin/group/taczexpands/server/util/GunManager.kt`、`server/.../network/`、`client/.../input/KeyInputs.kt`。
- `0common/src/main/kotlin/group/taczexpands/common/network/v1/c2s/`、`v2/c2s/` 相关按键包。

## 当前状态

- 上游已实现，依赖 TaCZ 枪械 ItemStack 的 NBT 与 `ModernKineticGunItem` 的内部逻辑，通过 Mixin 将下挂枪械信息挂在主枪 ItemStack 上。
- 下挂枪械并非独立物品，而是主枪 NBT 内的另一把枪的运行时数据；用户界面、动画与 HUD 均需按主/下挂状态切换。
- 与 F03/F11/F24 紧密耦合。

## 能否接到 CGC

**结论：CGC 具备对应结构，可接入（待办），但主枪与下挂枪的运行时分离需要 Mixin 与适配层。**

依据：

- CGC 的枪械运行时由 `GunManagerGroup` / `GunManager` / `IGunRuntime` 管理，可扩展 sub-manager；但单个 `GunItem` / `IGun` 只对应一把枪，没有「主枪 NBT 内嵌第二把枪」的模型：`core/src/main/java/dev/xcolorful/customgun/core/item/gun/GunItem.java`、`core/api/item/gun/IGunDataAccess.java`、`core/api/gun/*`、`core/api/entity/ILivingShooter.java`。
- CGC 的 `IGunOperator`（`core/src/main/java/dev/xcolorful/customgun/core/api/entity/shooter/operator/IGunOperator.java`）提供 `cgc$draw`、`cgc$aim`、`cgc$shoot`、`cgc$reload`、`cgc$bolt`、`cgc$switchFireMode` 等动作，可在动作路由层按 `USING_UNDER_BARREL` 状态分派到主枪或下挂枪实例。
- CGC 的射击状态与同步由 `IShooterState` / `ISynGunState` / `IShooterLatency` 承担，下挂枪状态同步需接入 CGC 的网络包（或 Overrider 自建消息）。
- 风险：下挂枪需要独立的枪械数据访问、弹药消耗与渲染替换，涉及 CGC 运行时核心与客户端模型/HUD 切换，改动面大；未做运行时验证。
