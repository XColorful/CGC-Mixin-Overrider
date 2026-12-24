# 分支处理记录：feature/rotation-and-camera

> 本文件保存 `feature/rotation-and-camera` 分支的处理记录、待测试项、测试状态与 PR 进度。
> 后续测试与 PR 进展请直接更新本文件，不要只留在对话记录中。
> 游戏内测试主清单见根目录 [TESTING.md](../../../TESTING.md)（可直接勾选）；本文件的测试项为分支备份记录。
> Wiki 位于 `docs/wiki/` 并已同步到本地 `../CGC-Mixin-Overrider.wiki/`（CC-BY-SA-4.0）。

## 基本信息

- 分支：`feature/rotation-and-camera`
- 基线：`e4d7e2c Merge pull request #9 from XColorful/feature/ammo-switching-and-under-barrel`（已包含 F01–F08、F10–F11、F28–F30、F34 等既有实现）
- 范围：`TODO.md` 中 F16 视角旋转限制与强制转向、F17 镜头路径、远程相机与视角状态
- 提交：
  - `865677c` feat: implement F16 rotation limits and force rotation
  - `af72e45` feat: implement F17 camera path, remote camera and view state
  - 本次文档提交：TODO / TESTING / docs/todo / 分支记录 / docs/wiki 同步
  - 本地 wiki 提交：`441ede0` wiki: document F16 rotation and F17 camera debug commands、`8070a19` wiki: clarify F16 rotation debug command semantics（`D:\Github\CGC-Mixin-Overrider.wiki`，仅本地提交未推送）
- 编译验证：执行 `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`
  - F16 实现后：`BUILD SUCCESSFUL in 31s`（首次因 `RotationCommand` 指令链括号错误编译失败，补齐括号后通过）
  - F17 实现后：`BUILD SUCCESSFUL in 31s`（首次因 `CameraCommand` 指令链括号错误编译失败，补齐括号后通过）
  - 修正 `CameraAccessMixin` 为接口 `@Invoker` 使 refmap 生成 `setPosition` 映射后：`BUILD SUCCESSFUL in 26s`
  - 编译警告：既有 `AttachmentCategoryMixin` 的 `@Shadow` 字段告警；`FMLJavaModLoadingContext.get()` 弃用（沿用 CGC 写法）；`TempExplodeMixin` 使用/覆盖 CGC `_TempExplode` 弃用 API notice；本次新增代码无新编译警告
  - `reobfJar` 产出的 `forge-compat/build/libs/cgcmoverrider-0.0.0-forge-1.20.1.jar` 包含新增类、更新后的 `cgcmoverrider.mixins.json`、`cgcmoverriderclient.mixins.json` 与 `cgcmoverrider.refmap.json`
  - refmap 已核对包含 `CameraAccessMixin#setPosition` → `m_90581_(Lnet/minecraft/world/phys/Vec3;)V`、`EntityTurnMixin#turn` → `Lnet/minecraft/world/entity/Entity;m_19884_(DD)V`
- 运行时验证：未执行（未启动服务端/客户端，未做游戏内验证；下列行为均为静态实现与编译验证，需实机确认）
- 新增 AI 标记：`@PureAiGenerated` 147 处、`@NeedHumanReview` 147 处（F16 54 + F17 93；构造器受注解 Target 限制未标注；修改已有代码新增的局部行按既有模式未额外标注）
- 修改已有代码：`OverriderCommands`（挂载 rotation/camera 调试指令）、`ForgeNetworkRegistry`（注册 1010–1015 消息）、`ForgeOverriderSetup`（注册 `RotationEventHandlers`、`CameraEventHandlers`）、`ForgeOverriderEvents`（登出/停服清理旋转与相机状态）、`ForgeClientOverriderSetup`（注册 `RotationClientEventHandlers`、`CameraClientEventHandlers`）、`ForgeClientOverriderEvents`（断开世界清理旋转/相机/远程相机/视角采样）、`EntityTurnMixin`（接入 F17 转向锁与 F16 `RotationController.turn`）、`KeyboardInputMixin`（合并 F17 移动/跳跃/疾跑锁）、`cgcmoverriderclient.mixins.json`（登记 `CameraAccessMixin`）、`ServerConfig`（新增 `getRayTraceDistance()` 读取既有 `rayTraceDistance` 配置）、中英文语言文件
- 依赖与资产：无新增编译期/运行时依赖；未新增美术/音频二进制资产；未新增配置项（`rayTraceDistance` 为既有配置项，本次仅补充读取方法）
- 网络消息 ID：新增 `1010` S2C `S2CMessageRotationState`、`1011` S2C `S2CMessageForceRotation`、`1012` C2S `C2SMessageViewState`、`1013` S2C `S2CMessageCameraPath`、`1014` C2S `C2SMessageCameraControl`、`1015` S2C `S2CMessageRemoteCamera`（既有 1000–1009 不变）
- 待审查平台 API 使用：
  - `core` 未引入 Forge/NeoForge/Bukkit import；新代码使用的 Minecraft 原版 API：
    - F16：`Entity`/`ServerPlayer` 的 yaw/pitch 读写与 `yRotO`/`xRotO`、`ServerPlayer#connection.teleport(x,y,z,yaw,pitch,Set<RelativeMovement>)`（仅旋转同步 `RelativeMovement.X/Y/Z`）、`ServerPlayer#getId`/`isAlive`/`level().dimension()`、`player.getInventory().selected`、`ItemStack.isSameItemSameTags`、`Pose`、`Mth`、`ResourceKey<Level>`；CGC API：`IMessage`、`SendUtils`、`INetworkAdapter`、`IEvent`/`EventType`/`EventPriority`/`IEventHandler`/`IEventRegister`、`SERVER_TICK_EVENT`/`SERVER_PLAYER_TICK_EVENT`/`PLAYER_RESPAWN_EVENT`/`ENTITY_TRAVEL_DIMENSION_EVENT`/`CLIENT_TICK_EVENT`、`ActionLockManager`（`hasStatus`/`removeCancel`/`notifyStatusEntry`/`notifyStatusLeave`）
    - F17：`ServerPlayer#setCamera(Entity)`、`Entity#getEyePosition`/`getLookAngle`/`getViewYRot`/`getViewXRot`/`getDeltaMovement`/`isRemoved`/`isAlive`、`ServerLevel#hasChunkAt`/`clip`、`ClipContext`、`ProjectileUtil.getEntityHitResult`、`AABB`、`BlockPos.containing`、`Vec3.directionFromRotation`/`yRot`/`xRot`、`Mth`、`ResourceKey<Level>`、客户端 `Camera#getYRot`/`getXRot`/`getPosition`、`Minecraft#setCameraEntity`/`getCameraEntity`/`gameRenderer.getMainCamera`、`CameraType`、`LocalPlayer`、`ResourceLocation`；CGC API：`IClientTickEvent`、`IComputeCameraAnglesEvent`、`IRenderLevelStageEvent`/`RenderLevelStage.AFTER_ENTITIES`、`SendUtils`、`ServerConfig.getRayTraceDistance()`
  - `forge-compat` Mixin 注入/访问 CGC 内部与原版方法：
    - `CameraAccessMixin`：`@Mixin(Camera.class)` 接口 Mixin + `@Invoker("setPosition")`（refmap 映射 `m_90581_`），供 `client/camera/CameraPositionAccess` 在 `IComputeCameraAnglesEvent` 中覆盖相机坐标
    - `EntityTurnMixin`：`@Inject(method = "turn", HEAD, cancellable = true)`（refmap 映射 `Entity#turn`），依次检查 F15 动作锁、F17 镜头路径/远程相机转向锁，再交给 `RotationController.turn`
    - `KeyboardInputMixin`：`tick` TAIL 注入，合并 F17 移动/跳跃/疾跑输入锁
  - 上述 API 是否需要兼容封装请审查确认
- 推送状态：已推送 `feature/rotation-and-camera` 与本地 wiki
- PR：https://github.com/XColorful/CGC-Mixin-Overrider/pull/10（待审查）

## 提交记录

| 顺序 | commit | 编号 | 功能 | 主要新增/修改 |
| --- | --- | --- | --- | --- |
| 1 | `865677c` | F16 | 视角旋转限制与强制转向 | `core/rotation/`：`RotationLimit`、`RotationMath`、`RotationSpec`、`ForceRotationSpec`、`RotationManager`、`RotationEventHandlers`；`core/network/message/S2CMessageRotationState`、`S2CMessageForceRotation`；`client/rotation/RotationController`、`client/event/RotationClientEventHandlers`、`client/network/message/_S2CMessageRotationState`、`_S2CMessageForceRotation`；`core/command/sub/RotationCommand`；`EntityTurnMixin`、`ForgeNetworkRegistry`、`ForgeOverriderSetup`、`ForgeOverriderEvents`、`ForgeClientOverriderSetup`、`ForgeClientOverriderEvents`、`OverriderCommands`、中英文语言文件 |
| 2 | `af72e45` | F17 | 镜头路径、远程相机与视角状态 | `core/camera/`：`CoordinateType`、`CameraPath`、`CameraInterpolation`、`CameraPathSession`、`RemoteCameraSession`、`PlayerViewState`、`CameraView`、`CameraTraceResult`、`CameraViewStateManager`、`CameraRaycastService`、`CameraEventHandlers`；`core/network/message/C2SMessageViewState`、`C2SMessageCameraControl`、`S2CMessageCameraPath`、`S2CMessageRemoteCamera`；`client/camera/`：`CameraPositionAccess`、`CameraManager`、`RemoteCameraSession`、`ViewStateManager`；`client/event/CameraClientEventHandlers`、`client/network/message/_S2CMessageCameraPath`、`_S2CMessageRemoteCamera`；`forgeclient/mixin/CameraAccessMixin`；`core/command/sub/CameraCommand`；`ServerConfig`、`KeyboardInputMixin`、`EntityTurnMixin`、`cgcmoverriderclient.mixins.json`、其余注册/清理钩子与语言文件 |
| 3 | 本次提交 | 文档 | F16/F17 状态、测试项与 Wiki | 更新 `TODO.md`、`docs/todo/F16-rotation-limits-and-force-rotation.md`、`docs/todo/F17-camera-path-and-view-state.md`、`TESTING.md`，新增本分支记录，更新 `docs/wiki/command/Debug command.md` 并同步本地 wiki |

## 实现摘要

### F16 视角旋转限制与强制转向

- 数据与数学：
  - `RotationLimit` 定义已解析限制：`yawCenter`（当前参考偏航）、相对该中心的 `yawMin`/`yawMax` 偏移、绝对 `pitchMin`/`pitchMax`（-90..90），构造时校验有限值与范围。
  - `RotationSpec` 对应 F12/F14 技能配置：`yawMin/yawMax/pitchMin/pitchMax`、`yawReference`（`CURRENT`/`FIXED`）、`pitchReference`（`CURRENT`/`HORIZONTAL`/`FIXED`）、`yawCenter/pitchCenter`、`releaseOnMove/releaseOnPoseChange/releaseOnItemChange`；`centered(...)` 以当前水平视角与 `HORIZONTAL` 俯仰生成默认范围。
  - `ForceRotationSpec` 记录目标 yaw/pitch、`relative` 与 `durationTicks`（`0` 立即生效），`instant(...)` 工厂方法。
  - `RotationMath.apply(limits, oldYaw, oldPitch, requestedYaw, requestedPitch)` 按上游交集算法将多个限制求交（偏航按最短弧区间），无交集或非法时保持旧角度；`wrap` 归一化角度。
- 服务端 `RotationManager`：
  - 以 `UUID` 维护多来源限制（`(status, identifier)` 键，最多 `S2CMessageRotationState.MAX_SOURCES=32`）、强制转向与 per-player revision。`applyLimit` 添加定时限制（`durationTicks <= 0` 移除同 identifier），`applyStatusLimit` 在状态已存在时添加状态限制，`removeLimit`/`removeStatusLimit`/`leaveStatus` 移除；添加限制时移除同来源/identifier 的 F15 `ROTATE` 动作锁（`ActionLockManager.removeCancel`），避免完全锁转覆盖范围限制。
  - 释放条件在 `SERVER_TICK_EVENT` 检查：玩家死亡/离线、到期、切换维度、状态离开、`releaseOnMove`（位移平方 > 0.0004）、`releaseOnPoseChange`（`Pose` 变化）、`releaseOnItemChange`（主手物品或快捷栏槽位变化）；每 20 tick 周期重发状态，限制变化时立即发送递增 revision 的 `S2CMessageRotationState(limits, entityId, dimension)`。
  - 强制转向：`forceRotation(player, ForceRotationSpec)` 计算绝对/相对目标（偏航取最短弧、俯仰钳制 -90..90），先发取消包；`durationTicks <= 0` 立即通过 `S2CMessageForceRotation(target)` 与仅旋转的 `connection.teleport(x,y,z,yaw,pitch,Set.of(X,Y,Z))` 同步服务端与客户端；持续型保存在 `FORCES`，`SERVER_PLAYER_TICK_EVENT` 中按 smoothstep 插值更新服务端 yaw/pitch（`setYRot/setXRot` 与 `yRotO/xRotO`），到达后发送仅旋转传送包并保持目标 `FORCE_HOLD_TICKS=10` tick；`stopForceRotation` 取消并发送当前角度立即包；`isForcingRotation`、`hasLimits`、`getLimits`、`clear`/`clearAll`/`discardPlayer`。
  - 限制应用：非强制期间每 tick 调用 `RotationMath.apply`，若结果与服务端当前视角偏差 > 1e-3 则通过仅旋转传送包修正，并记录 `LAST_APPLIED` 作为下一 tick 的旧角度。
  - `RotationEventHandlers` 订阅 `SERVER_TICK_EVENT`、`SERVER_PLAYER_TICK_EVENT`、`PLAYER_RESPAWN_EVENT`、`ENTITY_TRAVEL_DIMENSION_EVENT`，在重生/切维度 `clear`。
- 客户端 `RotationController`：
  - `acceptState` 只接受 revision 递增、实体 ID 与维度匹配的状态，保存限制并刷新 `LEASE_TICKS=60` tick 租约；`acceptForceRotation` 持续型建立 `ForceTask`，立即型直接设置本地玩家 yaw/pitch 与 `yRotO/xRotO`。
  - `turn(entity, yaw, pitch)`（由 `EntityTurnMixin` 在 `Entity#turn` HEAD 调用）：仅 LocalPlayer；强制转向期间返回 `true` 取消鼠标转向；否则按 `MOUSE_TURN_SCALE=0.15` 计算请求角度、`RotationMath.apply` 钳制后反算以原版 `entity.turn` 应用（带 `applyingTurn` 重入保护）；`onClientTick` 处理租约衰减与强制转向 smoothstep 插值，`reset` 在断开世界时清空。
  - `EntityTurnMixin` 优先级：F15 `ROTATE` 动作锁 > F17 相机路径/远程相机转向锁 > F16 `RotationController.turn`（限制/强制转向）。
- 调试：`/cgcmoverrider rotation limit|statuslock|unlock|unlockstatus|statusenter|statusleave|force|stopforce|clear|get ...`，写入 `[cgcmoverrider-debug] rotation op=... player=...` 日志。

### F17 镜头路径、远程相机与视角状态

- 数据与插值：
  - `CoordinateType` 定义 `WORLD_SPACE`、`MODEL_SPACE_NO_ROTATION`、`MODEL_SPACE_Y_ROTATION_ONLY`、`MODEL_SPACE_WITH_ROTATION`；`CameraPath` 记录可选坐标/角度、`durationMillis` 与类型，带有限性/`durationMillis>=0`/类型校验及网络读写（可选字段用存在位编码）；`S2CMessageCameraPath` 限制最多 256 个路径点。
  - `CameraInterpolation` 提供 `smoothstep`、`rotation`（`Mth.rotLerp` 最短弧）、`catmullRom`。
- 服务端：
  - `CameraPathSession` 保存会话 ID、维度、各段时长与路径点；`resolveOrigin(sessionId, serverTick, level)` 校验会话与维度、在首个解析 tick 启动并检查目标区块已加载，以 Catmull-Rom 计算服务端原点；`isExpired` 在未启动超过 200 tick 或播放超过总时长 + 1000ms 时过期。
  - `RemoteCameraSession` 保存观察实体 ID、`allowMove`/`allowRotate`、到期 tick（`0` 表示不限时）与维度；`CameraViewStateManager.startRemoteCamera` 校验目标实体存在且非玩家自身，调用原版 `ServerPlayer#setCamera(entity)` 并发送 `S2CMessageRemoteCamera(active)`；`stopRemoteCamera` 清空视角状态、`player.setCamera(player)` 并可选通知客户端。
  - `CameraViewStateManager` 每玩家维护客户端视角状态、路径会话、远程会话与 `clientCamera`（来自 `UPDATE_CLIENT_CAMERA`）；`update` 校验来源为非 `PLAYER`、角度有限/俯仰合法、序列号递增、每 tick 仅接受一次，并按来源校验远程实体或路径会话；`handleControl` 处理 `UPDATE_CLIENT_CAMERA` / `UNBIND_CLIENT_CAMERA`（清理相机与路径）/ `UNBIND_CAMERA`（停止远程相机）；`startCameraPath` 校验至少 2 个路径点、每段非负时长与总时长上限 3,600,000ms，解析各坐标类型到世界坐标，`latestStartTick = serverTick + 200`，使用原子递增会话 ID；服务端 tick 清理过期远程/路径并丢弃空状态；重生/切维度/登出/停服清理。
  - `CameraRaycastService.trace` 通过 `resolve(player)` 取得当前观察视角（有效客户端视角年龄 0..5 tick：远程投射物用实体眼位与世界方向、镜头路径用会话原点与方向，否则回退玩家眼位/视线），以 `ServerConfig.getRayTraceDistance()` 为最大距离执行 `level.clip`（方块）与 `ProjectileUtil.getEntityHitResult`（实体），返回 `CameraTraceResult(type/location/blockPos/entity/distance)`，供 F13 条件消费。
- 客户端：
  - `CameraManager`：收到路径后保存原始相机类型，解析路径点（模型空间基于玩家位置与视角转换）、记录起始眼位与主相机 yaw/pitch；在 `IComputeCameraAnglesEvent`（LOWEST）按已过时间定位当前段，smoothstep 参数 + Catmull-Rom 位置（经 `CameraPositionAccess` → `CameraAccessMixin` `@Invoker("setPosition")` 设置相机世界坐标），yaw 最短弧插值、pitch/roll 线性插值，强制 `CameraType.THIRD_PERSON_BACK`，每 tick 发送一次 `UPDATE_CLIENT_CAMERA`；路径结束调用 `reset(true)` 恢复原相机类型并发送 `UNBIND_CLIENT_CAMERA`；`isMoveLocked`/`isRotateLocked` 按 `allowMove/allowRotate` 供输入锁使用。
  - `RemoteCameraSession`（客户端）：`S2CMessageRemoteCamera(active)` 时保存原相机类型、校验目标实体存在/存活/非玩家自身，设置原版 `mc.setCameraEntity(entity)` 与第一人称；每 tick 校验实体仍存在/存活/同相机实体，否则 `close(true)` 恢复玩家相机并向服务端发送 `UNBIND_CAMERA`；`resolveCameraAngles` 在目标速度平方 > 0.001 时按运动方向计算 yaw/pitch，否则使用实体视图角度；`close(false)` 处理服务端下发 inactive 或断开世界。
  - `ViewStateManager`：在 `RENDER_LEVEL_STAGE_EVENT` 的 `AFTER_ENTITIES` 阶段每客户端 tick 采样一次主相机 yaw/pitch；远程相机激活且相机实体匹配时上报 `REMOTE_PROJECTILE`，否则镜头路径激活时上报 `CAMERA_PATH`，携带相机实体/路径会话 ID 与递增 sequence。
  - `CameraClientEventHandlers` 注册 `CLIENT_TICK_EVENT`（清理/校验）、`COMPUTE_CAMERA_ANGLES_EVENT`（LOWEST，路径覆盖位置角度；未激活路径且远程相机激活时按目标实体运动方向覆盖 yaw/pitch，roll=0）、`RENDER_LEVEL_STAGE_EVENT`（视角采样）。
  - 输入锁：`KeyboardInputMixin` 将 `CameraManager.isMoveLocked() || RemoteCameraSession.isMoveLocked()` 合并到前进/后退/左右/跳跃/疾跑屏蔽；`EntityTurnMixin` 将两者的转向锁与 F15 `ROTATE` 锁合并。
- 调试：`/cgcmoverrider camera path|remote|stop|state|trace ...`，写入 `[cgcmoverrider-debug] camera op=...` 日志。
- 与 F16 协同：`rotation force` 作用于玩家实体逻辑 yaw/pitch，不改变镜头路径的相机位置/角度；路径/远程相机输入锁与 F15/F16 叠加时以输入锁与 `ROTATE` 锁优先，互不清理对方状态，`/cgcmoverrider camera stop` 与 `rotation stopforce`/`clear` 分别管理各自状态；镜头路径 `reset` 发送 `UNBIND_CLIENT_CAMERA` 清理服务端 `clientCamera` 并清空路径会话。

## 暂缓与限制

- 运行时行为全部未验证（未启动客户端/服务端，未实机测试 Mixin 应用、视角限制/强制转向同步、镜头路径渲染、远程相机实体切换、视角采样或射线追踪）。
- F16：
  - 未接入 F12/F14 技能与动作系统：`ForceRotation`/`RotationSpec` 配置解析、状态进入/离开自动调用 `RotationManager`、`SetCamera` 等动作触发器均未实现，仅提供 `RotationSpec`、`ForceRotationSpec`、`RotationManager.applyLimit`/`applyStatusLimit`/`leaveStatus`/`forceRotation`/`stopForceRotation` 接口与 `/cgcmoverrider rotation` 调试指令；`releaseOnMove`/`releaseOnPoseChange`/`releaseOnItemChange` 只能由 Java API 传入 `RotationSpec` 测试，调试指令固定使用 `centered(...)`。
  - 未实现旋转速度限制/每 tick 最大转角；`RotationSpec` 的 `FIXED` yaw 参考与 `CURRENT`/`FIXED` pitch 参考仅由 API 使用，调试指令固定 `CURRENT`/`HORIZONTAL`。
  - 强制转向期间按上游语义绕过范围限制，结束后恢复限制；服务端强制转向与客户端平滑使用各自 tick 推进，存在轻微时序差，最终以服务端仅旋转传送包校正，需实机确认平滑观感与后坐力/抖动相机叠加。
  - 客户端 `RotationController.turn` 仅在 `Entity#turn` 收到鼠标转向时钳制，未拦截 CGC 其他直接改写 LocalPlayer yaw/pitch 的路径（如部分脚本/后坐力实现）；服务端每 tick 钳制作为权威兜底。
  - 服务端角度同步仅使用原版 `teleport` 仅旋转包包，未额外发送自定义 yaw/pitch 实体同步；`applyServerRotation(..., false)` 仅修改本地字段与 `yRotO/xRotO`，依赖原版玩家追踪包同步给其他客户端，需实机确认观察者看到的平滑度。
  - 状态限制要求状态已存在（`ActionLockManager.hasStatus`），`statuslock` 命令在状态未进入时不生效但仍返回成功并记录日志；添加限制会移除同来源/identifier 的 F15 `ROTATE` 动作锁，是否与 F12/F14 期望一致需审查。
  - `ActionLockManager` 状态集合最大来源数/限制来源上限（32）超限抛 `IllegalStateException`，命令路径未捕获该异常。
- F17：
  - 未实现 F21 的 `SurfaceCamera`/`SurfaceOverride`/`SurfacePose`/`SurfaceUpdate`/`SetSurfaceCamera`（屏幕/监控台相机画面），留待 F21；未实现 F09 的 TV/无人机/远程投射物绑定与自动切换，`REMOTE_PROJECTILE` 视角来源仅作为远程相机会话的标签复用；未实现 F12/F14 `SetCamera` 动作，仅提供 `CameraViewStateManager.startCameraPath`/`startRemoteCamera`/`stopRemoteCamera`/`resolve` 与 `CameraRaycastService.trace` 接口。
  - 镜头路径：客户端仅通过 `IComputeCameraAnglesEvent` 覆盖角度并经 `CameraPositionAccess` 覆盖原版 `Camera` 位置，强制 `THIRD_PERSON_BACK`；需实机确认与 CGC 第一人称手部/瞄具渲染、后坐力/瞄准抖动相机以及光影的叠加关系。路径起点使用客户端当前主相机 yaw/pitch，与调试指令构造的服务端起始节点可能有时序差；`CameraPath` 坐标系解析在客户端 `start` 时固定玩家位置/视角，模型空间路径不会随玩家后续移动实时跟随。
  - 镜头路径总时长上限 3,600,000ms（1 小时）、最多 256 个节点；`startCameraPath` 服务端解析坐标时依赖玩家当前方块位置且检查目标区块已加载，目标区块未加载则拒绝启动。
  - 远程相机：服务端使用原版 `ServerPlayer#setCamera`，客户端设置 `mc.setCameraEntity` 为第一人称；未像上游那样为远程投射物附加实体绑定/追踪同步，远程相机视角仅跟随实体眼位与运动方向/实体视角；`allowMove`/`allowRotate` 锁定的是玩家本地输入，服务端未额外拦截玩家移动包；目标实体跨维度、移除或死亡时自动恢复玩家相机并通知客户端。
  - 视角状态：客户端只在 `RENDER_LEVEL_STAGE_EVENT` 的 `AFTER_ENTITIES` 阶段采样；服务端只接受来源非 `PLAYER` 且年龄 ≤5 tick 的状态，否则 `resolve` 回退玩家自身眼位/视线；`C2SMessageViewState` 的 origin 字段当前发送 0（服务端按远程实体/路径会话原点解析），`clientCamera` 仅存储（`UPDATE_CLIENT_CAMERA` 写入）供后续 F21/远程渲染使用，尚未被任何逻辑读取。
  - `CameraRaycastService.trace` 使用 `ProjectileUtil.getEntityHitResult` 与 `level.clip`，未排除观察者/射手自身，命中实体时返回该实体；需按 F13 需求确认是否应过滤玩家自身。
  - 镜头路径与远程相机同时激活时：`COMPUTE_CAMERA_ANGLES_EVENT` 中镜头路径优先（`applyToCamera` 后若 `isModified()` 则跳过远程角度覆盖），`ViewStateManager` 也优先上报远程相机来源；两者联合使用时的停止顺序与语义需实机确认。
  - `KeyboardInputMixin` 的移动锁只清零输入并停止疾跑，不拦截服务端移动包；`CameraManager.reset` 仅在保存过相机类型时恢复，避免登出/无效路径覆盖用户设置。
  - `CameraAccessMixin` 采用接口 Mixin + `@Invoker("setPosition")`（`Camera#setPosition` 为 protected），refmap 已含 `m_90581_`；需实机确认接口 Mixin 与 `CameraPositionAccess` 在运行时正确应用。
- 通用：
  - 无新增 mixin 配置版本冲突验证；`EntityTurnMixin` 同时被 F15/F16/F17 修改，需确认优先级与 `@Inject` 冲突无告警。
  - 网络消息 1010–1015 需确认与服务端注册一致且 C2S 方向包只由客户端发送。

## 待测试项与测试状态

> 状态说明：`[ ]` 未测试 / 待测试；`[x]` 已测试通过；`[!]` 测试失败（请在条目下附现象）。
> 以下为分支创建时的原始测试清单备份；通过项请从根目录 `TESTING.md` 移出并归档到本节。

### F16 视角旋转限制与强制转向

> 需要客户端与服务端同时使用本分支构建；服务端指令需要权限等级 2。建议准备另一名观察者玩家/实体或第三人称视角确认服务端 yaw/pitch 同步。

- [ ] 范围限制：`/cgcmoverrider rotation limit <player> 200 -30 30 -60 60 cmd1` 后玩家视角被限制在当前水平朝向 ±30°、俯仰 -60..60，继续移动鼠标在边界处停住且不会抖动；`/cgcmoverrider rotation get <player>` 返回限制与 `forcing=false`，日志出现 `[cgcmoverrider-debug] rotation op=limit ...`；`unlock <player> cmd1` 后视角恢复自由
- [ ] 定时与多来源：`ticks` 到期后限制自动解除，`limit <player> 0 ... cmd1` 移除同 `identifier` 的定时限制；同时添加两个不同 `identifier` 的限制时取交集（例如两个 ±30° 限制交集更窄，无交集时保持原视角不抖动）；`clear <player>` 立即清除全部限制；玩家死亡重生、退出重进、切换维度后限制不残留
- [ ] 状态限制与 F15 联动：先 `statusenter <player> focus` 再 `statuslock <player> focus -45 45 -30 30 sid1`，限制在当前状态存在期间生效（同 `(focus, sid1)` 的 F15 `ROTATE` 状态锁被范围限制替换），`statusleave <player> focus` 后限制自动解除；`statusenter` + `statuslock` + `unlockstatus <player> focus sid1` 立即解除；未进入状态时 `statuslock` 不生效；再配合 `actionlock lock <player> rotate 100` 时鼠标完全不可转动
- [ ] 立即强制转向：`/cgcmoverrider rotation force <player> 90 0 false 0` 后玩家视角立即朝向 yaw=90、pitch=0，客户端与观察者看到的服务端朝向一致，日志 `op=force ... started=true`；强制期间鼠标无法改变视角；`get` 显示 `forcing=true`（平滑期间）
- [ ] 平滑强制转向：`/cgcmoverrider rotation force <player> 90 -20 false 20` 时视角在大约 20 tick 内以 smoothstep 平滑转到目标（跨 ±180° 走最短弧），到达后保持约 10 tick；中途 `stopforce <player>` 立即停在当前角度并可重新控制视角；`relative=true` 时按当前角度叠加偏移
- [ ] 强制与限制/瞄准共存：存在限制时执行 `force`，强制期间可超出限制角度，结束后限制重新生效并把视角钳回范围；强制转向期间 CGC 开镜/瞄具/后坐力/抖动无崩溃，射击方向与服务端实际朝向一致；`started=false`（玩家不存活/无效参数）时给出拒绝反馈
- [ ] 网络与启动：快速连续执行限制/解锁/状态切换时仅接受递增 revision，同实体/同维度校验不误拒绝；进入下界/末地后旧限制不残留；启动日志无 `Mixin apply failed`（尤其 `EntityTurnMixin`），refmap 正常应用

### F17 镜头路径、远程相机与视角状态

> 需要带 `rayTraceDistance` 配置（默认 128）的服务端与客户端构建；远程相机目标可先使用原版生物/盔甲架/掉落物。建议在有方块与实体的环境中测试 `state`/`trace`。

- [ ] 世界空间镜头路径：`/cgcmoverrider camera path <player> WORLD_SPACE 3000 10 70 10 90 -30 0 false false` 后相机在约 3 秒内沿 Catmull-Rom 样条平滑移动到目标坐标并转向 yaw=90/pitch=-30（切为第三人称背面视角），期间移动与鼠标转向被锁定；结束后恢复原视角、原相机类型与输入；日志 `[cgcmoverrider-debug] camera op=path ... session=...`
- [ ] 模型空间路径：分别以 `MODEL_SPACE_NO_ROTATION` / `MODEL_SPACE_Y_ROTATION_ONLY` / `MODEL_SPACE_WITH_ROTATION` 执行 `path`，相机终点相对玩家当前位置与朝向偏移符合命名（含玩家转动视角后的偏移）；`allowMove=true` / `allowRotate=true` 时可在镜头路径期间移动/转动；`<type>` 非法或坐标非有限时拒绝
- [ ] 路径中断与清理：路径播放中途执行 `/cgcmoverrider camera stop <player>` 或 `S2CMessageCameraPath` 空路径时立即恢复视角并通知服务端解绑；路径播放中退出重进、切换维度、死亡重生后无残留相机偏移/输入锁；`state` 显示 `pathSession=none`
- [ ] 远程相机：`/cgcmoverrider camera remote <player> <entity> 100 false false` 后玩家以第一人称跟随指定实体，移动/转向锁定，日志 `op=remote ... started=true`；目标实体移动时相机朝向随运动方向变化（静止时使用实体视线方向）；`allowMove`/`allowRotate` 为 `true` 时允许对应输入；`durationTicks` 到期、目标死亡/移除/跨维度或 `stop` 后恢复玩家相机并解绑
- [ ] 视角状态与射线追踪：镜头路径或远程相机激活时，`/cgcmoverrider camera state <player>` 输出的 `pathSession`/`remoteEntity` 与服务端解析视角 `origin`/`dir` 随相机变化并写入日志；`/cgcmoverrider camera trace <player>` 使用当前相机视角命中前方方块/实体并输出 `type`/`distance`/`entity`/`block`；无相机激活或客户端停止上报超过 5 tick 后回退为玩家自身眼位与视线
- [ ] 协同与相机回归：镜头路径/远程相机激活时执行 `rotation force`/限制，不崩溃且强制转向仅作用于玩家实体逻辑视角，停止相机后恢复正常；CGC 开镜/瞄具/手部渲染/第一人称显示在相机路径结束、远程相机结束及异常退出后均正常；`/cgcmoverrider camera stop` 后 `state` 无残留会话
- [ ] 启动与网络：启动日志无 `Mixin apply failed`（尤其 `CameraAccessMixin`、`KeyboardInputMixin`、`EntityTurnMixin`），refmap 含 `Camera#setPosition` 映射；客户端上报 `C2SMessageViewState` 与 `UPDATE_CLIENT_CAMERA` 无解码异常/日志刷屏；消息 ID 1010–1015 与服务端注册一致

## 审查重点

1. `core` 新增代码未引入平台包；但直接使用了原版 Minecraft 类（见"待审查平台 API 使用"），请确认哪些需要走项目兼容封装。
2. 服务端通过原版 `connection.teleport` 仅旋转包同步强制/钳制后的 yaw/pitch，以及客户端在 `Entity#turn` 中钳制鼠标转向，是否满足与 CGC 瞄准/开镜/后坐力/光影共存。
3. `EntityTurnMixin` 中 F15/F17/F16 三层优先顺序与 `KeyboardInputMixin` 合并运动锁的行为。
4. `CameraAccessMixin` 接口 Mixin + `@Invoker("setPosition")` 的运行时应用与 `CameraPositionAccess` 调用。
5. 状态限制与 F15 状态/`ROTATE` 锁的替换关系、`RotationSpec` 参考系语义与 F12/F14 未来对接方式。
6. 远程相机使用原版 `ServerPlayer#setCamera` + 客户端 `mc.setCameraEntity` 的兼容性，以及是否需要补充服务端移动包拦截。
7. `CameraViewStateManager` 对客户端视角状态的有效期/来源校验与 `CameraRaycastService` 的命中过滤（是否排除自身）。
8. 文档已同步到 `docs/wiki/` 与本地 `.wiki`（仅本地提交），未推送远端。
