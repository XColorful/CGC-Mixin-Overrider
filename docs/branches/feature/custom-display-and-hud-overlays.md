# 分支处理记录：feature/custom-display-and-hud-overlays

> 本文件保存 `feature/custom-display-and-hud-overlays` 分支的处理记录、待测试项、测试状态与 PR 进度。
> 后续测试与 PR 进展请直接更新本文件，不要只留在对话记录中。
> 游戏内测试主清单见根目录 [TESTING.md](../../../TESTING.md)（可直接勾选）；本文件的测试项为分支备份记录。
> Wiki 位于 `docs/wiki/` 并已同步到本地 `../CGC-Mixin-Overrider.wiki/`（CC-BY-SA-4.0）。

## 基本信息

- 分支：`feature/custom-display-and-hud-overlays`
- 基线：`1d8fd03 Merge pull request #10 from XColorful/feature/rotation-and-camera`（已包含 F01–F08、F10–F11、F15–F17、F28–F30、F34 等既有实现）
- 范围：`TODO.md` 中 F18 自定义展示实体、F24 附加 HUD 与状态覆盖层
- 提交：
  - `9293119` feat: implement F18 custom display entity
  - `9a86d29` feat: implement F24 custom HUD and status overlays
  - 本次文档提交：TODO / TESTING / docs/todo / 分支记录 / docs/wiki 同步
  - 本地 wiki 提交：`c6f07b8` wiki: document F18 custom display and F24 HUD debug commands（`D:\Github\CGC-Mixin-Overrider.wiki`，仅本地提交未推送）
- 编译验证：执行 `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`
  - F18 实现后：`BUILD SUCCESSFUL in 38s`（首次因 `CustomDisplayCommand` 指令链括号错误失败；修复后又因 record 紧凑构造器上的 AI 注解 Target 不适用、`readAdditionalSaveData`/`addAdditionalSaveData` 需 public 失败，修正后通过）
  - F24 实现后：`BUILD SUCCESSFUL in 37s`（首次因 `VariableService` 的 `List` 类型缺少 `addIfAbsent` 失败，改用 `CopyOnWriteArrayList` 后通过）
  - 编译警告：既有 `AttachmentCategoryMixin` 的 `@Shadow` 字段告警；`FMLJavaModLoadingContext.get()` 弃用（沿用 CGC 写法）；F18 `CustomDisplayEntityRenderer` 与 F24 `FrostbiteOverlay` 使用 1.20.1 `new ResourceLocation(...)` 的弃用移除告警（与项目既有 1.20.1 写法一致）
  - `reobfJar` 产出的 `forge-compat/build/libs/cgcmoverrider-0.0.0-forge-1.20.1.jar` 已包含 F18/F24 新增类与更新后的 `cgcmoverriderclient.mixins.json`（新增 `DefaultGunHudMixin`）
- 运行时验证：未执行（未启动服务端/客户端，未做游戏内验证；下列行为均为静态实现与编译验证，需实机确认）
- 新增 AI 标记：`@PureAiGenerated` 270 处、`@NeedHumanReview` 270 处（F18 112 + F24 158；record 紧凑构造器与普通构造器受注解 Target 限制未标注，修改已有代码新增的局部行按既有模式未额外标注）
- 修改已有代码：
  - F18：`CgcmOverrider`（`CustomDisplayManager.init()`）、`CgcmOverriderClient`（`CustomDisplayClientManager.init()`）、`OverriderCommands`（挂载 display 调试指令）、`CgcmOverriderForge`（在 Forge 构造阶段注册实体类型）、`ForgeOverriderEvents`（停服清理）、`ForgeClientOverriderEvents`（断开世界清理）、中英文语言文件
  - F24：`ClientConfig`（新增 `getHudAmmoFadeOut()` / `getShowOverheatBarByDefault()` 安全读取）、`OverriderCommands`（挂载 hud 调试指令）、`OverriderSyncService`（登录/重生/切维度同步 HUD）、`ForgeNetworkRegistry`（注册 1016–1022 消息）、`ForgeOverriderEvents`（登出丢弃 HUD 记录、停服清理）、`ForgeClientOverriderSetup`（注册 `HudClientEventHandlers`）、`ForgeClientOverriderEvents`（断开世界清理 HUD/覆盖层/变量/上下文）、`cgcmoverriderclient.mixins.json`（登记 `DefaultGunHudMixin`）、中英文语言文件
- 依赖与资产：无新增编译期/运行时依赖；未新增美术/音频二进制资产；未新增配置项（复用 F30 既有 `hudAmmoFadeOut` 与 `showOverheatBarByDefault`）
- 网络消息 ID：F18 未新增 ID（复用原版 `custom_display` 实体生成/移除与 `SynchedEntityData COMPOUND_TAG` 同步）；F24 新增 `1016` S2C `S2CMessageAddHUD`、`1017` S2C `S2CMessageRemoveHUD`、`1018` C2S `C2SMessageGetVariable`、`1019` S2C `S2CMessageSendVariable`、`1020` S2C `S2CMessageFlash`、`1021` S2C `S2CMessageFrostbite`、`1022` S2C `S2CMessageTVOverlay`（既有 1000–1015 不变）
- 待审查平台 API 使用：
  - `core` 未引入 Forge/NeoForge/Bukkit import；新代码使用的 Minecraft 原版 API：
    - F18：`EntityType.Builder`/`EntityType.create`/`SynchedEntityData`/`EntityDataSerializers.COMPOUND_TAG`、`LivingEntity`/`EntityDimensions`/`Pose`/`Attributes`/`DamageSource`/`Holder<DamageType>`/`Player`、`ServerLevel`/`ServerPlayer`/`Entity.broadcastToPlayer`/`onRemovedFromWorld`/`tickDeath`、`LevelRenderer.renderLineBox`、`RenderType.entityTranslucent`、`PoseStack`/`ItemDisplayContext`/`OverlayTexture`、`ResourceLocation`；CGC API：`IRegistrarFactory.createEntityTypes`/`IRegistrar.registerAll`、`ClientResourceApi.getBedrockModel`/`getBedrockAnimation`、`GunModelObject.fromPojo`、`BedrockModel`/`BedrockAnimation`/`AnimationHelper`/`AnimController`/`AnimationPlayType`、`ModelObject.render`（5 参默认实现）
    - F24：`FriendlyByteBuf`、`ServerPlayer`、`GuiGraphics.fill`/`blit`/`drawString`/`setColor`/`renderItem`/`pose`、`RenderSystem.getProjectionMatrix`/`setShaderColor`/`disableDepthTest`/`enableDepthTest`/`depthMask`、`Font`/`Minecraft`/`Window`/`Mth`、`ItemStack`、`ResourceLocation.tryParse`、`PlayerExtrasServer`/`GunScriptApiCommon.getPlayerScoreString`（F30/F11 变量）、`PlaceholderAPIForge.setPlaceholders`（F34）、`RenderConfig.ENABLE_GUN_HUD`、`AmmoBuilder`/`ModItems.AMMO`/`AmmoProperty.AMMO_LOCATION`、`GunExtraAmmoResolver`/`ExtrasLookup`/`GunExtraHolder`；CGC API：`IMessage`/`INetworkAdapter`/`SendUtils`、`IClientTickEvent`/`IRenderGuiEvent`/`IRenderLevelStageEvent`/`RenderLevelStage.AFTER_ENTITIES`、`IEventHandler`/`IEventRegister`/`EventType`/`EventPriority`、`IGun`/`IGunGetter`/`GunData.getHeatData/getMaxHeat`、`AmmoBuilder`、`ModItems`
  - `forge-compat` 平台/注册/Mixin：
    - `ForgeCustomDisplayEvents`：`@Mod.EventBusSubscriber(bus = MOD)` 订阅 `EntityAttributeCreationEvent`，为 `CustomDisplayEntities.CUSTOM_DISPLAY` 注册 `LivingEntity` 属性
    - `ForgeClientCustomDisplayRenderer`：`Dist.CLIENT` 订阅 `EntityRenderersEvent.RegisterRenderers`，注册 `CustomDisplayEntityRenderer`
    - `CgcmOverriderForge`：在模组构造阶段调用 `CustomDisplayEntities.registerAll(FMLJavaModLoadingContext.get().getModEventBus())`（`IRegistrar.registerEntity` 黑魔法仅支持 `GunProjectile`，故直接使用 `ENTITY_TYPES.register(...)` + `registerAll`）
    - `DefaultGunHudMixin`：`@Mixin(value = DefaultGunHud.class, remap = false)`，`@Inject` 到私有方法 `onPrepareRenderGui(IPrepareRenderGuiEvent)` 与 `onRenderGui(IRenderGuiEvent)` 的 HEAD，主手枪械 `extras.show_hud == false` 时 cancel；refmap 不参与 CGC 类重映射
  - 上述 API 是否需要兼容封装请审查确认
- 推送状态：已推送 `feature/custom-display-and-hud-overlays` 与本地 wiki
- PR：https://github.com/XColorful/CGC-Mixin-Overrider/pull/11（待审查）

## 提交记录

| 顺序 | commit | 编号 | 功能 | 主要新增/修改 |
| --- | --- | --- | --- | --- |
| 1 | `9293119` | F18 | 自定义展示实体 | `core/display/`：`CustomDisplayEntities`、`CustomDisplayEntity`、`CustomDisplaySpec`、`CustomDisplayInstance`、`CustomDisplayManager`、`CustomDisplayParticleHook`；`client/display/`：`CustomDisplayClientInstance`、`CustomDisplayClientManager`、`CustomDisplayEntityRenderer`；`core/command/sub/CustomDisplayCommand`；`forge/ForgeCustomDisplayEvents`、`forgeclient/ForgeClientCustomDisplayRenderer`；`CgcmOverrider`、`CgcmOverriderClient`、`CgcmOverriderForge`、`ForgeOverriderEvents`、`ForgeClientOverriderEvents`、`OverriderCommands`、中英文语言文件 |
| 2 | `9a86d29` | F24 | 附加 HUD 与状态覆盖层 | `core/hud/`：`HudElement`、`HudManager`、`VariableService`、`PapiManager`；`core/network/message/`：`S2CMessageAddHUD`、`S2CMessageRemoveHUD`、`C2SMessageGetVariable`、`S2CMessageSendVariable`、`S2CMessageFlash`、`S2CMessageFrostbite`、`S2CMessageTVOverlay`；`client/gui/`：`CustomHUDOverlay`、`CustomGunHudOverlay`、`VariableManager`、`PapiManager`、`GunContextManager`、`FlashOverlay`、`FrostbiteOverlay`、`TVOverlay`；`client/network/message/_S2CMessage*`（6 个）；`client/event/HudClientEventHandlers`；`forgeclient/mixin/DefaultGunHudMixin`；`core/command/sub/HudCommand`；`ForgeNetworkRegistry`、`OverriderSyncService`、`ClientConfig`、`ForgeOverriderEvents`、`ForgeClientOverriderSetup`、`ForgeClientOverriderEvents`、`OverriderCommands`、`cgcmoverriderclient.mixins.json`、中英文语言文件 |
| 3 | 本次提交 | 文档 | F18/F24 状态、测试项与 Wiki | 更新 `TODO.md`、`docs/todo/F18-custom-display-entity.md`、`docs/todo/F24-custom-hud-overlays.md`、`TESTING.md`，新增本分支记录，更新 `docs/wiki/command/Debug command.md`、`docs/wiki/config/Configuration.md` 并同步本地 wiki |

## 实现摘要

### F18 自定义展示实体

- 实体注册：`CustomDisplayEntities` 通过 `IRegistrarFactory.createEntityTypes` 注册 `cgcmoverrider:custom_display`（`MobCategory.MISC`，`noSummon`/`noSave`，`clientTrackingRange=10`，`updateInterval=1`，碰撞箱 `1.0×1.0` 并在同步数据变化时按 `dimensionWidth/Height` 刷新）；`ForgeCustomDisplayEvents` 注册 `LivingEntity` 属性（`MAX_HEALTH=1`、`KNOCKBACK_RESISTANCE=1`、`MOVEMENT_SPEED=0`）；`ForgeClientCustomDisplayRenderer` 在资源重载/客户端注册阶段绑定 `CustomDisplayEntityRenderer`。
- 同步数据与实体行为：`CustomDisplayEntity` 继承 `LivingEntity`，以 `SynchedEntityData` 的 `COMPOUND_TAG`（`DATA_ACCESSOR`）同步 `modelID/textureID/animationID/animationName/animationDelay/deathAnimationName/visible/scale/dimensionWidth/dimensionHeight/maxHealth`；默认 `noPhysics`、无重力、`isPushable=false`、`canBeCollidedWith=false`、空装备槽、`save=false`/`saveAsPassenger=false`；`isPickable` 仅在配置 `maxHealth` 时为 true，`hurt` 按服务端 `immuneTable`（同时匹配伤害类型 ID 与上游注册表 ID 写法）与 `immuneExceptPlayer` 拦截，`isInvulnerableTo` 尊重 `invulnerable`；`handleEntityEvent(3)` 直接 `setRemoved(KILLED)`；tick/移除/死亡/广播可见性通过静态委托转交 `CustomDisplayManager`，服务端未初始化委托时 tick 自毁避免泄漏。
- 服务端管理：`CustomDisplaySpec` 记录生成参数并校验 `modelId/textureId/scale/dimension/maxHealth/life`，提供 `basic(...)`、`withAnimation(...)`、`withVisibility(...)`；`CustomDisplayInstance` 保存目标实体、观看谓词与死亡回调，按 `life` 到期 discard 并保证 `onDeath` 只触发一次；`CustomDisplayManager` 维护 `LinkedHashMap<CustomDisplayEntity, CustomDisplayInstance>`，提供 `spawn(level, pos, yaw, pitch, target, spec)` / `spawnAt(anchor, spec)` / `update(entity, updater)` / `remove(entity)` / `getInstance(s)` / `isManaged`、tick 与死亡/移除委托、按 `viewers` 覆写 `broadcastToPlayer`、`clear()`（服务端停止清理），并在 spawn/tick/remove 调用 `CustomDisplayParticleHook`（F19 预留空接口）。
- 客户端渲染：`CustomDisplayClientManager` 以 UUID 缓存 `CustomDisplayClientInstance`，实体同步数据变化时重建；`CustomDisplayClientInstance.create` 通过 `ClientResourceApi.getBedrockModel/getBedrockAnimation`、`GunModelObject.fromPojo`、`AnimationHelper.createControllerFromBedrock` 加载模型与动画（失败/缺失安全回退），按 `animationDelay` 播放一次动画，死亡时播放 `deathAnimationName`（若存在）；`CustomDisplayEntityRenderer` 在 `visible=false` 时跳过模型，按实体 yaw+180、pitch、向上 1.5 格与 `-scale,-scale,scale` 渲染，贴图不存在时用白图；模型缺失时用 `LevelRenderer.renderLineBox` 绘制橙色线框便于调试。
- 调试：`/cgcmoverrider display spawn|update|remove|list`，日志 `[cgcmoverrider-debug] display ...`。
- 接口预留：`CustomDisplaySpec` 的 `viewers`/`onDeath` 与 `CustomDisplayManager.withCallbacks` 供 F14 技能动作 `CustomDisplay` / F08 弹道表现调用；F12/F14 配置解析与 `SetHUD`/技能触发未接入，F08 未主动生成展示实体。

### F24 附加 HUD 与状态覆盖层

- 数据与网络：
  - `HudElement` 记录 HUD 参数（`identifier`、`renderSpace=SCREEN/WORLD`、`alignment=LEFT/CENTER/RIGHT`、九宫格 `anchor`、`x/y/z/scale`、可选 `text/imagePath/imageWidth/imageHeight/pivot/feed`），带校验与 `FriendlyByteBuf` 编解码；`feed` 字段仅保存，未接 F21/表面渲染。
  - 新消息（ID 1016–1022）：`S2CMessageAddHUD`、`S2CMessageRemoveHUD`（identifier 为空表示清空）、`C2SMessageGetVariable`、`S2CMessageSendVariable`（`VARIABLE/INVALIDATE_VARIABLE/INVALIDATE_ALL_VARIABLE/UTIL_API/VOLATILE`）、`S2CMessageFlash`、`S2CMessageFrostbite`、`S2CMessageTVOverlay`；全部通过 `ForgeNetworkRegistry` 复用 CGC `INetworkAdapter` 注册。
- 服务端 HUD 管理：`HudManager` 以玩家 UUID 维护有序 `LinkedHashMap<String,HudElement>`，`add/remove/clearPlayer` 立即发送对应 S2C 消息，`syncPlayer` 在登录/重生/切维度重发已有元素，`discardPlayer` 登出移除服务端记录，`clear` 停服清理；另提供 `sendFlash` / `sendFrostbite` / `sendTvOverlay` 供调试指令与 F09/F14 消费。
- 变量与 PlaceholderAPI：
  - `VariableService` 支持内置变量 `VarName/VarUUID/VarID/VarX/VarY/VarZ/VarYaw/VarPitch/VarHP/VarMaxHP/VarGunID/VarGunAmmo/VarGunAmmoId/VarGunMagSize`，`Var_/VarFloat_/VarString_` 复用 `GunScriptApiCommon.getPlayerScoreString`（F11/F30），未命中时读取 `PlayerExtrasServer` 字符串键；未知/非法返回 `未知`；可用 `registerResolver` 注入 F13 表达式解析器。
  - `C2SMessageGetVariable` 在服务端线程解析并回复 `S2CMessageSendVariable(VARIABLE, ...)`。
  - 客户端 `VariableManager` 缓存变量（5 秒过期刷新），在 `CLIENT_TICK_EVENT` 统一向服务端发包；`processString` 支持 `%VarXxx%`、`%VarXxx$2%`（小数位）、`%VarXxx$2$(默认值)%`，获取中/未知时用默认值或原状态文本，数字格式化异常回退默认值/`错误`。
  - `PapiManager`（core + client）复用 F34 `PlaceholderAPIForge`，无插件/无 Bukkit 桥接或异常时原样返回。
- 客户端覆盖层：
  - `CustomHUDOverlay` 维护元素表，屏幕空间按锚点与 pivot 偏移缩放；世界空间使用 `RENDER_LEVEL_STAGE_EVENT(AFTER_ENTITIES)` 捕获的模型视图矩阵、`RenderSystem.getProjectionMatrix()` 与相机坐标投影，超过 16 格距离或 `w<=0` 跳过；图片经 `GuiGraphics.blit` 绘制，文本依次经 `PapiManager` 与 `VariableManager` 后绘制。
  - `FlashOverlay` 全屏白色淡入/持续/淡出（处理 0 时长防除零），`strength` 限制 1–100；`FrostbiteOverlay` 按消息设置 tick 并在客户端 tick 递减，玩家 `getTicksFrozen()>0` 时跳过，使用原版细雪轮廓贴图；`TVOverlay` 由消息驱动速度条、高度条、顶部罗盘刻度与可选背景贴图，接口 `setState/stop/isActive` 供 F09 使用。
  - `GunContextManager` 实现 `S2CSendVariable` 所需的 `UTIL_API` 倍镜元素状态表、`VOLATILE`（`render_util`/`animation_redirect`）标记、动画重定向表、下挂锁定时间与弹药 HUD 淡出时间戳；完整倍镜元素/弹药模型部件渲染留给 F23/F27。
  - `CustomGunHudOverlay` 在 `RENDER_GUI_EVENT` 渲染当前弹种图标（`AmmoBuilder` 构造弹药物品，位置沿用上游 `width - 117 - 6 - 16, height - 42`，按 `GunContextManager.getAmmoDisplayAlpha` 应用 `hudAmmoFadeOut` 淡出）与过热条（`gunData.getHeatData()` 非空且 `extras.show_overheat_bar` 或 `showOverheatBarByDefault` 为 true 时按 `getHeatCount/maxHeat` 绘制）；`show_hud=false` 时跳过全部扩展绘制。
  - `DefaultGunHudMixin` 在主手枪械 `extras.show_hud=false` 时取消 CGC `DefaultGunHud` 的 action bar 与归零距离渲染，与自定义覆盖层共同实现开关；`show_vanilla_damage_bar` 复用 F05 既有 `ItemDurabilityBarMixin`，`SelectAmmoScreen` 复用 F03 既有实现未重写。
- 生命周期与事件：`HudClientEventHandlers` 注册 `CLIENT_TICK_EVENT`（变量发包、冻伤计时）、`RENDER_LEVEL_STAGE_EVENT`（捕获投影矩阵）与 `RENDER_GUI_EVENT`（TV → 自定义 HUD → 枪械 HUD 扩展 → 闪光 → 冻伤，隐藏 GUI 时跳过）；登出/停服清理客户端缓存与服务端记录。
- 调试：`/cgcmoverrider hud add|remove|clear|flash|frostbite|tv|tvstop ...`，日志 `[cgcmoverrider-debug] hud ...`。

## 暂缓与限制

- 运行时行为全部未验证（未启动客户端/服务端，未实机测试实体同步/渲染、Mixin 应用、HUD/覆盖层渲染、变量网络交换、配置读取或 CGC 内置 HUD 隐藏效果）。
- F18：
  - Snowstorm 粒子特效受 F19 阻塞，仅提供 `CustomDisplayParticleHook` 空接口（`onServerSpawn/onClientSpawn/onServerTick/onClientTick/onRemove`），未实现粒子数据解析/同步/渲染，也未接入 `setParticleHook` 的具体实现。
  - 未接入 F12/F14 技能动作 `CustomDisplay`：技能配置解析、`CustomDisplaySpec` 的动画/死亡动画/最大生命/免疫表/实体名/观看谓词字段的配置来源与动作触发均未实现，仅提供 `CustomDisplayManager.spawn/spawnAt/update/remove` 与 `withCallbacks` 接口及调试指令；调试指令仅暴露 `life/animationId/animationName/scale/visible`，`maxHealth`/`immuneTable`/`immuneExceptPlayer`/`entityName`/`deathAnimationName` 需通过 Java API 构造 `CustomDisplaySpec` 测试。
  - 未接入 F08 弹道命中表现；F18 仅保存 `target` 实体引用供后续动作读取，不自动跟随目标位置/旋转。
  - 客户端模型加载依赖 CGC 已注册的 Bedrock 模型/动画资源与 `GunModelObject.fromPojo`，模型缺失时退化为橙色线框盒；贴图缺失使用 `minecraft:textures/misc/white.png`，未按模型自带贴图回退；`ModelObject.render` 使用 `ItemDisplayContext.GROUND` 与 `RenderType.entityTranslucent`，与 CGC 枪械渲染/光影的最终观感需实机确认。
  - `CustomDisplayEntity` 继承 `LivingEntity` 但不持久化（`save/saveAsPassenger=false`），区块卸载/重启后不保留；`life=-1` 的实体依赖服务端 `CustomDisplayManager` 映射存活，`clear()`（停服）后不保证自动移除。
  - `hurt` 免疫表匹配同时接受伤害类型资源 ID（`minecraft:player_attack`）与上游 `key().registry().toString()` 写法，实际上游配置使用的字符串格式需结合 F12/F14 数据确认。
  - 客户端 `CustomDisplayClientManager` 按 UUID 缓存并按同步数据重建，死亡动画在 `onDeath` 调用后播放，但未阻止实体立即移除导致的客户端 `removed` 清理；需实机确认死亡动画是否可见（当前实现会随实体移除清理实例）。
- F24：
  - F24 的 `TVOverlay` 当前仅由服务端消息/调试指令驱动（`HudManager.sendTvOverlay`、`TVOverlay.setState`），未接入 F09 导弹实体相机、TV/无人机绑定、速度/高度同步或广角后处理；F09 实现后应替换数据来源并复用该覆盖层渲染。
  - `ItemPreviewManager`（F27）与 `ScopeManager`（F23）未实现；`GunContextManager` 仅实现 F24 所需的状态表/淡出/锁定时间，未接入模型部件按弹种显隐、倍镜元素渲染与动画重定向的实际模型渲染钩子（无对应 Mixin）；`S2CSendVariable` 的 `UTIL_API`/`VOLATILE` 已保存状态但暂无渲染消费者。
  - `CustomHUDOverlay` 的 `feed` 字段仅编码/保存，未接入 F21 表面纹理路由；世界空间投影矩阵来自 `RENDER_LEVEL_STAGE_EVENT(AFTER_ENTITIES)`，与相机路径/远程相机/光影的叠加以及 GUI 缩放下的位置精度需实机确认；`imagePath` 仅支持原版/已注册资源位置且无缺失资源占位。
  - 变量解析：`VariableService` 未接入 F13 表达式引擎（仅提供 `VariableResolver` 接口）；默认内置变量与 F11/F30 计分板/扩展数据之外的自定义表达式返回 `未知`；客户端 `VariableManager` 每 5 秒刷新且首次显示 `获取中`；PlaceholderAPI 依赖 F34 Bukkit 桥接，纯 Forge 客户端或服务端无插件时保留原样占位符。
  - 枪械 HUD 扩展：CGC 1.20.1 的 `GunHeatOverlay` 为 `@Deprecated` 空类，过热条由 `CustomGunHudOverlay` 简化为 60×4 色条（无 CGC 官方 HUD 布局），位置/样式可与 CGC 其他 HUD 元素重叠；`hudAmmoFadeOut` 按上游语义在切换弹种后延迟淡出且不会因开火自动恢复，需确认是否符合预期；`show_hud=false` 仅隐藏 CGC `DefaultGunHud` 的 action bar/归零文字与 F24 扩展（弹药图标/过热条），不影响 F03 `SelectAmmoScreen`、F05 耐久条或其他 CGC HUD/准心；`show_vanilla_damage_bar` 复用 F05 既有实现，无新增逻辑。
  - 覆盖层顺序：`TV → 自定义 HUD → 枪械 HUD 扩展 → 闪光 → 冻伤`，其中 TV/闪光/冻伤为全屏层；隐藏 GUI（F1）时所有 F24 覆盖层跳过；闪光/冻伤是否应盖过调试界面（F3）或聊天栏需实机确认。
  - 未实现 `Frostbite` 上游的移动/跳跃/转向动作锁与 `FlashEmitter` 对生物致盲：`S2CMessageFrostbite` 仅触发客户端覆盖层，动作锁需由 F08/F15 动作调用 `ActionLockManager`；`Flash` 仅对玩家显示全屏闪光，不含生物致盲。
  - `DefaultGunHudMixin` 注入 `DefaultGunHud` 两个私有方法（`onPrepareRenderGui`/`onRenderGui`），CGC 若改动方法签名会触发 `defaultRequire=1` 启动失败；需实机确认 `remap=false` 在 Forge 1.20.1 下正确应用。
- 通用：
  - 无新增 mixin 配置版本冲突验证；`cgcmoverriderclient.mixins.json` 新增 `DefaultGunHudMixin`，需确认无 `Mixin apply failed`。
  - 网络消息 1016–1022 需确认与服务端注册一致且 C2S 方向包只由客户端发送；消息未做长度上限截断（`writeUtf` 默认上限 32768），超长文本/贴图路径依赖上游调用约束。

## 待测试项与测试状态

> 状态说明：`[ ]` 未测试 / 待测试；`[x]` 已测试通过；`[!]` 测试失败（请在条目下附现象）。
> 以下为分支创建时的原始测试清单备份；通过项请从根目录 `TESTING.md` 移出并归档到本节。

### F18 自定义展示实体

> 需要客户端与服务端同时使用本分支构建；服务端指令需要权限等级 2。展示实体参数通过原版实体同步发送，建议在客户端 `F3` 观察实体与日志；模型资源 ID 可先用不存在值验证退化线框。

- [ ] `/cgcmoverrider display spawn <player> "<modelId>" "<textureId>"` 在玩家位置生成展示实体，日志出现 `[cgcmoverrider-debug] display spawn ... entityId=...`；`/cgcmoverrider display list` 列出该实体 ID 与坐标；默认 `life=40` 后约 2 秒实体自动消失且列表为空
- [ ] 使用不存在的模型/贴图 ID 生成：客户端显示橙色线框调试盒（无模型时），`visible`、`scale` 更新后盒子立即隐藏/显示或缩放；`/cgcmoverrider display update <entity> visible false`、`scale 2.0`、`animation "idle"` 分别返回成功并写入对应日志，客户端同步变化
- [ ] 使用 CGC 可加载的模型与贴图资源 ID 生成：客户端按实体位置/朝向渲染模型与贴图，`life=-1` 时持续存在直到 `/cgcmoverrider display remove <entity>`；移除后实体消失、映射清理且日志记录 `display remove entityId=...`
- [ ] `spawn` 参数链：先 `life`，再 `animationId animationName`，再 `scale`，最后 `visible`；`visible=false` 时生成后不渲染模型但仍可被 `list`/`update`/`remove` 操作；缺省值时 `life=40`、`scale=1.0`、`visible=true`、无动画
- [ ] 多实体与生命周期：连续生成多个展示实体后 `list` 数量与坐标正确；登出重进/切换维度后实体不持久化（重启/重载后无残留）；服务端停止无异常；`display remove` 对非展示实体提示“目标不是自定义展示实体”
- [ ] 启动与同步：客户端/服务端启动日志无 `Mixin apply failed`、无实体类型/属性注册异常；`custom_display` 实体同步参数无解码错误；死亡动画、最大生命、免疫表、观看者过滤与粒子接口（F19 空实现）当前未由指令暴露，需结合后续 F12/F14 或自定义调用验证

### F24 附加 HUD 与状态覆盖层

> 需要客户端与服务端同时使用本分支构建；服务端指令需要权限等级 2。建议准备带 `extras.ammo_types`、`extras.show_hud`、`extras.show_overheat_bar` 的枪械数据用于 HUD 扩展测试。

- [ ] `/cgcmoverrider hud add <player> test1 screen center top_left 10 10 0 1 "Hello"`：客户端屏幕左上角显示带阴影白色文字，日志出现 `[cgcmoverrider-debug] hud add ...`；`hud remove <player> test1` 后消失；`hud clear <player>` 清空该玩家全部 HUD，重复 remove 不报错
- [ ] 变量与格式：`hud add <player> var1 screen center top_left 10 40 0 1 "%VarName% %VarX$2% %VarID$1$(N/A)% %VarNotExist% %VarNotExist$(fallback)%"` 后在客户端显示玩家名、两位小数 X 坐标、默认值/未知回退；服务端日志无变量解析异常；`/cgcmoverrider score ...` 改变可观察变量后约 5 秒内刷新；`Var_/VarFloat_/VarString_` 计分板变量可通过 `hud add` 读取
- [ ] HUD 锚点/对齐/缩放/图片：分别使用 `screen/world`、`left/center/right` 与九宫格锚点及不同 `scale` 添加元素，位置随锚点/对齐变化；带 `imagePath`（已注册贴图资源位置）与 `imageWidth/imageHeight` 的 HUD 显示贴图；非法 `renderSpace`/`alignment`/`anchor` 返回无效参数提示且不添加
- [ ] 世界空间 HUD：`hud add <player> w1 world center center <x> <y> <z> 1 "World"`（坐标位于玩家前方约 5 格）显示在对应世界位置，转动视角时跟随投影移动、背对时隐藏；距离超过约 128 格或相机后方不显示；客户端无投影/矩阵异常
- [ ] HUD 同步生命周期：添加若干 HUD 后玩家死亡重生、切换维度、退出重进，客户端重新收到并显示已保存元素；`hud clear` 后重进不再出现；登出后服务端记录清除；隐藏 GUI（F1）时 HUD 与覆盖层不渲染
- [ ] 闪光覆盖层：`/cgcmoverrider hud flash <player> 1000 200 400 80` 后客户端全屏白色按 200ms 淡入、持续 1000ms、400ms 淡出，最大不透明度约 80%；`duration/strengh` 边界（`strength 1/100`、`fadeIn 0`、`fadeOut 0`）不崩溃/不除零；日志记录 `[cgcmoverrider-debug] hud flash ...`
- [ ] 冻伤覆盖层：`/cgcmoverrider hud frostbite <player> 100` 后客户端显示细雪轮廓贴图并在约 5 秒后消失；玩家自身进入细雪/冻结状态（`getTicksFrozen()>0`）时不显示额外轮廓；`ticks 0` 立即清除；日志记录 `hud frostbite ...`
- [ ] TV 覆盖层：`/cgcmoverrider hud tv <player> 90 5.0 10.0 20.0` 后客户端显示左侧速度条、右侧高度条、顶部罗盘与右侧数值；`hud tv ... /invalid/path.png` 时背景贴图安全忽略不崩溃；`hud tvstop <player>` 立即停止绘制；日志记录 `hud tv ...` 与 `hud tvstop ...`
- [ ] 枪械 HUD 开关：主手枪械 `extras.show_hud: false` 时 CGC 默认 action bar 枪械 HUD 与归零文字不显示（`DefaultGunHudMixin`），F24 弹药图标与过热条也不显示；`show_hud: true`（或未配置）时恢复显示；`SelectAmmoScreen`（F03）与耐久条（F05）不受影响
- [ ] 附加弹药图标与淡出：主手持带 `extras.ammo_types` 的枪械显示当前弹种图标于屏幕右下角；切换弹种后图标位置/物品变化，客户端 `hudAmmoFadeOut` 设为如 `2000` 时切换后约 2 秒开始淡出并在 1 秒内消失，设为 `0` 时始终不淡出且不受开火/切枪干扰
- [ ] 过热条：持带 `heat_data` 且 `show_overheat_bar: true`（或未配置时跟随 `showOverheatBarByDefault=true`）的枪械开火后显示右下方过热条，颜色随热量由绿变红；配置 `show_overheat_bar: false` 或 `showOverheatBarByDefault=false` 时不显示；无 `heat_data` 的枪械不显示
- [ ] 启动与网络：启动日志无 `Mixin apply failed`（尤其 `DefaultGunHudMixin`），refmap 正常；消息 ID 1016–1022 与服务端注册一致；客户端 `C2SMessageGetVariable` 定期请求无解码错误/日志刷屏；断开世界后 HUD/覆盖层/变量缓存清空，重新连接无残留或重复元素

## 审查重点

1. `core` 新增代码未引入平台包；但直接使用了原版 Minecraft API（见“待审查平台 API 使用”），请确认哪些需要走项目兼容封装。
2. F18 实体注册未使用 `IRegistrar.registerEntity`（Forge 映射只支持 `GunProjectile`），改为 `createEntityTypes` 直接注册 `EntityType`，请确认与 CGC 注册生命周期/热重载兼容。
3. F18 展示实体继承 `LivingEntity` 且不持久化、渲染使用 CGC `GunModelObject.fromPojo` 以 `ItemDisplayContext.GROUND` 绘制，请确认与 CGC 模型/光影及服务器性能的可接受性。
4. F18 免疫表同时匹配伤害类型 ID 与上游 `key().registry().toString()` 写法、死亡动画随实体移除清理的行为，是否符合 F12/F14/F08 预期。
5. F24 `DefaultGunHudMixin` 对 CGC `DefaultGunHud` 私有方法 `onPrepareRenderGui`/`onRenderGui` 的 HEAD cancel 行为（`show_hud=false`），以及自定义过热条/弹药图标布局与 CGC 既有 HUD 的协调。
6. F24 变量服务作用域与解析顺序（插件 resolver → F11/F30 前缀变量 → 玩家扩展数据 → 内置变量 → `未知`），以及客户端 5 秒刷新/请求发包时序是否符合预期。
7. F24 覆盖层渲染顺序（TV → 自定义 HUD → 枪械 HUD 扩展 → 闪光 → 冻伤）、世界空间投影矩阵捕获方式与 F1/F3 隐藏行为。
8. `CustomHUDOverlay` 的 `feed` 字段、`TVOverlay` 的 F09 数据来源、`GunContextManager` 的 F23/F27 状态接口当前仅为预留，需确认后续接入方式。
9. 文档已同步到 `docs/wiki/` 与本地 `.wiki`（仅本地提交），未推送远端。
