# F06 瞄准抖动

## 功能

- 枪械通过 `aim_shake` 配置定义瞄准状态下的镜头抖动参数。
- 服务端计算/触发抖动并通过网络包（`Shake`）同步客户端，客户端 `ShakeManager` 在渲染/输入阶段叠加抖动。
- NBT 侧提供 `AimShake` 乘数键（`GunKeys` 的 modifier 系列），允许技能或配件修改抖动强度。
- 与 F11（脚本 API / NBT 修符）、F23（瞄具渲染）联动。

## TaCZ Arcana 源码

- `0common/src/main/java/group/taczexpands/common/data/AimShake.java`、`GunExtraHolder.java`。
- `0common/src/main/kotlin/group/taczexpands/common/nbt/GunKeys.kt`、`GunExtras.kt`。
- `0common/src/main/kotlin/group/taczexpands/common/network/v1/s2c/Shake.kt` 及对应序列化。
- `client/src/main/kotlin/group/taczexpands/client/input/ShakeManager.kt`。
- `server/src/main/kotlin/group/taczexpands/server/network/`（触发/下发）。
- `0common/src/main/java/group/taczexpands/common/mixin/MixinLivingEntityAim.java`、`MixinModernKineticGunItem.java`（读取抖动乘数）。

## 当前状态

- 上游已实现；抖动为服务端下发 + 客户端本地表现的组合，包含配置数据、网络同步与客户端叠加。
- 依赖 TaCZ 瞄准/开火逻辑与 Arcana 自己的 v1 网络包；`AimShake` 参数可被 NBT 乘数修改。

## 能否接到 CGC

**结论：CGC 具备对应结构，可接入（待办）。**

依据：

- CGC 没有 `aim_shake` 数据字段与抖动管理器；`GunData` / `GunExtra` 需按 F01 方案扩展。
- CGC 提供客户端相机/输入事件：`core/src/main/java/dev/xcolorful/customgun/client/api/event/` 下的 `IComputeCameraAnglesEvent`、`IClientTickEvent` 等，以及 `client/api/input/*`，可用于在渲染/输入阶段叠加抖动；`ShakeManager` 可作为独立客户端模块迁移。
- 服务端触发可挂在 CGC 的 `ShooterFireEvent` / `ShooterReloadEvent` 等射击事件（`core/src/main/java/dev/xcolorful/customgun/core/api/event/`），并使用 `INetworkAdapter`（`core/src/main/java/dev/xcolorful/customgun/core/api/network/INetworkAdapter.java`）注册自定义同步包（注意 F26/网络消息规范）。
- NBT 乘数修改可挂在 CGC 的 `ShooterGunModifierCache` / 修改器缓存事件上，或在读取抖动参数时叠乘。
- 风险：抖动需要与 CGC 的相机角度计算顺序一致（尤其开镜与光影下），未做运行时验证。
