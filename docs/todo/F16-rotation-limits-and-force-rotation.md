# F16 视角旋转限制与强制转向

## 功能

- `RotationLimit`（`0common/.../rotation/RotationLimit`）定义玩家视角旋转限制：水平/垂直范围、相对/绝对限制、速度限制等。
- `RotationManager` 服务端管理旋转限制与强制转向状态，`S2CRotationState` 同步客户端；`RotationController` 客户端在输入阶段应用限制/强制旋转。
- `ForceRotation` 技能动作驱动强制转向（`RotationSpec`）；`MixinLivingEntityAim` / `MixinLivingEntity` 接入瞄准与实体旋转。
- 与 F12/F14（技能/动作）、F17（相机）联动。

## TaCZ Arcana 源码

- `0common/src/main/java/group/taczexpands/common/rotation/RotationLimit.java`。
- `server/src/main/java/group/taczexpands/server/module/rotation/RotationManager.java`。
- `server/src/main/kotlin/group/taczexpands/server/config/action/ForceRotation.kt`、`.../action/rotation/RotationSpec*.kt`。
- `client/src/main/kotlin/group/taczexpands/client/input/RotationController.kt`。
- `server/src/main/kotlin/group/taczexpands/server/network/`、`0common/.../network/`（旋转状态包）。
- `server/src/main/java/group/taczexpands/server/mixin/MixinLivingEntityAim.java`。

## 当前状态

- 上游已实现；服务端维护旋转限制与强制转向目标，客户端在鼠标输入/视角更新时应用，并通过网络与服务端同步。
- 依赖 Arcana 网络包与输入层；强制转向需要与瞄准、相机系统协调。

## 能否接到 CGC

**结论：CGC 具备对应结构，可接入（待办）。**

依据：

- CGC 有客户端相机/输入事件：`core/src/main/java/dev/xcolorful/customgun/client/api/event/` 的 `IComputeCameraAnglesEvent`、`IClientTickEvent`，以及 `client/api/input/*` 的鼠标与按键事件，可用于在每帧/每 tick 限制或覆盖玩家视角；`RotationController` 可迁移为客户端模块。
- 服务端可使用 `IServerPlayerTickEvent` 下发布局，并通过 `INetworkAdapter` 注册旋转状态同步包；CGC 的 `ILivingShooter` / `IShooterState` 提供瞄准状态来源。
- 强制转向作用于服务端玩家 yaw/pitch（实体数据同步），CGC 的 `ISynGunState` 与 `ILivingShooter` 可协助保持服务端/客户端视角一致。
- 风险：客户端渲染相机与逻辑视角（yaw/pitch）在 CGC 中由不同路径处理，需确认 `IComputeCameraAnglesEvent` 的时机（尤其开镜/光影）；未做运行时验证。

## 实现进度（feature/rotation-and-camera）

- 已实现：`core/rotation/RotationLimit`、`RotationMath`、`RotationSpec`、`ForceRotationSpec`、`RotationManager`、`RotationEventHandlers`；`S2CMessageRotationState`（S2C ID 1010，带 revision）与 `S2CMessageForceRotation`（S2C ID 1011）同步；客户端 `RotationController` 与 `RotationClientEventHandlers`，通过 `EntityTurnMixin` 在 `Entity#turn` 应用范围钳制或屏蔽强制转向期间的鼠标输入；服务端在 `SERVER_PLAYER_TICK_EVENT` 应用限制/平滑强制转向（smoothstep）并通过仅旋转的原版传送包同步，支持定时限制、状态限制、移动/姿态/物品变化释放与 F15 `ROTATE` 锁联动；登出/重生/切维度/停服清理；调试指令 `/cgcmoverrider rotation ...`。
- 未完成/限制：F12/F14 技能动作与 `ForceRotation`/`RotationSpec` 配置解析未接入（仅提供 `RotationSpec`、`RotationManager.applyLimit`/`applyStatusLimit`/`forceRotation` 接口）；速度限制未实现；`releaseOnMove` 按位移距离判断；强制转向期间绕过范围限制（与上游一致）；未做游戏内运行时验证。
- 分支记录：[feature/rotation-and-camera.md](../branches/feature/rotation-and-camera.md)。
