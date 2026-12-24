# 分支处理记录：feature/script-api-and-action-lock

> 本文件保存 `feature/script-api-and-action-lock` 分支的处理记录、待测试项、测试状态与 PR 进度。
> 后续测试与 PR 进展请直接更新本文件，不要只留在对话记录中。
> 游戏内测试主清单见根目录 [TESTING.md](../../../TESTING.md)（可直接勾选）；本文件的测试项为分支备份记录。
> Wiki 位于 `docs/wiki/` 并已同步到本地 `../CGC-Mixin-Overrider.wiki/`（CC-BY-SA-4.0）。

## 基本信息

- 分支：`feature/script-api-and-action-lock`
- 基线：`cc5f791 Merge pull request #7 from XColorful/feature/hook-and-dash-melee`（已包含 F01、F02、F05、F06、F07、F08、F10、F28、F29、F30、F34）
- 范围：`TODO.md` 中 F11 枪械脚本 API 与 NBT 属性修饰、F15 动作锁与输入/交互禁用
- 提交：
  - `a037278` feat: F11 gun script API and NBT modifiers
  - `0ec6588` feat: F15 action lock and input disable
  - 本次文档提交：TODO / TESTING / 分支记录 / docs/todo / docs/wiki 同步
  - 本地 wiki 提交：`2b71906` wiki: document F11 gun script API/NBT modifiers and F15 action lock（`D:\Github\CGC-Mixin-Overrider.wiki`）
- 编译验证：执行 `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`
  - F11/F15 合并代码完成后：`BUILD SUCCESSFUL in 18s`
  - 拆分为两个功能提交并恢复共享文件后复验：`BUILD SUCCESSFUL in 10s`（`compileJava` UP-TO-DATE，`reobfJar` 重新产出）
  - 编译期间修正的编译错误：`ActionLockCommand` 命令链括号错误、`S2CMessageActionLockState` 紧凑构造器拼写错误、`ActionLockManager` 中 CGC 1.20.1 无 `ILivingShooter#cgc$isAim()`（改用 `ILivingShooterGetter#cgc$fromLivingEntity(...).cgc$getShooterProperty().isAiming`）；均为编译期问题，无运行时验证
  - 编译警告：既有 `AttachmentCategoryMixin` 的 `@Shadow` 字段告警；`FMLJavaModLoadingContext.get()` 弃用（沿用 CGC 写法）；`TempExplodeMixin` 使用/覆盖 CGC `_TempExplode` 弃用 API notice；本次新增代码无新编译警告
  - `reobfJar` 产出的 `forge-compat/build/libs/cgcmoverrider-0.0.0-forge-1.20.1.jar` 包含新增 Mixin 类、更新后的 `cgcmoverrider.mixins.json`、`cgcmoverriderclient.mixins.json` 与 `cgcmoverrider.refmap.json`
  - refmap 已核对包含本次新增 vanilla/SRG 映射：`ServerGamePacketListenerImplMixin`（`handlePlayerAction` → `m_7502_`、`handleContainerClick` → `m_5914_`、`handleSetCarriedItem` → `m_7798_`、`resetLastActionTime` → `m_9243_`）、`EntityTurnMixin#turn` → `m_19884_`、`InventorySwapPaintMixin#swapPaint` → `m_35988_`、`KeyboardInputMixin#tick` → `m_214106_`、`MinecraftKeybindMixin#handleKeybinds` → `m_91279_`；CGC 自有方法名 Mixin 使用 `remap = false`
- 运行时验证：未执行（未启动服务端/客户端，未做游戏内验证；所有行为均“未运行时验证/待测试”）
- 新增 AI 标记：`@PureAiGenerated` 298 处、`@NeedHumanReview` 298 处（F11 210 + F15 88；每个新增类型/方法均成对标注，构造器按既有模式未额外标注，修改已有方法新增的局部行未额外标注）
- 修改已有代码：
  - F11：`CgcmOverrider`、`CgcmOverriderClient`、`GunExtrasNbt`、`OverriderEventHandlers`、`_S2CMessageSyncPlayerStorage`、`cgcmoverrider.mixins.json`、`cgcmoverriderclient.mixins.json`、`ForgeClientOverriderSetup`
  - F15：`OverriderCommands`、`OverriderEventHandlers`、`ForgeNetworkRegistry`、`ForgeOverriderEvents`、`ForgeOverriderSetup`、`ForgeClientOverriderEvents`、`ForgeClientOverriderSetup`、`cgcmoverrider.mixins.json`、`cgcmoverriderclient.mixins.json`、中英文语言文件
- 依赖与资产：无新增编译期/运行时依赖（未引入 EvalEx 等第三方库）；未新增美术/音频二进制资产；未新增配置项
- 网络消息 ID：新增 `1006` S2C `S2CMessageActionLockState`（既有 1000–1005 不变；F11 未新增网络 ID）
- 待审查平台 API 使用：
  - `core` 未引入 Forge/NeoForge/Bukkit import；新增代码使用的 Minecraft 原版 API：
    - F11：`CompoundTag`、`Tag`、`Scoreboard`/`Objective`/`ScoreHolder`、`Minecraft`/`Window`、`LocalPlayer`、`PoseStack` 等；CGC API：`GunScriptApi`、`ShooterGunModifierCacheEvent`、`IRpmModifier`/`IAdsModifier`、`AttachmentModifierType`、`ShootState`、`GunAttackManager`、`ILivingShooter`/`ILivingShooterGetter`/`ILocalShooterGetter`、`ShooterProperty`、`CustomEventType`、`ICustomEventHandler`、`IEventHandler`、`DataStorage`、`PlayerExtras`、`SignalManager`
    - F15：`ServerPlayer`、`ServerLevel`、`ServerGamePacketListenerImpl` 相关原版包处理与 `ClickType`/`Inventory`/`InteractionHand`、`LivingEntity`/`Entity`、`Inventory`、`KeyMapping`/`Options`、`KeyboardInput`、`Minecraft`、`Entity#turn` 等；CGC API：`IClientTickEvent`、`CLIENT_TICK_EVENT`、`IInputKeyManager`/`IInputKeyEvent`/`IMouseButtonEvent`/`IMouseScrollingEvent`、`CustomGunClient.getInputKeyManager()`、`InputAction`/`CustomInputKey`、`IKeyMapping`、`IRightClickItemEvent`/`IRightClickBlockEvent`/`IEntityInteractEvent`、`ILivingShooter.cgc$aim`/`cgc$cancelReload`/`ILocalShooterGetter.fromLocalPlayer`
  - `forge-compat` Mixin 注入 CGC 内部/原版方法：
    - F11 common：`GunScriptApiMixin`（扩展 `GunScriptApi` 公共方法，`remap=false`）、`ShooterGunModifierCacheMixin`（CGC 缓存，`remap=false`）、`GunAttackManagerMixin`（CGC 散布/跳跃散布，`remap=false`）、`DefaultGunActionTimingMixin`（`_DefaultGunAction#tickBolt/tickReload`，`remap=false`）、`LivingShooterDrawMixin`（CGC 切枪/收枪，`remap=false`）、`LivingShooterAimMixin`（CGC 瞄准，`remap=false`）、`LivingShooterAspectAccessor`（访问父类字段，`remap=false`）
    - F11 client：`GunCameraHelperMixin`（克隆后坐力数据，`remap=false`）、`LocalShooterAimMixin`（`remap=false`）、`LocalShooterBoltMixin`（`remap=false`）、`LocalShooterAspectAccessor`（`remap=false`）
    - F15 common：`ServerGamePacketListenerImplMixin`（原版 `handlePlayerAction` / `handleContainerClick` / `handleSetCarriedItem`，refmap 映射）、`LivingShooterZoomLockMixin`、`LivingShooterBoltLockMixin`（CGC，`remap=false`）
    - F15 client：`LocalShooterAimLockMixin`、`LocalShooterShootLockMixin`、`LocalShooterReloadLockMixin`、`LocalShooterBoltLockMixin`、`LocalShooterZoomLockMixin`、`LocalShooterInspectLockMixin`、`LocalShooterSprintLockMixin`（CGC，`remap=false`）；`KeyboardInputMixin`、`MinecraftKeybindMixin`、`InventorySwapPaintMixin`、`EntityTurnMixin`（原版，refmap 映射）
  - 上述 API 是否需要兼容封装请审查确认
- 推送状态：已推送 `feature/script-api-and-action-lock` 与本地 wiki
- PR：https://github.com/XColorful/CGC-Mixin-Overrider/pull/8（待审查）

## 提交记录

| 顺序 | commit | 编号 | 功能 | 主要新增/修改 |
| --- | --- | --- | --- | --- |
| 1 | `a037278` | F11 | 枪械脚本 API 与 NBT 属性修饰 | `core/extras/GunKeys`、`GunExtrasNbt` 扩展；`core/script/`：`GunScriptApiCommon`、`GunScriptApiServer`、`GunModifierCacheEventHandler`；`client/script/GunScriptApiClient`、`client/event/GunExtrasClientEventHandlers`；common 7 个 Mixin + client 4 个 Mixin；`CgcmOverrider`、`CgcmOverriderClient`、`_S2CMessageSyncPlayerStorage`、`OverriderEventHandlers`、`ForgeClientOverriderSetup`、两份 mixin JSON |
| 2 | `0ec6588` | F15 | 动作锁与输入/交互禁用 | `core/action/`：`ActionLockAction`、`ActionLockManager`、`ActionLockEventHandlers`、`ActionLockInteractionEventHandlers`；`S2CMessageActionLockState` 与 `_S2CMessageActionLockState`；`client/input/ClientActionLockState`、`client/event/ActionLockClientEventHandlers`；`ActionLockCommand`；common 3 个 Mixin + client 11 个 Mixin；`OverriderCommands`、`OverriderEventHandlers`、`ForgeNetworkRegistry`、`ForgeOverriderEvents`、`ForgeOverriderSetup`、`ForgeClientOverriderEvents`、`ForgeClientOverriderSetup`、两份 mixin JSON、中英文语言文件 |
| 3 | 本次提交 | 文档 | F11/F15 状态、测试项与 Wiki | 更新 `TODO.md`、`docs/todo/F11-gun-script-api-and-nbt-modifiers.md`、`docs/todo/F15-action-lock-and-input-disable.md`、`TESTING.md`、新增本分支记录、更新 `docs/wiki/` 并同步本地 wiki |

## 实现摘要

### F11 枪械脚本 API 与 NBT 属性修饰

- `GunKeys`：定义枪械 NBT `Extras` 与玩家扩展数据同名乘数键 `RPMModifier`、`AimTimeModifier`、`ReloadTimeModifier`、`DrawSpeedModifier`、`BoltSpeedModifier`、`JumpSpreadModifier` 及按 CGC `ShootState` 前缀（`Stand`/`Move`/`Sneak`/`Lie`/`Aim`/`All`，`PRONE` 对应 `Lie`，`RIDE`/`LEVITATE` 回退 `All`）生成的 `RecoilModifier` / `SpreadModifier` 键；另含 `AimShake*`、`DurabilityDamage`、`OverrideBlockingPower` 等既有键常量及下挂/临时弹药键。
- `GunExtrasNbt`：扩展枪械/玩家扩展数据读写、浮点/布尔修饰键合并、缺失默认值、删除与缓存刷新辅助；写入枪械浮点/布尔键后通知属性缓存刷新。
- `GunScriptApiCommon` / `GunScriptApiServer` / `GunScriptApiClient` + `GunScriptApiMixin`：在 CGC `GunScriptApi` 上暴露：
  - 计分板/变量：`getPlayerScoreInt/Float/String`、`setPlayerScoreInt/Float/String`（服务端，分别要求 `Var_` / `VarFloat_` / `VarString_` 前缀；`Var_` 走原版计分板 `tacz_<name>`，浮点/字符串走 F30 `DataStorage`）、`dispatchSignal`（复用 `SignalManager`）、`refreshVariable` / `refreshAllVariable`（预留）；
  - 枪械/玩家扩展数据读写（`getGunExtrasTag`、`getGunExtra*`、`setGunExtra*`、`removeGunExtra`、`getPlayerExtrasTag`、`getPlayerExtra*`、`setPlayerExtra*`）、下挂与临时弹药（`getUsingUnderBarrel`、`setUsingUnderBarrel`、`getCurrentExtraAmmoId`、`setCurrentExtraAmmoId`、`getUnderBarrelRootTag`、`getOrCreateUnderBarrelRootTag`、`deleteUnderBarrelRootTag`）；
  - 属性修饰 getter：`getRPMModifier`、`getAimTimeModifier`、`getDrawTimeModifier`、`getReloadTimeModifier`、`getBoltTimeModifier`、`getJumpSpreadModifier`、`getRecoilModifier`、`getSpreadModifier`（枪械 × 玩家乘数，后坐力/散布按当前射击状态回退 `All`）；
  - 客户端窗口信息 `getWindowWidth/Height/GuiScaledWidth/GuiScaledHeight/GuiScale`（服务端返回 0）；
  - F12/F13/F14 预留钩子：`parseExpression` 原样返回表达式、`modify` / `storeLockingTarget` 为空实现。
- 属性修饰接入：
  - `GunModifierCacheEventHandler` / `ShooterGunModifierCacheMixin` 在 CGC 枪械属性缓存计算中缩放 RPM（限制 1–1200）与 ADS，并处理 `apply_builtin_attachments_modifiers`（显式 `false` 时跳过内置配件修饰，未配置时保持 CGC 默认 `true`）。
  - `DefaultGunActionTimingMixin` 缩放默认 `_DefaultGunAction` 的换弹/拉栓阶段时长（保留 CGC 原有 `boltTime >= gunData.getBoltActionTime()` 毫秒与秒比较逻辑）。
  - `GunAttackManagerMixin` 缩放 `doBulletSpread` 与空中散布（结合枪械 `extras.jump_spread_modifier` 与 `JumpSpreadModifier`）。
  - `GunCameraHelperMixin` 在客户端按当前射击状态缩放克隆的 `_RecoilData`。
  - `LivingShooterDrawMixin` 缩放服务端切枪冷却与收枪时长。
  - `LivingShooterAimMixin` / `LocalShooterAimMixin` 实现 `block_aim_while_reloading`（枪械显式配置优先，未配置回退服务端 `defaultBlockAimWhileReloading`，双端执行）。
  - `LocalShooterBoltMixin` 实现 `only_bolt_on_release`；`GunExtrasClientEventHandlers` 订阅客户端输入事件实现 `disable_scroll_on_aim`。
- 事件与同步：`OverriderEventHandlers` 订阅 F11 自定义事件入口；`_S2CMessageSyncPlayerStorage` 同步玩家扩展数据变更到客户端缓存。
- 调试与测试：复用 `/cgcmoverrider score ...`、`/cgcmoverrider signal ...` 与 `/cgcmoverrider dump`；无独立 F11 调试指令。

### F15 动作锁与输入/交互禁用

- `ActionLockAction`：`SPRINT`、`AIM`、`WALK`、`JUMP`、`FIRE`、`RELOAD`、`MISSILE_FIRE`、`ZOOM`、`ROTATE`、`SHOOT_KEY`、`INVENTORY`、`INSPECT`、`DROP` 及 `fromName`。
- `ActionLockManager`：按玩家 UUID 管理定时锁（`TIMED`）、状态锁（`STATUS`）、内部锁（`INTERNAL`），维护当前锁定集合、状态集合、revision 与最近同步状态；提供 `initialize` / `reinitialize` / `discardPlayerInstance` / `reset` / `resetAll` / `clear`、`cancelAction`（定时与状态重载）、`cancelInternalAction`、`removeCancel`、`removeInternalAction`、`shouldCancel`、`getLockedActions`、`isLocked`、`onServerTick`、`synchronize`。
  - 立即生效：新增 SPRINT 取消冲刺；AIM 调用 `ILivingShooter.cgc$aim(false)`；RELOAD 调用 `cgc$cancelReload()` 并将 `ShooterProperty.reloadStateType` 置为 `NOT_RELOADING`、`reloadTimestamp = -1`；服务端每 tick 强制 SPRINT/WALK、AIM=false、RELOAD 中断。
  - F11/F14/F16 接口：`hasStatus` / `notifyStatusEntry` / `notifyStatusLeave` 供 F12/F14 驱动状态锁；`disableItem` / `disableMainHandItem` / `isItemDisabled` 供 F14 `DisableItem`（通过原版物品冷却）；`isLocked` / `getLockedActions` 供其他动作查询。
  - 同步：变更后通过 `S2CMessageActionLockState`（1006，动作集合 + 递增 revision）下发；定时锁使用服务端全局 tick 计数。
- 服务端拦截：
  - `ActionLockEventHandlers`（HIGHEST，忽略客户端逻辑侧）拦截 CGC `SHOOTER_FIRE_EVENT`、`GUN_FIRE_EVENT`、`SHOOTER_SWITCH_AIM_EVENT`（阻止进入瞄准）、`SHOOTER_RELOAD_EVENT`、`SHOOTER_INSPECT_EVENT`。
  - `ActionLockInteractionEventHandlers`（HIGHEST）拦截 `RIGHT_CLICK_ITEM_EVENT`、`RIGHT_CLICK_BLOCK_EVENT`、`ENTITY_INTERACT_EVENT`：INVENTORY 锁定或主手物品处于 `DisableItem` 冷却时取消交互。
  - `ServerGamePacketListenerImplMixin`：`handlePlayerAction` 阻断 DROP 锁下的丢弃与 INVENTORY 锁下的副手交换；`handleContainerClick` 阻断 INVENTORY 锁下全部点击及 DROP 锁下的丢弃/快捷移动/数字键丢弃，并调用 `sendAllDataToRemote` 重同步；`handleSetCarriedItem` 阻断 INVENTORY 锁下快捷栏切换。
  - `LivingShooterZoomLockMixin` 阻断服务端 ZOOM 换倍率；`LivingShooterBoltLockMixin` 将服务端拉栓纳入 RELOAD 锁。
- 客户端输入与兜底：
  - `ClientActionLockState` 保存服务端同步集合与 revision（丢弃旧 revision），新 AIM 锁立即 `cgc$aim(false)`，新 RELOAD 锁通过反射访问 `LocalPlayer.cgc$localReload` 调用 `cancelReload()`，新 SPRINT 锁取消冲刺。
  - `ActionLockClientEventHandlers` 订阅 `CLIENT_TICK_EVENT`（强制 SPRINT/AIM 关闭）与 CGC `INPUT_KEY_EVENT` / `MOUSE_BUTTON_EVENT` / `MOUSE_SCROLLING_EVENT`（HIGHEST，`receiveCanceled=false`），将 `CustomInputKey` 映射到 `FIRE`/`SHOOT_KEY`、`AIM`、`RELOAD`、`INSPECT`、`ZOOM`、`INVENTORY` 并取消事件；因 CGC `InputKeyManager` 不检查取消，另以 Mixin 保证实际阻断。
  - `LocalShooterAimLockMixin`（AIM，含 `tickAimingProgress`）、`LocalShooterShootLockMixin`（FIRE/SHOOT_KEY，返回 `ShootResult.STATE_LOCK`，蓄力判断返回 false）、`LocalShooterReloadLockMixin`、`LocalShooterBoltLockMixin`、`LocalShooterZoomLockMixin`、`LocalShooterInspectLockMixin`、`LocalShooterSprintLockMixin`（SPRINT/WALK）。
  - `KeyboardInputMixin` 在 tick 后清空 WALK 移动输入、JUMP 跳跃、SPRINT/WALK 冲刺；`MinecraftKeybindMixin` 在 `handleKeybinds` 释放/清空 INVENTORY 相关快捷栏/背包/副手键与 DROP 丢弃键；`InventorySwapPaintMixin` 阻止 INVENTORY 锁下滚轮交换物品；`EntityTurnMixin` 阻止 ROTATE 锁下本地玩家视角转动。
- 调试指令：`/cgcmoverrider actionlock` 子指令 `lock` / `statuslock` / `internal` / `remove` / `removestatus` / `removeinternal` / `statusenter` / `statusleave` / `clear` / `disableitem` / `get`，记录 `[cgcmoverrider-debug] actionlock op=... player=... action=...`。
- 生命周期：登录 `initialize(player)`、登出 `discardPlayerInstance(player)`、停服 `clear()`、重生/切维度 `reinitialize(player)`；客户端断开世界重置 `ClientActionLockState`。
- 与 F28/F10：未修改 F28 `DashManager` / 事件与 F10 `HookManager`；SPRINT 锁直接调用原版冲刺关闭，F28 冲刺不在此次拦截范围，F10 钩爪锁字段仅保留未消费。

## 暂缓与限制

- 运行时行为全部未验证（未启动客户端/服务端，未实机测试 Mixin 应用、脚本 API、属性乘数、行为开关、动作锁同步或输入/交互拦截）。
- F11：
  - `refreshVariable` / `refreshAllVariable`、`parseExpression`、`modify`、`storeLockingTarget` 为 F12/F13/F14 预留接口，当前占位/空实现；未实现条件表达式引擎（按任务要求不引入 EvalEx）。
  - 客户端 `getPlayerScoreFloat/String` 对 `VarFloat_` / `VarString_` 暂返回默认值，待 F13 客户端变量缓存接入；客户端 `setPlayerExtra*` 仅更新本地缓存不持久化。
  - 换弹/拉栓/切枪乘数仅作用于 CGC 默认 `_DefaultGunAction` 与 `LivingShooterDraw` 流程；脚本自定义 `TICK_RELOAD` / `TICK_BOLT` 需自行调用 getter，本地切枪动画未缩放；后坐力乘数仅缩放客户端 `_RecoilData` 克隆，服务端后坐力/散布相关流程需实机确认。
  - `apply_builtin_attachments_modifiers` 未配置时保持 CGC 默认 `true`（与上游默认 `false` 不同，已在 wiki 标注）；`disable_scroll_on_aim` 通过取消客户端滚动事件实现，与 CGC 输入管理器实际消费顺序需实机确认。
  - `GunExtrasNbt` 写入逻辑与 F05/F07/F06 现有 NBT 键兼容性需回归；脚本 API 方法签名与上游 TaCZ Arcana 不完全一致，属 CGC 适配。
- F15：
  - `MISSILE_FIRE` 仅保留枚举，CGC 1.20.1 无导弹系统（F09 未实现），无客户端/服务端拦截。
  - F10 `HookData` 的 `run_lock` / `jump_lock` / `reload_lock` / `inspect_lock` / `move_lock` / `inventory_lock` 尚未消费，待 F10/F14 动作锁接入；F12 状态锁与 F14 `DisableItem` 只提供接口与调试指令，未接到技能执行器。
  - 定时锁使用 `CustomGun.getMinecraftServer().getTickCount()` 全局 tick，与服务端暂停/单玩家维度时间差异需确认；状态锁/内部锁不做持久化，玩家重连后仅保留默认/重新初始化行为。
  - CGC 默认 `interruptReload` 为 no-op，`ActionLockManager` 直接重置服务端 `ShooterProperty` 停止进行中的换弹；客户端取消当前换弹通过反射访问 `LocalPlayer.cgc$localReload`，字段名在 CGC 发布 jar 中需实机确认，失败时由 `LocalShooterReloadLockMixin` 拦截后续流程。
  - CGC `InputKeyManager` 不检查 `IInputKeyEvent` 取消，因此 `ActionLockClientEventHandlers` 的取消只是预留/双保险，真实阻断依赖 `LocalShooter*LockMixin` 与 `KeyboardInputMixin` / `MinecraftKeybindMixin` 等；按键映射（`CustomInputKey` 到动作）需实机核对，尤其滚轮倍率与快捷栏切换。
  - `ActionLockInteractionEventHandlers` 在 INVENTORY 锁下额外阻止方块/实体右键交互，在 `DisableItem` 冷却下取消交互事件（较上游仅有丢弃 Mixin 更宽），需审查是否符合预期；`ServerGamePacketListenerImplMixin` 的 INVENTORY 全容器点击阻断与 `sendAllDataToRemote` 重同步、DROP 锁下快捷移动/数字键丢弃拦截也超出上游最小实现，需确认交互兼容性与性能。
  - `LocalShooterShootLockMixin` 在蓄力判断提前返回 false 时未调整蓄力进度；`KeyboardInputMixin` 对 `WALK` 清空移动输入可能影响外部模组注入的移动；`EntityTurnMixin` 仅阻止本地玩家 `Entity#turn`，不阻断服务端传送或外部强制转向。
  - F28 冲刺与 F15 `SPRINT` 锁：仅调用原版 `setSprinting(false)` 并阻止冲刺输入，不主动中断进行中的 `DashManager` 冲刺；F15 与 F10/F16 联动仅提供接口。

## 待测试项与测试状态

> 状态说明：`[ ]` 未测试 / 待测试；`[x]` 已测试通过；`[!]` 测试失败（请在条目下附现象）。
> 以下为分支创建时的原始测试清单备份；通过项请从根目录 `TESTING.md` 移出并归档到本节。

### F11 枪械脚本 API 与 NBT 属性修饰

> 需要枪包内使用 Lua 脚本的枪械，在脚本中调用本次新增的 `GunScriptApi` 方法（并观察服务端/客户端日志）；NBT 修饰键可直接写入枪械物品 NBT 的 `Extras` 复合标签（如 `/give` 带 NBT 的枪械）或由脚本 `setGunExtraFloat` 写入。服务端与客户端使用同一枪包。

- [ ] 脚本调用 `getGunExtrasTag()` / `getGunExtraFloat/Int/String/Boolean(key[, default])`：有键时返回对应值，缺失键返回传入默认值（未传时返回 0/空串/false）；调用 `setGunExtra*` 写入后读回一致，`removeGunExtra` 移除后恢复默认；写入浮点/布尔键后下一条属性缓存读取立即反映新值
- [ ] 玩家扩展数据：服务端脚本 `setPlayerExtraFloat/String/Boolean` 后 `getPlayerExtra*` 读回一致，重新登录后仍保留，且其他客户端/重连客户端能读取到同步值；客户端脚本写入仅更新本地状态，重启/重连后不保留（当前限制）
- [ ] 计分板 getter/setter：服务端脚本对 `Var_<name>` / `VarFloat_<name>` / `VarString_<name>` 调用 `setPlayerScore*` 返回 `true`，随后 `/cgcmoverrider score float|string get ...` 或原版计分板 `tacz_<name>` 可读到相同值；前缀不匹配时返回 `false` 且不写入；`getPlayerScore*` 在服务端读回同一值，客户端可读取已同步整数计分板，浮点/字符串客户端读取按当前限制返回默认值
- [ ] 脚本调用 `dispatchSignal("test_sig", 40)` 后 `/cgcmoverrider dump` 的 `signals:` 出现 `test_sig`；`getWindowWidth/Height/GuiScaledWidth/GuiScaledHeight/GuiScale` 客户端脚本返回与窗口/界面缩放一致的数值，服务端脚本均返回 `0`
- [ ] `getUsingUnderBarrel` / `setUsingUnderBarrel`、`getCurrentExtraAmmoId` / `setCurrentExtraAmmoId`（空字符串清除）、`getUnderBarrelRootTag` / `getOrCreateUnderBarrelRootTag` / `deleteUnderBarrelRootTag` 读写结果与枪械 NBT 一致，删除后重新读取为空标签
- [ ] 枪械 `Extras.RPMModifier: 0.5`（或脚本/玩家同名乘数）：射速明显减半；枪械与玩家扩展数据同名键同时存在时按“枪械值 × 玩家值”叠加；`AimTimeModifier` 缩放完全进入瞄准所需时间；极值（如 `0` 或过大值）不会导致除零/卡死，RPM 处于合理上下限
- [ ] `ReloadTimeModifier` / `BoltSpeedModifier` 缩放默认换弹/拉栓各阶段时长（默认换弹枪械与默认拉栓枪械均生效）；`DrawSpeedModifier` 缩放服务端切枪/收枪延迟；脚本自定义 `TICK_RELOAD` / `TICK_BOLT` 时脚本自行调用 `getReloadTimeModifier()` / `getBoltTimeModifier()` 能取得相同乘数
- [ ] `Stand/Move/Sneak/Lie/Aim` 前缀的 `RecoilModifier` 与 `SpreadModifier`：在各射击状态开火时后坐力与散布按对应键缩放；仅配置 `AllRecoilModifier` / `AllSpreadModifier` 时以上状态均回退生效；趴下状态读取 `Lie` 键；`getRecoilModifier()` / `getSpreadModifier()` 返回当前状态有效值
- [ ] `JumpSpreadModifier`（枪械/玩家 NBT 或脚本）与枪械 `extras.jump_spread_modifier` 叠加影响空中散布：跳跃/空中开火时散布按乘积变化，地面开火不受跳跃倍率影响；两者缺失时保持 CGC 默认
- [ ] 行为开关 `block_aim_while_reloading`：换弹期间按住瞄准键无法进入瞄准（完全进入瞄准被打断/阻止）；枪械未配置时跟随服务端 `defaultBlockAimWhileReloading`，配置 `true`/`false` 可覆盖该全局默认；换弹结束后恢复正常瞄准，服务端与客户端表现一致
- [ ] 行为开关 `only_bolt_on_release: true`：按住开火键不自动拉栓，松开开火键后才开始拉栓；设为 `false` 时保持 CGC 原拉栓时机；`disable_scroll_on_aim: true` 时瞄准期间滚轮不再切换倍镜/快捷栏，取消瞄准后恢复
- [ ] 行为开关 `apply_builtin_attachments_modifiers: false` 时枪械不再应用内置配件属性修饰（对比未配置/`true` 时的 RPM、ADS 等差异）；未配置该键的枪械保持 CGC 默认行为不变
- [ ] `refreshVariable` / `refreshAllVariable` / `parseExpression` / `modify` / `storeLockingTarget` 在 Lua 中调用不报错（当前为预留占位/空实现）；写玩家扩展数据、枪械扩展数据、计分板后不产生并发修改/重入异常，服务端/客户端日志无脚本错误或 Mixin 报错

### F15 动作锁与输入/交互禁用

> 使用权限等级 2 的服务端指令 `/cgcmoverrider actionlock ...` 验证；需要一名在线客户端玩家。动作名见调试指令表，指令执行记录 `[cgcmoverrider-debug] actionlock ...` 日志。

- [ ] `/cgcmoverrider actionlock lock <player> fire 100 testid`：`get <player>` 显示 `FIRE`；锁定期内客户端无法开火，约 100 tick 后自动解锁可恢复开火；日志出现 `op=lock ... ticks=100 id=testid` 与解锁后的同步；`remove <player> fire testid` 可立即解锁；`lock ... 0 testid` 也可移除
- [ ] 分别锁定 `aim` / `shoot_key` / `reload` / `inspect` / `zoom`：客户端与服务端均阻止对应操作；其中 `aim` 锁定时正在瞄准会被立即取消瞄准，`reload` 锁定时无法开始换弹且正在进行的换弹被中断并恢复 `NOT_RELOADING`，`zoom` 锁定无法切换倍率，`shoot_key` 阻止开火；解锁后对应操作恢复正常
- [ ] 分别锁定 `sprint` / `walk` / `jump`：客户端锁定期间无法冲刺、前进/后退/左右移动被阻止（`walk`）、无法跳跃；服务端状态同步一致；解锁后移动与跳跃立即恢复
- [ ] 锁定 `rotate`：锁定期内本地玩家鼠标/视角转动被阻止（外部传送或强制转向不受影响）；解锁后视角恢复正常；`missile_fire` 锁定不报错且当前无实际拦截（保留枚举）
- [ ] 锁定 `drop`：锁定期内按丢弃键（Q/双击 Q/Ctrl+Q）不会掉落物品；在背包界面内用丢弃键、拖出/快捷移动（Shift 点击）与数字键丢弃同样被阻止，背包内容与服务端一致无不同步/回弹异常
- [ ] 锁定 `inventory`：锁定期内无法切换快捷栏数字键、滚轮/副手交换键无效、无法点击/拖拽背包物品、无法使用右键交互与打开容器；服务端 `inventory` 锁定期间玩家掉线与重连后状态一致；解锁后背包操作与交互恢复
- [ ] 状态锁：`statuslock <player> aim <status> sid` 后在未进入状态前 `get` 不生效；`statusenter <player> <status>` 后进入锁定，`get` 显示 `AIM`，`statusleave` 或 `removestatus` 后解除；重复进入/离开不产生重复条目或异常日志
- [ ] 内部锁：`internal <player> sprint iid` 后持续生效（不随 tick 过期），`removeinternal` 后解除；`clear <player>` 清空全部定时/状态/内部锁并同步客户端；对无锁定玩家执行 `clear` 不报错
- [ ] `disableitem <player> 100`：目标玩家主手物品进入约 100 tick 冷却，冷却期间无法使用/右键交互（原版与 CGC 枪械均被拦截）；冷却结束后恢复正常；`ticks` 参数必须 ≥1；日志出现 `op=disableitem ... ticks=100`
- [ ] 网络与状态同步：多次连续锁定/解锁时客户端以 revision 递增应用（旧 revision 消息不会覆盖新状态），`get` 与服务端日志一致；被锁玩家重新登录、死亡重生、切换下界/末地维度后锁状态按服务端重新初始化且不残留客户端拦截；服务端停止/重启后无残留锁与异常
- [ ] 启动日志无 `Mixin apply failed`（尤其 `ServerGamePacketListenerImplMixin`、`LivingShooterZoomLockMixin`、`LivingShooterBoltLockMixin`、`LocalShooter*LockMixin`、`KeyboardInputMixin`、`MinecraftKeybindMixin`、`InventorySwapPaintMixin`、`EntityTurnMixin`），refmap 映射正常应用

## 审查关注点

- F11 属性乘数覆盖范围（RPM/ADS/换弹/拉栓/切枪/散布/后坐力/跳跃散布）与 CGC 现有缓存、脚本自定义阶段、客户端本地动画的差异是否符合预期。
- F11 `apply_builtin_attachments_modifiers` 默认沿用 CGC `true`（上游默认 `false`）的取舍；`disable_scroll_on_aim` 与滚轮倍率切换的交互。
- F11 脚本 API 方法签名与上游 TaCZ Arcana 的差异，以及 `parseExpression` / `modify` / `storeLockingTarget` / `refreshVariable` 预留接口是否满足 F12/F13/F14 需要。
- F15 服务端拦截范围扩大（INVENTORY 锁拦截所有容器点击并重同步、DROP 锁拦截容器内快捷移动/数字键丢弃、右键交互按 INVENTORY/DisableItem 拦截）是否需要收窄或保持。
- F15 定时锁使用全局 tick、客户端反射取消换弹、CGC `InputKeyManager` 取消语义失效时的 Mixin 兜底方案需实机确认。
- F15 `MISSILE_FIRE` 仅保留枚举与 F10 钩爪锁字段待消费是否符合当前阶段要求；F14 `DisableItem` / F12 状态锁接口是否够用。
- 网络消息 ID 分配（1006 S2C `S2CMessageActionLockState`）与 revision 同步格式；两份 mixin JSON 的 Mixin 顺序与客户端/服务端注册是否会在实机产生冲突。
- 启动日志确认所有新增 Mixin（F11 common 7 个 + client 4 个、F15 common 3 个 + client 11 个）应用成功，尤其原版 `ServerGamePacketListenerImpl`、`KeyboardInput`、`Minecraft`、`Entity`、`Inventory` 目标与 CGC 内部类字段。
