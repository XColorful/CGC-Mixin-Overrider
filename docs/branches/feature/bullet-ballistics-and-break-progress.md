# 分支处理记录：feature/bullet-ballistics-and-break-progress

> 本文件保存 `feature/bullet-ballistics-and-break-progress` 分支的处理记录、待测试项、测试状态与 PR 进度。
> 后续测试与 PR 进展请直接更新本文件，不要只留在对话记录中。
> 游戏内测试主清单见根目录 [TESTING.md](../../../TESTING.md)（可直接勾选）；本文件的测试项为分支备份记录。
> Wiki 位于 `docs/wiki/` 并已同步到本地 `../CGC-Mixin-Overrider.wiki/`（CC-BY-SA-4.0）。

## 基本信息

- 分支：`feature/bullet-ballistics-and-break-progress`
- 基线：`3c6a056 Merge pull request #5 from XColorful/feature/gun-durability-and-metadata`（已包含 F01、F02、F05、F06、F07、F30、F34）
- 范围：`TODO.md` 中 F08 子弹扩展弹道与命中效果、F29 可视化方块破坏进度
- 提交：
  - `5fad82c` feat: implement block break progress tracking and crack sync (F29)
  - `cfe8eb9` feat: implement extended bullet ballistics and hit events (F08)
  - 本次文档提交：TODO / TESTING / 分支记录 / docs/todo / docs/wiki 同步
  - 本地 wiki 提交：`ece023d` wiki: document F08 bullet ballistics and F29 break progress behavior（`D:\Github\CGC-Mixin-Overrider.wiki`）
- 编译验证：执行 `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`
  - F29 单独实现后：`BUILD SUCCESSFUL in 18s`
  - F08 实现后首次构建：`BUILD SUCCESSFUL in 17s`
  - 修正 Mixin refmap 映射后：`BUILD SUCCESSFUL in 18s`
  - 最终文档提交前复验：`BUILD SUCCESSFUL in 10s`（`compileJava` UP-TO-DATE，`reobfJar` 重新产出）
  - 编译警告：`AttachmentCategoryMixin` 的 `@Shadow` 字段告警（既有问题）；`FMLJavaModLoadingContext.get()` 弃用（沿用 CGC 写法）；`TempExplodeMixin` 使用/覆盖了 `_TempExplode` 的弃用 API notice（CGC 侧 `_TempExplode` 标注）
  - `reobfJar` 产出的 `forge-compat/build/libs/cgcmoverrider-0.0.0-forge-1.20.1.jar` 含 6 个新 Mixin 类、更新后的 `cgcmoverrider.mixins.json` 与 `cgcmoverrider.refmap.json`
  - refmap 已包含 3 处 vanilla/SRG 映射：`Entity#remove` → `m_142687_`、`ServerLevel#sendParticles` → `m_8767_`、`_TempExplode$ProjectileExplosion#explode` → `m_46061_()`（已用 CGC 发布 jar `custom-gun-continued-1653554-10282578.jar` 的 `javap` 核对 CGC 方法名与内部类字段名）
- 运行时验证：未执行（未启动服务端/客户端，未做游戏内验证）
- 新增 AI 标记：`@PureAiGenerated` 98 处、`@NeedHumanReview` 98 处（F29 24 + F08 74；新增 21 个文件及 `ServerConfig` 新增方法；修改既有方法的新增行未额外标注；构造器受注解 Target 限制未标注）
- 修改已有代码：`ServerConfig`（新增 `getShouldDestroyBlock` / `getBlockResistanceTable`）、`ShieldManager`（护盾读取运行时剩余穿透）、`ForgeOverriderSetup`（注册 F29 tick 处理器与 F08 子弹事件处理器）、`ForgeOverriderEvents`（停服清理进度与子弹运行时状态）、`cgcmoverrider.mixins.json`（登记 6 个 Mixin）
- 依赖变更：无新增编译期/运行时依赖；未新增美术/音频资产；未新增网络消息 ID（沿用已用 1000–1003，F29 复用原版 `ClientboundBlockDestructionPacket`）
- 待审查平台 API 使用：
  - `core` 未引入 Forge/NeoForge/Bukkit import；新代码使用的 Minecraft 原版服务端 API：`ClientboundBlockDestructionPacket`、`ServerLevel#getChunkSource().chunkMap.getPlayers(ChunkPos, boolean)`、`ChunkPos`、`ResourceKey<Level>`、`ServerLevel#destroyBlock` / `levelEvent`、`ServerLevel#sendParticles`、`BlockPos#asLong/of/immutable`、`Entity#remove`/`discard`、`RayTraceUtils.BlockTrace`、`ClipContext`、`VoxelShape#clip`、`EntityUtils`（CGC）等；请确认这些原版 API 是否需要兼容封装
  - `forge-compat` Mixin 注入 CGC 内部：`GunProjectile#processTick`、`ProjectilePhysicsManager#physicTick`、`ProjectileImpactManager#cgc$onProjectileImpact(BlockHitResult, IGunProjectile, Entity)`、`_TempExplode#preExplode`、`_TempExplode$ProjectileExplosion#explode` 与 `EntityUtils#hurt` 调用、`Entity#remove`；`ProjectileImpactManagerMixin` 与 `TempExplodeProjectileExplosionMixin` 使用 remap=true 以生成 vanilla/SRG 映射，其余 CGC 自有方法名 Mixin 使用 remap=false（已核对发布 jar 方法名一致）
- 推送状态：已推送 `feature/bullet-ballistics-and-break-progress` 与本地 wiki
- PR：https://github.com/XColorful/CGC-Mixin-Overrider/pull/6（待审查）

## 提交记录

| 顺序 | commit | 编号 | 功能 | 主要新增/修改 |
| --- | --- | --- | --- | --- |
| 1 | `5fad82c` | F29 | 可视化方块破坏进度 | `core/breakprogress/`：`BlockHolder`、`BreakProgressManager`、`BreakProgressTickHandler`、`BreakProgressEventHandlers`；`ServerConfig#getShouldDestroyBlock`；`ForgeOverriderSetup` / `ForgeOverriderEvents` 注册与停服清理 |
| 2 | `cfe8eb9` | F08 | 子弹扩展弹道与命中效果 | `core/bullet/`：`BulletBallisticsHandler`、`BulletEvent`、`BulletTriggerType`、`BulletEventHandlers`、`BulletProjectileEventHandler`、`BulletRuntimeState`、`BulletRuntimeStates`、`BulletResistanceResolver`、`BlockResistanceData`、`BulletExtrasLookup`、`BulletVisuals`；`ServerConfig#getBlockResistanceTable`；`ShieldManager` 读取运行时剩余穿透；`forge/mixin/` 6 个 Mixin；更新 `cgcmoverrider.mixins.json` |
| 3 | 本次提交 | 文档 | F08/F29 状态、测试项与 Wiki | 更新 `TODO.md`、`docs/todo/F08-bullet-ballistics-and-hit-effects.md`、`docs/todo/F29-visual-break-progress.md`、`TESTING.md`、新增本分支记录、更新 `docs/wiki/` 并同步本地 wiki |

## 实现摘要

### F29 可视化方块破坏进度

- `BreakProgressManager` 按维度（`ResourceKey<Level>`）与 `BlockPos#asLong` 维护 `BlockHolder`（`progress` 0–1、`lastUpdated` tick）；`getStage()` 将 `[0,1)` 映射为原版裂纹阶段 `0–9`，满进度返回 `-1`。
- `updateDamage` 对目标方块追加基础破坏进度（伤害 > 0 时），返回溢出伤害 `remainingDamage` 与是否 `broken`；满进度移除记录并通知客户端清除裂纹；未满时通过 `ClientboundBlockDestructionPacket(pos.hashCode(), pos, stage)` 向 `level.getChunkSource().chunkMap.getPlayers(new ChunkPos(pos), false)` 的跟踪玩家同步。
- 衰减清理通过 CGC `SERVER_TICK_EVENT`（`BreakProgressTickHandler` 注册在 `EventType.SERVER_TICK_EVENT`）调用 `onServerTick()`：每 50 tick 检查一次，清理超过 100 tick 未更新的记录并发送 `-1`；服务端停止事件调用 `clear()`。
- `shouldAllowDestruction(bypassGlobalDestroyLimit)` 对应 `ServerConfig.shouldDestroyBlock || bypassGlobalDestroyLimit`；`ServerConfig#getShouldDestroyBlock` 配置未加载时回退 `true`。
- 可视化明确选择复用原版 `ClientboundBlockDestructionPacket`（与上游一致、客户端无需改动、无需注册新消息 ID）；不新增自定义网络包。

### F08 子弹扩展弹道与命中效果

- 运行时状态：`BulletRuntimeStates`（`WeakHashMap<Entity, BulletRuntimeState>`）记录初始/剩余穿透、累积伤害系数（`damageFactor`）、偏转次数、`impacted`、生成/丢弃事件标记、发射位置/tick、近炸解锁状态、本 tick 已处理方块集合。
- 入口与事件：
  - `GunProjectileProcessMixin` 在 `GunProjectile#processTick` HEAD 调用 `onProcessTickHead`：初始化状态、在服务端首次 tick 发布 `ON_BULLET_SPAWN`。
  - `EntityProjectileDiscardMixin` 在 `Entity#remove` HEAD 对服务端 `IGunProjectile` 调用 `onProjectileRemoved`：以 `DISCARDED` 移除且未发布过时发布 `ON_BULLET_DISCARD`，并清理状态。
  - `BulletProjectileEventHandler` 订阅 CGC `PROJECTILE_HIT_ENTITY_EVENT` / `PROJECTILE_HIT_ENTITY_FINISH_EVENT` / `PROJECTILE_HIT_BLOCK_EVENT`（`receiveCanceled=true`）：标记 `impacted`，并在 `PROJECTILE_HIT_ENTITY_EVENT` 中按 `damageFactor` 缩放本次实体基础伤害。
- 方块抗性：`BulletResistanceResolver` 先查子弹 `extras.block_table.table` 内联条目，再查全局配置 `blockResistanceTable`；键支持方块 ID 与 `#` 标签；全局配置按列表内容缓存，重载后自动重建，格式为 6 个逗号字段 `key,resistance,destroyable,showParticle,accumulateDamage,deflectable`（去除空格，严格 `true`/`false` 解析，非法行警告忽略）。
- 方块穿透/破坏：`ProjectilePhysicsManagerMixin` 在 `physicTick` TAIL 调用 `afterPhysicTick` → `handleBlockPass`（服务端）：
  - 穿透值足够（`penetration >= resistance`）：发布可取消 `ON_BULLET_PENETRATE`；扣除抗性；`penetration_decay` 时按 `剩余/初始` 缩放速度与 `damageFactor`（速度低于 `MIN_VELOCITY_SQUARED` 停止）；满足 `destroyable && shouldAllowDestruction(...)` 时播放 `levelEvent(2001)` 并 `destroyBlock`，否则按 `show_particle` 播粒子、按 `render_penetration_bullet_hole` 发送入射与反向出口弹孔；随后尝试偏转或 `findNextBlock` 继续。
  - 穿透不足但可破坏且允许破坏：按 `penetration / resistance` 调用 F29 `BreakProgressManager.updateDamage`；打满后播放 `levelEvent(2001)`、`destroyBlock`、按溢出伤害更新剩余穿透并继续；未打满时尝试偏转，否则停在当前方块。
  - 无抗性条目或停止时保留 CGC `tickContext.blockHitResult` 交由 CGC 默认方块命中（爆炸/普通弹孔/移除）。
- 偏转：`tryDeflect` 在方块 `deflectable`、子弹 `deflection`、次数未达 `max_deflection_count`、入射角 ≥ `min_incidence_angle` 时发布可取消 `ON_BULLET_DEFLECT`；反射速度乘 `deflection_speed_factor`、`damageFactor` 乘 `deflection_damage_factor`、偏转次数 +1、将子弹落到命中点并发送受 `render_deflection_bullet_hole` 控制的偏转弹孔。
- 近炸引信：`afterPhysicTick` → `addProximityTarget` 在 `proximity_fuze_range > 0` 且 CGC `getExplosionData(...).getEnableExplode()` 为真时检查解锁（tick/距离取子弹与 `missile` 同名字段较大值）与 `proximity_fuze_min_speed`；在 CGC 裁剪后的本 tick 线段附近用 `PROJECTILE_TARGET_ENTITY_FILTER` 查找最近候选实体，以 traced hitbox 中心到线段距离判定，通过 `createWithFilter` 校验后注入 `EntityHitResult` 并按起点距离排序。
- `start_explosion_delay_on_impact`：`TempExplodeMixin` 在 `_TempExplode#preExplode` HEAD 取消（`ci.cancel()`），当字段为真且尚未 `impacted` 时抑制引信超时空中爆炸；命中实体/方块后由 CGC 正常爆炸。
- 爆炸事件：`TempExplodeProjectileExplosionMixin` 重定向 `_TempExplode$ProjectileExplosion#explode` 中的 `EntityUtils.hurt` 调用到 `handleExplosionHurt`：非 CGC 子弹爆炸直接委托 `EntityUtils.hurt`；CGC 子弹爆炸发布可取消/可改伤害的 `ON_BULLET_EXPLOSION_HURT`，命中后若实体由存活变为死亡发布 `ON_BULLET_EXPLOSION_KILL`。
- 普通弹孔开关：`ProjectileImpactManagerMixin` 重定向 `ProjectileImpactManager.cgc$onProjectileImpact(BlockHitResult, IGunProjectile, Entity)` 中 `ServerLevel#sendParticles`，按 `render_normal_bullet_hole` 决定是否发送；穿透/偏转弹孔由 `BulletVisuals` 直接构造 CGC `BulletHoleOption` 发送，并沿用 `IBulletVictimBlock#cgc$hasProjectileHitVisual()` 判断。
- F07 护盾联动：`ShieldManager#getBulletPenetration` 先取 `extras.penetration` 作为基础值，子弹实体存在时改为读取 `BulletRuntimeStates.getRemainingPenetration(projectileEntity, basePenetration)`，使穿透方块后的剩余穿透参与护盾威力上限比较。
- 事件：`BulletTriggerType` 定义 `ON_BULLET_SPAWN`、`ON_BULLET_DISCARD`、`ON_BULLET_PENETRATE`、`ON_BULLET_DEFLECT`、`ON_BULLET_EXPLOSION_HURT`、`ON_BULLET_EXPLOSION_KILL`；`BulletEvent` 携带 bullet/blockHitResult/victimEntity/causingEntity/damageSource/damageAmount 与取消状态，通过既有 `OverriderEventBus` 分发。

## 暂缓与限制

- 运行时行为全部未验证（未启动客户端/服务端，未实机测试 Mixin 应用、命中流程、裂纹同步或爆炸事件）。
- `block_table.reference` 外部 `RESISTANCE_TABLE_DATA` 引用仍随 F01 暂缓；当前仅支持子弹内联 `block_table.table` 与全局配置 `blockResistanceTable`。全局格式仅 6 字段，因此全局条目的 `bypass_global_destroy_limit` 恒为 `false`。
- `accumulate_damage` 字段已解析但当前沿用上游行为：子弹穿透不足时始终通过 `BreakProgressManager` 累积进度，不因该字段关闭累积。
- `bypass_global_destroy_limit` 仅在 `shouldDestroyBlock=false` 时体现差异，且只来自内联抗性条目。
- 方块穿透后，同一 tick 内不会对穿透路径之后新暴露的实体重新进行实体射线检测；实体命中通常从下一 tick 起生效。CGC 自身的实体 `pierce`（实体穿透数）与 `extras.penetration`（方块穿透值）彼此独立，未做换算。
- 偏转事件取消语义：`tryDeflect` 取消时返回 `false`；在“穿透值足够”分支会继续未偏转的穿透流程，在“穿透不足”分支会停在当前方块。`BulletTriggerType.ON_BULLET_DEFLECT` 注释写为“取消后按普通命中处理”，与穿透足够分支的实际继续穿透行为略有出入，待审查确认预期。
- 近炸引信仅通过注入本 tick 实体命中结果实现，使用追逐 hitbox 中心与线段距离判定，未处理遮挡；`missile` 同名字段仅取较大解锁值，F09 导弹制导/锁定对抗尚未接入，目标选择使用 CGC 现有目标过滤器。
- 爆炸伤害/击杀事件只覆盖 CGC `_TempExplode$ProjectileExplosion` 的 `EntityUtils.hurt` 调用，不影响原版 TNT/其他模组爆炸；若 CGC 未来改变爆炸实现或方法名，Mixin 需同步调整（refmap 已验证当前发布 jar 为 `m_46061_`）。
- 子弹穿透/偏转弹孔使用 CGC `BulletHoleOption` 并检查方块的 `cgc$hasProjectileHitVisual()`；反向出口弹孔通过反向 `ClipContext` 计算，命中位置/方向可能与视觉模型有细微偏差。
- F29 进度只保存在内存中，不随世界/区块持久化；进度存在期间新进入跟踪范围的玩家不会立即收到当前裂纹阶段（需下一次命中或衰减清理）。服务端停止时仅清空服务端记录，不主动向已连接玩家补发 `-1`。
- CGC 默认流程可能对无抗性方块/玻璃等有自身命中与破坏处理；当前仅对命中抗性条目的方块接管 `blockHitResult` 与破坏，未命中条目保持 CGC 原逻辑，但仍需实机确认是否存在重复粒子/弹孔/破坏。
- 事件 `ON_BULLET_*` 通过 Overrider 事件总线分发，当前无监听器/调试指令可直接观察或取消事件；需后续 F12/F14 或测试监听器接入后验证取消/修改伤害语义。
- `BulletVisuals`/`BreakProgressManager` 使用 `ServerLevel#getChunkSource().chunkMap` 等原版服务端 API，是否需兼容封装待确认。

## 待测试项与测试状态

> 状态说明：`[ ]` 未测试 / 待测试；`[x]` 已测试通过；`[!]` 测试失败（请在条目下附现象）。
> 以下为分支创建时的原始测试清单备份；通过项请从根目录 `TESTING.md` 移出并归档到本节。

### F08 子弹扩展弹道与命中效果

> 需要含子弹 `extras` 的枪械/弹药数据与服务端 `config/cgcmoverrider-server.toml` 的 Bullet Settings；建议准备内联 `block_table.table` 条目，例如 `oak_planks`（`resistance: 1, destroyable: true, show_particle: true, deflectable: false`）、`stone`（`resistance: 2, destroyable: true, show_particle: true, deflectable: false`）、`#minecraft:logs`（`resistance: 3, destroyable: false, show_particle: true, deflectable: true`）。全局 `blockResistanceTable` 每行格式为 `键,resistance,destroyable,showParticle,accumulateDamage,deflectable`。服务端与客户端使用同一枪包。

- [ ] 穿透足够（如 `penetration: 2`）射击 `oak_planks`（抗性 1）：方块被破坏并发出破坏粒子/音效，子弹继续穿透；剩余穿透为 1 后命中 `stone`（抗性 2）时不再直接穿透，而是进入累积破坏
- [ ] `penetration_decay: true` 穿透方块后：子弹速度与后续伤害按“剩余穿透 / 初始穿透”比例下降（剩余为 0 时低于速度阈值停止），弹道明显变慢/停住；`penetration_decay: false` 时速度与后续伤害不衰减
- [ ] 关闭 `shouldDestroyBlock`（`false`）时：`destroyable: true` 的方块不再被直接破坏或累积进度，穿透时仅按 `show_particle` 显示粒子并按 `render_penetration_bullet_hole` 显示弹孔；内联条目标记 `bypass_global_destroy_limit: true` 时仍可破坏方块与累积进度
- [ ] 全局 `blockResistanceTable` 添加 `minecraft:stone,2,true,true,true,false` 与 `#minecraft:logs,3,false,true,true,true`：对应方块按配置生效；配置触发重载后新表立即生效；写入格式错误行（字段数不足/非布尔/非法方块 ID）时日志输出 `[cgcmoverrider] Invalid blockResistanceTable entry ...` 警告并忽略该行，其余条目仍生效
- [ ] 穿透不足（如 `penetration: 1` 对 `resistance: 2`）：每次命中不破坏方块而累积 `0.5` 进度，画面出现原版方块裂纹并逐次加深；第二次命中累计满后方块破坏，子弹按溢出伤害继续穿透（未破坏前子弹停在方块处）
- [ ] 偏转：`deflection: true`、`max_deflection_count: 2`、`deflection_speed_factor: 0.5`、`deflection_damage_factor: 0.5`、`min_incidence_angle: 30` 射击 `deflectable: true` 方块：擦射（入射角 ≥ 30°）发生反射、速度减半、后续命中实体伤害逐次减半，超过 2 次后不再偏转；接近垂直命中（入射角 < 30°）不偏转；`render_deflection_bullet_hole` 控制偏转弹孔显示
- [ ] 近炸引信：启用 CGC 爆炸的子弹设置 `proximity_fuze_range > 0`、`proximity_fuze_arming_ticks` / `proximity_fuze_arming_distance`、`proximity_fuze_min_speed`：子弹达到解锁 tick 与距离且速度足够后，从目标附近掠过会在范围内引爆；未解锁、速度不足或超出范围时不会触发；未启用爆炸的子弹不触发
- [ ] `start_explosion_delay_on_impact: true`：向空中射击并等待超过引信时长，子弹不在命中前空中起爆；随后命中实体或方块时正常爆炸；设为 `false` 时引信超时在原行为下起爆
- [ ] 弹孔开关：`render_normal_bullet_hole: false` 时普通方块命中不显示 CGC 默认弹孔；`render_penetration_bullet_hole: false` / `render_deflection_bullet_hole: false` 分别关闭穿透（含出口）与偏转弹孔，设为 `true` 时对应弹孔正常显示且不重复
- [ ] 未配置抗性表的方块保持 CGC 默认命中行为（单次命中、普通弹孔/爆炸/丢弃正常），无重复粒子、重复弹孔或重复破坏；服务端/客户端日志无异常
- [ ] 与 F07 护盾联动：`penetration: 2` 子弹先穿透 `oak_planks`（消耗 1）后再命中 `blocking_power: 2` 的护盾时，按剩余穿透 1（小于上限）被格挡；未穿透方块的同种子弹（穿透 2，达到上限）不被格挡

### F29 可视化方块破坏进度

> 与 F08 共用抗性表与方块破坏流程；需要客户端与服务端同时进入世界，并准备另一名位于同一区块的玩家用于观察同步。

- [ ] 子弹多次命中 `destroyable: true` 方块且穿透不足时：方块保持存在，附近玩家看到原版破坏裂纹按进度从阶段 0 逐步加深到 9；进度打满后方块破坏并产生粒子/音效，裂纹清除
- [ ] 进度未满时停止射击：方块裂纹保留；超过约 100 tick（5 秒）未再受击后，在每 50 tick（2.5 秒）检查的时机裂纹自动清除；期间再次命中会刷新计时并从当前进度继续累积
- [ ] 多玩家同步：同一区块内的其他玩家看到相同的裂纹阶段；远离方块或位于其他维度的玩家不显示该裂纹；中途新登录/进入跟踪范围的玩家不会立即看到已有裂纹（需下一次命中或清理）
- [ ] 进度不持久化：存在未满进度时重启服务端或退出重进世界，原方块进度归零且无残留裂纹；服务端停止后重新启动无异常
- [ ] `shouldDestroyBlock: false` 时打不破可破坏方块且不出现累积裂纹；内联抗性条目 `bypass_global_destroy_limit: true` 仍可正常累积进度、显示裂纹并破坏
- [ ] 与 CGC 默认流程协调：同一方块只触发一次破坏（无重复粒子/音效/破坏事件），无抗性条目的方块保持 CGC 默认行为；带爆炸的子弹仍按 CGC 爆炸逻辑破坏方块且不与累积进度冲突

## 审查关注点

- F29 选择原版 `ClientboundBlockDestructionPacket` 复用可视化的方案是否满足需求（无新网络消息、无客户端代码）。
- F29 进度衰减每 50 tick 检查一次性清理超过 100 tick 的条目，以及服务端停止不向在线玩家补发 `-1` 的处理是否可接受。
- F08 方块处理挂在 `ProjectilePhysicsManager#physicTick` TAIL 并在其内部修改 `tickContext.blockHitResult`/`deltaMovement`，以及偏转时 `setPos` 的时序是否与 CGC 后续 `impactTick`/`physicMove` 完全兼容（未实机验证）。
- F08 `ON_BULLET_DEFLECT` 取消后在穿透足够分支继续穿透、在穿透不足分支停在当前方块的行为与注释差异。
- F08 近炸引信注入 `EntityHitResult` 的方式及其与 CGC 实体命中/护盾/伤害事件的顺序兼容性。
- F08 `_TempExplode$ProjectileExplosion` 爆炸伤害重定向的 remap（`explode` → `m_46061_`）依赖 CGC 发布 jar 方法名；后续 CGC 版本若改名需更新 Mixin。
- `ServerConfig.shouldDestroyBlock` / `blockResistanceTable` 配置消费已接入，是否需要同步更新 F07 等旧 TODO 描述。
