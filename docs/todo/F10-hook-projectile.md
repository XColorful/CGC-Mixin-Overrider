# F10 抓钩弹与拉拽

## 功能

- 子弹通过 `hook` 数据（`HookData` / `HookType`）成为抓钩：命中实体或方块后建立 `HookInstance`。
- `HookManager` 服务端管理钩爪连接、拉拽玩家/实体、距离约束、收回与释放。
- 客户端 `HookManager.kt` 渲染钩爪绳索与钩头；相关触发器 `ON_HOOK_*`；与 F08（子弹命中）、F14（动作）联动。

## TaCZ Arcana 源码

- `0common/src/main/java/group/taczexpands/common/data/HookData.java`、`HookType.java`、`BulletExtraHolder.java`。
- `0common/src/main/kotlin/group/taczexpands/common/data/HookInstance.kt`。
- `server/src/main/kotlin/group/taczexpands/server/skill/HookManager.kt`。
- `client/src/main/java/group/taczexpands/client/render/HookManager.kt`（钩爪渲染）。
- `server/src/main/java/group/taczexpands/server/mixin/MixinEntityKineticBullet.java`、`server/src/main/java/group/taczexpands/server/event/BulletSpawnEvent.java`。
- `server/src/main/kotlin/group/taczexpands/server/skill/TriggerType.kt`。

## 当前状态

- 上游已实现；服务端钩爪状态与实体/方块绑定，客户端按 `HookInstance` 数据渲染绳索。
- 依赖子弹实体的命中信息与 Arcana 事件；钩爪受力与玩家移动约束在服务端处理。

## 能否接到 CGC

**结论：CGC 具备对应结构，可接入（待办）。**

依据：

- CGC 的 projectile 命中事件（`ProjectileHitEntityEvent` / `ProjectileHitBlockEvent`）可触发钩爪建立；`core/src/main/java/dev/xcolorful/customgun/core/api/projectile/*` 与 `IGunProjectile` 可取得命中实体/方块与弹道位置。
- 钩爪拉拽属于独立服务端逻辑，可迁移 `HookManager` 并用 `IServerTickEvent` 更新受力；客户端渲染可挂 `IRenderLevelStageEvent` / 自定义几何提交（`client/api/event/*`、`ClientRenderRegistry`）绘制绳索，或复用 CGC 的 `BeamRender` 风格渲染器。
- `HookData` / `HookType` 数据字段由 F01 扩展；触发事件可走 Overrider 自定义事件系统。
- 风险：绳索渲染需要与 CGC 的渲染管线/光影配合；与 F08 的子弹命中处理顺序需协调；未做运行时验证。
