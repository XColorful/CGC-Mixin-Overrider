# F17 镜头路径、远程相机与视角状态

## 功能

- `CameraPath` 数据与 `S2CSendCameraPath` 下发镜头路径，客户端 `CameraManager` / `CameraInterpolation` 沿路径平滑移动相机。
- 远程相机：`RemoteCameraSession`、`CameraPathSession`、`SetCamera` / `SetSurfaceCamera` 动作；`C2SViewState` / `S2CViewState` 同步玩家视角状态。
- 服务端 `CameraViewStateManager` / `PlayerViewState`、`CameraRaycastService` 提供相机视角状态与射线追踪（F13 条件）。
- `SurfaceCamera` / `SurfaceOverride` / `SurfacePose` / `SurfaceUpdate`（F21）基于此实现屏幕/监控台相机画面。
- 与 F09（TV/无人机）、F14（动作）、F21（屏幕系统）联动。

## TaCZ Arcana 源码

- `0common/src/main/kotlin/group/taczexpands/common/data/CameraPath.kt`。
- `0common/src/main/kotlin/group/taczexpands/common/network/v2/s2c/S2CSendCameraPath.kt`、`S2CSurfaceCamera.kt`、`.../c2s/C2SViewState.kt`。
- `client/src/main/kotlin/group/taczexpands/client/input/CameraManager.kt`、`CameraInterpolation.kt`、`RemoteCameraSession.kt`、`ViewStateManager.kt`。
- `server/src/main/kotlin/group/taczexpands/server/util/CameraPathSession.kt`、`CameraViewStateManager.kt`、`PlayerViewState.kt`。
- `client/src/main/java/group/taczexpands/client/render/surface/SurfaceCamera.java`、`SurfaceOverride.java`、`SurfacePose.java`、`SurfaceUpdate.java`。
- `server/src/main/kotlin/group/taczexpands/server/config/action/SetCamera.kt`、`SetSurfaceCamera.kt`。

## 当前状态

- 上游已实现；相机控制由服务端会话驱动，客户端相机模块接管游戏相机位置/朝向，网络包同步状态。
- 与 F21 屏幕系统共享 `SurfaceCamera`；远程相机依赖 F14 动作与 F12 技能。

## 能否接到 CGC

**结论：CGC 具备对应结构，可接入（待办）。**

依据：

- CGC 客户端相机事件包括 `IComputeCameraAnglesEvent`（`core/src/main/java/dev/xcolorful/customgun/client/api/event/`），以及 `IRenderLevelStageEvent` 等渲染阶段钩子；`CameraManager` / `CameraInterpolation` 可在这些事件或 Mixin 游戏相机渲染中接管相机。
- 相机路径与视角状态可通过 `INetworkAdapter`（`core/src/main/java/dev/xcolorful/customgun/core/api/network/INetworkAdapter.java`）注册 C2S/S2C 消息；服务端会话管理可挂在 `IServerPlayerTickEvent` / `IServerTickEvent`。
- CGC 的 `ILivingShooter` / `IShooterState` 提供玩家瞄准/视角状态来源；相机射线追踪可复用 CGC 世界射线或 Arcana 的 `CameraRaycastService` 逻辑。
- 屏幕相机（F21）的 `SurfaceCamera` 与 CGC 渲染管线/模板渲染如何对接需要单独设计（可在 `IRenderLevelStageEvent` 或模板渲染中切换相机/投影矩阵）。
- 风险：接管游戏相机需要与 CGC 手动开镜/后坐力相机以及光影（F32）共存，存在冲突风险；未做运行时验证。

## 实现进度（feature/rotation-and-camera）

- 已实现：`core/camera/CoordinateType`、`CameraPath`、`CameraInterpolation`、`CameraPathSession`、`RemoteCameraSession`、`PlayerViewState`、`CameraView`、`CameraTraceResult`、`CameraViewStateManager`、`CameraRaycastService`、`CameraEventHandlers`；网络包 `C2SMessageViewState`（C2S ID 1012）、`S2CMessageCameraPath`（S2C ID 1013）、`C2SMessageCameraControl`（C2S ID 1014）、`S2CMessageRemoteCamera`（S2C ID 1015）；客户端 `CameraManager`、`RemoteCameraSession`、`ViewStateManager`、`CameraClientEventHandlers` 及 `CameraAccessMixin`（`@Invoker("setPosition")` 改写相机位置）、`KeyboardInputMixin`/`EntityTurnMixin` 输入锁；服务端远程相机使用原版 `ServerPlayer#setCamera`，视角采样走 CGC `COMPUTE_CAMERA_ANGLES_EVENT`/`RENDER_LEVEL_STAGE_EVENT`；调试指令 `/cgcmoverrider camera ...`。
- 未完成/限制：F21 的 `SurfaceCamera`/`SurfaceOverride`/`SurfacePose`/`SurfaceUpdate`/`SetSurfaceCamera` 未实现；F09 远程投射物/TV/无人机绑定与 F12/F14 `SetCamera` 动作未接入；`CameraRaycastService` 已供 F13 使用但尚无技能条件消费者；未做游戏内运行时验证。
- 分支记录：[feature/rotation-and-camera.md](../branches/feature/rotation-and-camera.md)。
