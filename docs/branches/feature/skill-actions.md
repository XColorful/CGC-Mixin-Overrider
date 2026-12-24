# 分支处理记录：feature/skill-actions

> 本文件保存 `feature/skill-actions` 分支的处理记录、待测试项、测试状态与 PR 进度。
> 后续测试与 PR 进展请直接更新本文件，不要只留在对话记录中。
> 游戏内测试主清单见根目录 [TESTING.md](../../../TESTING.md)（可直接勾选）；本文件的测试项为分支备份记录。
> Wiki 位于 `docs/wiki/` 并已同步到本地 `../CGC-Mixin-Overrider.wiki/`（CC-BY-SA-4.0）。

## 基本信息

- 分支：`feature/skill-actions`
- 基线：`313750ce54aa68b8a27f7333d98b3fa002a5a530`（`Merge pull request #13 from XColorful/feature/skill-system-and-conditions`）
- 范围：`TODO.md` 中 F14 技能动作库
- 提交：单次功能提交（见本分支最新提交；本地 wiki 单独提交，不推送）
- 编译验证：执行 `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`
  - 最终构建：`BUILD SUCCESSFUL in 19s`（`compileJava` 与 `reobfJar` 均成功，EXIT=0；无新增编译错误）
  - 编译警告：仅 10 条既有警告（`AttachmentCategoryMixin` shadow、`FMLJavaModLoadingContext#get` 弃用、既有 `ResourceLocation` 构造弃用），本次新增代码未引入新警告；未新增 Mixin 注入失败日志（运行时 Mixin 应用仍需实测）
  - `reobfJar` 产出的 `forge-compat/build/libs/cgcmoverrider-0.0.0-forge-1.20.1.jar` 构建成功
- 运行时验证：**未运行时验证**；以下功能均只做了编译验证与静态检查，需按 `TESTING.md` 游戏内验证
- AI 标记统计（本次改动，文档提交前）：净新增 `@PureAiGenerated` 230、`@NeedHumanReview` 230；所有新增类型/方法均成对标注，构造器未标注（注解目标仅 TYPE/METHOD）
- 未新增美术/音频二进制资产与第三方依赖；`core` 新增代码未 import 平台类（已检查 `net.minecraftforge.*`、`net.neoforged.*`、Bukkit/Paper）；平台代码仅位于 `forge-compat`
- 网络消息：未占用 1000–1025；新增 `S2CMessageAnimation`（ID **1026**）与 `S2CMessageSudoAction`（ID **1027**），在 `ForgeNetworkRegistry` 注册
- 推送状态：已推送 `feature/skill-actions` 与本地 wiki
- PR：https://github.com/XColorful/CGC-Mixin-Overrider/pull/14（待审查）

## 实现摘要

### 动作注册与命令

- `ActionManager` 保留注册时的原始大小写显示名；`registeredNames()` 返回全部已注册动作类型（不可变有序集合）。
- `Actions` 注册 **40** 个动作类型：
  - 基础/组合：`TriggerSignal`、`Message`、`RunCommand`、`Modify`、`CancelSkill`、`Chain`、`ChainAction`（`Chain` 别名）、`Branch`、`Timer`
  - 战斗/移动/状态：`Animation`、`CancelAction`、`Dash`、`DisableItem`、`FlashEmitter`、`ForceFire`、`ForceRotation`、`Frostbite`、`GenerateBullet`、`Hurt`、`Ignite`、`SetAmmoType`、`SetAttachment`、`SetLockingPos`、`SetLockingTarget`、`Summon`
  - 展示/世界/脚本：`CustomDisplay`、`Effect`、`InvalidateCache`、`MythicMobsSkill`、`NBTEdit`、`RenderUtil`、`SetCamera`、`SetHUD`、`Shake`、`Sound`、`SudoAction`
  - 阻塞/受限：`ParticleEmitter`、`ParticleUpdate`（F19）、`SetSurfaceCamera`（F21）、`SetTexture`（F23/F26 仅部分映射 F25 整枪静态贴图）
- `/cgcmoverrider skill actions` 改为列出全部已注册动作类型；`/cgcmoverrider skill trigger` 传入 `magicNum` 时同步解析槽位来源枪械并写入动作 `SkillContext.gun`；同步中英文语言消息。
- 未知动作仍降级为 `UnsupportedAction` 并在首次执行时告警，不会静默跳过。

### 执行上下文与组合能力

- `SkillContext` 新增 `gun`（默认主手）、`variables`（局部/上下文变量，表达式求值时局部变量覆盖上下文变量）、`modifyBaseDamage*` 原值捕获/写回状态。
- `ExpressionHelper.evaluate` 合并 `context.getVariables()` 与局部变量；`Variables` 接入 `GunKeys` 覆盖的夜视/热成像/黑白变量和 `MissileManager.getBulletFlightProfileType`。
- `Skill` / `SkillManager` 触发前把来源物品写入 `context.gun`；`Skill` 的动作执行统一走 `ActionManager.performAction`。
- `SkillCustomEventHandler`（`ON_HIT_ENTITY` / `ON_HIT_BY_TARGET`）与 `SkillEventHandlers`（`ON_MELEE_HIT`）捕获基础伤害并应用 `Modify` 的 `Damage` 修改；`Modify` 支持 `action: set/reset` 与 `entities` 类型过滤。
- `InvalidateCache`、`Timer`、`ChainAction`、`Branch` 可组合使用；`InvalidateCache` 刷新玩家/枪械缓存并发布修饰缓存更新与 S2C 刷新通知。

### `Modify` 全参数

- 扩展原有 `Modify`：`Damage`（含 reset 与命中事件写回）、`HP`、`MaxHP`、`Hunger`、`DeltaSpeed`（`S2CMessageSudoAction` 速度）、`AmmoCount`。
- 枪械修饰键：RPM/Recoil/Spread/JumpSpread/Reload/Aim/Draw/Bolt 等写入主手 NBT、刷新 modifier cache 并广播；`Recoil`/`Spread` 使用 `ShootState` 键；`Lie` 映射趴下状态。
- `GunNightVision` / `GunThermalImaging` / `GunMonochrome`、`GunFlightProfileType`、`GunEnforcingSimpleLocking`、`GunBulletAmount`、`GunShieldBlockingPower` 写入 `GunExtrasNbt` 或对应 CGC/Overrider 状态。
- 子弹：`BulletLife`、`BulletSpeed`、`BulletGravity`、`BulletFriction`、`BulletDeltaSpeed`、`BulletExplosion*`（`_ExplosionData`，延迟按秒转换 `maxDelaySeconds`）、`BulletFlightProfileType`。
- 其他：`MovementSpeed`（UUID 瞬态 `MULTIPLY_BASE`）、`Locking`/`LockingTime`、`CurrentDurabilityDamage`、`IsBlocked`、`BlockingFactor`、`VarFloat_`/`VarString_`/`Var_`（DataStorage/计分板），未知或只读变量告警。
- 兼容 F11 脚本入口 `Actions.applyModifyParameter`。

### F03 / F04 / F08–F10 / F15–F24 联动

- `Dash`：复用 `DashManager.startDash` 与 `DashMode`；`ForceRotation`：解析 `RotationSpec`/`ForceRotationSpec` 并复用 `RotationManager`；`ForceFire`：`SHOOT` 调 `ILivingShooter.cgc$shoot`，`MELEE_ATTACK` 调 `cgc$melee`。
- `CancelAction`：支持全部 `ActionLockAction` 定时/状态取消/移除与 `Rotate` 的 `RotationSpec` 限制；`DisableItem` 写主手物品冷却并触发护盾禁用；`Frostbite` 组合 `WALK`/`JUMP`/`ROTATE` 动作锁与 F24 冻伤覆盖层；`FlashEmitter` 触发 F24 闪光与生物致盲。
- `GenerateBullet`：按 `gunId` 解析枪械基础 `bulletData`，解析表达式坐标/角度/散布，创建 `GunProjectile`（null 射手构造后 `setOwner`，避免射手修饰缓存污染基础数据），处理曳光、速度、散布、音效、可选 TV 引导/锁定目标缓冲，标记 spawn 事件并按 `bypassSpawnTrigger` 发布 `ON_BULLET_SPAWN`。
- `Hurt`：支持 `VALUE`/`PERCENTAGE`、伤害类型、direct/indirect 来源选择器与按目标/组 tick 冷却；`Ignite`：写入燃烧 tick 与额外燃烧伤害（`EntitySkillCompatMixin` 在 `Entity#baseTick` 火焰伤害时追加）。
- `Summon`：按实体类型生成并合并 NBT，记录主人（`SummonOwnerManager`）并通过 `EntitySkillCompatMixin#isAlliedTo` 视主人为盟友；服务端停止清理记录表。
- `Animation`：通过 `S2CMessageAnimation` 同步 track 动画/重定向（PLAY/STOP/ADD_REDIRECT/REMOVE_REDIRECT），客户端复用 `GunAnimStateContext`；`SetHUD`、`SetCamera`（镜头路径）、`Shake`、`Sound`、`RenderUtil` 分别复用 F24/F17/F25 等既有模块。
- `CustomDisplay`：复用 F18 `CustomDisplayManager` 与 `CustomDisplaySpec`，支持死亡动作、观看者过滤、尺寸/血量/名称/免疫表与动画字段；静态坐标在生成时求值。
- `Effect`：复用注册表获得 `MobEffect`，支持 GIVE/CLEAR（带持续时间时按 tick 周期清除）；`NBTEdit`：对主手/目标 NBT 执行 INSERT/SET/MERGE/REMOVE 与安全路径；`MythicMobsSkill`：F34 不可用时告警跳过，可用时反射调用；`SetAmmoType`：复用 `GunAmmoSwitchService`/`GunExtrasNbt`，支持 `index` 与 `preserveLoadedAmmo`、开关事件触发；`SetAttachment`：校验附件分类与槽位、安装/移除/强制写入、弹匣卸弹与修饰缓存事件；`SetLockingPos`/`SetLockingTarget`：复用 `MissileManager` 与锁定解析器。
- `SudoAction`：服务器发送 `S2CMessageSudoAction`；客户端支持刷新缓存、换弹、拉栓/绘制、停止抖动、保存绘制栈、射击、检视、冻伤、速度、强制射击/近战、旋转等子动作。

### 新增网络消息

- `S2CMessageAnimation`（1026）：动作枚举、track、动画名/过渡、blending、playMode、transitionTime。
- `S2CMessageSudoAction`（1027）：动作枚举、signal、yaw/pitch、速度三元组；客户端 `_S2CMessageSudoAction` 处理对应状态机/缓存/玩家操作。
- 同步注册于 `ForgeNetworkRegistry`，并更新消息 ID 注释。

## 改动文件

### 新增

- `core/.../core/skill/action/ActionSupport.java`
- `core/.../core/skill/action/CombatActions.java`
- `core/.../core/skill/action/DisplayActions.java`
- `core/.../core/skill/action/WorldActions.java`
- `core/.../core/skill/action/IgniteManager.java`
- `core/.../core/skill/action/HurtCooldownManager.java`
- `core/.../core/skill/action/SummonOwnerManager.java`
- `core/.../core/network/message/S2CMessageAnimation.java`
- `core/.../core/network/message/S2CMessageSudoAction.java`
- `core/.../client/network/message/_S2CMessageAnimation.java`
- `core/.../client/network/message/_S2CMessageSudoAction.java`
- `forge-compat/.../forge/mixin/EntitySkillCompatMixin.java`

### 修改

- `core/.../core/skill/action/Actions.java`（40 动作注册、完整 `Modify`、组合动作执行走 `ActionManager`）
- `core/.../core/skill/action/ActionManager.java`（显示名与已注册动作列表）
- `core/.../core/skill/context/SkillContext.java`（枪械/变量/基础伤害修改状态）
- `core/.../core/skill/expression/ExpressionHelper.java`（上下文变量合并）
- `core/.../core/skill/expression/Variables.java`（GunKeys 覆盖变量与飞行剖面）
- `core/.../core/extras/GunKeys.java`、`GunExtrasNbt.java`（夜视/热成像/黑白覆盖）
- `core/.../core/bullet/BulletRuntimeStates.java`（spawn 事件去重标记）
- `core/.../core/missile/MissileManager.java`（TV 引导、锁定状态、飞行剖面读写）
- `core/.../core/skill/Skill.java`、`SkillManager.java`（`magicNum` 与来源枪械上下文）
- `core/.../core/skill/SkillCustomEventHandler.java`、`SkillEventHandlers.java`（伤害修改写回）
- `core/.../core/command/sub/SkillCommand.java`、`assets/cgcmoverrider/lang/{en_us,zh_cn}.json`（`skill actions`/提示）
- `core/src/main/resources/cgcmoverrider.mixins.json`（注册 `EntitySkillCompatMixin`）
- `forge-compat/.../forge/ForgeNetworkRegistry.java`（1026/1027 注册）
- `forge-compat/.../forge/ForgeOverriderEvents.java`（服务端停止清理 Hurt/Ignite/Summon 记录）

## 已知限制、未完成与阻塞项

1. **未运行时验证**：本分支全部功能仅通过编译与静态检查，未进入游戏验证；包括 Mixin（`EntitySkillCompatMixin` baseTick/isAlliedTo）注入、1026/1027 消息编解码与客户端处理、全部动作执行效果。
2. **F19 阻塞：`ParticleEmitter` / `ParticleUpdate`**：保留解析、校验与注册；执行时首次输出 `[cgcmoverrider] ParticleEmitter/ParticleUpdate ... F19 particle runtime is not implemented; action ignored` 告警并空操作（不静默跳过）。
3. **F21 阻塞：`SetSurfaceCamera`**：保留 `identifier`/`space`/`anchor`/`bone`/`remove` 校验与注册；执行时首次告警 F21 未实现并忽略。
4. **F23/F26 限制：`SetTexture`**：仅接受资源位置并写入主手 `Extras.OverrideTexture`（F25 整枪静态贴图）；附件/模型部件贴图未实现，执行时告警一次；非法资源位置告警跳过。
5. **F23 渲染未接入**：`Modify` 的 `GunNightVision`/`GunThermalImaging`/`GunMonochrome` 写入 `GunExtrasNbt` 覆盖字段且 `Variables` 可读，但对应客户端渲染效果仍受 F23 未完成限制。
6. **`SudoAction` 客户端子动作不完整**：`BindCamera`、`BindTarget`、`BindLockingTime`、`BindCurrentLockingTime`、`Hook` 客户端首次告警并忽略；`Rotate` 与部分相对视角/状态行为有限，未实机核对与上游客户端动作的一致性。
7. **`ForceFire` 限制**：服务端直接调用 CGC `cgc$shoot`/`cgc$melee`，未发送上游客户端 `ForceShoot`/`MeleeAttack` 动作包，也不主动触发客户端动画；`triggerAnimation=false` 无法抑制 CGC 动画，仅首次告警并使用正常开火路径；需实测与 CGC 射击冷却/状态机交互。
8. **`SetAttachment` 简化**：当前实现只做分类/槽位校验、`canInstallAttachment` / enforce 写入、旧件回背包/掉落、弹匣 `unloadAmmo` 与 `postChangeEvent`；未实现上游完整 GunManager 的 under-barrel 切换、基础/触发弹药重装、Draw 包刷新等细节；`MODULE` 槽位依赖 F02 动态模块分类，缺失时告警跳过。
9. **`SetAmmoType`**：`preserveLoadedAmmo` 直接写入当前弹种并广播/刷新缓存（不切弹重新装填），`triggerSwitchAmmoEvent` 通过 ThreadLocal 防重入触发 `ON_SWITCH_AMMO`；需实测与 CGC 换弹/切弹流程及事件重复触发。
10. **`GenerateBullet`**：使用枪械基础 `bulletData` 生成（null 射手构造后 `setOwner`），不套用射手配件/脚本修饰；无客户端动画/枪口特效，仅按 `soundDistance` 发送第三人称音效；TV 引导、锁定缓冲、spawn 事件去重需实测。
11. **`CustomDisplay`**：坐标/尺寸/血量在生成时求值（上游每 tick 更新），`ambientSound` 未实现（告警忽略）；`viewers` predicate 每次重算选择器；死亡动作复用当前技能上下文。
12. **`Hurt` / `Damage` 写回**：`Hurt` 使用 `DamageSource(holder, direct, indirect)` 与按目标/组 tick 冷却；`Modify` 的 `Damage` 写回只在 `ProjectileHitEntityEvent`（射手 `ON_HIT_ENTITY` 与受击者 `ON_HIT_BY_TARGET`）及 `MeleeHitEvent` 接入，`LIVING_HURT_EVENT` 等路径未扩展；受害串行修改时原值捕获可能与预期基础伤害不同，需按场景验证。
13. **`NBTEdit` / `Sound` / `SetHUD`**：`NBTEdit` 的 merge 仅对 `CompoundTag` 迭代；`Sound` 超距 `minVolume` 按上游 distance=0/minVolume 近似；`SetHUD` 的 null identifier 会移除全部 HUD 元素（沿用上游语义），需测试。
14. **组合与清理**：`InvalidateCache` 刷新缓存与修饰事件，但不会清理 F15 既有 `ActionLockManager` 状态锁；`Timer` 依赖 tick 调度（F12 近似实现）；服务端停止清理了 Hurt/Ignite/Summon 新增记录表；`SkillContext.gun` 默认主手，`magicNum` 来源解析需结合槽位/信号触发实测。

## 待测试项与测试状态

> 以下项均未执行；测试后请更新本文件与 `TESTING.md`（通过项移出 `TESTING.md` 并在此记录结果）。

- [ ] `/cgcmoverrider skill actions` 输出全部 40 个已注册动作类型（含 `ChainAction` 别名）；未知动作仍输出未实现告警
- [ ] `/cgcmoverrider skill trigger <player> <trigger> [magicNum]` 触发的动作上下文包含来源枪械/射手/目标/变量；`Chain`/`ChainAction`/`Timer`/`InvalidateCache`/`Branch` 组合执行正确
- [ ] `Modify` 各参数：`Damage`（set/reset 与实体类型过滤）、HP/MaxHP/Hunger/DeltaSpeed/AmmoCount、枪械修饰键、GunExtras 覆盖键、子弹物理/爆炸、MovementSpeed、锁定、耐久、护盾、变量与未知变量告警
- [ ] `Dash`/`ForceRotation`/`CancelAction`/`DisableItem`/`Frostbite`/`FlashEmitter` 与 F15/F16/F24 状态同步一致；`CancelAction` 的 Rotate 限制与移除逻辑正确
- [ ] `ForceFire`（SHOOT/MELEE_ATTACK）与 `GenerateBullet`（坐标/角度/散布/曳光/速度/音效/事件/TV/锁定目标）在 CGC 枪械上生效且不破坏冷却/状态机
- [ ] `Hurt`（VALUE/PERCENTAGE/冷却组/伤害类型）与 `Ignite`（燃烧 tick + 额外燃烧伤害，Mixin 生效）行为正确，服务端停止后记录清理
- [ ] `Summon`（NBT 合并 + 主人存储）生成实体不主动攻击主人；`Effect` GIVE/CLEAR（含周期清除）正确；`MythicMobsSkill` 在不可用/可用环境分别告警与调用
- [ ] `SetAmmoType`（index/ammoType/preserveLoadedAmmo/triggerSwitchAmmoEvent）与 `SetAttachment`（各槽位/slot 校验/remove/enforce/弹匣卸弹/事件）行为符合预期
- [ ] `SetLockingPos`（clear/fromSimpleMode/坐标表达式）与 `SetLockingTarget`（raw/simple/selector）影响导弹锁定解析
- [ ] `Animation` 客户端 track 动画与重定向、`SetHUD`、`SetCamera`、`Shake`、`Sound`、`RenderUtil`、`SudoAction` 与 F17/F24/F25 联动及 1026/1027 消息无编解码错误
- [ ] `CustomDisplay` 生成/死亡动作/观看者过滤/尺寸血量名称/动画字段；静态坐标与 `ambientSound` 告警符合限制
- [ ] `SetTexture` 仅对主手整枪静态覆盖生效并告警限制；`SetSurfaceCamera`、`ParticleEmitter`、`ParticleUpdate` 保留解析/注册且执行时告警忽略、服务端不崩溃
- [ ] 启动日志无本分支新增 Mixin 失败（尤其 `EntitySkillCompatMixin`）；`core` 无平台 import；消息 ID 1026/1027 与注册一致；无既有 Mixin/事件重复注入冲突

## 审查关注点

- `EntitySkillCompatMixin` 对 `Entity#baseTick` 的 `hurt` 重定向与 `isAlliedTo` 注入需实机确认注入成功与语义（继承上游额外燃烧伤害/主人盟友判定）。
- `Modify` 写回伤害的多个事件路径（`ProjectileHitEntityEvent` 射手/受击者、`MeleeHitEvent`）需确认不会与 F12 既有触发上下文重复修改。
- `GenerateBullet` 以 null 射手构造后 `setOwner` 的取舍需确认与 CGC 枪射物初始化/事件监听器兼容。
- `S2CMessageSudoAction` 客户端动作范围与 CGC 客户端状态机/输入处理的交互需重点审查。
- `SetAttachment`/`SetAmmoType` 简化路径与 CGC/F03/F04 原生流程的差异需确认是否满足上游语义。
- `CustomDisplay` 静态坐标求值与 `onDeath` 复用触发上下文在延迟/嵌套技能场景下的生命周期。
