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
