# F09 导弹制导与锁定对抗

## 功能

- 子弹通过 `missile` 数据（`MissileData`）成为制导导弹：`GuidanceType`（制导方式）、`FlightProfileType`（飞行剖面），并支持 TV 制导、无人机视角、雷达。
- `MissileManager` 服务端管理导弹飞行、寻的、锁定目标解析（`LockingTargetResolver`）、干扰（`MissileJammingRules`）、爆炸与伤害。
- 锁定/干扰能力与 `jamming_entities` 配置、`ENFORCING_SIMPLE_LOCK_MODE`、`MISSILE_FLIGHT_PROFILE_TYPE` 等 NBT 键相关。
- 客户端 `TVOverlay`、相机视图、`S2CSyncBullet` 同步导弹状态；与 F17（相机）、F24（HUD）、F08（弹道）联动。

## TaCZ Arcana 源码

- `0common/src/main/java/group/taczexpands/common/data/MissileData.java`、`GuidanceType.java`、`FlightProfileType.java`、`GunExtraHolder.java`。
- `server/src/main/kotlin/group/taczexpands/server/bullet/MissileManager.kt`、`LockingTargetResolver.kt`、`MissileJammingRules.kt`。
- `server/src/main/kotlin/group/taczexpands/server/TACZExpandsServer.kt`（delegates 注册）、`server/.../network/`。
- `client/src/main/kotlin/group/taczexpands/client/gui/TVOverlay.kt`、`client/.../input/RemoteCameraSession.kt`、`client/.../network/v2/s2c/S2CSyncBullet.kt`。
- `server/src/main/kotlin/group/taczexpands/server/config/ServerConfig.kt`（`jammingCheckDelay`、`jammingEntities`、`radarCheckDelay`、`rayTraceDistance`）。

## 当前状态

- 上游已实现；导弹是一个服务端运行的复杂子系统（制导、锁定、干扰、TV/无人机相机），客户端主要负责视角/覆盖层与状态同步。
- 依赖 F01 数据字段、F17 相机系统与 v2 网络包；公开源码不含 gunpack 保护组件。

## 能否接到 CGC

**结论：CGC 具备对应结构，可接入（待办），但工作量较大。**

依据：

- CGC 没有导弹、制导、锁定、干扰概念；`core/api/projectile/*` 的 `IProjectilePhysicsRuntime` / `IProjectileProcessRuntime` 与 `ProjectileManagerGroup` 可承载导弹的每 tick 制导与物理更新，`IGunProjectile` 提供位置/速度/目标访问。
- 锁定与干扰可在 CGC 弹道事件（`ProjectileHitEntityEvent` 等）与 Overrider 自建 manager 中实现；`MissileJammingRules`、`LockingTargetResolver` 为纯逻辑类，可迁移为服务端 manager。
- TV/无人机视角可接入 CGC 的 `client/api/event/` 相机事件与 F17 的远程相机模块；`TVOverlay` 可复用 `ClientOverlayRegistry`（`client/api/gui/overlay/`）注册覆盖层。
- 客户端导弹状态同步可使用 `INetworkAdapter` 或 CGC 的实体数据同步（`S2CMessageUpdateEntityData` 模式）。
- 风险：导弹逻辑量大，需要 CGC projectile 生命周期与同步的深度适配；TV 相机与 F17/F32（光影）互相影响；未做运行时验证。

## 实现进度（feature/missile-and-sound-hooks）

- 已实现：`core/missile/` 下的导弹数学、干扰规则、运行时状态、管理器、锁定目标解析、事件与 tick 处理；`forge-compat` 的 `ProjectileMissileMixin`（CGC `ProjectilePhysicsManager#physicTick` 入口）；`S2CMessageMissileSync`（1023）与 `C2SMessageMissileControl`（1024）；客户端 `MissileCameraController` 与 `_S2CMessageMissileSync`；复用 F17 远程相机与 F24 `TVOverlay`/`HudManager`；`ServerConfig` 的 `jammingCheckDelay`/`jammingEntities`/`radarCheckDelay`；`GunExtrasNbt`/`GunKeys` 的 `EnforcingSimpleLockMode`、`MissileFlightProfileType`；`ActionLockEventHandlers` 的 `MISSILE_FIRE` 拦截；`EntityTurnMixin` 的相机转向；`/cgcmoverrider missile` 调试指令。
- 已实现子项：`none` / `semi_active_laser` / `semi_active_laser_2` / `tv` / `drone` / `active_radar` 制导；`pure_pursuit` / `height_offset_pure_pursuit` / `proportional_navigation` / `top_attack` 飞行剖面；简单锁定/技能锁定解析（`RAW`/`SIMPLE`/`EFFECTIVE`/`SKILL`）、`must_locking` 与 `is_simple_locking`；全局与枪械干扰规则、遮挡加成、`guidance_stability` 抗干扰；近炸引信起爆并复用 CGC/F08 爆炸伤害；导弹丢弃/命中/登出/停服清理与相机解绑；TV/无人机位置速度与相机旋转限制同步；技能锁定目标/坐标接口。
- 未完成/限制：客户端锁定目标与锁定进度 HUD 同步未实现（保留 PlayerState binding 字段与 `LockingTargetResolver` API 供 F12）；远程相机清理以 `BulletEvent ON_BULLET_DISCARD` 与 10 tick stale 清理替代上游 `onBulletDiscard`/`StopTracking`；`ACTIVE_RADAR` 搜索取最近匹配后即停止；未实现上游 `isValidCameraRotation` 的更多细节；未新增客户端导弹粒子/飞行视觉特效；未做游戏内运行时验证。
- 分支记录：[feature/missile-and-sound-hooks.md](../branches/feature/missile-and-sound-hooks.md)。
