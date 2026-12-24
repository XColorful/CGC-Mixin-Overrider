# F07 枪械护盾

## 功能

- 枪械通过 `shield` 配置提供护盾：包含格挡条件（`ShieldBlockCondition`）、格挡角度、威力上限、冷却、耐久/能量等。
- `GunShieldManager` 服务端拦截近战/弹道等伤害，按条件判定是否格挡并消耗护盾；支持斧类破盾、`OVERRIDE_GUN_SHIELD_BLOCKING_POWER` 覆盖值。
- 触发护盾相关技能触发器（`ON_SHIELD_BLOCK` / `ON_SHIELD_BREAK` 等）。
- 与 F01（数据）、F12/F14（技能）、F08（子弹命中）联动。

## TaCZ Arcana 源码

- `0common/src/main/java/group/taczexpands/common/data/Shield.java`、`ShieldBlockCondition.java`、`GunExtraHolder.java`。
- `server/src/main/kotlin/group/taczexpands/server/module/gun_shield/GunShieldManager.kt`。
- `server/src/main/java/group/taczexpands/server/mixin/MixinLivingEntity.java`、`MixinDamageSource.java`、`MixinEntityHurtByGunEventPre.java`（伤害拦截）。
- `server/src/main/kotlin/group/taczexpands/server/skill/TriggerType.kt`（护盾触发器）。
- `0common/src/main/kotlin/group/taczexpands/common/nbt/GunKeys.kt`。

## 当前状态

- 上游已实现；护盾以枪械持有状态为条件，在服务端伤害事件中拦截并计算格挡；客户端仅有状态/HUD 表现。
- 依赖 Arcana 技能触发系统与自身数据字段；斧破盾等原版机制交互需在 Mixin 层处理。

## 能否接到 CGC

**结论：CGC 具备对应结构，可接入（待办）。**

依据：

- CGC 没有枪械护盾概念；`GunData` 需按 F01 扩展 `shield` 字段。
- CGC 事件系统提供 `ILivingAttackEvent` / `ILivingHurtEvent` 等伤害事件（`core/src/main/java/dev/xcolorful/customgun/core/api/event/`），可在服务端拦截伤害并实现格挡判定；如需更底层可 Mixin 伤害源/实体受伤流程。
- 护盾技能触发器可挂到 Overrider 的自定义事件总线（参考 Arcana 的 `TriggerType` 设计），由 Overrider 统一分发；若接入 CGC 技能系统可复用 F12/F14 的桥接。
- CGC 有 `IServerPlayerTickEvent` 与 `INetworkAdapter` 可用于冷却刷新与状态同步；HUD 状态可走 F24 的覆盖层。
- 风险：护盾判定需与 CGC 的枪械持有判定、近战/弹道伤害来源一致；与 CGC 默认伤害流程的优先级未验证。

## 实现进展（feature/aim-shake-and-gun-shield）

> 状态：🚧 部分完成（提交 `aaaa368`）

### 已完成

- 数据：复用 F01 的 `GunExtraHolder.shield`（`Shield` / `ShieldBlockCondition`）；`ExtrasLookup` 读取主手枪械扩展数据。
- 核心判定：`core/shield/ShieldManager` 按上游 `GunShieldManager` 实现格挡条件（`when_aiming` 需 `synIsAiming && synAimingProgress >= 1`、`when_not_aiming` 需 `!synIsAiming && synAimingProgress <= 0`、`always`）、视角夹角（`dot < -cos(180° - blocking_angle)`）、威力上限（`penetration < blockingPower`，NBT `Extras.OverrideBlockingPower` 浮点覆盖值参与生效）、冷却检查（`ServerPlayer#getCooldowns().isOnCooldown`）、阻塞因子与耐久扣除（`GunExtrasNbt` 读写 `Extras.DurabilityDamage`，耐久上限取 `extras.durability`，≤0 视为不损坏）、斧类破盾（`can_be_disabled_by_axes` 为真时给主手物品添加 `cooldown` tick 冷却）。
- 伤害拦截：
  - `core/shield/ShieldAttackEventHandler` 注册 CGC `EventType.LIVING_ATTACK_EVENT`，处理近战/原版/其他模组自定义来源；`blockingFactor >= 1` 时取消 `LivingAttackEvent`，按上游逻辑在非投掷物命中且攻击者主手为 `AxeItem` 时破盾；忽略 CGC 自身伤害命名空间（`customgun`，兼容旧 `tacz`），避免与枪射物路径重复。
  - `core/shield/ShieldProjectileEventHandler` 注册 CGC `CustomEventType.PROJECTILE_HIT_ENTITY_EVENT`，处理 CGC 枪射物命中；全格挡取消 `ProjectileHitEntityEvent`，部分格挡按上游 `baseAmount *= (1 - blockingFactor)` 缩放 `Context.baseDamage`；穿透值读取 F01 解析的子弹 `extras.penetration`。
  - 耐久扣减按上游 `base_durability_damage + (blockingFactor > 0 ? extra_durability_damage_on_blocked : 0)`；`dispatchBlock` 在枪械耐久耗尽时返回损坏标记，用于触发 `ON_SHIELD_BREAK`。
- 事件总线：新增 `core/event/OverriderEventBus`（按事件具体类型分发，线程安全）与 `core/shield/ShieldEvent`、`ShieldTriggerType`：
  - `ON_SHIELD_BLOCK_VANILLA` / `ON_SHIELD_BLOCK_BULLET`：判定可格挡后、取消/减伤/扣耐久前发布，监听者可修改 `blocked`、`blockingFactor`、`damageAmount`（对应上游技能上下文）。
  - `ON_SHIELD_BLOCK`：上位触发器，通过 `ShieldTriggerType.matches` / `ShieldEvent.matches` 匹配上述两种具体触发器。
  - `ON_SHIELD_DISABLED`：斧类破盾触发冷却时发布。
  - `ON_SHIELD_BREAK`：CGC 适配新增（上游无独立触发器），护盾耐久从可用变为耗尽时发布。
- 注册：`core/shield/ShieldEventHandlers` 在 `ForgeOverriderSetup` CommonSetup 中注册到 CGC 事件注册表（`LIVING_ATTACK_EVENT`、`PROJECTILE_HIT_ENTITY_EVENT`），客户端/集成服务端同样生效，处理器内跳过客户端逻辑侧事件。

### 暂缓与限制

- 技能消费：触发器仅发布到 Overrider 事件总线，尚未接入 F12 技能定义/触发匹配与 F14 动作上下文（上游 `SkillManager.trigger` 与表达式变量 `GunShieldBlockingPower` 待 F12/F13）；`ShieldEvent` 已预留可修改字段供技能桥接。
- HUD/状态同步：客户端护盾状态表现与 `S2C` 状态包待 F24；核心格挡由服务端权威判定，斧类冷却通过原版 `ItemCooldowns` 同步，耐久写入枪械 NBT 与 F05 耐久系统共用（完整耐久条/损坏移除/受击概率待 F05）。
- 子弹穿透衰减：当前使用 `extras.penetration` 静态值，穿透过程中数值衰减待 F08（届时改读子弹运行时剩余穿透值）。
- 公式说明：`getBlockingFactor` 严格保留上游公式，`penetration` 位于 `[0.5 × blockingPower, blockingPower)` 时返回 `0`（不取消伤害但触发格挡与基础耐久扣除）；如后续确认上游意图为线性过渡需同步调整并记录。
- 能量护盾：上游 `Shield` 数据无能量字段，当前仅实现耐久与冷却；如后续 gunpack 扩展能量机制需另行设计。
- 未做游戏内运行时验证（未启动服务端/客户端），手动验证项见根目录 `TESTING.md` 与 `docs/branches/feature/aim-shake-and-gun-shield.md`。
