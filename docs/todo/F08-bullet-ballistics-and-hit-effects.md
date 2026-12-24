# F08 子弹扩展弹道与命中效果

## 功能

- 子弹通过 `BulletExtraHolder` 获得：穿透层数与衰减（`penetration`、`penetration_decay`）、方块抗性表 `block_table`（`ResistanceTable`）、近炸引信字段、命中后延迟起爆（`start_explosion_delay_on_impact`）。
- 弹道偏转：`deflection`、`max_deflection_count`、`deflection_speed_factor`、`deflection_damage_factor`、`min_incidence_angle`。
- 方块破坏与累积破坏流程（与 F29 联动）；弹孔开关。
- 触发子弹穿透/偏转等事件（`ON_BULLET_PENETRATE`、`DEFLECT`）。

## TaCZ Arcana 源码

- `0common/src/main/java/group/taczexpands/common/data/BulletExtraHolder.java`、`ResistanceTable.java`、`BlockEntry.java`。
- `server/src/main/java/group/taczexpands/server/mixin/MixinEntityKineticBullet.java`（穿透、偏转、近炸、起爆延迟、破坏方块）。
- `server/src/main/java/group/taczexpands/server/bullet/BulletManager.java`、`BulletCollisionPass.java`。
- `server/src/main/java/group/taczexpands/server/event/`：`BulletPenetrateEvent`、`BulletDeflectEvent`、`BulletExplosionHurtEvent`、`BulletExplosionKillEvent`、`BulletSpawnEvent`、`BulletDiscardEvent`。
- `0common/src/main/kotlin/group/taczexpands/common/entity/EntityKineticBulletShared.kt`。
- `server/src/main/kotlin/group/taczexpands/server/skill/TriggerType.kt`。

## 当前状态

- 上游已实现；核心逻辑位于服务端 Mixin 的 `EntityKineticBullet` 与 `BulletManager`，配合抗性表资源（F01）与技能触发器。
- 依赖 TaCZ 子弹实体内部字段与命中流程，属于高侵入 Mixin 实现。

## 能否接到 CGC

**结论：CGC 具备对应结构，可接入（待办）。**

依据：

- CGC 的弹道与命中由 `ProjectileManagerGroup`（Effect / Impact / Physics / Process managers）与 `IProjectileRuntime` / `IProjectilePhysicsRuntime` / `IProjectileProcessRuntime` / `IProjectileEffectRuntime` / `IProjectileImpactRuntime` 驱动：`core/src/main/java/dev/xcolorful/customgun/core/api/projectile/`、`core/src/main/java/dev/xcolorful/customgun/core/api/entity/IGunProjectile.java`。
- CGC 已具备 `GunProjectile` 的 owner / gun / ammo / explosion / damage / pierce / tracer 字段，以及受害者接口 `IBulletVictimEntity` / `IBulletVictimBlock` / `IBulletVictimBlockGetter` / `IBulletVictimBlockImpact`、`IEntityHitboxHistory`、`BulletHoleOption` / `BulletHoleParticle` / `GunProjectileRenderer`，可直接扩展穿透、抗性表、弹孔开关。
- 偏转与近炸引信可挂在 projectile 物理/命中管理器或 Mixin CGC 弹道流程；触发事件可基于 CGC 的 `ProjectileHitEntityEvent` / `ProjectileHitBlockEvent` / `ProjectileKillEntityEvent` / `ProjectileHitEntityFinishEvent` 及自定义事件分发。
- 方块破坏与抗性表可复用 F29 的累积破坏流程；抗性表资源由 F01 提供。
- 风险：CGC 弹道流程采用 manager 链式处理，偏转需要修改速度/命中目标并保持同步；`pierce` 与 Arcana 的穿透衰减语义不同，需要适配；未做运行时验证。


## 实现进度（feature/bullet-ballistics-and-break-progress）

- 已实现：`core/bullet/` 下的子弹扩展弹道处理、运行时状态、抗性解析、事件与弹孔发送；`forge-compat` 下 6 个 Mixin 分别挂接 CGC `GunProjectile#processTick`、`ProjectilePhysicsManager#physicTick`、`ProjectileImpactManager#cgc$onProjectileImpact`、`_TempExplode#preExplode`、`_TempExplode$ProjectileExplosion#explode` 及原版 `Entity#remove`。
- 已实现子项：`penetration` / `penetration_decay`、`block_table.table` 内联条目与 `ServerConfig.blockResistanceTable` 全局条目、`shouldDestroyBlock` 与 `bypass_global_destroy_limit`、穿透不足时的累积破坏（联动 F29）、`deflection` 等 5 个偏转字段、近炸引信 4 个字段、`start_explosion_delay_on_impact`、`render_normal_bullet_hole` / `render_penetration_bullet_hole` / `render_deflection_bullet_hole`、`ON_BULLET_SPAWN` / `ON_BULLET_DISCARD` / `ON_BULLET_PENETRATE` / `ON_BULLET_DEFLECT` / `ON_BULLET_EXPLOSION_HURT` / `ON_BULLET_EXPLOSION_KILL`，并更新 F07 护盾读取扣除后的剩余穿透。
- 未完成/限制：`block_table.reference` 外部 `RESISTANCE_TABLE_DATA` 仍随 F01 暂缓（当前仅内联与全局配置可用）；`accumulate_damage` 已解析但子弹流程沿用上游始终累积；`extras.penetration` 与 CGC 实体 `pierce` 相互独立；方块穿透后同 tick 不重新搜索穿透路径后的实体（下一 tick 生效）；未做游戏内运行时验证。
- 分支记录：[feature/bullet-ballistics-and-break-progress.md](../branches/feature/bullet-ballistics-and-break-progress.md)。
