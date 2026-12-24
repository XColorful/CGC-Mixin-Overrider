# 分支处理记录：feature/hook-and-dash-melee

> 本文件保存 `feature/hook-and-dash-melee` 分支的处理记录、待测试项、测试状态与 PR 进度。
> 后续测试与 PR 进展请直接更新本文件，不要只留在对话记录中。
> 游戏内测试主清单见根目录 [TESTING.md](../../../TESTING.md)（可直接勾选）；本文件的测试项为分支备份记录。
> Wiki 位于 `docs/wiki/` 并已同步到本地 `../CGC-Mixin-Overrider.wiki/`（CC-BY-SA-4.0）。

## 基本信息

- 分支：`feature/hook-and-dash-melee`
- 基线：`098eea7 Merge pull request #6 from XColorful/feature/bullet-ballistics-and-break-progress`（已包含 F01、F02、F05、F06、F07、F08、F29、F30、F34）
- 范围：`TODO.md` 中 F10 抓钩弹与拉拽、F28 冲刺与近战等状态扩展
- 提交：
  - `c6c617a` feat: implement hook projectile and pull (F10)
  - `99ca92e` feat: implement dash, melee events and state events (F28)
  - 本次文档提交：TODO / TESTING / 分支记录 / docs/todo / docs/wiki 同步
  - 本地 wiki 提交：`e3e89d0` wiki: document F10 hook projectile and F28 debug commands（`D:\Github\CGC-Mixin-Overrider.wiki`）
- 编译验证：执行 `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`
  - F10 实现后首次构建：`BUILD SUCCESSFUL in 32s`
  - F10 修正 `BlockState.liquid()` 弃用后：`BUILD SUCCESSFUL in 18s`
  - F28 首次编译失败：`DashCommand` 命令链括号错误（编译错误，非运行时问题），改写为辅助方法后：`BUILD SUCCESSFUL in 17s`
  - F28 修正 `@Shadow` 继承字段告警（新增 `LivingShooterAspectAccessor`）后：`BUILD SUCCESSFUL in 18s`
  - 最终文档提交前复验：`BUILD SUCCESSFUL in 11s`（`compileJava` UP-TO-DATE，`reobfJar` 重新产出）
  - 编译警告：既有 `AttachmentCategoryMixin` 的 `@Shadow` 字段告警；`FMLJavaModLoadingContext.get()` 弃用（沿用 CGC 写法）；`TempExplodeMixin` 使用/覆盖 CGC `_TempExplode` 弃用 API notice；本次新增代码无新编译警告
  - `reobfJar` 产出的 `forge-compat/build/libs/cgcmoverrider-0.0.0-forge-1.20.1.jar` 包含新增 Mixin 类、更新后的 `cgcmoverrider.mixins.json` 与 `cgcmoverrider.refmap.json`
  - refmap 包含本次新增 vanilla/SRG 映射：`LivingEntity#hasLineOfSight` → `m_142582_`、`Mob#setTarget` → `m_6710_`（F08 既有 `Entity#remove` → `m_142687_` 等保留）；其余 CGC 自有方法名 Mixin 使用 `remap = false`（已用 CGC 发布 jar `custom-gun-continued-1653554-10282578.jar` 的 `javap` 核对 `_DefaultGunAttack#_doMelee/_doPerLivingHurt`、`LivingShooterProne#_setPronePose`、`LivingShooterZoom#_doZoom`、`LivingShooterAspect#livingShooter` 字段与 `AttachmentNBTAccessor#setScopeViewIndex` 调用）
- 运行时验证：未执行（未启动服务端/客户端，未做游戏内验证）
- 新增 AI 标记：`@PureAiGenerated` 148 处、`@NeedHumanReview` 148 处（F10 67 + F28 81；新增 33 个文件及 `OverriderCommands` 等已有文件中的新增方法；构造器受注解 Target 限制未标注；修改已有代码新增的局部行按既有模式未额外标注）
- 修改已有代码：`OverriderCommands`（挂载 hook/dash/blind 调试指令）、`ForgeNetworkRegistry`（注册 1004/1005 消息）、`ForgeOverriderSetup`（注册 hook/dash 事件处理器）、`ForgeOverriderEvents`（登出/停服清理钩爪、冲刺、致盲状态）、`ClientOverriderEventHandlers`（注册 `RENDER_LEVEL_STAGE_EVENT` 渲染钩爪）、`ForgeClientOverriderEvents`（断开世界清理客户端钩爪）、`cgcmoverrider.mixins.json`（登记 6 个 Mixin）、中英文语言文件
- 依赖与资产：无新增编译期/运行时依赖；未新增美术/音频二进制资产；未新增配置项
- 网络消息 ID：新增 `1004` C2S `ReleaseHook`、`1005` S2C `Hook`（既有 1000–1003 不变）；F28 未新增网络 ID（速度通过原版实体追踪/`hurtMarked` 同步）
- 待审查平台 API 使用：
  - `core` 未引入 Forge/NeoForge/Bukkit import；新代码使用的 Minecraft 原版 API：
    - F10：`Entity#getUUID`/`getBoundingBox`/`getEyePosition`/`getRopeHoldPosition`/`discard`、`hurtMarked`/`hasImpulse`/`setDeltaMovement`、`Level#clip`/`getBlockState`、`BlockState#isRedstoneConductor`/`isSolidRender`/`getFluidState`、`DamageSource`、`Mth`、`RenderType#leash`/`lines`、`LightTexture#pack`、`MultiBufferSource.BufferSource`、`Minecraft#getInstance`、`ClientLevel#getEntity` 等；CGC API：`IMessage`、`SendUtils`、`IRenderLevelStageEvent`/`RenderLevelStage`、`EventType`/`CustomEventType`/`EventPriority`、`BulletExtrasLookup`
    - F28：`Level#getEntities`、`Registries.DAMAGE_TYPE`/`ResourceKey`/`DamageSource`、`BlockState#isRedstoneConductor`/`isSolidRender`、`Entity` 碰撞标志与 `noPhysics`、`WeakHashMap`、`LivingEntity#hasLineOfSight` / `Mob#setTarget`（Mixin）；CGC API：`EventType.SERVER_TICK_EVENT`、`ICustomEventHandler`/`IEventHandler`、`CustomGun.getMcRegistry().createResourceLocation`
  - `forge-compat` Mixin 注入 CGC 内部/原版方法：
    - `DefaultGunAttackMixin`：重定向 `_DefaultGunAttack#_doMelee` 内的 `_doPerLivingHurt` 调用（`remap=false`）
    - `LivingShooterProneMixin`：`LivingShooterProne#_setPronePose` HEAD/TAIL（`remap=false`），通过 `LivingShooterAspectAccessor` 访问父类 `livingShooter`
    - `LivingShooterAspectAccessor`：`@Mixin(LivingShooterAspect)` + `@Accessor("livingShooter")`（`remap=false`）
    - `LivingShooterZoomMixin`：`LivingShooterZoom#_doZoom` 中 `AttachmentNBTAccessor#setScopeViewIndex` 调用前注入（`remap=false`）
    - `LivingEntityBlindMixin`：`LivingEntity#hasLineOfSight` HEAD（refmap 映射）
    - `MobBlindMixin`：`Mob#setTarget` HEAD（refmap 映射）
  - 上述 API 是否需要兼容封装请审查确认
- 推送状态：已推送 `feature/hook-and-dash-melee` 与本地 wiki
- PR：https://github.com/XColorful/CGC-Mixin-Overrider/pull/7（待审查）

## 提交记录

| 顺序 | commit | 编号 | 功能 | 主要新增/修改 |
| --- | --- | --- | --- | --- |
| 1 | `c6c617a` | F10 | 抓钩弹与拉拽 | `core/hook/`：`HookInstance`、`HookTriggerType`、`HookEvent`、`HookManager`、`HookProjectileEventHandler`、`HookTickHandler`、`HookEventHandlers`；`client/hook/ClientHookManager`；`network/message/S2CMessageHook`、`C2SMessageReleaseHook`；`client/network/message/_S2CMessageHook`；`command/sub/HookCommand`；`ForgeNetworkRegistry`、`ForgeOverriderSetup`、`ForgeOverriderEvents`、`ClientOverriderEventHandlers`、`ForgeClientOverriderEvents`、`OverriderCommands`、中英文语言文件 |
| 2 | `99ca92e` | F28 | 冲刺与近战等状态扩展 | `core/dash/`：`DashMode`、`DashSpec`、`DashInstance`、`DashManager`、`DashTickHandler`、`DashEventHandlers`；`core/melee/`：`MeleeHitEvent`、`MeleeDamageEvent`、`MeleeKillEvent`、`MeleeEventManager`；`core/state/`：`LivingEntityCrawlSetEvent`、`LivingEntityZoomSetEvent`；`core/blind/BlindManager`；`command/sub/DashCommand`、`BlindCommand`；`forge/mixin/` 6 个 Mixin；`ForgeOverriderSetup`、`ForgeOverriderEvents`、`OverriderCommands`、`cgcmoverrider.mixins.json`、中英文语言文件 |
| 3 | 本次提交 | 文档 | F10/F28 状态、测试项与 Wiki | 更新 `TODO.md`、`docs/todo/F10-hook-projectile.md`、`docs/todo/F28-dash-and-melee-state.md`、`TESTING.md`、新增本分支记录、更新 `docs/wiki/` 并同步本地 wiki |

## 实现摘要

### F10 抓钩弹与拉拽

- 数据来源：复用 F01 `BulletExtrasLookup.getBulletExtras(...).hookData()`（`HookData` / `HookType`），不重复解析扩展 JSON。
- 命中接管：`HookProjectileEventHandler` 以 `EventPriority.HIGHEST`、`receiveCanceled=false` 注册 CGC `PROJECTILE_HIT_ENTITY_EVENT` 与 `PROJECTILE_HIT_BLOCK_EVENT`：
  - 实体命中：`is_hook` 为真且射手为 `LivingEntity`、目标为 `LivingEntity` 时调用 `HookManager.addHook` 建立实体连接，`discard()` 丢弃子弹并取消 CGC 命中事件（不造成普通伤害、不触发默认命中结算）。
  - 方块命中：`is_hook` 为真时，射手为 `LivingEntity` 且 `type != PULLING` 才建立方块连接（与上游一致，`pulling` 不建立方块锚点）；将子弹速度设为命中点方向、丢弃并取消事件，避免方块破坏/弹孔/爆炸等默认效果。
  - 与 F08 顺序：钩爪在最高优先级先接管并取消；F08 子弹事件处理器 `receiveCanceled=true` 仍会收到已取消事件（只标记 `impacted`），盾牌（F07）等后续处理器不再执行默认伤害。
- 服务端 `HookManager`（`HookTickHandler` 订阅 `EventType.SERVER_TICK_EVENT`）：
  - `HookEntity`：检查双方存活/未移除/同维度、距离 ≤ `max_length`、按类型检查视线（`PULLING` 检查目标→射手，`CHASING` 检查射手→目标，`CONVERGING` 双向，前 10 tick 只查眼位、之后加查脚底）、射手包围盒与目标膨胀 2 格包围盒相交则断开；按 `force` 调用上游 `applyScaledPullForce`（距离 < 2 格横向阻尼 0.1，否则按 `distance/6` 缩放目标速度、0.25 平滑逼近、纵向力限制 ±0.5）。
  - `HookBlock`：锚点方块非空气/非液体、非 `PULLING`、距离 ≤ `max_length`、视线（忽略锚点方块自身，修正上游命中锚点时射线立即命中锚点导致断开的风险）、接近命中点 2 格范围内断开；`CHASING` / `CONVERGING` 拉射手向锚点。
  - 断开时移除连接、向附近及自身玩家广播 `DETACH_ENTITY` / `DETACH_BLOCK`，并通过 `OverriderEventBus` 发布 `ON_HOOK_DETACH_*`；`release(LivingEntity)` 标记该实体全部连接下一 tick 断开并返回数量；`clear()` 停服清理且不补发包。
  - 速度同步：写入 `deltaMovement` + `hasImpulse` + `hurtMarked=true`，由原版实体追踪/玩家速度同步下发（未新增速度网络包）。
- 事件：`HookTriggerType` 定义 `ON_HOOK_ATTACH_ENTITY`、`ON_HOOK_ATTACH_BLOCK`、`ON_HOOK_DETACH_ENTITY`、`ON_HOOK_DETACH_BLOCK`；`HookEvent` 携带触发器、射手、目标实体/方块命中结果、子弹（建立时）与 `HookData`，通过 `OverriderEventBus` 分发。同步载荷 `HookInstance` 记录连接类型、实体 ID、目标坐标与 `HookData`。
- 网络：`S2CMessageHook`（1005）广播连接建立/断开并序列化全部 `HookData` 字段（枚举越界回退默认值）；`C2SMessageReleaseHook`（1004）由客户端请求释放本地玩家全部钩爪。
- 客户端：`ClientHookManager` 接收 S2C 维护本地连接列表，在 CGC `RENDER_LEVEL_STAGE_EVENT` 的 `AFTER_ENTITIES` 阶段用 `RenderType.leash()` 绘制 24 段双顶点绳索（方块光/天空光沿绳插值）、用 `RenderType.lines()` 绘制线框钩头；`requestRelease()` 发送释放包；断开世界时 `ForgeClientOverriderEvents.onLoggingOut` 重置；渲染前清理实体失效/跨维度连接。
- 调试：`/cgcmoverrider hook release <player>` 调用 `HookManager.release` 并写入 `[cgcmoverrider-debug] hook release ...` 日志与中英文反馈。
- 登录/登出清理：玩家登出时 `HookManager.release(player)`；停服时 `HookManager.clear()`。

### F28 冲刺与近战等状态扩展

- 冲刺：
  - `DashMode`：`OMNI_DIRECTIONAL`、`GROUND_FOLLOW`、`BLINK`；`DashSpec` 记录方向、速度、阻力、持续时间（`durationTicks`，0 表示不限制）、冷却（`cooldownTicks`）、`applyEnvironment`、伤害类型与碰撞/自伤伤害；`DashManager.getDirectionVec(yaw, pitch)` 与上游公式一致，`getDashDirection(mode, yaw, pitch)` 仅全向模式使用 pitch。
  - `DashManager.startDash(LivingEntity, DashSpec)` 校验服务端环境、实体存活/未移除、参数合法性、是否正在冲刺或冷却中；`stopDash`、`isDashing`、`getCooldownTicks`、`getActiveDash`、`onServerTick`、`onPlayerLoggedOut`、`clear`。`DashTickHandler` 订阅 `EventType.SERVER_TICK_EVENT`，`DashEventHandlers` 在 common setup 注册。
  - `DashInstance` 每 tick：实体失效/速度 < 0.1/达到持续时间则结束；按模式写入速度（`BLINK` 设置 `noPhysics=true`；`GROUND_FOLLOW` 检查朝向方块为红石导体且上方非实心渲染时抬升 `0.42`，否则水平推进）；始终写入 `deltaMovement` + `hurtMarked=true` 同步；对包围盒膨胀 0.5 范围内的其他 `LivingEntity` 按伤害类型（缺失时回退 `generic`）造成 `impactDamage`；非 `BLINK` 水平碰撞时造成 `selfImpactDamage` 并结束；每 tick 速度乘 `drag`；`BLINK` 结束时恢复 `noPhysics=false` 并清空速度。
  - 冷却在冲刺正常结束或 `stopDash` 时开始计入，每服务端 tick 递减；玩家登出移除冲刺与冷却。
  - 调试：`/cgcmoverrider dash <mode> <entity> <yaw> <pitch> <speed> <durationTicks> [cooldownTicks] [drag] [impactDamage] [selfImpactDamage]`，伤害类型固定 `minecraft:in_wall`（与上游示例一致），写入 `[cgcmoverrider-debug] dash ...` 日志。
- 近战事件：
  - `MeleeHitEvent`（user、target、可变 damage）、`MeleeDamageEvent`（可修改 damage、可取消）、`MeleeKillEvent`（user、target、最终 damage），通过 `OverriderEventBus` 分发。
  - `DefaultGunAttackMixin` 重定向 `_DefaultGunAttack#_doMelee` 中对 private static `_doPerLivingHurt` 的调用：跳过自己；依次发布 `MeleeHitEvent`、`MeleeDamageEvent`（以 Hit 修改后的伤害初始化）；若 `MeleeDamageEvent` 被取消则跳过本次 CGC 伤害/击退/目标效果结算；否则记录 `wasAlive` 后调用原 `_doPerLivingHurt`，若结算前存活且结算后死亡则发布 `MeleeKillEvent`。`MeleeEventManager` 统一事件顺序。
- 状态事件：
  - `LivingShooterProneMixin` 在 `LivingShooterProne#_setPronePose` HEAD 记录旧值、TAIL 比较 `isProne`，仅在实际变化且服务端时发布 `LivingEntityCrawlSetEvent(livingShooter, isProne)`；通过 `LivingShooterAspectAccessor` 读取父类 `livingShooter` 字段。
  - `LivingShooterZoomMixin` 在 `LivingShooterZoom#_doZoom` 调用 `AttachmentNBTAccessor#setScopeViewIndex` 前发布可取消的 `LivingEntityZoomSetEvent(livingShooter, toScopeViewIndex)`，事件被取消时取消整个 `_doZoom`（不写入倍率 NBT）。
- 致盲与感知：
  - `BlindManager` 用 `WeakHashMap<LivingEntity, Long>` 记录 `tickCount + ticks` 到期时间；`setBlindTime`（≤0 清除）、`isBlind`（过期自动移除）、`clear`。
  - `LivingEntityBlindMixin` 在 `hasLineOfSight` HEAD 对致盲实体返回 `false`；`MobBlindMixin` 在 `setTarget` HEAD 阻止致盲生物设置非空新目标。停服清理 `BlindManager.clear()`。
  - 调试：`/cgcmoverrider blind <entity> <ticks>` 设置致盲时长（0 清除），写入 `[cgcmoverrider-debug] blind ...` 日志。
- 与 F07/F14/F15：F07 护盾流程未改动；F14 动作（Dash/释放钩爪/锁定）与 F15 输入禁用只提供 `DashManager.startDash/stopDash`、`HookManager.release`、`ClientHookManager.requestRelease()` 与事件接口，未实现动作锁/按键；F12 可通过事件总线订阅近战/钩爪/趴下/倍率事件。

## 暂缓与限制

- 运行时行为全部未验证（未启动客户端/服务端，未实机测试 Mixin 应用、钩爪拉拽/渲染、冲刺同步、近战事件注入、趴下/倍率事件或致盲）。
- F10：
  - 客户端渲染为简化实现：绳索起点使用 `Entity#getRopeHoldPosition`（实体绳索持有点），未迁移上游第一人称 ScopeManager 枪口 NDC 起点；不绘制飞行中子弹到目标的绳索；钩头为线框立方体，未使用自定义模型/贴图；未新增美术资产。渲染矩阵/光照在 `AFTER_ENTITIES` 阶段依赖 CGC `IRenderLevelStageEvent#getModelViewMatrix`，需实机确认与光影/视角兼容。
  - `HookData` 的 `run_lock` / `jump_lock` / `reload_lock` / `inspect_lock` / `move_lock` / `inventory_lock` 已随 S2C 同步保留，但输入/交互/背包锁定未消费（待 F14/F15 接入）；`acceleration` 字段保留同步但当前拉拽算法不使用。
  - 客户端没有按键绑定调用 `ClientHookManager.requestRelease()`，目前只能通过服务端 `/cgcmoverrider hook release` 或后续 F14/F15 动作释放；`release` 标记后连接在下一服务端 tick 才断开并广播。
  - 连接不持久化，服务端停止直接清空且不补发断开包；客户端在连接建立时若目标实体尚未加载/客户端追踪，可能不显示该连接且后续不会重发（仅在断线清理与渲染期校验时移除）；切换维度/重生重连的客户端列表残留需实机确认。
  - 拉拽同步使用原版 `hurtMarked`，未像上游那样直接对玩家发送 `SetVelocity` 动作包；需实机确认对 `ServerPlayer` 与普通生物的拉拽手感及与原版移动/输入的关系。
  - 与 F08 协调：钩爪处理器 HIGHEST 取消后，F08 处理器仍以 `receiveCanceled=true` 收到已取消事件并可能对即将丢弃的子弹创建瞬时运行时状态（随后 `Entity#remove` 清理）；需确认是否有可观察副作用（如 `start_explosion_delay_on_impact` 等已随丢弃移除）。
  - 方块钩爪视线判定忽略锚点方块自身（相对上游为避免命中点方块自身遮挡导致立即断开的修正）；上/下游行为差异需审查确认。
  - `pulling` 类型命中方块时不建立连接且仍丢弃子弹/取消方块默认效果（沿上游行为）；非 `LivingEntity` 目标或未找到射手时按普通子弹处理不建钩。
  - 连接/断开事件目前无监听器，除调试指令日志外无法直接观察事件载荷，需后续 F12/F14 订阅后验证。
- F28：
  - `Dash` 支持任意 `LivingEntity`（上游仅 `ServerPlayer`）并新增持续时间/冷却参数；`applyEnvironment` 字段仅保留未接入上游技能环境修正管线，因此速度同步始终设置 `hurtMarked=true`（与上游在 `applyEnvironment=true` 时不设 `hurtMarked` 不同）。
  - 持续时间结束时非 `BLINK` 模式不会强制清零速度（沿用上游结束时仅 `BLINK` 恢复物理与清速；其余模式交原版摩擦/输入衰减）；冲刺碰撞伤害按上游每 tick 对范围内实体调用 `hurt`（依赖受击无敌帧），没有每目标一次的去重。
  - 冲刺模式与 CGC 后坐力/趴下/移动状态的冲突未验证；无冲刺事件通过事件总线发布，F14 需直接调用 `DashManager.startDash/stopDash` 并读取 `DashSpec`/`DashInstance`。
  - `MeleeDamageEvent` 因 CGC 无 TaCZ `EntityHurtByGunEvent.Pre` 等价基类，改为 Overrider 事件总线独立可取消事件，字段为 `user/target/damage`（上游继承事件对象仅作技能上下文且 `PlayerListener` 从 `MeleeHitEvent` 再构造）；`MeleeHitEvent` → `MeleeDamageEvent` → CGC 结算 → `MeleeKillEvent` 的顺序为本实现约定，需审查确认。
  - 未迁移上游 `MixinModernKineticGunItem` 对 `doMelee` 的额外光标射线补目标（`findTargetInLineOfSight`），只保留 CGC 原近战范围/锥形/视线逻辑；近战事件当前无监听器/调试指令直接观察，需 F12 订阅后验证取消/改伤害语义。
  - 趴下事件映射 CGC `LivingShooterProne#_setPronePose`（CGC 无独立 crawl 状态），仅服务端且仅在 `isProne` 实际变化时发布；`tickProne` 每 tick 重复设置同值不会重复触发事件。
  - 倍率事件在 `LivingShooterZoom#_doZoom` 写 NBT 前拦截；上游 TaCZ 目标为 `setZoomNumberToTag`，CGC 为 `AttachmentNBTAccessor#setScopeViewIndex`；取消后整个 `_doZoom` 返回，不保存 NBT，需实机确认取消后客户端/服务端倍率同步无残留。
  - 致盲仅服务端内存计时，未同步客户端、无客户端视觉效果；上游粒子视野阻挡（`ParticleEmitterManager`，依赖 Snowstorm/F19 阻塞项）未迁移，故只实现 `hasLineOfSight` 与 `Mob#setTarget` 拦截；上游 `IAccessorLivingEntity` 的 `isJumping` 等访问器未迁移。`hasLineOfSight` 影响所有致盲实体的视线检查（包括被致盲玩家的近战视线判定），需审查是否符合预期。
  - `LivingShooterAspectAccessor` 为绕过 Mixin AP 无法定位父类字段告警而引入的访问器 Mixin，需实机确认在 CGC 1.20.1 发布 jar 运行时应用成功。
  - F14 技能动作（Dash/释放钩爪/锁）、F15 动作锁、F12 技能触发订阅、F07 护盾与近战事件交互均未实现或接入，仅提供接口与事件。

## 待测试项与测试状态

> 状态说明：`[ ]` 未测试 / 待测试；`[x]` 已测试通过；`[!]` 测试失败（请在条目下附现象）。
> 以下为分支创建时的原始测试清单备份；通过项请从根目录 `TESTING.md` 移出并归档到本节。

### F10 抓钩弹与拉拽

> 需要含 `extras.hook` 的子弹数据（如 `is_hook: true, max_length: 32, type: chasing, force: 1.0, acceleration: 2.0`）；服务端与客户端使用同一枪包。`pulling` / `chasing` / `converging` 可用不同弹药或不同枪械分别准备。调试指令需权限等级 2。

- [ ] `is_hook: true`、`type: chasing` 命中生物：子弹消失且不对目标造成普通伤害/方块效果；日志无异常；客户端看到射手到目标的绳索与线框钩头；射手被拉向目标，目标不被拉拽；接触目标附近或超过 `max_length` 后绳索消失（连接断开）
- [ ] `type: pulling` 命中生物：目标被拉向射手，射手不被拉拽；命中方块时不建立连接且子弹消失，不产生方块破坏/弹孔/爆炸；`converging` 命中生物/方块时双方（或射手）以半力相向拉拽，目标为方块时射手被拉向命中点
- [ ] 连接断开条件：射手或目标死亡/移除、目标切换维度、距离超过 `max_length`、中间出现遮挡方块、锚点方块被破坏或变成液体、主动释放 → 连接断开且客户端绳索消失；无残留拉拽力
- [ ] 释放与登出：执行 `/cgcmoverrider hook release <player>` 返回释放数量并写入 `[cgcmoverrider-debug] hook release player=... count=...`，下一 tick 客户端绳索清除、不再拉拽；玩家携带连接登出再登录无残留；服务端停止无异常
- [ ] 非钩爪子弹（`is_hook: false` 或未配置 `hook`）保持原版/F08/F07 命中流程，不建立连接；钩爪弹命中实体时 F08 子弹事件/护盾不被触发默认伤害或方块效果；服务端/客户端日志无 Mixin 应用失败或解码错误
- [ ] 客户端渲染限制确认：绳索起点位于实体持有点而非第一人称枪口；飞行中子弹不显示绳索；多连接/多玩家附近均能看到连接与断开同步；连接建立时目标实体未加载的极端情况下不崩溃

### F28 冲刺与近战等状态扩展

> 冲刺与致盲可通过服务端调试指令验证；近战事件/趴下事件/倍率事件需要后续 F12 订阅器（或临时监听代码）观察事件载荷与取消效果，当前先验证原流程回归与无 Mixin 报错。

- [ ] `/cgcmoverrider dash omni_directional <player> 0 -30 1.5 10 20 0.95`：玩家沿视线方向（含俯仰）冲刺，持续约 10 tick 后停止控制，冷却约 20 tick 内再次执行被拒绝（回复拒绝且日志 `started=false`），冷却结束后可再次触发；日志出现 `[cgcmoverrider-debug] dash ...`
- [ ] `/cgcmoverrider dash ground_follow <player> 0 0 1.0 10 0 0.95`：玩家水平冲刺；正前方为一格高障碍时向上抬升（`0.42`）越过，正前方两格高实心墙时发生水平碰撞并结束冲刺；配置 `selfImpactDamage > 0` 时撞墙受到一次自伤
- [ ] `/cgcmoverrider dash blink <player> 0 0 1.5 5 0 0.95`：冲刺期间穿过方块无碰撞，约 5 tick 后恢复物理碰撞且速度清零，不卡在方块内、不穿出世界边界；无异常日志
- [ ] `impactDamage > 0` 时对路径上的生物（如僵尸）执行冲刺：接触到的生物受到伤害且冲刺继续直到结束；无碰撞时不受 `selfImpactDamage`；对尸体/已移除目标或冷却中目标触发被拒绝（日志 `started=false`）
- [ ] 冲刺期间退出世界/死亡/停服：无残留冲刺、冷却或 `noPhysics` 状态；重新登录后玩家可正常移动并可再次冲刺
- [ ] 近战流程回归：使用枪械近战命中生物仍正常造成伤害/击退/目标效果，击杀生物时正常死亡；原 `ShooterMeleeEvent` 取消/行为不变；服务端日志无 Mixin 异常（`MeleeHitEvent`/`MeleeDamageEvent` 改伤害或取消、`MeleeKillEvent` 的观察与取消语义待 F12 订阅器接入后验证）
- [ ] 趴下与倍率回归：CGC 趴下/起身切换、开镜滚轮切换倍率仍正常工作，趴下状态与实际变化一致时 `LivingEntityCrawlSetEvent` 仅发布一次（需 F12 监听观察）；`LivingEntityZoomSetEvent` 被监听取消后倍率 NBT 不被写入、恢复正常（需 F12 监听观察）
- [ ] 致盲：对僵尸执行 `/cgcmoverrider blind <zombie> 100`，日志出现 `[cgcmoverrider-debug] blind ...`；致盲期间僵尸无法将玩家设为目标、无法通过视线判定追击；约 100 tick 后恢复正常索敌；`/cgcmoverrider blind <zombie> 0` 立即清除；对非生物目标提示“目标不是生物”，无异常日志
- [ ] 启动日志无 `Mixin apply failed`（尤其 `LivingShooterAspectAccessor`、`LivingShooterProneMixin`、`LivingShooterZoomMixin`、`DefaultGunAttackMixin`、`LivingEntityBlindMixin`、`MobBlindMixin`），refmap 映射正常应用

## 审查关注点

- F10 钩爪接管采用 CGC 事件最高优先级取消 + 丢弃子弹，与 F08 `receiveCanceled=true` 处理器顺序及 F07 护盾/DamageHandler 的交互是否符合预期。
- F10 客户端渲染简化（实体持有点起点、线框钩头、不绘制飞行中绳索、无第一人称枪口 NDC）是否满足当前阶段要求；是否需要后续接入 F17/ScopeManager 或自定义模型渲染。
- F10 方块钩爪视线忽略锚点方块与拉拽同步使用 `hurtMarked` 是否会带来可观察差异。
- F28 `DashInstance` 的持续时间结束行为（非 BLINK 保速）、碰撞伤害每 tick 结算与 `applyEnvironment` 未消费的处理是否满足 F14 需要。
- F28 `MeleeDamageEvent` 改为 Overrider 独立可取消事件、事件顺序与取消语义是否适合 F12 技能接入；`_doMelee` 额外光标补目标未迁移是否接受。
- F28 趴下/倍率 Mixin 对 CGC 私有方法的注入稳定性（`_setPronePose`、`_doZoom`、`_DefaultGunAttack` 私有静态方法）以及 `LivingShooterAspectAccessor` 访问器方案需实机确认。
- F28 致盲 `hasLineOfSight` 全局拦截与未迁移粒子视野阻挡（F19 阻塞）的取舍；是否需要同步客户端致盲状态或提供视觉表现。
- 网络消息 ID 分配（1004/1005）与 `hook` 数据序列化格式是否需要扩展（后续 F09/F12/F14 使用）。
