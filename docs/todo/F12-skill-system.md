# F12 技能系统定义与触发

## 功能

- YAML 技能定义（`SkillConfig` / `ConditionConfig` / `ActionConfig` / `ValuesConfig` / `VolatileVariablesConfig`）经 `PackSkillsManager` / `PackValuesManager` / `PlainSkillDefinitionManager` 加载为 `Skill`。
- `SkillManager` 管理技能匹配、分组/作用域（`ScopedDefinitionName`）、冷却（`SkillReload*`）、触发类型（`TriggerType`）。
- 大量触发类型：`ON_SHOOT`、`ON_HIT_*`、`ON_RELOAD`、`ON_AIM`、`ON_ACTION_1..4`、`ON_SIGNAL`、`ON_ZOOM_CHANGE`、`ON_CHANGE_ATTACHMENT`、`ON_HURT`、`ON_DEATH`、`ON_SWITCH_FLASHLIGHT`、`ON_SWITCH_LASER`、`ON_HOOK_*`、`ON_BULLET_PENETRATE`、`DEFLECT`、`ON_WHEEL_SCROLL`、`ON_SHIELD_*`、`ON_CHARGE`、`REQUEST_CHANGE_AMMO` 等。
- 重载事务：资源重载时原子替换技能定义；技能名/条件支持正则匹配。
- 与 F13（条件/表达式）、F14（动作）、F15（动作锁）组成完整技能引擎。

## TaCZ Arcana 源码

- `server/src/main/kotlin/group/taczexpands/server/skill/`：`Skill.kt`、`SkillManager.kt`、`TriggerType.kt`、`ActionManager.kt`、`DefinitionScope.kt`、`PackSkillsManager.kt`、`PackValuesManager.kt`、`PlainSkillDefinitionManager.kt`、`ScopedDefinitionName.kt`、`SkillReload*.kt`。
- `server/src/main/kotlin/group/taczexpands/server/config/`（YAML 配置数据类）。
- `server/src/main/kotlin/group/taczexpands/server/event/`（`MeleeHitEvent`、`MeleeDamageEvent`、`BulletPenetrateEvent`、`BulletDeflectEvent`、`LivingEntityCrawlSetEvent`、`LivingEntityZoomSetEvent`、`PlayerMouseScrollEvent` 等）。
- `server/src/main/kotlin/group/taczexpands/server/signal/SignalManager.kt`（信号触发）。
- `server/src/main/kotlin/group/taczexpands/server/TACZExpandsServer.kt`（初始化与重载监听）。

## 当前状态

- 上游已实现；技能引擎是 Arcana 的玩法核心，服务端持有定义与运行时状态，客户端仅接收动作结果（锁、粒子、HUD、相机等）。
- 公开源码不含受保护的 skill pack 加载/保护组件；技能可来自公开 YAML 定义。
- 与多个事件 Mixin（`MixinLivingEntity`、`MixinEntityKineticBullet`、`MixinServerTickEvent` 等）联动。

## 能否接到 CGC

**结论：CGC 具备对应结构，可接入（待办），技能引擎本身可作为独立模块迁移并以 CGC 事件/API 驱动。**

依据：

- CGC 没有 YAML 技能引擎、表达式系统或信号系统；但有脚本系统 `core/src/main/java/dev/xcolorful/customgun/core/script/`（`DataScript`、`ScriptManager`、`GunScriptApi`、Lua 沙箱）与自定义事件注册 `ICustomEventRegister` / `IEventRegister` / `CustomEvent`，可用于注册 Overrider 自有事件。
- CGC 提供丰富的触发来源事件：`ShooterFireEvent`、`ShooterReloadEvent`、`ShooterMeleeEvent`、`ShooterDrawEvent`、`ShooterSwitchAimEvent`、`ShooterSwitchFireModeEvent`、`ShooterInspectEvent`、`ShooterGunModifierCacheEvent`、`GunFireEvent`、`ProjectileHitEntityEvent` / `ProjectileHitBlockEvent` / `ProjectileKillEntityEvent` / `ProjectileHitEntityFinishEvent`、`ILivingAttackEvent` / `ILivingHurtEvent`、`IServerPlayerTickEvent` / `IServerTickEvent` 等（`core/src/main/java/dev/xcolorful/customgun/core/api/event/`）。
- 技能定义加载可复用 CGC 资源重载事件（`IAddServerReloadListenerEvent`）与 `PackSkillsManager` 思路；`SignalManager`、`ActionManager`、`SkillManager` 为纯服务端逻辑，可迁移并挂在 CGC 事件上。
- 客户端动作结果同步可使用 `INetworkAdapter` 注册自建消息；若需要与 CGC 现有 HUD/相机/输入联动，对接 F15–F24。
- 风险：触发点需要逐一映射 CGC 事件，部分 TaCZ 内部触发（如 `ON_CHANGE_ATTACHMENT`、`ON_ZOOM_CHANGE`）可能需要 Mixin；技能引擎与 CGC 自带 Lua 脚本并存，需明确边界；未做运行时验证。
