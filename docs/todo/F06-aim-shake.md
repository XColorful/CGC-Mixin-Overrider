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

## 实现进展（feature/aim-shake-and-gun-shield）

> 状态：🚧 部分完成（提交 `3164577`）

### 已完成

- 数据：复用 F01 的 `GunExtraHolder.aimShake`（`AimShake`）；新增 `core/extras/ExtrasLookup` 从物品与 CGC 资源索引读取枪械 `extras`。
- NBT 倍率：`core/extras/GunExtrasNbt` 按上游 `GunKeys` / `GunExtras` 读取枪械物品 `Extras` 复合标签与玩家扩展数据中的 `AimShakeXModifier` / `AimShakeYModifier` / `AimShakeFrequencyModifier` 浮点键（默认 `1.0`），两者相乘后作用于幅度/频率；缺省或类型不符时回退默认值。
- 客户端瞄准抖动：`client/shake/ShakeManager` 每客户端 tick 检查主手枪械 `extras.aim_shake` 与 CGC 同步瞄准状态（`ILivingShooter.cgc$getSynIsAiming`），按上游创建/更新持续 24 小时的 `Shake`（`delay` / `frequency_hz` / `randomness` / `dynamic_phase_offset` / `phase_offset_*` 语义与上游一致）；`client/shake/Shake` 按帧时间采样俯仰/偏航偏移并在动态相位周期切换时重新随机相位，包含随机噪声。
- 相机叠加：`client/event/ClientOverriderEventHandlers` 通过 CGC `IEventRegister` 注册 `CLIENT_TICK_EVENT`（NORMAL）与 `COMPUTE_CAMERA_ANGLES_EVENT`（LOW，位于 CGC 后坐力/镜头动画之后、归零修正之前），仅对事件 `pitch` / `yaw` 做累加与 `[-90, 90]` 夹取，不改写玩家朝向，兼容 CGC 归零计算与光影相机事件链；退出世界时 `ShakeManager.reset()` 清理状态。
- 服务端触发与网络：新增 `S2CMessageShake` / `S2CMessageStopShake`（实现 CGC `IMessage`，经 `SendUtils` 发送），在 `ForgeNetworkRegistry` 注册消息 ID `1002` / `1003`；`core/shake/OverriderShakeService` 提供服务端触发/停止入口；新增调试指令 `/cgcmoverrider shake trigger|stop ...`（写入 `[cgcmoverrider-debug]` 日志）用于验证服务端 S2C 抖动链路。客户端 `_S2CMessageShake` 将一次性抖动加入触发列表，`_S2CMessageStopShake` 清空该列表（不影响瞄准抖动），对应上游 `S2CShake` / `StopShake`。
- 与上游差异：瞄准抖动本身按上游语义由客户端根据已同步数据计算（上游不存在服务端下发瞄准抖动的包）；上游在渲染帧直接改写 `player.xRot/yRot`，本实现改为仅叠加相机事件角度，避免与 CGC 相机计算/输入/光影冲突，不改变实际开火方向。

### 暂缓与限制

- NBT 写入接口（设置枪械/玩家 `AimShake*Modifier`、脚本 API）随 F11 接入；当前仅提供读取与倍率生效。
- 技能动作 `Shake`（F14）可直接调用 `OverriderShakeService.triggerShake/stopShake` 与 `ShakeSpec`，技能 YAML 与触发器分发待 F12/F14。
- 与 F23 瞄具渲染（镜片后处理下的抖动表现）及 F32 Iris 光影联调未做运行时验证。
- 未做游戏内运行时验证（未启动服务端/客户端），手动验证项见根目录 `TESTING.md` 与 `docs/branches/feature/aim-shake-and-gun-shield.md`。
