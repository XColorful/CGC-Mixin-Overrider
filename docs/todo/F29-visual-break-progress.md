# F29 可视化方块破坏进度

## 功能

- `BreakProgressManager` / `BlockHolder` 在服务端记录方块受到的子弹累积伤害与破坏进度，并在客户端/玩家侧通过通知包显示可视化破坏进度（进度条/裂纹等）。
- 与 `BulletManager` 的抗性表（F08）配合：不同方块抗性决定穿透/破坏与累积伤害。
- 支持子弹对方块逐步破坏而非一次性摧毁；`ServerConfig.shouldDestroyBlock` 控制是否允许破坏。
- 与 F01（抗性表资源）、F08（子弹命中）联动。

## TaCZ Arcana 源码

- `server/src/main/kotlin/group/taczexpands/server/module/visual_break_progress/BreakProgressManager.kt`、`BlockHolder.kt`。
- `server/src/main/java/group/taczexpands/server/bullet/BulletManager.java`。
- `server/src/main/kotlin/group/taczexpands/server/config/ServerConfig.kt`（`shouldDestroyBlock`、`blockResistanceTable`）。
- `server/src/main/java/group/taczexpands/server/mixin/MixinEntityKineticBullet.java`（方块破坏调用）。
- `0common/src/main/kotlin/group/taczexpands/common/network/`（破坏进度通知包）。

## 当前状态

- 上游已实现；服务端维护每方块累积进度，客户端显示破坏进度可视化；依赖子弹对方块命中/破坏流程的 Mixin 与网络通知。
- `ResistanceTable` 数据资源由 F01 提供。

## 能否接到 CGC

**结论：CGC 具备对应结构，可接入（待办）。**

依据：

- CGC 的弹道方块命中由 `ProjectileHitBlockEvent` / `IBulletVictimBlock` / `IBulletVictimBlockGetter` / `IBulletVictimBlockImpact` 与 `IProjectileImpactRuntime` 处理（`core/src/main/java/dev/xcolorful/customgun/core/api/event/`、`core/api/projectile/`、`core/api/minecraft/entity/` 等）；可在此处调用 `BreakProgressManager` 与抗性表判定。
- `BreakProgressManager` / `BlockHolder` 为服务端独立逻辑，可迁移并用 `MockPlayer`/原版协议（`ClientboundBlockDestructionPacket` 类粒子/破坏进度）或自建通知包向客户端发送进度；CGC 有 `IServerTickEvent` 用于进度衰减/清理。
- 抗性表资源由 F01 扩展；NBT/方块状态持久化可复用 CGC 数据存储或 `DataStorage`（F30）。
- 风险：CGC 可能已有自己的方块破坏/穿透逻辑，需避免重复破坏；进度通知包的客户端显示需与原版/光影渲染兼容；未做运行时验证。


## 实现进度（feature/bullet-ballistics-and-break-progress）

- 已实现：`core/breakprogress/` 下的 `BreakProgressManager`、`BlockHolder`、`BreakProgressTickHandler` 与 `BreakProgressEventHandlers`；通过 CGC `SERVER_TICK_EVENT` 做衰减检查，通过 Overrider 服务端停止事件清理；F08 子弹穿透不足时调用 `BreakProgressManager.updateDamage` 累积进度并在打满后破坏方块。
- 可视化：复用原版 `ClientboundBlockDestructionPacket` 向跟踪目标区块的玩家发送裂纹阶段 0–9（超时发送 -1 清除），不新增网络消息 ID。
- 控制与配合：`ServerConfig.shouldDestroyBlock`（默认 `true`）全局控制破坏，内联抗性条目 `bypass_global_destroy_limit` 可绕过；仅对命中抗性表且 `destroyable` 的方块生效，未命中条目继续走 CGC 默认流程，避免重复破坏。
- 未完成/限制：进度不持久化；玩家在进度存在期间进入跟踪范围不会立即看到当前裂纹（需下一次命中或衰减清除）；未做游戏内运行时验证。
- 分支记录：[feature/bullet-ballistics-and-break-progress.md](../branches/feature/bullet-ballistics-and-break-progress.md)。
