# 分支处理记录：feature/flashlight-and-scope-rendering

> 本文件保存 `feature/flashlight-and-scope-rendering` 分支的处理记录、待测试项、测试状态与 PR 进度。
> 后续测试与 PR 进展请直接更新本文件，不要只留在对话记录中。
> 游戏内测试主清单见根目录 [TESTING.md](../../../TESTING.md)（可直接勾选）；本文件的测试项为分支备份记录。
> Wiki 位于 `docs/wiki/` 并已同步到本地 `../CGC-Mixin-Overrider.wiki/`（CC-BY-SA-4.0）。

## 基本信息

- 分支：`feature/flashlight-and-scope-rendering`
- 基线：`b6355d9 Merge pull request #15 from XColorful/feature/model-render-and-item-preview`（已包含 F01–F30、F34 等既有实现）
- 范围：`TODO.md` 中 F22 手电筒与体积光渲染、F23 瞄具夜视 / 热成像 / 单色
- 提交：
  - `434da5b` feat: implement F22 flashlight toggle and fallback rendering
  - `ee01864` feat: implement F23 scope vision state and fallback overlay
  - 本次文档提交：TODO / TESTING / 分支记录 / docs/wiki 同步
  - 本地 wiki 提交：`ec7dd12` wiki: document F22 flashlight and F23 scope vision degraded rendering, config and commands（`D:\Github\CGC-Mixin-Overrider.wiki`，已推送）
- 编译验证：执行 `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`
  - F22 实现后：`BUILD SUCCESSFUL in 1m 27s`（首次因 `FlashlightResolver` 包名 import 写错及灯头 `quad` 参数少 4 个坐标编译失败，修正后通过）
  - F23 实现后：`BUILD SUCCESSFUL in 53s`
  - 补充注释注解后：`BUILD SUCCESSFUL in 34s`
  - 编译警告：10 条既有告警（`AttachmentCategoryMixin` 的 `@Shadow` 字段、`FMLJavaModLoadingContext.get()` 弃用、若干 `ResourceLocation` 构造器弃用），无本分支新增错误
  - `reobfJar` 产出的 `forge-compat/build/libs/cgcmoverrider-0.0.0-forge-1.20.1.jar` 已包含 F22/F23 新类与更新后的 `cgcmoverriderclient.mixins.json`（新增 `AttachmentModelRenderMixin`）
- 运行时验证：未执行（未启动服务端/客户端，未做游戏内验证；下列行为均为静态实现与编译验证，**未运行时验证/待测试**）
- 新增 AI 标记：`@PureAiGenerated` 117 处、`@NeedHumanReview` 117 处（F22 各 61 处 + F23 各 56 处；record 类型注解可用，构造器/record 紧凑构造器按注解 Target 未标注，修改已有代码新增的局部行按既有模式未额外标注）
- 修改已有代码：
  - F22：`GunKeys`（新增 `FLASHLIGHT` 键）、`GunExtrasNbt`（`FLASHLIGHT` 读写与 `hasFlashlightKey`）、`ServerConfig`（新增 `defaultFlashlightState` 与安全读取 `getDefaultFlashlightState()`）、`OverriderKeyMappings`（新增 `L` 键切换手电筒）、`GunSwitchClientEventHandlers`（`L` 键发送 C2S 切手电筒）、`GunCommand`（`gun flashlight on|off|toggle` 与 `info` 增加手电筒字段）、`ForgeNetworkRegistry`（新增 ID 1028/1029 与导入）、`ForgeClientOverriderSetup`（注册 `FlashlightClientEventHandlers`）、`ForgeClientOverriderEvents`（登出清理手电筒状态/眩光/路径缓存）、`AttachmentRenderMixin`（F26 既有 `renderAttachment` RETURN 注入末尾追加手电筒渲染调用，保留原有 `ModelRenderHooks` 分发）、中英文语言文件
  - F23：`ClientConfig`（新增安全读取 `getEnableAdvancedRenderingByDefault()`）、`GunCommand`（`gun scope nightvision|thermal|monochrome on|off|clear` 与 `info` 增加瞄具字段）、`ForgeClientOverriderSetup`（注册 `ScopeClientEventHandlers`）、`ForgeClientOverriderEvents`（登出清理 `ScopeManager`/`ScopeLensComposition`/`ScopeShaderSupport`）、`cgcmoverriderclient.mixins.json`（登记 `AttachmentModelRenderMixin`）、中英文语言文件；`FlashlightGlareOverlay` 内嵌 `Flare` record 补充 AI 标记随 F23 提交
- 依赖与资产：无新增编译期/运行时第三方依赖；**未新增美术/音频/着色器资源文件**（无 png/音频/`.fsh`/`.vsh`/shader json）；未新增客户端配置项，新增 1 个服务端配置项 `defaultFlashlightState`（默认 `false`，与既有 `defaultLaserState` 分开，因上游 `FLASHLIGHT` 默认 `false` 而 `defaultLaserState` 语义仅属激光）
- 网络消息 ID：F22 新增 `C2SMessageToggleFlashlight` = 1028、`S2CMessageFlashlightState` = 1029；F23 未新增网络消息；既有 1000–1027 不变，无冲突
- 待审查平台 API 使用：
  - `core` 未引入 Forge/NeoForge/Bukkit import；新代码使用的 Minecraft 原版 / CGC API：
    - F22：`IGun`/`IGunGetter`/`IAttachment`/`AttachmentCategory`/`ResourceTag`/`ResourceLocation`、`ShooterGunModifierManager.postChangeEvent`、`SendUtils.sendMessageToPlayer`、`ClientRenderRegistry.LaserBeamRenderState.getLaserBeam()`、`ClientRenderHelper.GL.getModelBufferSource()`/`FirstPersonArmHelper.getFirstPersonArmCollector()`、`ClientRenderUtils.LightTexture_.pack`、`IrisCompat.isRenderShadow`、`ModelObject.getNode`/`BedrockPart.getParent`/`translate_rotate_scale`/`visible`、`AttachmentRender` 调用参数 `iAttachment.getAttachmentLocation`、`PoseStack`/`VertexConsumer`/`MultiBufferSource`/`RenderSystem.getProjectionMatrix`/`getModelViewMatrix`、`GuiGraphics.fill`、`ClientInputUtils.KeyCode._KEY_L`
    - F23：`ClientResourceApi.getClientAttachmentIndexInstance`、`ClientAttachmentIndexInstance.getAttachmentData().getScopeData()`/`getEnableScope`、`AttachmentModelObject.getEnableScope`/`getEnableSight`/`getScopeViewPath`、`ILocalShooterGetter.fromLocalPlayer(player).cgc$getRenderAimingProgress`、`IRenderLevelStageEvent`/`RenderLevelStage.AFTER_ENTITIES`、`IRenderGuiEvent`/`GuiGraphics.fill`、`_ScopeData`、`Minecraft.gameMode.getPlayerMode`/`getCameraEntity`/`options.getCameraType`/`hideGui`
  - `forge-compat` 平台/事件/Mixin：
    - 修改 `AttachmentRenderMixin`（既有 F26 Mixin，目标 `AttachmentRender.renderAttachment` RETURN，`remap = false`；在原有 `ModelRenderHooks` 分发之后调用 `FlashlightAttachmentRenderer.render`，不重复注入）
    - 新增 `AttachmentModelRenderMixin`（`@Mixin(value = _AttachmentModelRender.class, remap = false)`，注入 CGC 自有方法 `render` HEAD、`renderOcularAndDivision` HEAD/RETURN、`renderDivisionOnly` HEAD/RETURN、`renderDivision` HEAD/RETURN，仅做 `ScopeManager`/`ScopeLensComposition` 状态跟踪；方法均为私有静态，桌面开发/生产运行时均无 SRG 方法名变化依赖，但需确认显式 `remap = false` 下 Mixin 能定位到这些私有方法）
    - 已检查不与 F26 `ModelObjectMixin`、F25 `GunItemRendererMixin`/`GunFirstPersonRenderMixin`、F31/F28 视角输入 Mixin 重复注入同一目标；客户端输入键 `L` 与既有 `K`/`I` 及 CGC 默认键（`O`/`H`/`Z`/`T`/`F12`/`C`/`V`/`G`/`R` 等）无冲突
  - 上述 API 是否需要兼容封装请审查确认
- 推送状态：已推送 `origin/feature/flashlight-and-scope-rendering`
- PR：https://github.com/XColorful/CGC-Mixin-Overrider/pull/16（已合并）

## 提交记录

| 顺序 | commit | 编号 | 功能 | 主要新增/修改 |
| --- | --- | --- | --- | --- |
| 1 | `434da5b` | F22 | 手电筒状态、切换与降级渲染 | `core/flashlight/FlashlightResolver`、`FlashlightService`、`FlashlightSwitchEvent`；`GunKeys`/`GunExtrasNbt`/`ServerConfig`；`C2SMessageToggleFlashlight`(1028)/`S2CMessageFlashlightState`(1029)/`_S2CMessageFlashlightState`；`client/render/flashlight/FlashlightData`、`FlashlightClientState`、`FlashlightViews`、`FlashlightLodRenderer`、`FlashlightAttachmentRenderer`、`FlashlightEmitterRenderer`、`FlashlightGlareOverlay`；`FlashlightClientEventHandlers`；`OverriderKeyMappings`、`GunSwitchClientEventHandlers`、`GunCommand`、`ForgeNetworkRegistry`、`ForgeClientOverriderSetup`、`ForgeClientOverriderEvents`、`AttachmentRenderMixin`、语言文件 |
| 2 | `ee01864` | F23 | 瞄具夜视/热成像/单色状态与降级覆盖层 | `core/scope/ScopeExtrasResolver`；`client/scope/ScopeVisibility`、`ScopeLensComposition`、`ScopeManager`、`ScopeShaderSupport`；`client/gui/ScopeVisionOverlay`；`ScopeClientEventHandlers`；`AttachmentModelRenderMixin`；`ClientConfig`、`GunCommand`、`ForgeClientOverriderSetup`、`ForgeClientOverriderEvents`、`cgcmoverriderclient.mixins.json`、语言文件 |
| 3 | 本次提交 | 文档 | F22/F23 状态、测试项与 Wiki | 更新 `TODO.md`、`TESTING.md`、新增本分支记录、更新 `docs/wiki/config/Configuration.md`、`docs/wiki/gunpack/Extras data.md`、`docs/wiki/command/Server commands.md` 并同步本地 wiki |

## 实现摘要

### F22 手电筒与体积光渲染

- 数据/NBT：复用 F01 已解析的 `AttachmentExtraHolder.flashlight`（`enable/angle/range/luminance`）；`GunKeys` 新增 `FLASHLIGHT = "Flashlight"`，`GunExtrasNbt` 提供 `getFlashlight`/`setFlashlight`/`hasFlashlightKey`。未显式写入键时回退服务端 `defaultFlashlightState`（默认 `false`）；`defaultLaserState` 未复用（语义属于激光）。
- 解析：`FlashlightResolver` 按 `MUZZLE/LASER/GRIP/MAGAZINE/SCOPE/STOCK` 顺序取已安装配件优先、内置配件回退的首个 `flashlight.enable=true` 配置及其附件位置；`isActive` 同时要求 NBT 开关开启。
- 服务端切换：`FlashlightService.toggleFlashlight/setFlashlight` 校验主手为 `IGun`，写入 `Extras.Flashlight`，调用 `ShooterGunModifierManager.postChangeEvent`、`inventoryMenu.broadcastChanges()`，下发 `S2CMessageFlashlightState`(1029)，发布 `FlashlightSwitchEvent` 并触发 `TriggerType.ON_SWITCH_FLASHLIGHT`，写 `[cgcmoverrider-debug] switch flashlight ...` 日志。
- 输入与指令：`L` 键（`key.cgcmoverrider.toggle_flashlight`，默认解锁，`IN_GAME` 无修饰键）在 `GunSwitchClientEventHandlers` 中检查 `ClientInputUtils.isGameplayFocused()`、非旁观、非切枪锁定且主手为枪后发送 `C2SMessageToggleFlashlight`(1028)；`/cgcmoverrider gun flashlight on|off|toggle` 直接调用服务端服务；`gun info` 输出 `flashlight`/`flashlightAttachment`；中英文语言键已补。
- 客户端同步：`FlashlightClientState` 缓存 S2C 权威状态；仅当物品 NBT 未写入显式 `Flashlight` 键且主手物品匹配本地玩家时使用缓存，否则以物品 NBT 为准；登出清空。
- 渲染（降级）：`AttachmentRenderMixin` 在 `renderAttachment` RETURN 调用 `FlashlightAttachmentRenderer`，匹配附件位置与开关后，经 `FlashlightLodRenderer` 在模型节点 `flashlight`（沿 `getParent()` 构造路径，弱引用缓存）定位，由 `FlashlightEmitterRenderer` 使用 CGC 既有 `LaserBeamRenderState.getLaserBeam()` 加色管线绘制暖白灯头三面片光点与分段半透明锥体（16 边、4 环、`tan(angle)` 锥角、随距离衰减、视觉长度上限 32 格），经 `FlashlightViews` 以当前投影/模型视图矩阵构造 6 个视锥平面裁剪；第一人称与第三人称均跟随附件模型，`enableRenderFunc=false` 或 `IrisCompat.isRenderShadow()` 时跳过。
- 眩光与生命周期：`FlashlightEmitterRenderer.submitGlare` 在第三人称下把灯头投影到视图空间并排队，`FlashlightGlareOverlay` 在 `RENDER_GUI_EVENT` 用多层同心椭圆/水平拖尾半透明 `fill` 近似镜头眩光（无界面打开时），每帧 `AFTER_SKY` 清空；登出重置状态、眩光队列与路径缓存。
- 与既有功能联动：复用 `ON_SWITCH_FLASHLIGHT` 触发器；发布 `FlashlightSwitchEvent`；`AttachmentRenderMixin` 协调 F26 `ModelRenderHooks`（保持原有第一人称/LOD 回调先执行）；LOD 使用同一 `AttachmentModelObject` 路径解析。

### F23 瞄具夜视 / 热成像 / 单色

- 配置读取：`ClientConfig` 新增 `getEnableAdvancedRenderingByDefault()`（安全读取，未加载回退 `false`）；`ScopeShaderSupport` 读取并消费 F30 `ScopeShaderConfig.current()` 的 `enableScopeShaderFlickerFix`/`preloadScopeShaderResources`：进入世界且 `preload=true` 时记录一次“shader 资源不可用、降级屏幕覆盖层”日志，`preload=false` 时首次显示视觉覆盖层再记录；`flickerFix` 被读取并写入日志/暴露 API，但屏幕覆盖层无 shader 历史可切换。
- 状态解析：`ScopeExtrasResolver` 读取已安装/内置 `SCOPE` 配件的 `AttachmentExtraHolder`；`advanced_rendering` 为空回退 `enableAdvancedRenderingByDefault`；`shouldUseThermalImaging`/`shouldUseNightVision`/`isMonochrome` 先读 `Extras.OverrideThermalImaging/OverrideNightVision/OverrideMonochrome`（可为空），再读配件配置；所有方法受 `enableRenderFunc` 总开关约束；使用 `ResourceApi` 以便服务端指令也可读取。
- 门控与状态：`ScopeVisibility.visible/gate` 要求高级渲染启用、本地玩家、第一人称、未隐藏 GUI、非旁观/睡眠、相机=玩家、`cgc$getRenderAimingProgress > 0`、主手为 `IGun`、SCOPE 配件已安装/内置、客户端 index 的 `_ScopeData.getEnableScope()` 为真。`ScopeLensComposition` 跟踪目镜/准心合成与准心绘制深度，提供 `isComposing`/`isTrackingDraw`/`divisionType`/`preserveThermalMask`/`usesArcanaVision`/`finish`（降级空实现）；`ScopeManager` 记录最近一次瞄具模型、第一定位组路径、枪械/附件物品、`ItemDisplayContext`，并于 `AFTER_ENTITIES` 捕获投影/视图矩阵与相机位置，提供 `onClientTick` 计时与 `reset()`。
- Mixin 接入：`AttachmentModelRenderMixin` 注入 CGC `_AttachmentModelRender.render` HEAD 记录 `ScopeManager`，在 `renderOcularAndDivision` 与 `renderDivisionOnly` HEAD/RETURN 维护 `ScopeLensComposition.begin/endComposition`，在 `renderDivision` HEAD/RETURN 维护 `begin/endDivisionDraw`；不改变 CGC 原有模板渲染流程。
- 视觉降级：`ScopeVisionOverlay` 在 `RENDER_GUI_EVENT` 且 `ScopeVisibility.gate(ScopeExtrasResolver.isAdvancedRendering(主手))` 时，按瞄准进度计算镜片半径并随进度缩放，在屏幕中心以扫描线 `fill` 绘制圆形半透明染色层（热成像紫蓝 `65,65,130`、夜视绿 `179,255,179`、单色灰 `160,160,160`，带 1.5px 外环），优先级热成像 > 夜视 > 单色；无真实后处理/去色/热源映射；该圆面会同时覆盖镜片区域内的准心与 HUD。
- 指令：`/cgcmoverrider gun scope nightvision|thermal|monochrome on|off|clear` 写入/清除对应 `Extras.Override*` NBT、广播物品同步并写 `[cgcmoverrider-debug] gun scope override ...`；`gun info` 追加 `scopeAdvanced/nightVision/thermalImaging/monochrome`；中英文语言键已补。
- 生命周期与集成：`ScopeClientEventHandlers` 注册 tick/关卡阶段/GUI 事件；登出重置 `ScopeManager`/`ScopeLensComposition`/`ScopeShaderSupport`。与 F26 `ModelRenderHooks` 无破坏；`ScopeManager` 字段可供 F24 后续接入（当前未改动 `GunContextManager`）；`ScopeShaderPipelines`/Iris 管线留待 F32。

## 暂缓与限制（降级/未完成项）

- 运行时行为全部未验证（未启动客户端/服务端，未实机测试 Mixin 应用、渲染、输入、同步、指令与配置；下列需实机确认）。
- 通用：`AttachmentRenderMixin` 已在 F26 基础上修改但未新增客户端 Mixin；F23 新增 `AttachmentModelRenderMixin`（`defaultRequire = 1`，注入 CGC 私有静态方法 `renderOcularAndDivision`/`renderDivisionOnly`/`renderDivision` 与 `render`，若签名/可见性变化会导致启动失败，需确认无 `Mixin apply failed`）。无新增 shader/png/音频资源，无新增依赖。
- F22：
  - 未实现上游 `flashlight.fsh/vsh`、`shaders/post/flashlight.json`、深度 FBO（`FlashlightDepthState`/`FlashlightDepthTarget`/`FlashlightComposition`/`TextureCache`）、`FlashlightEmbeddium` 与 Iris `FlashlightShaderState` 管线；因此没有受场景遮挡的体积光、真实场景照明/软阴影、屏幕空间地形深度合成；锥体仅用加色管线近似且视觉长度上限 32 格。
  - 未实现上游多 `SurfaceFeed` 视图裁剪与 `FlashlightLodRenderer` 的 high-model 变换缓存；CGC 低模直接在自身模型空间解析同一 `flashlight` 节点；无 `flashlight` 节点或末节点不可见时不渲染。
  - 第一人称手电筒未做世界空间相机重算（直接跟随第一人称模型变换），第三人称眩光为屏幕 `fill` 近似（非真实镜头光斑），且仅 `minecraft.screen == null` 时绘制；`enableRenderFunc=false`/Iris 阴影阶段跳过。
  - 服务端 `defaultFlashlightState=true` 时，未写显式 NBT 的远程专用客户端可能因未加载服务端配置而按 `false` 渲染，直到 S2C 状态/切换写入 NBT；建议默认保持 `false`。
  - 无手电筒配件时服务端仍允许切换 NBT（与上游一致），客户端不渲染；`FlashlightViews` 的 JOML `frustumPlane` 行为与第一人称视锥裁剪需实机确认。
- F23：
  - 未实现上游瞄具后处理 shader、`ScopeLensRenderer`/`ScopeThermalRenderer`、`ScopeShaderPipelines`、Iris 管线与 `ScopeShaderConfig` 的 flicker 修复/资源预加载实际行为；`enableScopeShaderFlickerFix` 仅读取/记录，降级覆盖层无视觉差异；`preloadScopeShaderResources` 仅记录降级初始化日志。
  - 夜视/热成像/单色仅为屏幕中心圆形半透明染色近似，不做真实场景亮度提升、去色、热成像映射、深度/模板合成，也不修改光照贴图/实体着色器；覆盖层会同时染色圆面内准心与 HUD，且以固定半径比例（屏幕短边 42% × 瞄准进度）近似镜头大小，不同 FOV/瞄具倍率下可能不贴合实际镜片。
  - `ScopeLensComposition.finish()` 为空实现；未实现上游 RenderType 跟踪包装与 `divisionType` 消费者；`ScopeManager` 仅缓存状态，未迁移落点预测、锁定目标偏移、屏幕坐标等；未改动 F24 `GunContextManager`/`ScopeShaderPipelines`（F32）。
  - `ScopeVisibility.gate` 使用的 `_ScopeData.getEnableScope()` 与 `ScopeExtrasResolver` 的 `ResourceApi` 索引读取在专用服务端/客户端同步时机下需实测；按下 `L`/释放、GUI 打开等状态下覆盖层门控需实机确认。
- 两项功能均未新增网络协议用于 F23（NBT 覆盖经 `inventoryMenu.broadcastChanges()` 同步）；若客户端物品 NBT 更新延迟，F23 覆盖层可能滞后一帧/一 tick；F22 S2C 状态缓存仅在 NBT 缺键时生效。

## 待测试项与测试状态

> 状态说明：`[ ]` 未测试 / 待测试；`[x]` 已测试通过；`[!]` 测试失败（请在条目下附现象）。
> 以下测试项同时写入根目录 `TESTING.md` 的 `## 当前测试`；通过后从根清单移除并归档到本节。

### F22 手电筒与体积光渲染（待测试）

> 需要客户端与服务端同时使用本分支构建；准备带节点 `flashlight` 且 `extras.flashlight.enable=true` 的配件与枪械。全部仅完成编译与静态检查，**未运行时验证**。

- [ ] 启动日志无 `Mixin apply failed`（重点确认 F26 `AttachmentRenderMixin` 修改后仍正常应用）；`core` 无平台 import；消息 ID 1028/1029 无编解码错误
- [ ] NBT 与默认值：`/cgcmoverrider gun info` 显示 `flashlight`/`flashlightAttachment`；`/cgcmoverrider gun flashlight on|off|toggle` 写入/切换 `Extras.Flashlight` 并输出 `[cgcmoverrider-debug] switch flashlight ...`；`defaultFlashlightState=true` 时未写键的枪械按开启处理（服务端），`false` 时默认关闭；`clear`/切换后装备与 HUD 状态同步
- [ ] 按键切换：主手为枪时按 `L` 触发 C2S 1028 并收到 S2C 1029；旁观、界面打开、切枪锁定、主手非枪时无请求/不崩溃；`K`/`I` 功能不受影响
- [ ] 触发与事件：触发 `ON_SWITCH_FLASHLIGHT` 技能（用 `skill trigger` 或切换按键），确认对应技能日志/动作执行；`FlashlightSwitchEvent` 订阅方可收到状态；`gun info` 与日志显示切换后的状态
- [ ] 渲染降级：第三人称可见灯头光点与暖白半透明光锥从 `flashlight` 节点发出，锥体随 `angle/range/luminance` 变化（视觉长度上限 32 格），第一人称光锥跟随枪体；无 `flashlight` 节点、节点不可见、`flashlight.enable=false`、NBT 关闭、非第一/第三人称、`enableRenderFunc=false` 或 Iris 阴影阶段不渲染且不崩溃
- [ ] 眩光覆盖层：第三人称观察开着手电筒的枪械且灯头面向镜头时屏幕出现眩光；打开界面（`screen != null`）或 `hideGui` 时不绘制；每帧/登出后队列清空无残留
- [ ] 生命周期与清理：切换物品/丢弃枪械/退出重进世界/登出后 `FlashlightClientState`、`FlashlightGlareOverlay`、`FlashlightLodRenderer` 缓存清空；资源重载后路径缓存不持有旧模型；无异常或内存泄漏（按已知限制，无后处理体积光/遮挡/真实照明）

### F23 瞄具夜视 / 热成像 / 单色（待测试）

> 需要客户端与服务端同时使用本分支构建；准备带 `extras.advanced_rendering: true` 及 `night_vision`/`thermal_imaging`/`monochrome` 的 SCOPE 配件（模型带 `ocular_scope`/`division` 等），以及可瞄准的枪械。全部仅完成编译与静态检查，**未运行时验证**。

- [ ] 启动日志无 `Mixin apply failed`（重点确认新增 `AttachmentModelRenderMixin` 成功注入 `_AttachmentModelRender.render/renderOcularAndDivision/renderDivisionOnly/renderDivision`）；`core` 无平台 import
- [ ] 配置与解析：`/cgcmoverrider gun info` 显示 `scopeAdvanced/nightVision/thermalImaging/monochrome`；`advanced_rendering` 缺省时按 `enableAdvancedRenderingByDefault` 生效（`true/false` 切换验证）；`enableRenderFunc=false` 时所有瞄具视觉状态为 false 且覆盖层不显示；无 SCOPE 配件时 `scopeAdvanced=false`
- [ ] NBT 覆盖：`/cgcmoverrider gun scope nightvision|thermal|monochrome on|off|clear` 写入/清除 `Extras.Override*` 并输出 `[cgcmoverrider-debug] gun scope override ...`；覆盖优先于配件配置（如配件 `night_vision=false` 时 override `on` 仍亮）；`clear` 恢复配件配置；重启/重新登录后覆盖值保留
- [ ] 窥具门控：仅第一人称、未隐藏 GUI（`hideGui=false`）、非旁观、非睡眠、相机为本地玩家、主手为启用了 scope 的瞄具且瞄准进度 > 0 时覆盖层出现；第三人称、停止瞄准、切枪、打开 GUI/隐藏 GUI、旁观、睡眠时不显示
- [ ] 视觉降级：热成像显示紫蓝染色圆面、夜视显示绿色染色圆面、单色显示灰色染色圆面（无真实去色/热成像/亮度提升）；圆面随瞄准进度由中心扩展并带外环；热成像/夜视优先于单色；切换模式无异常；覆盖层同时染色圆面内准心/HUD（已知限制）
- [ ] 状态接口：`ScopeLensComposition.isComposing()/isTrackingDraw()` 在瞄具镜片/准心渲染期间状态变化符合预期（可用调试 addon/日志验证）；`ScopeManager.lastScopeModel/lastScopeViewPath/lastProjectionMatrix/lastViewMatrix/lastCameraPos` 在开镜渲染/`AFTER_ENTITIES` 后更新；登出后重置
- [ ] 配置消费：`preloadScopeShaderResources=true` 进入世界日志出现一次 shader 资源不可用降级提示；`false` 时首次显示覆盖层才出现惰性初始化日志；`enableScopeShaderFlickerFix` 值被读取并写入日志（无 shader 历史，预期无视觉差异）
- [ ] 生命周期：退出世界/重新登录后 `ScopeManager`、`ScopeLensComposition`、`ScopeShaderSupport` 状态清理正常；资源重载后瞄具渲染正常；无 `ScopeVisionOverlay`/`AttachmentModelRenderMixin` 异常
