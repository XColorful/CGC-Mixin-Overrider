# F13 条件系统与表达式引擎

## 功能

- 技能条件（`conditions`）支持多种内置条件：`AmmoCount`、`AmmoType`、`ArmorType`、`Biome`、`BulletFlyingTime`、`ChainCondition`、`DamageType`、`EntityInRange`、`HasAttachment`、`HasEffect`、`HasItem`、`HasMod`、`HasNBT`、`HasPermission`、`HitBlockType`、`IsBraced`、`IsChangeAttachment`、`SelfStandsOn`、`SignalState`、`TargetIsEntities`、`TargetIsPlayer`、`Time`、`Variables`、`Weather`、`WorldType` 等。
- 表达式引擎：`EvalEx` 表达式，变量（`Variables` / `VolatileVariablesConfig`）、`AmmoVariables`、选择器（目标/自身实体数据）、`ExpressionHelper`、`ExpressionData`。
- 相机射线追踪条件：`CameraRaycastService`、`CameraTraceEvaluation`、`CameraTraceResult`（F17 相关）。
- 支撑 F12 技能触发与 F14 动作参数计算。

## TaCZ Arcana 源码

- `server/src/main/kotlin/group/taczexpands/server/skill/condition/`：`AmmoCount`、`AmmoType`、`ArmorType`、`Biome`、`BulletFlyingTime`、`ChainCondition`、`DamageType`、`EntityInRange`、`HasAttachment`、`HasEffect`、`HasItem`、`HasMod`、`HasNBT`、`HasPermission`、`HitBlockType`、`IsBraced`、`IsChangeAttachment`、`SelfStandsOn`、`SignalState`、`TargetIsEntities`、`TargetIsPlayer`、`Time`、`Variables`、`Weather`、`WorldType`。
- `server/src/main/kotlin/group/taczexpands/server/skill/expression/`：`ExpressionData`、`ExpressionHelper`、`Variables`、`AmmoVariables`。
- `server/src/main/kotlin/group/taczexpands/server/util/CameraRaycastService.kt`、`CameraTraceEvaluation.kt`、`CameraTraceResult.kt`。
- `server/src/main/kotlin/group/taczexpands/server/config/ConditionConfig` 相关 YAML 数据类。

## 当前状态

- 上游已实现；条件与表达式完全服务端求值，依赖 EvalEx（jarJar 内嵌）与技能上下文数据（枪、玩家、目标、信号、变量等）。
- 条件既可用于技能触发，也可用于动作分支（`ChainCondition`）；相机射线条件依赖 F17 的相机状态。

## 能否接到 CGC

**结论：CGC 具备对应结构，可接入（待办），条件/表达式作为 Overrider 自有技能引擎的一部分迁移。**

依据：

- CGC 没有 EvalEx 条件表达式系统；但 CGC 有脚本求值能力 `ScriptUtils.eval` / `IGunModifier.evalSimpleModifierDataByScript` 与 Lua 脚本系统（`core/src/main/java/dev/xcolorful/customgun/core/script/`），可作为表达式求值的另一种实现或并存方案。
- CGC 提供条件所需的数据访问接口：`IGun` / `IGunDataAccess` / `IGunAmmoDataAccess` / `IGunAttachmentDataAccess`（`core/src/main/java/dev/xcolorful/customgun/core/api/item/gun/`）、`ILivingShooter`（`core/api/entity/ILivingShooter.java`）、`ILivingShooterConfig` / `IGunOperator` / `IShooterState`、`IProjectileRuntime`（`core/api/projectile/`）；`HasMod` 可用 CGC 的 `ModCompat` / `IMcRegistry.isModLoaded`（`core/src/main/java/dev/xcolorful/customgun/core/compat/ModCompat.java`）。
- 相机射线条件可基于 CGC 的实体/世界射线与 F17 相机状态实现。
- EvalEx 若引入，需要按 Overrider 依赖策略评估内置可行性（只允许跨版本严格强于 CGC 的依赖内置，或改为 CGC Lua 表达式）。
- 风险：条件上下文的数据获取需按 CGC API 重写；部分 TaCZ 专属概念（如 `IsChangeAttachment`、`IsBraced`）在 CGC 中需要额外状态来源；未做运行时验证。
