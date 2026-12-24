# F14 技能动作库

## 功能

- 技能动作 `actions` 目录提供大量动作：`Animation`、`Branch`、`CancelAction`、`CancelSkill`、`ChainAction`、`CustomDisplay`、`Dash`、`DisableItem`、`Effect`、`FlashEmitter`、`ForceFire`、`ForceRotation`、`Frostbite`、`GenerateBullet`、`Hurt`、`Ignite`、`InvalidateCache`、`Message`、`Modify`、`MythicMobsSkill`、`NBTEdit`、`ParticleEmitter`、`ParticleUpdate`、`RenderUtil`、`RunCommand`、`SetAmmoType`、`SetAttachment`、`SetCamera`、`SetHUD`、`SetLockingPos`、`SetLockingTarget`、`SetSurfaceCamera`、`SetTexture`、`Shake`、`Sound`、`SudoAction`、`Summon`、`Timer`、`TriggerSignal`、`rotation/RotationSpec` 等。
- 动作由 `ActionManager` 执行并管理动作锁（F15）；`DefinitionScope` / `ScopedDefinitionName` 管理作用域；`InvalidateCache`、`Timer`、`ChainAction` 构成组合能力。
- 与 F03、F04、F08–F10、F16–F24 深度联动（动作可控制切弹、相机、HUD、粒子、实体展示、NBT 等）。

## TaCZ Arcana 源码

- `server/src/main/kotlin/group/taczexpands/server/skill/ActionManager.kt`。
- `server/src/main/kotlin/group/taczexpands/server/config/action/`：上述动作类及其配置数据。
- `server/src/main/kotlin/group/taczexpands/server/config/action/rotation/RotationSpec*`。
- `server/src/main/kotlin/group/taczexpands/server/skill/ParticleManager.kt`、`CustomDisplayManager.kt`、`Shake.kt`、`SignalManager.kt`。
- `server/src/main/kotlin/group/taczexpands/server/api/GunScriptAPIServer.kt`（动作可调用脚本 API）。

## 当前状态

- 上游已实现；动作库依赖大量服务端子系统，部分动作（`SetHUD`、`SetCamera`、`SetSurfaceCamera`、`SetTexture`、`FlashEmitter`、`Dash`、`ForceRotation`、`GenerateBullet`、`NBTEdit`、`SetAmmoType`、`SetAttachment`）分别对应 F03/F04/F15–F24。
- 动作执行上下文包含触发技能、发射者、枪械、目标与变量；`MythicMobsSkill` 通过反射调用外部插件（F34）。

## 能否接到 CGC

**结论：CGC 具备对应结构，可接入（待办），动作库可按子系统分批迁移。**

依据：

- 动作库是 Overrider 自有逻辑，主要依赖 CGC 的运行时操作接口与事件/网络：
  - `ForceFire` / `SetAmmoType` / `SetAttachment`：`IGunOperator`（`cgc$shoot`、`cgc$reload` 等）、`IGunAttachmentDataAccess`、`IGunAmmoDataAccess`（`core/src/main/java/dev/xcolorful/customgun/core/api/`）。
  - `Dash` / `ForceRotation` / `Shake`：客户端相机/输入事件（`IComputeCameraAnglesEvent` 等）与 `INetworkAdapter` 同步。
  - `SetHUD` / `SetCamera` / `SetSurfaceCamera` / `SetTexture` / `FlashEmitter`：对应 F17、F21–F24 的 Overrider 模块；CGC 提供 `ClientOverlayRegistry` / 渲染事件 / `ClientRenderRegistry` 扩展点。
  - `GenerateBullet` / `Hurt` / `Ignite` / `Summon` / `RunCommand` / `Sound` / `Effect`：CGC 的 projectile 创建 API（`core/api/projectile/`）、`ILivingHurtEvent` 等或原版服务端 API。
  - `NBTEdit` / `Modify` / `TriggerSignal` / `Timer` / `ChainAction` / `Branch` / `CancelAction`：Overrider 自有逻辑，可直接迁移；`CustomDisplay` 对应 F18。
- `MythicMobsSkill` 依赖外部插件反射集成，见 F34。
- 风险：动作库规模大，需要逐个确认 CGC 操作语义（例如强制开火与 CGC 射击冷却/状态机的关系）；未做运行时验证。
