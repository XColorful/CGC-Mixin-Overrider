# 分支处理记录：feature/missile-and-sound-hooks

> 本文件保存 `feature/missile-and-sound-hooks` 分支的处理记录、待测试项、测试状态与 PR 进度。
> 后续测试与 PR 进展请直接更新本文件，不要只留在对话记录中。
> 游戏内测试主清单见根目录 [TESTING.md](../../../TESTING.md)（可直接勾选）；本文件的测试项为分支备份记录。
> Wiki 位于 `docs/wiki/` 并已同步到本地 `../CGC-Mixin-Overrider.wiki/`（CC-BY-SA-4.0）。

## 基本信息

- 分支：`feature/missile-and-sound-hooks`
- 基线：`8578c12 Merge pull request #11 from XColorful/feature/custom-display-and-hud-overlays`（已包含 F01–F08、F10–F11、F15–F18、F24、F28–F30、F34 等既有实现）
- 范围：`TODO.md` 中 F09 导弹制导与锁定对抗、F25 动态音效与动画/声音钩子
- 提交：
  - `f213c87` feat: implement F09 missile guidance, locking and TV camera
  - `099b1ed` feat: implement F25 dynamic sound and animation hooks
  - 本次文档提交：TODO / TESTING / docs/todo / 分支记录 / docs/wiki 同步
  - 本地 wiki 提交：`9892b49` wiki: document F09 missile and F25 sound/animation hooks（`D:\Github\CGC-Mixin-Overrider.wiki`，仅本地提交未推送）
- 编译验证：执行 `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`
  - F09 实现后：首次编译因 `MissileCameraController` 访问 `Entity` 坐标字段方式与 `GunProjectile#getRandom` 调用错误失败；修改为坐标 getter/旧坐标字段复制与 `level().getRandom()` 后通过，`BUILD SUCCESSFUL in 50s`
  - F25 实现后：首次编译因在构造器上使用仅支持 TYPE/METHOD 的 AI 注解、`SoundReplacementHooks` 对 `Entity` 直接调用 `getMainHandItem()`、`DefaultStateMachineReplacement` 使用已弃用 `new ResourceLocation(...)` 失败；分别移除构造器注解、收窄为 `LivingEntity`、改用 `CustomGun.getMcRegistry().createResourceLocation(...)` 后通过，`BUILD SUCCESSFUL in 21s`；随后将 `GunItemRendererMixin` 的 `@Unique ThreadLocal` 字段去掉 `final` 并重新构建，`BUILD SUCCESSFUL in 18s`（`reobfJar` 通过）
  - 编译警告：既有 `AttachmentCategoryMixin` 的 `@Shadow` 字段告警；`FMLJavaModLoadingContext.get()` 弃用；`CustomDisplayEntityRenderer` 与 `FrostbiteOverlay` 使用 1.20.1 `new ResourceLocation(...)` 的弃用移除告警（均为分支既有警告，无 F09/F25 新警告）
  - `reobfJar` 产出的 `forge-compat/build/libs/cgcmoverrider-0.0.0-forge-1.20.1.jar` 已包含 F09/F25 新增类、更新后的 `cgcmoverrider.mixins.json`（新增 `ProjectileMissileMixin`）与 `cgcmoverriderclient.mixins.json`（新增 F25 六个客户端 Mixin）
- 运行时验证：未执行（未启动服务端/客户端，未做游戏内验证；下列行为均为静态实现与编译验证，需实机确认）
- 新增 AI 标记：`@PureAiGenerated` 265 处、`@NeedHumanReview` 265 处（F09 153 + F25 112；普通构造器/record 紧凑构造器受注解 Target 限制未标注，修改已有代码新增的局部行按既有模式未额外标注）
- 修改已有代码：
  - F09：`GunKeys`/`GunExtrasNbt`（新增 `EnforcingSimpleLockMode`、`MissileFlightProfileType` 键与读写方法）、`ServerConfig`（新增 `jammingCheckDelay`/`jammingEntities`/`radarCheckDelay` 读取）、`ActionLockEventHandlers`（`MISSILE_FIRE` 纳入开火拦截）、`CameraViewStateManager`（`UNBIND_CAMERA` 通知导弹解绑）、`CameraClientEventHandlers`（客户端 tick 与相机角度事件接入 `MissileCameraController`）、`OverriderCommands`（挂载 `missile` 子指令）、`ForgeNetworkRegistry`（注册 1023/1024）、`ForgeOverriderEvents`（登出/停服清理导弹状态与干扰规则缓存）、`ForgeOverriderSetup`（注册 `MissileEventHandlers`）、`ForgeClientOverriderEvents`（断开世界重置 `MissileCameraController`）、`EntityTurnMixin`（导弹相机激活时转发鼠标转向）、`cgcmoverrider.mixins.json`、中英文语言文件
  - F25：`ClientConfig`（新增 `getEnableRenderFunc()` / `getEnableModsCompatibilityCheck()` 安全读取）、`PreLoadConfig`（注释指向消费类 `DefaultStateMachineReplacement`）、`ClientOverriderEventHandlers`（`CLIENT_TICK_EVENT` 增加动态音效 tick）、`OverriderCommands`（挂载 `sound` 子指令）、`ForgeNetworkRegistry`（注册 1025）、`ForgeClientOverriderSetup`（注册 `ClientResourceReloadHooks` 重载监听）、`ForgeClientOverriderEvents`（断开世界清理动态音效与贴图覆盖缓存；新增登录提示）、`cgcmoverriderclient.mixins.json`、中英文语言文件
- 依赖与资产：无新增编译期/运行时依赖；未新增美术/音频二进制资产；未新增配置项（复用 F30 既有 `enableRenderFunc` / `enableModsCompatibilityCheck` / `enableDefaultStateMachineReplacement` 与 F09 新增服务端导弹配置）；未内置替代默认状态机的 Lua 文本（不复制上游受限 Lua 资产）
- 网络消息 ID：F09 新增 `1023` S2C `S2CMessageMissileSync`、`1024` C2S `C2SMessageMissileControl`；F25 新增 `1025` S2C `S2CMessageDynamicSound`（既有 1000–1022 不变，统一登记于 `ForgeNetworkRegistry`）
- 待审查平台 API 使用：
  - `core` 未引入 `net.minecraftforge.*` / `net.neoforged.*` / Bukkit import；新代码直接使用的原版/客户端 API 与 CGC API：
    - F09：`FriendlyByteBuf`、`ResourceLocation.tryParse`、`ServerPlayer`/`LocalPlayer`/`Entity`/`LivingEntity`/`EnderDragonPart`/`Projectile`/`HitResult`/`Vec3`/`Mth`/`Heightmap`/`TagKey`/`Registries`/`EntityType`、`Minecraft` 客户端相机实体；CGC：`IProjectileProcessRuntime.TickContext`、`IGunProjectile`、`IGunGetter`、`ILivingShooterGetter`/`ShooterProperty`、`GunData`/`GunIndexInstance`/`ResourceApi`、`GunFireEvent`、`INetworkAdapter`/`IMessage`/`SendUtils`、`IComputeCameraAnglesEvent`、`GunDisplayInstance`/`GunSoundType`、`GunUnderBarrelResolver`、`_TempExplode`、F17 `CameraViewStateManager`/`RemoteCameraSession`、F24 `HudManager`
    - F25：`AbstractTickableSoundInstance`/`SoundSource`/`ResourceSound`/`ResourceSoundInstance`、`SimplePreparableReloadListener`、`Minecraft.gameDirectory`/`getResourceManager`、`ResourceLocation.tryParse`、`FriendlyByteBuf`、`Player`/`ServerPlayer`/`Entity`/`LocalPlayer`、`Component.translatable`；CGC：`ModSounds.GUN`、`SoundPlayManager`、`ObjectAnimationRunner`/`AnimController`/`AnimStateContext`/`GunAnimStateContext`、`GunDisplay`/`GunDisplayInstance`/`GunItemRenderer`、`ClientResourceApi`/`AssetsScript`、`GunSoundType`、`GunUnderBarrelResolver`、`GunExtrasNbt`、`GunScriptApiCommon`
  - `forge-compat` 平台/注册/Mixin：
    - F09：`ProjectileMissileMixin`（`@Mixin(value = ProjectilePhysicsManager.class, remap = false)`，`@Inject` `physicTick` HEAD 可取消）、`EntityTurnMixin`（继承既有客户端 Mixin 增加导弹相机分支）
    - F25：`ObjectAnimationRunnerMixin`（`@Mixin(value = ObjectAnimationRunner.class, remap = false)`，`@ModifyVariable update` 的 `alphaProgress` STORE、`@ModifyArg updateSoundOnly`、`@Redirect` `ObjectAnimationSoundChannel.playSound`）、`AnimationStateContextMixin`（`AnimStateContext`，`@Redirect` `AnimController.runAnimation` + `@Inject TAIL`）、`GunAnimationStateContextMixin`（`GunAnimStateContext`，`@Unique` 三个 score getter）、`SoundPlayManagerMixin`（`playClientSound` HEAD `@ModifyVariable` argsOnly + `stopMainTrackSound` `@Redirect` `GunDisplayInstance#getGunSound`）、`GunDisplayInstanceMixin`（`resetCache` `@Redirect` `ClientResourceApi.getAssetsScript`）、`GunItemRendererMixin`（`getTextureLocation` `@Inject RETURN` + `renderFirstPerson`/`renderByItem` HEAD/RETURN 与 `GunDisplay#getTextureLocation` `@Redirect`）
    - F25 平台 API：`net.minecraftforge.client.event.RegisterClientReloadListenersEvent`、`net.minecraftforge.fml.ModList`、`ClientPlayerNetworkEvent.LoggingIn`、`LocalPlayer.sendSystemMessage`、`Component.translatable`；`PoseStack` 与 `ItemDisplayContext` 用于渲染 Mixin 参数
  - 上述新增平台 API 是否需要兼容封装请审查确认
- 推送状态：已推送 `feature/missile-and-sound-hooks` 与本地 wiki
- PR：https://github.com/XColorful/CGC-Mixin-Overrider/pull/12（待审查）

## 提交记录

| 顺序 | commit | 编号 | 功能 | 主要新增/修改 |
| --- | --- | --- | --- | --- |
| 1 | `f213c87` | F09 | 导弹制导与锁定对抗 | `core/missile/`：`MissileMath`、`MissileJammingRules`、`MissileRuntimeState`、`MissileManager`、`LockingTargetResolver`、`MissileCustomEventHandler`、`MissileTickHandler`、`MissileEventHandlers`；`core/network/message/`：`S2CMessageMissileSync`、`C2SMessageMissileControl`；`client/camera/MissileCameraController`、`client/network/message/_S2CMessageMissileSync`；`core/command/sub/MissileCommand`；`forge/mixin/ProjectileMissileMixin`；`GunKeys`、`GunExtrasNbt`、`ServerConfig`、`ActionLockEventHandlers`、`CameraViewStateManager`、`CameraClientEventHandlers`、`EntityTurnMixin`、`ForgeNetworkRegistry`、`ForgeOverriderEvents`、`ForgeOverriderSetup`、`ForgeClientOverriderEvents`、`OverriderCommands`、`cgcmoverrider.mixins.json`、中英文语言文件 |
| 2 | `099b1ed` | F25 | 动态音效与动画/声音钩子 | `client/sound/`：`DynamicSoundInstance`、`DynamicSoundManager`、`SoundReplacementHooks`；`client/texture/TextureOverrideResolver`；`client/animation/`：`AnimationHooks`、`AnimationSpeedAccess`、`statemachine/AnimationStateContextAccess`、`statemachine/DefaultStateMachineReplacement`；`client/event/ClientResourceReloadHooks`；`core/sound/DynamicSoundService`；`core/network/message/S2CMessageDynamicSound`、`client/network/message/_S2CMessageDynamicSound`；`core/command/sub/DynamicSoundCommand`；`forgeclient/mixin/`：`ObjectAnimationRunnerMixin`、`AnimationStateContextMixin`、`GunAnimationStateContextMixin`、`SoundPlayManagerMixin`、`GunDisplayInstanceMixin`、`GunItemRendererMixin`；`ClientConfig`、`PreLoadConfig`、`ClientOverriderEventHandlers`、`OverriderCommands`、`ForgeNetworkRegistry`、`ForgeClientOverriderSetup`、`ForgeClientOverriderEvents`、`cgcmoverriderclient.mixins.json`、中英文语言文件 |
| 3 | 本次提交 | 文档 | F09/F25 状态、测试项与 Wiki | 更新 `TODO.md`、`docs/todo/F09-missile-guidance-and-locking.md`、`docs/todo/F25-dynamic-sound-and-animation-hooks.md`、`TESTING.md`，新增本分支记录，更新 `docs/wiki/command/Debug command.md`、`docs/wiki/config/Configuration.md`、`docs/wiki/gunpack/Extras data.md`、`docs/wiki/gunpack/Gun script API.md`、`docs/wiki/Home.md` 并同步本地 wiki |

## 实现摘要

### F09 导弹制导与锁定对抗

- 数据与 NBT：复用 F01/F08 的 `MissileData`/`GuidanceType`/`FlightProfileType`/`BulletExtraHolder`；`GunKeys`/`GunExtrasNbt` 新增 `Extras.EnforcingSimpleLockMode`（布尔）与 `Extras.MissileFlightProfileType`（整数，`-1` 清除）；`ServerConfig` 新增 `jammingCheckDelay`、`jammingEntities`、`radarCheckDelay` 读取并在配置缺失时安全回退默认值。
- 服务端管理：`MissileManager` 维护按导弹实体索引的 `MissileRuntimeState`、按玩家 UUID 的 `PlayerState` 与 `CameraData`；`MissileTickHandler` 订阅 `SERVER_PLAYER_TICK_EVENT` 更新锁定累计/保留计时、`PLAYER_RESPAWN_EVENT` 与 `ENTITY_TRAVEL_DIMENSION_EVENT` 清理玩家状态；`MissileEventHandlers` 注册 `GUN_FIRE_EVENT`（HIGHEST）、玩家 tick/重生/切维度与 `BulletEvent` `ON_BULLET_DISCARD`。`MissileCustomEventHandler` 在服务端 `GUN_FIRE_EVENT` 上调用 `onGunFire`。
- 制导与物理：`ProjectileMissileMixin` 在 CGC `ProjectilePhysicsManager#physicTick` HEAD 调用 `MissileManager.onMissilePhysicTickHead`，必要时取消本次物理射线（近炸起爆）；`MissileMath` 提供角度/向量/线性插值等数学工具；`applyPositionGuidance` 实现 `guidance_delay`、`fuel`、`max_speed`、`thrust`、`acceleration_limit` 限制下的速度转向，支持 `pure_pursuit`、`height_offset_pure_pursuit`、`proportional_navigation`、`top_attack`（`climb_distance`/`ascent_angle`/`strike_angle`）四种剖面与 `max_off_axis_angle_on_guidance`。
- 制导方式：`none` 维持当前方向；`semi_active_laser` 使用玩家锁定目标或瞄准射线命中点；`semi_active_laser_2` 在未命中时沿视线取 `max_locking_distance` 处点；`active_radar` 按 `radarCheckDelay` 在 `max_locking_distance`/`max_off_axis_angle_on_locking` 锥内选取最近 `targetable_entity_types` 目标；`tv`/`drone` 通过导弹远程相机引导（TV 使用相机 yaw/pitch 作为方向，无人机按 `min_input` 与键盘输入生成目标方向并减速接近）。
- 锁定：`LockingTargetResolver` 支持 `RAW`/`SIMPLE`/`EFFECTIVE`/`SKILL`；`onPlayerTick` 在瞄准时从视线内选取 `max_locking_distance` 内符合 `targetable_entity_types`（实体 ID、`#` 标签、`any`/`otherteamplayers`/`offtheground`/`riding`/`isnotdragonparts`）的目标并累计 `lockingTime`，失去瞄准后保留 `locking_remaining_time`；`is_simple_locking` 或 `EnforcingSimpleLockMode` 走简单锁定，否则走技能目标（F12 预留）；`must_locking` 未满足时通过 `ActionLockManager` 添加/移除内部 `MISSILE_FIRE` 锁并取消 `GUN_FIRE_EVENT`；TV/无人机引导期间锁 `MISSILE_FIRE` 并取消重复开火。
- 干扰：`MissileJammingRules` 解析全局 `jammingEntities` 与枪械 `extras.jamming_entities`（`实体类型或#标签,efficiency,radius`），`LinkedHashMap` 去重、非法行忽略，全局规则优先且局部规则不与全局重复匹配；`finishLockingTick` 按 `jammingCheckDelay` 在 `jammable_angle`/`max_jammable_distance` 内搜索符合规则实体，结合遮挡、距离衰减、`guidance_stability` 与随机概率决定干扰，干扰成功后转向该实体并在超出 `max_off_axis_angle_on_guidance` 后解除。
- 近炸/爆炸：`MissileData.proximity_fuze_*` 解锁后当导弹与目标距离小于 `proximity_fuze_range` 时调用 CGC `_TempExplode.explode`（沿用子弹爆炸数据与 F08 `ON_BULLET_EXPLOSION_HURT/KILL` 事件），随后取消物理 tick 并清理；导弹丢弃/命中时 `onMissileDiscarded` 清理状态并解绑对应 TV/无人机相机。
- TV/无人机相机与同步：`CameraViewStateManager.startRemoteCamera` 以导弹实体建立 F17 远程相机（禁止移动/转向输入）；`S2CMessageMissileSync`（1023）每秒同步导弹位置/速度/朝向与旋转限制参数；客户端 `MissileCameraController` 接收同步、记录/限制 yaw/pitch、处理 `EntityTurnMixin` 转发的鼠标转向与 WASD 输入，在 `CameraClientEventHandlers` 的相机角度事件中覆盖视角；`C2SMessageMissileControl`（1024）上报 `UPDATE`/`UNBIND`。`HudManager.sendTvOverlay` 复用 F24 `TVOverlay`，显示速度/高度/罗盘/背景贴图，解绑时关闭。
- 调试指令：`/cgcmoverrider missile info|lock|clear|camera|unbind|enforcing|profile|skilltarget|skillpos`，日志 `[cgcmoverrider-debug] missile ...`；`MissileCommand` 使用 `MissileManager`/`LockingTargetResolver` 与 `GunExtrasNbt` 读写 NBT。

### F25 动态音效与动画/声音钩子

- 动态音效：`DynamicSoundInstance` 扩展 CGC `ModSounds.GUN` 的 `AbstractTickableSoundInstance`，用 `ResourceSoundInstance.getPathLocation` 在 `cgc_sounds` + `tacz_sounds` 定位资源并重定向 `ResourceSound`；`DynamicSoundManager` 以 `group` 维护 `ArrayDeque`，每组最多 8 个实例，清理不活跃实例、每 5 tick `onClientTick` 清理/离线停播，`stop`/`stopAll`/`reset`/`clearSoundResourceCache`，资源存在性缓存并对缺失资源警告一次；音量按距离衰减 `(volume * (1 - min(1, distance/maxDistance)))^2`。
- 动态音效网络：`S2CMessageDynamicSound`（1025）携带 `PLAY`/`STOP`、分组、资源位置、音源类型、距离、音量、音高、mono、源坐标/实体 ID；`DynamicSoundService` 提供服务端 `play`/`playAttached`/`stop`（组名归一化、参数清洗）；`_S2CMessageDynamicSound` 客户端解码并创建/停止实例；`DynamicSoundCommand` 提供 `/cgcmoverrider sound play|stop`。
- 声音替换：`SoundReplacementHooks` 提供 `SoundReplacement` 接口与 `registerReplacement`/`unregisterReplacement`/`clear`/`resolveSoundLocation`，并内置下挂主枪声音回退（主手有有效下挂且未启用下挂时，当前显示与原始显示不同则按 `GunSoundType` 取原始显示同类声音）；`SoundPlayManagerMixin` 在 `playClientSound` 统一入口替换声音位置并对 `stopMainTrackSound` 的 `getGunSound` 重定向以保持一致。
- 动画钩子：`ObjectAnimationRunnerMixin` 实现 `AnimationSpeedAccess`，`@ModifyVariable update` 缩放 `alphaProgress`、`@ModifyArg updateSoundOnly` 与两处 `ObjectAnimationSoundChannel.playSound` pitch 乘速度；`AnimationStateContextMixin` 实现 `AnimationStateContextAccess` 额外轨道列表，`@Redirect AnimController.runAnimation` 解析 `GunContextManager.getRedirect`、下挂旁路表与 `sub_` 前缀，`@Inject TAIL` 对 `reload`/`aim`/`ads`/`bolt`/`draw` 动画按 `1 / modifier` 同时设置运行器与 `transitionTo` 速度；`GunAnimationStateContextMixin` 向 `GunAnimStateContext` 增加 `getPlayerScoreInt/Float/String`（委托 `GunScriptApiCommon`，无玩家返回 `0`/`0.0`/空串）。
- 默认状态机替换：`DefaultStateMachineReplacement` 在 `GunDisplayInstanceMixin` 的 `resetCache` 重定向 `ClientResourceApi.getAssetsScript`；仅当使用 `GunDisplay.DEFAULT_SCRIPT_LOCATION` 且 `PreLoadConfig.isDefaultStateMachineReplacementEnabled()` 为真时，按 `setReplacementScriptLocation` 显式注册 → `config/cgcmoverrider/default_state_machine.lua`（按 mtime/size 缓存）→ 资源包 `cgcmoverrider:default_state_machine` 解析替代脚本；无有效替代时警告一次并回退原脚本，无效配置脚本记录 error。
- 静态贴图覆盖：`TextureOverrideResolver` 读取 `Extras.OverrideTexture`，用 `ResourceLocation.tryParse` 校验并检查资源存在后缓存；`GunItemRendererMixin` 在 `getTextureLocation` 返回时覆盖，在 `renderFirstPerson`/`renderByItem` HEAD/RETURN 维护 `ThreadLocal<ItemStack>` 并对 `GunDisplay#getTextureLocation` 重定向应用覆盖（仅基模型显示）。
- 兼容性/登录提示与生命周期：`ClientConfig` 新增安全读取方法；`ForgeClientOverriderEvents` 在 `ClientPlayerNetworkEvent.LoggingIn` 中按 `enableRenderFunc: false` 发送 `message.cgcmoverrider.advanced_rendering_notify`、按 `enableModsCompatibilityCheck: true` 且 `tacztweaks` 主版本 ≥3 发送 `message.cgcmoverrider.incompatible.downgrade`；登出清理动态音效与贴图缓存（保留自定义 `SoundReplacement` 注册）；`ClientResourceReloadHooks` 在资源重载时清理音效资源缓存与贴图覆盖缓存，并在 `ForgeClientOverriderSetup` 注册。

## 暂缓与限制

- 运行时行为全部未验证（未启动客户端/服务端，未实机测试 Mixin 应用、导弹制导/相机、动态音效播放、声音替换、状态机替换、贴图覆盖、配置读取或网络交换）。
- F09：
  - 客户端锁定目标与锁定进度 HUD 同步未实现：服务端 `PlayerState` 保留 `currentClientBindingTarget`/`currentClientBindingLockingTime` 字段，`LockingTargetResolver` 提供 `RAW`/`SIMPLE`/`EFFECTIVE`/`SKILL` 解析 API，等待 F12/F24 接入显示。
  - 远程相机清理依赖 `BulletEvent ON_BULLET_DISCARD` 与 `STALE_CAMERA_DATA_TICKS = 10` 的过期清理，替代上游 `onBulletDiscard`/`StopTracking`；特殊情况下导弹实体被非 CGC 方式移除后，相机可能延迟至客户端 tick/过期清理才解绑。
  - `ACTIVE_RADAR` 搜索对锥内最近匹配目标取第一个后即 `break`（有意修正上游行为，避免遍历全部候选）；未实现上游 `isValidCameraRotation` 的更多细节校验。
  - 未新增客户端导弹粒子/飞行视觉特效或尾迹；导弹飞行中的第一人称枪械渲染仍由 CGC 原流程负责。
  - `TVOverlay` 数据由 F09 在主线程同步时下发；`tv_overlay_texture` 缺失/无效时的客户端降级表现需实机确认。
  - `targetable_entity_types` 的 `offtheground` 按实体下方 1–10 格全为空气判断；自定义字符串与上游数据格式如有差异需结合枪包验证。
  - `BulletEvent` `ON_BULLET_DISCARD` 的触发依赖 F08 既有发射器；若导弹在 CGC 物理流程中直接被 `discard()` 且未经过该事件，状态可能保留至玩家登出/停服清理。
- F25：
  - 默认状态机替换**不内置任何替代 Lua 文本**：不新增/不复制上游受限 Lua 资产，开启 `enableDefaultStateMachineReplacement` 后需由调用方/资源包/配置文件提供替代脚本；来源优先级为显式 API → `config/cgcmoverrider/default_state_machine.lua` → 资源包 `cgcmoverrider:default_state_machine`；均无效时仅警告一次并回退原脚本。
  - 配置目录的默认状态机脚本通过 `AssetsScript.fromStream` 解析但不注册 `package.preload` 模块；若替代脚本 `require` 外部 Lua 模块，需使用资源包脚本路径或由调用方预先注册。
  - 默认状态机替换仅精确匹配 `GunDisplay.DEFAULT_SCRIPT_LOCATION`，枪包自定义状态机脚本不会被替换；配置目录文件缓存依赖 `resetCache` 再次调用，资源重载后是否刷新到已在显示的枪械需实机确认。
  - 声音替换内置下挂规则在 CGC 中因 F04 显示路由已按 `UsingUnderBarrel` 切换，多数情况下当前显示与原始显示一致而成为 no-op；自定义声音替换目前仅提供 `SoundReplacementHooks.registerReplacement` Java API，未新增配置项/调试指令入口。
  - 未重写 CGC `SoundPlayManager` 的主轨/并发限制逻辑，仅在 `playClientSound` 统一入口替换声音位置并对 `stopMainTrackSound` 的 `getGunSound` 做一致重定向；`stopMainTrackSound()` 无参版本/主轨记录的原声与替换后声音的一致性需实机确认。
  - `ObjectAnimationRunnerMixin` 的 `alphaProgress` 依赖 CGC 编译保留局部变量名（Gradle 默认含调试信息）；CGC 若关闭 LVT 会导致 Mixin 注入失败，需实机确认。速度修饰作用于 `AnimStateContext.runAnimation` 路径，`AnimController.queueAnimation` 内部直接调用路径不经过该钩子（与上游一致）。
  - `GunAnimationStateContextMixin` 新增 score getter 通过 `GunScriptApiCommon` 客户端代理读取，依赖 F11/F13 客户端变量缓存；LuaJ 反射能否访问 Mixin 新增的 `@Unique public` 方法需实机确认；仅覆盖 `GunAnimStateContext`，未扩展其他脚本上下文的计分板/窗口方法。
  - `enableModsCompatibilityCheck` 仅按 Forge `ModList` 的 `tacztweaks` 版本字符串首个数字主版本 ≥3 判定，不等价于上游 `CompatHelper.hasTACZTweaksV3` 类检测；`enableRenderFunc` 登录提示沿用上游文案，但当前不直接关闭 CGC 渲染。
  - `TextureOverrideResolver` 仅实现静态 `Extras.OverrideTexture` 解析与缓存、`GunItemRenderer` 的基模型/物品栏/第一人称覆盖；LOD 独立贴图、涂装系统、附件/部件级覆盖留待 F23/F26；`GunItemRendererMixin` 使用 `ThreadLocal<ItemStack>` 在 `renderFirstPerson`/`renderByItem` 维护当前物品，嵌套或异常退出时需确认会正确清理；仅重定向 `GunDisplay#getTextureLocation`，`_LodDisplay.getTextureLocation()` 不覆盖。
  - `DynamicSoundManager` 声音存在性检查复用 `ResourceSoundInstance.getPathLocation`（`cgc_sounds` + `tacz_sounds`），不做服务端资源包校验；客户端缺失资源跳过并仅警告一次；`DynamicSoundInstance.resolve` 构造 `ResourceSound(path, path, template)` 的实际播放效果需实机确认。
  - 动态音效仅提供 `DynamicSoundService` API、1025 消息与调试指令，尚未接入 F12/F13 技能动作；`TextureOverrideResolver` 缓存与 `DefaultStateMachineReplacement` 文件缓存不持久化，资源重载/断开连接清理。
- 通用：
  - `cgcmoverrider.mixins.json` 新增 `ProjectileMissileMixin`，`cgcmoverriderclient.mixins.json` 新增六个 F25 客户端 Mixin；全部 `remap=false` 的 CGC 类 Mixin 未出现在 refmap，需确认 Forge 1.20.1 下无 `Mixin apply failed`、目标方法签名与 LVT 名称符合预期。
  - 网络消息 1023–1025 需确认客户端/服务端注册方向一致；`S2CMessageDynamicSound`/`S2CMessageMissileSync` 字段长度与编解码需实机验证。

## 待测试项与测试状态

> 状态说明：`[ ]` 未测试 / 待测试；`[x]` 已测试通过；`[!]` 测试失败（请在条目下附现象）。
> 以下为分支测试清单备份；完整条目与前置条件见根目录 [TESTING.md](../../../TESTING.md) 的“当前测试”一节。

### F09 导弹制导与锁定对抗

- [ ] `missile info` 输出主手导弹配置与 NBT 覆盖；非导弹枪输出 `mainHandMissile=false`，日志 `[cgcmoverrider-debug] missile info ...`
- [ ] `missile lock` 输出 `raw/simple/effective/skill` 与 `lockingTime`，锁定累计/失去瞄准保留与 `clear` 行为正确
- [ ] `missile enforcing true|false`、`profile -1..3` 写入/清除 `Extras.EnforcingSimpleLockMode`、`Extras.MissileFlightProfileType` 并在后续 `info`/发射中生效
- [ ] `missile skilltarget`/`skillpos` 设置与 `clear` 生效，参数非法/无权限不崩溃
- [ ] 简单锁定、`must_locking`、`is_simple_locking`、`MISSILE_FIRE` 动作锁与 TV/无人机引导期间重复开火拦截正确
- [ ] `semi_active_laser` / `semi_active_laser_2` 目标及准星落点引导正确，`targetable_entity_types` 实体/标签/内置条件过滤生效
- [ ] `active_radar` 按 `radarCheckDelay` 选择最近目标，超 `max_off_axis_angle_on_guidance` 解除跟踪且无目标直飞
- [ ] TV/无人机进入远程相机、鼠标/WASD 引导、`tv_rotation_lock`/`tv_rotation_clamp` 生效；命中/丢弃/燃料耗尽/`unbind` 后退出并恢复视角；`TVOverlay` 显示与关闭正常，1023/1024 无解码错误
- [ ] 四种飞行剖面、`guidance_delay`/`fuel`/`max_speed`/`thrust`/`acceleration_limit` 行为与配置一致
- [ ] 干扰规则（全局 `jammingEntities` 与枪械 `jamming_entities`、遮挡、`guidance_stability`、非法行忽略、全局优先）生效并转向干扰实体
- [ ] 近炸引信解锁/起爆条件与爆炸伤害、`ON_BULLET_EXPLOSION_HURT/KILL` 事件正确
- [ ] 登出/切维度/重生/停服清理状态与相机，重进无残留；启动无 `Mixin apply failed`（`ProjectileMissileMixin`/`EntityTurnMixin`）

### F25 动态音效与动画/声音钩子

- [ ] `/cgcmoverrider sound play`/`stop` 播放/停止 CGC 音效，日志 `[cgcmoverrider-debug] sound ...`；非法资源位置被拒绝；缺失资源客户端跳过且仅警告一次
- [ ] 动态音效 `distance`/`volume`/`pitch`/`mono` 生效，每组最多 8 实例、旧实例被停止、不同组独立；退出世界/断开连接后全部停止并清缓存；1025 无编解码异常
- [ ] `SoundReplacementHooks` 注册替换器后 `playClientSound`/`stopMainTrackSound` 使用替换声音，注销/清空后恢复；下挂主枪声音规则不报错（多数情况预期原声）；资源重载刷新缓存
- [ ] `ReloadTimeModifier`/`AimTimeModifier`/`BoltSpeedModifier`/`DrawSpeedModifier` 按 `1 / modifier` 缩放对应状态机动画与对象动画运行器速度，`transitionTo` 同步，非法值回退 1
- [ ] 下挂非旁路动画加 `sub_` 前缀、旁路动画不追加、已含前缀不重复；F24 动画重定向优先生效
- [ ] 动画 Lua 通过 `GunAnimStateContext#getPlayerScoreInt/Float/String` 读取计分板/变量正确，无玩家返回 `0`/`0.0`/空串，无反射异常
- [ ] `enableDefaultStateMachineReplacement: false` 时不替换；开启且无替代时仅一次警告并回退原状态机；显式 API、配置文件、资源包三种来源优先级正确，配置脚本修改后重载刷新，无效 Lua 记 error 并回退，自定义枪械脚本不受影响
- [ ] `enableRenderFunc: false` 登录提示、`enableModsCompatibilityCheck` 检测 `tacztweaks` 主版本 ≥3 登录提示及开关关闭时不提示
- [ ] `Extras.OverrideTexture` 有效资源覆盖物品栏/第一人称/基模型贴图，无效资源回退原贴图；资源重载/断开清理缓存；LOD/涂装/附件贴图不受影响
- [ ] 启动无 `Mixin apply failed`（六个 F25 客户端 Mixin），`ClientResourceReloadHooks` 注册并在重载时清理缓存；退出重载/断开世界无残留音效或覆盖缓存

## 审查重点

1. `core` 新增代码未引入平台包；直接使用的原版 Minecraft/CGC API 见“待审查平台 API 使用”，请确认哪些需要走项目兼容封装。
2. F09 的 `ProjectileMissileMixin` 在 CGC `ProjectilePhysicsManager#physicTick` HEAD 注入并取消物理射线以处理近炸起爆，以及 `EntityTurnMixin` 的导弹相机转向分支，请确认与 CGC 物理/输入流程及现有 Mixin 优先级兼容。
3. F09 的锁定时间累计、`MUST_LOCKING` 内部 `MISSILE_FIRE` 动作锁、TV/无人机引导期间重复开火拦截，以及 `ACTIVE_RADAR` 选择最近目标后停止遍历，是否符合上游意图。
4. F09 的远程相机清理时机（`ON_BULLET_DISCARD` + 10 tick stale + 客户端 tick）与 F17 远程相机/`UNBIND_CAMERA`、F24 `TVOverlay` 生命周期的联动是否可靠。
5. F25 的 `SoundPlayManagerMixin` 对 `playClientSound` 的统一声音替换与 `stopMainTrackSound` 重定向、`SoundReplacementHooks` 下挂规则在 CGC F04 显示路由下的语义差异。
6. F25 的 `ObjectAnimationRunnerMixin` 对 `alphaProgress` 局部变量名、`updateSoundOnly` 时间进度与 `ObjectAnimationSoundChannel.playSound` pitch 的注入，以及 `AnimationStateContextMixin` 的动画重定向/`sub_` 前缀/时间乘数顺序。
7. F25 的 `DefaultStateMachineReplacement` 不内置 Lua 的来源优先级、配置文件缓存与回退警告行为是否符合预期；`enableModsCompatibilityCheck` 使用 Forge `ModList` 版本字符串解析是否可接受。
8. F25 的 `GunItemRendererMixin` 贴图覆盖范围（仅基模型/物品渲染）、`ThreadLocal<ItemStack>` 生命周期清理与 `GunDisplayInstanceMixin` 重定向调用点是否正确。
9. 文档已同步到 `docs/wiki/` 与本地 `.wiki`（仅本地提交），未推送远端；加入 `TESTING.md` 的“当前测试”为新追加段落，原有测试项未改动。
