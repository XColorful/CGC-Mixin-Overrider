# F28 冲刺与近战等状态扩展

## 功能

- 冲刺模块：`DashManager` / `DashInstance` 为玩家/实体提供可控冲刺运动（方向、速度、持续时间、冷却），与 `Dash` 技能动作（F14）联动。
- 近战扩展事件：`MeleeHitEvent`、`MeleeKillEvent`、`MeleeDamageEvent` 供技能触发（F12）使用；扩展 TaCZ 近战伤害/命中/击杀流程。
- 状态事件：`LivingEntityCrawlSetEvent`、`LivingEntityZoomSetEvent`，以及生物致盲/感知相关 Mixin（`MixinMob`、`MixinLivingEntity`）。
- 与 F07（护盾）、F12/F14（技能/动作）、F15（动作锁）联动。

## TaCZ Arcana 源码

- `server/src/main/kotlin/group/taczexpands/server/module/dash/DashManager.kt`、`DashInstance.kt`。
- `server/src/main/kotlin/group/taczexpands/server/config/action/Dash.kt`。
- `server/src/main/java/group/taczexpands/server/event/MeleeHitEvent.java`、`MeleeKillEvent.java`、`MeleeDamageEvent.java`、`LivingEntityCrawlSetEvent.java`、`LivingEntityZoomSetEvent.java`。
- `server/src/main/java/group/taczexpands/server/mixin/MixinLivingEntity.java`、`MixinLivingEntityCrawl.java`、`MixinMob.java`、`MixinEntity.java`。
- `server/src/main/kotlin/group/taczexpands/server/skill/TriggerType.kt`、`server/.../TACZExpandsServer.kt`。

## 当前状态

- 上游已实现；冲刺为独立服务端运动模块，近战事件通过 Mixin 注入 TaCZ 近战逻辑。
- 与 Arcana 技能引擎深度耦合（事件直接驱动技能触发）。

## 能否接到 CGC

**结论：CGC 具备对应结构，可接入（待办）。**

依据：

- CGC 有近战流程与事件：`ShooterMeleeEvent`、`ILivingShooter` / `IGunOperator.cgc$melee`（`core/src/main/java/dev/xcolorful/customgun/core/api/event/`、`core/api/entity/`）；可在此基础上扩展近战伤害/命中/击杀事件或直接驱动 Overrider 技能触发。
- CGC 有玩家动作/移动状态与冲刺/趴下相关：`ILivingShooter` 的 `cgc$prone`、`core/api/entity/shooter/*`；`DashManager` 独立实现可直接迁移，用 `IServerTickEvent` / `IServerPlayerTickEvent` 更新速度并同步（`INetworkAdapter` 或实体数据）。
- 爬行/瞄准/致盲等状态事件可通过 CGC 的 `ShooterSwitchAimEvent` / `ShooterSwitchFireModeEvent` 等与 Mixin CGC 状态切换点实现；`MixinMob` 类可改为对 CGC/原版实体 Mixin。
- 风险：CGC 近战流程与 TaCZ `ModernKineticGunItem` 不同，事件注入点需重找；冲刺与 CGC 的移动/后坐力/趴下状态可能冲突；未做运行时验证。


## 实现进度（feature/hook-and-dash-melee）

- 已实现：`core/dash/`（`DashMode`、`DashSpec`、`DashInstance`、`DashManager`、`DashTickHandler`、`DashEventHandlers`）为任意 `LivingEntity` 提供方向/速度/阻力/持续时间/冷却可控冲刺，服务端 CGC `SERVER_TICK_EVENT` 推进并通过 `hurtMarked` 同步；`core/melee/`（`MeleeHitEvent`、`MeleeDamageEvent`、`MeleeKillEvent`、`MeleeEventManager`）通过 `DefaultGunAttackMixin` 注入 CGC `_DefaultGunAttack#_doMelee`；`core/state/`（`LivingEntityCrawlSetEvent`、`LivingEntityZoomSetEvent`）通过 `LivingShooterProneMixin` / `LivingShooterAspectAccessor` / `LivingShooterZoomMixin` 注入 CGC 趴下与倍率写入点；`BlindManager` + `LivingEntityBlindMixin` / `MobBlindMixin` 实现服务端致盲；调试指令 `/cgcmoverrider dash ...`、`/cgcmoverrider blind ...`。
- 未完成/限制：`MeleeDamageEvent` 改为 Overrider 独立可取消事件（无 TaCZ `EntityHurtByGunEvent.Pre` 等价基类）；未迁移上游近战额外光标补目标；Dash/钩爪释放与锁定动作（F14/F15）、技能订阅（F12）仅留接口/事件；致盲未同步客户端、无视觉表现，粒子视野阻挡（F19 阻塞）未迁移；爬行事件映射 CGC 趴下状态；未做游戏内运行时验证。
- 分支记录：[feature/hook-and-dash-melee.md](../branches/feature/hook-and-dash-melee.md)。
