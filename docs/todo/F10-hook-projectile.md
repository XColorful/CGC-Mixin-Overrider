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


## 实现进度（feature/hook-and-dash-melee）

- 已实现：`core/hook/` 下的 `HookInstance`、`HookTriggerType`、`HookEvent`、`HookManager`、`HookProjectileEventHandler`、`HookTickHandler`、`HookEventHandlers`；通过 CGC `PROJECTILE_HIT_ENTITY_EVENT` / `PROJECTILE_HIT_BLOCK_EVENT` 最高优先级接管钩爪弹命中并取消默认效果；`HookManager` 在 CGC `SERVER_TICK_EVENT` 更新拉拽、距离/视线/接触断开并发布 `ON_HOOK_ATTACH_ENTITY` / `ON_HOOK_ATTACH_BLOCK` / `ON_HOOK_DETACH_ENTITY` / `ON_HOOK_DETACH_BLOCK`。
- 同步与渲染：新增 S2C 1005 `S2CMessageHook` 与 C2S 1004 `C2SMessageReleaseHook`；客户端 `ClientHookManager` 在 CGC `RENDER_LEVEL_STAGE_EVENT` 的 `AFTER_ENTITIES` 绘制原版 `leash` 绳索与 `lines` 线框钩头；调试指令 `/cgcmoverrider hook release <player>`。
- 未完成/限制：锁定字段（`run_lock`/`jump_lock`/`reload_lock`/`inspect_lock`/`move_lock`/`inventory_lock`）随连接同步保留但消费待 F14/F15；`acceleration` 当前不参与拉拽；客户端起点为实体绳索持有点而非第一人称枪口，未绘制飞行中子弹绳索，钩头为线框；无按键绑定调用 `ClientHookManager.requestRelease()`；连接不持久化，断线/停服不补发包；未做游戏内运行时验证。
- 分支记录：[feature/hook-and-dash-melee.md](../branches/feature/hook-and-dash-melee.md)。
