# TODO

CGC Mixin Overrider（上游基线：TaCZ Arcana，上游仓库 [Hamster-Baron/TACZ-Arcana](https://github.com/Hamster-Baron/TACZ-Arcana)，分支 `main`，提交 `238a9aa fix: update TacZ Addon compatibility`）功能统计与 CGC 接入评估。CGC 基线为 `Custom-Gun-Continued` `core1.20.1`（提交 `f0991ebbb`）。

上游 README 声明 Arcana 1.4.2 hotfix（Forge 1.20.1，依赖 TaCZ 1.2.0），`version.properties` 为 `VERSION_NAME=1.4`、`VERSION_INCREMENT=2`。仓库为多模块 Kotlin/Java 工程（`0common`、`client`、`server`、`0server-bukkit`、`loader`、`zHybrid`），公开源码不含受保护的 gunpack / skill pack 加载与保护组件。

状态说明：

- **⚠️ 待办**：尚未在 CGC Mixin Overrider 实现；CGC 侧具备对应结构，可通过 CGC 公开 API/事件或 Mixin CGC 内部实现接入。
- **🚧 部分完成**：核心数据解析与同步挂载已实现，部分资源管理/玩法消费暂缓，详见对应文档与分支记录。
- **✅ 已完成**：已在 CGC Mixin Overrider 实现。
- **✅ CGC 已内置**：CGC 本体已提供等价功能，无需迁移。
- **❌ 阻塞**：不能直接接到 CGC，已在文档中留下说明，暂不研究适配方式。
- **❌ 不适用**：仅服务于 TaCZ 版本 / 其他模组生态适配，不属于 CGC 迁移范围。

每个功能的详细说明、源码位置与接入判断见 `docs/todo/` 下对应文档。

## 枪包数据与玩法扩展

| 编号 | 功能 | 当前状态 | 简述 |
| --- | --- | --- | --- |
| F01 | [扩展枪包数据解析与同步](docs/todo/F01-extras-data-sync.md) | 🚧 部分完成 | `GunExtraHolder` / `AttachmentExtraHolder` / `BulletExtraHolder` 与索引元数据解析、原始 JSON 保留与 CGC 同步挂载已完成；`AMMO_DATA`、`RESISTANCE_TABLE_DATA` 资源管理与双端同步暂缓（详见文档与分支记录） |
| F02 | [模块配件与物品元数据](docs/todo/F02-module-attachment-and-item-metadata.md) | 🚧 部分完成 | 已通过 Mixin 注入 `MODULE` 配件分类、新增 misc/module 创造页、按 `misc` 过滤原分类创造页、按 `tooltip_hide_flags` 隐藏枪械 Tooltip 项；`hidden` 复用 CGC，预览字段与 Tooltip 定制已由 F27 消费，`gunpack_allow_attachments.json` 由 CGC modtags 等价能力替代 |
| F03 | [多弹种与临时切换弹药](docs/todo/F03-switch-ammo-types.md) | 🚧 部分完成 | 已实现 `ammo_types` / `switch_ammo_condition` 解析、多弹种切换与库存/归还、环形选弹界面与 `K` 键、弹丸数据/数量与 `OverrideBulletAmount`、脚本 API 与 `/cgcmoverrider gun` 指令；`hidden_attachment` / `trigger_base_ammo_reload_event` / `auto_model_control` 仅解析并发布事件，外部 `reference` 未接入，创造模式切弹补满弹匣与上游有差异，未做运行时验证 |
| F04 | [下挂枪械切换](docs/todo/F04-under-barrel-gun.md) | 🚧 部分完成 | 已实现 `under_barrel` 解析、独立 `UnderBarrelRoot` 状态与 `I` 键/指令切换、动作/配件数据路由、显示位置切换、`ignore_silencer`、客户端 `animation_lock_time` 动作锁定与脚本 API；切枪淡出/枪口焰、服务端动作锁与卸下握把自动清理未实现，未做运行时验证 |
| F05 | [枪械耐久与损坏](docs/todo/F05-gun-durability.md) | 🚧 部分完成 | 已完成服务端耐久/损坏概率/延迟移除/护盾联动与耐久触发器事件、客户端原版耐久条与剩余耐久 Tooltip；技能消费（F12/F14）与脚本写入（F11）待后续接入 |
| F06 | [瞄准抖动](docs/todo/F06-aim-shake.md) | 🚧 部分完成 | 已完成 `aim_shake` 客户端瞄准抖动、CGC 相机事件叠加、枪械/玩家 NBT 倍率读取、S2C 抖动网络同步与调试指令；NBT/脚本写入接口待 F11，服务端自动瞄准触发无需网络（按上游客户端计算） |
| F07 | [枪械护盾](docs/todo/F07-gun-shield.md) | 🚧 部分完成 | 已完成 `shield` 格挡条件、角度、威力上限与覆盖值、冷却、耐久扣除与斧破盾、原版/枪射物伤害拦截、Overrider 事件总线触发器；技能消费（F12/F14）、HUD/状态同步（F24）、完整耐久系统（F05）与穿透衰减（F08）待后续接入 |
| F08 | [子弹扩展弹道与命中效果](docs/todo/F08-bullet-ballistics-and-hit-effects.md) | 🚧 部分完成 | 已实现穿透/衰减、内联与全局抗性表、方块破坏/累积破坏、偏转、近炸引信、命中后延迟起爆、弹孔开关与子弹事件（`ON_BULLET_SPAWN/DISCARD/PENETRATE/DEFLECT/EXPLOSION_HURT/EXPLOSION_KILL`）；`block_table.reference` 外部 `RESISTANCE_TABLE_DATA` 仍随 F01 暂缓，`accumulate_damage` 沿上游在子弹流程中不关闭累积；未做运行时验证 |
| F09 | [导弹制导与锁定对抗](docs/todo/F09-missile-guidance-and-locking.md) | 🚧 部分完成 | 已实现 `core/missile/` 制导/锁定/干扰/近炸/爆炸与运行时状态、`ProjectileMissileMixin`、`S2CMessageMissileSync`（1023）/`C2SMessageMissileControl`（1024）、客户端 TV/无人机相机（复用 F17 远程相机与 F24 `TVOverlay`）、`ServerConfig` 干扰/雷达配置与 `/cgcmoverrider missile` 调试指令；客户端锁定目标/进度 HUD 同步未接入，未做运行时验证 |
| F10 | [抓钩弹与拉拽](docs/todo/F10-hook-projectile.md) | 🚧 部分完成 | 已实现 `HookData`/`HookType` 消费、实体与方块钩爪连接及拉拽（`pulling`/`chasing`/`converging`）、距离/视线/释放断开、S2C 同步、客户端绳索线框渲染、`ON_HOOK_*` 事件与调试指令；锁定字段消费（F14/F15）、第一人称枪口起点/飞行中绳索与按键释放待后续接入，未做运行时验证 |

## 技能、脚本与运行时状态

| 编号 | 功能 | 当前状态 | 简述 |
| --- | --- | --- | --- |
| F11 | [枪械脚本 API 与 NBT 属性修饰](docs/todo/F11-gun-script-api-and-nbt-modifiers.md) | 🚧 部分完成 | 已实现 `GunScriptApi` Common/Client/Server 扩展方法、`GunKeys` NBT 乘数（RPM/Aim/Reload/Bolt/Draw/JumpSpread/Recoil/Spread）、五项行为开关与计分板 getter/setter（复用 F30）；F12/F13/F14 钩子为预留接口，客户端浮点/字符串变量缓存待 F13，未做运行时验证 |
| F12 | [技能系统定义与触发](docs/todo/F12-skill-system.md) | 🚧 部分完成 | 已实现 YAML 技能/条件/动作配置与本地/资源包加载、重载事务与资源重载监听、TriggerType 与 CGC/Overrider 事件/信号/玩家 tick 触发、冷却/频率/保持检查/反向动作、SkillScheduler、动作子集（TriggerSignal/Message/RunCommand/Modify 子集/CancelSkill/Chain/Branch/Timer）与 `/cgcmoverrider skill` 指令、F11 钩子贯通；部分输入类触发（ON_ACTION_1..4/ON_WHEEL_SCROLL/FLASHLIGHT/LASER/AUTO_BURST 等）未接入来源，F14 完整动作库待后续，未运行时验证 |
| F13 | [条件系统与表达式引擎](docs/todo/F13-conditions-and-expressions.md) | 🚧 部分完成 | 已实现自包含 YAML 子集解析器、全部上游内置条件与命名条件组、自包含表达式求值器/变量/选择器/模板、表达式数据与实例、相机追踪 fallback 与求值作用域、ModInfoProvider/Forge 适配及 F11 parseExpression/storeLockingTarget 接入；未引入 EvalEx，表达式/部分变量与上游存在语法和语义差异，未运行时验证 |
| F14 | [技能动作库](docs/todo/F14-skill-actions.md) | 🚧 部分完成 | 已注册 40 个动作类型（含 ChainAction 别名）与完整 Modify 参数、上下文枪械/变量/基础伤害修改、1026/1027 网络消息及 `skill actions`/`skill trigger` 更新，联动 F03/F04/F08–F10/F15–F18/F24/F25/F28/F34；ParticleEmitter/ParticleUpdate（F19）、SetTexture 模型/配件覆盖（F23/F26）及 SudoAction Bind*/Hook 等保留解析并告警忽略；SetSurfaceCamera 已接入 F21 屏幕相机覆盖（表达式求值、selector/anchor、remove、服务端校验下发，未运行时验证） |
| F15 | [动作锁与输入/交互禁用](docs/todo/F15-action-lock-and-input-disable.md) | 🚧 部分完成 | 已实现 `ActionLockManager` 定时/状态/内部锁、`S2CActionLockState`（1006）revision 同步、客户端输入屏蔽与服务端丢弃/背包/交互拦截、`DisableItem` 物品冷却及 F11/F14/F16 接口；`MISSILE_FIRE` 仅保留枚举，F10 钩爪锁字段待消费，未做运行时验证 |
| F16 | [视角旋转限制与强制转向](docs/todo/F16-rotation-limits-and-force-rotation.md) | 🚧 部分完成 | 已实现 `RotationLimit`/`RotationMath`/`RotationSpec`/`ForceRotationSpec`、服务端 `RotationManager` 定时/状态限制与平滑强制转向、`S2CMessageRotationState`（1010）/`S2CMessageForceRotation`（1011）同步、客户端 `RotationController` 输入钳制与强制转向、F15 `ROTATE`/状态锁联动及 `/cgcmoverrider rotation` 调试指令；F12/F14 动作配置与技能触发仅提供接口未接入，未做运行时验证 |
| F17 | [镜头路径、远程相机与视角状态](docs/todo/F17-camera-path-and-view-state.md) | 🚧 部分完成 | 已实现 `CameraPath`/`CoordinateType`/`CameraInterpolation`、服务端 `CameraPathSession`/`CameraViewStateManager`/`CameraRaycastService` 与远程相机、`S2CMessageCameraPath`（1013）等 4 个网络包、客户端 `CameraManager` 路径插值（`CameraAccessMixin`）/远程相机/视角采样及 `/cgcmoverrider camera` 调试指令；F21 `SurfaceCamera` 屏幕相机与离屏画面已接入（F17 相机路径/远程相机不注入离屏画面，离屏 pass 跳过视角采样，避免互相污染）；F09 TV/无人机绑定与 F12/F14 `SetCamera` 动作未接入，未做运行时验证 |
| F18 | [自定义展示实体](docs/todo/F18-custom-display-entity.md) | 🚧 部分完成 | 已实现 `cgcmoverrider:custom_display` 实体注册、`SynchedEntityData` 参数同步、`CustomDisplayManager` 生成/更新/移除/tick/死亡/免疫表/观看者过滤委托、客户端 CGC 基岩模型/动画渲染与退化线框盒、`/cgcmoverrider display` 调试指令；Snowstorm 粒子受 F19 阻塞仅留 `CustomDisplayParticleHook` 接口，F12/F14 技能动作与 F08 弹道联动未接入，未做运行时验证 |

## 客户端视觉、音频与交互

| 编号 | 功能 | 当前状态 | 简述 |
| --- | --- | --- | --- |
| F19 | [Snowstorm 粒子特效同步](docs/todo/F19-snowstorm-particles.md) | ❌ 阻塞 | `S2CParticleEffect` 与 Snowstorm 粒子加载器；强依赖 SimpleBedrockModel 粒子运行时，CGC 不使用 SBM |
| F20 | [涂装系统](docs/todo/F20-paint-system.md) | 🚧 部分完成 | 已实现 `PaintState`（15 维 + NBT v1/v2）、`PaintUpdate`（type 3 / protocol v2）与 1030 `C2SMessagePaintUpdate`、服务端校验/写入与 `enablePaintSystem` 配置同步、`GunUUID` 生成/迁移、`PaintConfig`/`PaintParameters`/`PaintPbr`/`PaintCompositor`、资源/材质/贴图/预览缓存、枪械与配件普通/LOD 贴图解析（Mixin 接入 `GunItemRenderer`/`AttachmentRender`/`_AssetsInstanceManager`）、改装界面 `PaintEditorEntry` 涂装编辑器与 `/cgcmoverrider gun paint info\|clear`；受禁止新增 shader/美术资源与 CGC 结构限制，未实现配件变体/槽位适配器与外部展示快照、独立 shader 管线；Iris PBR 加载器由 F32 反射注册（需光影模组与光影包），预览/渲染未做运行时验证 |
| F21 | [屏幕画面与监控台系统](docs/todo/F21-surface-system.md) | 🚧 部分完成 | 已实现 `SurfaceConfig`/`SurfaceDefinition`/`SurfaceEngine`/`SurfaceFeed`、1.20.1 离屏相机画面与 HUD/模型面渲染、服务端 `SurfaceCameraService`/`S2CMessageSurfaceCamera`（1031）与 `/cgcmoverrider surface camera`、客户端 `/cgcmoverrider_surface reload\|stats\|clear`、F14 `SetSurfaceCamera` 动作与 `enableSurfaceSystem` 配置；Iris 光影下相机画面降级为纯色/HUD 回退（F32 已注册屏幕 PBR 自发光与纹理跟踪，辅助世界管线未实现），`night`/`thermal` 仅 HUD 染色近似，F19 粒子画面/F22 手电筒合成/配件变体未接入，AR 模型接管时不显示面，未做运行时验证 |
| F22 | [手电筒与体积光渲染](docs/todo/F22-flashlight-rendering.md) | 🚧 部分完成 | 已实现 `GunKeys.FLASHLIGHT`/`GunExtrasNbt` NBT 与默认值、服务端 `defaultFlashlightState` 配置、`FlashlightResolver`、`FlashlightService`（`ShooterGunModifierManager`/`broadcastChanges`/`ON_SWITCH_FLASHLIGHT`/`FlashlightSwitchEvent`）、1028 `C2SMessageToggleFlashlight` 与 1029 `S2CMessageFlashlightState`、`L` 键切换、`/cgcmoverrider gun flashlight on\|off\|toggle` 与 `gun info`、`FlashlightClientState`/`FlashlightData`/`FlashlightLodRenderer`/`FlashlightViews`、`FlashlightEmitterRenderer`（复用 `LaserBeamRenderState` 绘制灯头光点与分段加色锥体、视锥裁剪、视觉长度上限 32 格）、`FlashlightGlareOverlay` GUI 眩光；受禁止新增 shader/资源限制，未实现上游 `flashlight.fsh/vsh`、深度 FBO、`FlashlightComposition`、真实场景照明/遮挡与 Embeddium/Iris 管线（F32 仅保留手电筒 Iris 状态能力查询与降级说明），未做运行时验证 |
| F23 | [瞄具夜视 / 热成像 / 单色](docs/todo/F23-scope-night-vision-thermal.md) | 🚧 部分完成 | 已实现 `ScopeExtrasResolver`（`advanced_rendering` 回退 `enableAdvancedRenderingByDefault`、`Extras.Override*` NBT 优先级、`enableRenderFunc` 约束）、`ScopeVisibility` 第一人称/瞄准/镜片门控、`ScopeLensComposition` 与 `ScopeManager` 状态跟踪、新增 `AttachmentModelRenderMixin` 注入 `_AttachmentModelRender`、`ScopeShaderSupport` 消费 `ScopeShaderConfig`（降级日志）、`ScopeVisionOverlay` 屏幕中心圆形半透明染色（热成像紫蓝/夜视绿/单色灰）与 `/cgcmoverrider gun scope nightvision\|thermal\|monochrome on\|off\|clear`、`gun info` 字段；受禁止新增 shader/资源限制，未实现上游瞄具后处理/去色/热成像管线、flicker 修复与预加载实际效果（F32 仅保留瞄具 shader 管线能力查询与降级说明），未接入 F24 `GunContextManager`，未做运行时验证 |
| F24 | [附加 HUD 与状态覆盖层](docs/todo/F24-custom-hud-overlays.md) | 🚧 部分完成 | 已实现 `S2CAddHUD`/`S2CRemoveHUD` 等 7 个消息（1016–1022）、`HudManager`、`CustomHUDOverlay`、`VariableManager`/`VariableService`、`PapiManager`、`FlashOverlay`/`FrostbiteOverlay`/`TVOverlay`、`GunContextManager` 最小实现、枪械 HUD 扩展（`show_hud`、`hudAmmoFadeOut`、附加弹药图标、过热条）与 `DefaultGunHudMixin`、`/cgcmoverrider hud` 调试指令；`SelectAmmoScreen`（F03）与耐久条（F05）复用既有实现，F09 TV 数据源已接入，F13 表达式与 F23 `ScopeManager` 未接入（F27 物品预览已独立实现），未做运行时验证 |
| F25 | [动态音效与动画/声音钩子](docs/todo/F25-dynamic-sound-and-animation-hooks.md) | 🚧 部分完成 | 已实现 `DynamicSoundManager`/`DynamicSoundInstance`、`SoundPlayManagerMixin` 声音替换、`ObjectAnimationRunnerMixin`/`AnimationStateContextMixin`/`GunAnimationStateContextMixin` 动画与状态机钩子、`DefaultStateMachineReplacement`、`TextureOverrideResolver`、`S2CMessageDynamicSound`（1025）与 `/cgcmoverrider sound` 调试指令、登录兼容性/渲染提示；默认状态机不内置替代 Lua（仅 API/config 文件/资源包来源），`overrideTexture` 仅基模型静态覆盖，未做运行时验证 |
| F26 | [模型渲染增强与兼容钩子](docs/todo/F26-model-render-enhancements.md) | 🚧 部分完成 | 已实现共面分离（`CoplanarFaceLayers`/`CoplanarFaceSeparation` + `ClientResourceApiMixin`）、基岩模型/部件/立方体/多边形与第一人称/LOD 钩子（`ModelRenderHooks`）、`BeamRendererOverride`、`ModelTranslateListenerOverride`（CGC 已有等价监听，扩展变换钩子）、枪口焰下挂消音/弹壳当前弹种/弹药实体与粒子钩子及 14 个 Mixin；F20/F23/F32 仅留接口，弹药模型动画无对应目标，未做运行时验证 |
| F27 | [物品预览、提示框与改装界面扩展](docs/todo/F27-item-preview-tooltip-refit.md) | 🚧 部分完成 | 已实现 `ItemPreviewManager` 预览面板（无美术贴图纯色面板）与枪械/配件/弹药 `preview` 元数据展示、枪械 Tooltip 当前弹种/子弹数据/`OverrideBulletAmount`/`HideAmmoCount`/`OverrideAmmoCount`、配件与弹药 Tooltip 增强（`TooltipExtensionHelper` + 9 个 Mixin）、改装界面槽位偏移与 F20 `PaintEditorEntry` 入口（`RefitScreenExtensions`）、库存/切枪拦截（`PaintInteractionGuard` + `InventorySwapPaintMixin`/`MinecraftKeybindMixin`/`ScreenEvent.Opening`）；涂装编辑器本身由 F20 实现，预览未引入贴图，F23/F24 未额外耦合，未做运行时验证 |
| F28 | [冲刺与近战等状态扩展](docs/todo/F28-dash-and-melee-state.md) | 🚧 部分完成 | 已实现 `DashManager`/`DashInstance`（含持续时间、冷却与任意生物支持）、`MeleeHit`/`MeleeDamage`/`MeleeKill` 事件、趴下/倍率切换事件、致盲管理与 `hasLineOfSight`/`Mob#setTarget` 拦截及调试指令；F12/F14/F15 消费与粒子视野阻挡（F19）待后续接入，未做运行时验证 |
| F29 | [可视化方块破坏进度](docs/todo/F29-visual-break-progress.md) | ✅ 已完成 | 已实现服务端 `BreakProgressManager` / `BlockHolder` 累积破坏进度、`shouldDestroyBlock` 与抗性表联动、原版破坏裂纹协议（`ClientboundBlockDestructionPacket`）向区块跟踪玩家同步与 100 tick 衰减清理；未新增网络 ID，未做运行时验证 |

## 配置、工具与兼容

| 编号 | 功能 | 当前状态 | 简述 |
| --- | --- | --- | --- |
| F30 | [配置、服务端指令与计分板](docs/todo/F30-config-commands-scoreboard.md) | ✅ 已完成 | Client/Server/Preload/Runtime/PaintUi/ScopeShader 配置定义；`/cgcmoverrider` 的 `version` / `dump` / `signal` / `score` 指令；`DataStorage`、`PlayerExtras` 与 S2C 配置/数据同步及生命周期（部分配置消费与技能触发待 F12/F20/F22/F23/F26 接入） |
| F31 | [核心加载器与混合包构建](docs/todo/F31-coremod-loader-hybrid.md) | ❌ 不适用 | ASM coremod transformers、`ModLocator`、`zHybrid` 混合 jar 构建；面向 TaCZ 类结构 |
| F32 | [Iris / 光影兼容](docs/todo/F32-iris-integration.md) | 🚧 部分完成 | 已实现 `RendererCapabilitiesPresence`/`RendererCapabilitiesContract`/`RendererCapabilities`（CGC `ModInfoProvider` 模组探测 + Mixin 字节码契约，兼容 Oculus 1.7.0 与 Legacy 1.6.13 包布局）、`IrisCompat`/`IrisClientCompat`、反射注册 `IrisPaintPbr`/`IrisSurfacePbr`（`PBRTextureLoader`、纹理跟踪、LabPBR 自发光）、安装 `IrisSurfacePipeline` 为 F21 后端及 `IrisViewPipelines`/`IrisTerrainBindings`/`ScopeShaderPipelines`/`FlashlightShaderState` 降级能力查询与日志；受禁止新增 shader/深度资源与缺少稳定 API 限制，未实现辅助 Iris 世界管线切换、地形程序重绑定、瞄具后处理管线、手电筒深度视图及 `MixinIris`/coremod 插件（F21 光影下相机仍降级为纯色/HUD 回退，F22/F23 保持几何/染色近似），未做运行时验证 |
| F33 | [TaCZ 生态兼容](docs/todo/F33-tacz-ecosystem-compat.md) | ❌ 不适用 | TaCZ Addon / TaCZ Tweaks / SimpleBedrockModel / SuperbWarfare 兼容钩子 |
| F34 | [Bukkit / MythicMobs / PlaceholderAPI 集成](docs/todo/F34-bukkit-mythicmobs-placeholderapi.md) | ✅ 已完成 | 反射调用 MythicMobs 技能与 PlaceholderAPI 变量、Bukkit 环境探测 |
