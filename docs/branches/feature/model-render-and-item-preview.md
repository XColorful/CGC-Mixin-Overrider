# 分支处理记录：feature/model-render-and-item-preview

> 本文件保存 `feature/model-render-and-item-preview` 分支的处理记录、待测试项、测试状态与 PR 进度。
> 后续测试与 PR 进展请直接更新本文件，不要只留在对话记录中。
> 游戏内测试主清单见根目录 [TESTING.md](../../../TESTING.md)（可直接勾选）；本文件的测试项为分支备份记录。
> Wiki 位于 `docs/wiki/` 并已同步到本地 `../CGC-Mixin-Overrider.wiki/`（CC-BY-SA-4.0）。

## 基本信息

- 分支：`feature/model-render-and-item-preview`
- 基线：`be6f9bf Merge pull request #14 from XColorful/feature/skill-actions`
- 范围：`TODO.md` 中 F26 模型渲染增强与兼容钩子、F27 物品预览、提示框与改装界面扩展
- 提交：
  - `15038f9` feat: implement F26 model render enhancements
  - `e1103be` feat: implement F27 item preview, tooltips, and refit extensions
  - 本次文档提交：TODO / TESTING / docs/todo / 分支记录 / docs/wiki 同步
  - 本地 wiki 提交：`173f14c` wiki: document F26/F27 render config, preview metadata and tooltip extensions（`D:\Github\CGC-Mixin-Overrider.wiki`，仅本地提交未推送）
- 编译验证：执行 `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`
  - F26 实现后：`BUILD SUCCESSFUL in 27s`（首次因 `RenderOverrideHooks`/`AmmoParticleSpawnerMixin` 误 import `client.api.entity.IGunProjectile`，改为 `core.api.entity.IGunProjectile`，并移除不适用于构造器的 `@NeedHumanReview`/`@PureAiGenerated` 后通过）
  - F27 实现后：`BUILD SUCCESSFUL in 46s`；补齐 Tooltip Part 方法描述符后再次执行：`BUILD SUCCESSFUL in 23s`
  - 编译警告：10 条既有告警（`AttachmentCategoryMixin` 的 `@Shadow` 字段、`FMLJavaModLoadingContext.get()` 弃用、若干 `ResourceLocation` 构造器弃用），无本分支新增错误
  - `reobfJar` 产出的 `forge-compat/build/libs/cgcmoverrider-0.0.0-forge-1.20.1.jar` 已包含 F26/F27 新类与更新后的 `cgcmoverriderclient.mixins.json`（新增 14 + 9 个 Mixin）
- 运行时验证：未执行（未启动服务端/客户端，未做游戏内验证；下列行为均为静态实现与编译验证，需实机确认）
- 新增 AI 标记：`@PureAiGenerated` 228 处、`@NeedHumanReview` 228 处（F26 各 143 处 + F27 各 85 处；record 类型注解可用，构造器/record 次级构造器按注解 Target 未标注）
- 修改已有代码：
  - F26：`ClientConfig`（新增 `getEnableAdvancedBeamRendering()` / `getCoplanarFaceSeparation()` / `getCoplanarFaceSeparationNamespaces()` 安全读取）、`ClientResourceReloadHooks`（重载清理共面缓存）、`ForgeClientOverriderEvents`（登出清理共面缓存并重置光束状态）、`cgcmoverriderclient.mixins.json`（登记 14 个 Mixin）
  - F27：`IndexMetadata`（新增 `PreviewMetadata` 与 `getPreviewMetadata`）、`GunKeys`/`GunExtrasNbt`（新增隐藏/覆盖弹药数量键与 getter/setter）、`ClientOverriderEventHandlers`（客户端 tick 递减库存拦截计时）、`ForgeClientOverriderEvents`（`ScreenEvent.Render.Post` 接物品预览、`ScreenEvent.Opening` 拦截打开背包、登出清理 Tooltip 缓存与拦截状态）、`InventorySwapPaintMixin`（F15 既有 Mixin 增加库存拦截守卫条件）、`MinecraftKeybindMixin`（F15 既有 Mixin 增加背包/快捷栏/拾取键释放条件）、`cgcmoverriderclient.mixins.json`（登记 9 个 Mixin）、中英文语言文件
- 依赖与资产：无新增编译期/运行时依赖；未新增美术/音频二进制资产（预览面板使用纯色填充与边框绘制，不引入上游贴图）；未新增配置项（复用 F30 既有 `enableRenderFunc`、`enableAdvancedBeamRendering`、`coplanarFaceSeparation`、`coplanarFaceSeparationNamespaces`、`PaintUiConfig`）
- 网络消息 ID：未新增 ID（既有 1000–1027 不变）
- 待审查平台 API 使用：
  - `core` 未引入 Forge/NeoForge/Bukkit import；新代码使用的 Minecraft 原版 / CGC API：
    - F26：`BedrockModel`/`_GeometryModel`/`_Bone`/`_Cube`/`_Uv`/`_FaceUv`、`ModelObject`/`BedrockPart`/`FunctionalBedrockPart`/`BedrockCubeBox`/`BedrockCubePerFace`/`BedrockPolygon`/`IBedrockCube`、`GunModelObject`/`AttachmentModelObject`/`AmmoModelObject`/`AnimatedModelObject`、`BeamRender`/`_LaserDisplay`/`ClientRenderRegistry.LaserBeamRenderState`/`ClientRenderHelper`/`ClientRenderUtils`/`RenderConfig.ENABLE_LASER_FADE_OUT`、`IrisCompat.isRenderShadow`、`IAnimationListener`/`AnimationChannelType`、`FireSoundType`、`GunData`、`GunExtraAmmoResolver`/`GunUnderBarrelResolver`/`UnderBarrel`、`ClientAttachmentIndexInstance`/`ClientRenderDistance`、`HandRender`（仅参考，未修改）；原版：`PoseStack`、`RenderSystem.getModelViewMatrix`、`Minecraft.level.clip`/`ClipContext`/`Vec3`、`ItemDisplayContext`、`VertexConsumer`、`MultiBufferSource`、`OverlayTexture`
    - F27：`Screen`/`AbstractContainerScreen`/`Slot`/`GuiGraphics`（`fill`/`pose`）、`Font`（`split`/`width`/`drawInBatch`/`lineHeight`）、`PoseStack`/`Axis`/`Lighting`/`RenderSystem`（`enableScissor`/`disableScissor`/`enableBlend`/`blendFunc`/`setShaderTexture`/`setShaderColor`/`applyModelViewMatrix`）、`TextureAtlas.LOCATION_BLOCKS`、`ItemRenderer.renderStatic`、`OverlayTexture`、`ItemDisplayContext`、`Component.Serializer.fromJson`、`Window.getGuiScale/getHeight`；CGC API：`GunTooltip`/`AmmoBuilder`/`AmmoProperty`/`ModItems.AMMO`、`GunExtraAmmoResolver`/`ExtrasLookup`/`AttachmentExtraHolder`/`GunExtraAmmo`/`SwitchAmmoCondition`/`GunExtrasNbt`、`ClientGunTooltip`/`GunBaseInfoPart`/`GunStateInfoPart`、`ClientAttachmentTooltip`/`AttachmentBaseInfoPart`、`ClientAmmoTooltip`/`AmmoEnchantmentInfoPart`、`BaseTooltipContext`/`GunTooltipMask`/`AttachmentTooltipMask`/`AmmoTooltipMask`、`GunRefitScreen`/`AttachmentCategorySlot`/`InventoryAttachmentSlot`/`RefitUnloadButton`/`RefitTurnPageButton`/`RefitScreenTransformState`、`PaintUiConfig`
  - `forge-compat` 平台/事件/Mixin：
    - `ForgeClientOverriderEvents`：`ScreenEvent.Render.Post`（`getScreen`/`getGuiGraphics`）调用 `ItemPreviewManager.onScreenRenderPost`；`ScreenEvent.Opening` 在 `PaintInteractionGuard` 拦截期间对 `InventoryScreen` 调用 `setNewScreen(null)`
    - F26 新增 Mixin（`remap = false`，目标为 CGC 类）：`ClientResourceApiMixin`、`ModelObjectMixin`、`BedrockPartMixin`、`FunctionalBedrockPartMixin`、`BedrockCubeBoxMixin`、`BedrockCubePerFaceMixin`、`AnimatedModelObjectMixin`、`BeamRenderMixin`、`MuzzleFlashRenderMixin`、`ShellRenderMixin`、`GunProjectileRendererMixin`、`AmmoParticleSpawnerMixin`、`AttachmentRenderMixin`、`GunFirstPersonRenderMixin`
    - F27 新增 Mixin（`remap = false`，目标为 CGC 类）：`GunTooltipMixin`、`GunStateInfoPartMixin`、`GunBaseInfoPartMixin`、`ClientGunTooltipExtensionMixin`、`AttachmentBaseInfoPartMixin`、`ClientAttachmentTooltipExtensionMixin`、`AmmoEnchantmentInfoPartMixin`、`ClientAmmoTooltipExtensionMixin`、`GunRefitScreenExtensionMixin`；其中 `GunRefitScreenExtensionMixin` 按生产 Jar 中 CGC 重写原版方法后的 SRG 名 `m_7856_`（`init`）、`m_88315_`（`render`）、`m_7379_`（`onClose`）注入，其余 CGC 自定义方法使用原名；`GunStateInfoPart`/三个 Tooltip Part 的 `build`/`measureHeight` 注入使用完整方法描述符区分桥接重载
  - 上述 API 是否需要兼容封装请审查确认
- 推送状态：已推送 `feature/model-render-and-item-preview` 与本地 wiki
- PR：https://github.com/XColorful/CGC-Mixin-Overrider/pull/15（待审查）

## 提交记录

| 顺序 | commit | 编号 | 功能 | 主要新增/修改 |
| --- | --- | --- | --- | --- |
| 1 | `15038f9` | F26 | 模型渲染增强与兼容钩子 | `client/model/CoplanarFaceLayers`、`CoplanarFaceSeparation`；`client/render/BeamRendererOverride`；`client/render/hook/ModelRenderHooks`、`RenderOverrideHooks`；`client/animation/ModelTranslateListenerOverride`；`ClientConfig`、`ClientResourceReloadHooks`、`ForgeClientOverriderEvents`；14 个 `forgeclient/mixin/*Mixin`；`cgcmoverriderclient.mixins.json` |
| 2 | `e1103be` | F27 | 物品预览、提示框与改装界面扩展 | `client/gui/ItemPreviewManager`；`client/gui/tooltip/TooltipExtensionHelper`；`client/gui/refit/RefitScreenExtensions`、`PaintInteractionGuard`；`IndexMetadata`、`GunKeys`、`GunExtrasNbt`；`ClientOverriderEventHandlers`、`ForgeClientOverriderEvents`、`InventorySwapPaintMixin`、`MinecraftKeybindMixin`；9 个 `forgeclient/mixin/*Mixin`；`cgcmoverriderclient.mixins.json`、中英文语言文件 |
| 3 | 本次提交 | 文档 | F26/F27 状态、测试项与 Wiki | 更新 `TODO.md`、`docs/todo/F26-model-render-enhancements.md`、`docs/todo/F27-item-preview-tooltip-refit.md`、`TESTING.md`，新增本分支记录，更新 `docs/wiki/config/Configuration.md`、`docs/wiki/gunpack/Extras data.md` 并同步本地 wiki |

## 实现摘要

### F26 模型渲染增强与兼容钩子

- 配置读取：`ClientConfig` 增加 `getEnableAdvancedBeamRendering()`（默认 `true`）、`getCoplanarFaceSeparation()`（默认 `0.002`）、`getCoplanarFaceSeparationNamespaces()`（默认 `["tacz"]`，返回不可变副本）等安全读取方法，复用 F30 既有配置项。
- 共面分离：`CoplanarFaceLayers` 按轴对齐立方体包围盒两两比较共面冲突面并计算分层抬升量；`CoplanarFaceSeparation` 在 `ClientResourceApi.getBedrockModel(ResourceLocation)` 返回时按命名空间精确匹配与体积分层偏移 `_Cube` 的顶点/面 UV 边界，同一 POJO 用弱引用 Map 只处理一次；`clearCache()` 在资源重载与登出时清理。
- 模型渲染钩子：`ModelRenderHooks` 提供 `ModelRenderHook<T extends ModelObject>`（模型渲染/第一人称/LOD 前后回调，before 返回 `true` 可取消即时渲染）、`PartRenderHook<T extends BedrockPart>`（`render`/`renderStatus`/`renderGeometry` 前后）、`CubeRenderHook<T extends IBedrockCube>`、`PolygonRenderHook`；按运行时 `Class.isInstance` 匹配，异常捕获并只告警一次。`RenderOverrideHooks` 提供 `ProjectileRenderHook` 与 `AmmoParticleHook`（before 返回 `true` 取消）。
- 渲染覆盖与接入：
  - `BeamRendererOverride` 在 `enableRenderFunc && enableAdvancedBeamRendering` 时接管 CGC `BeamRender.render`，保留光束四边形/颜色/宽长/淡出，第一人称用 `Minecraft.level.clip` 截断并绘制光点；世界变换使用当前模型视图矩阵逆与相机位置。`BeamRenderMixin` 在 HEAD 调用并取消原渲染。
  - `ModelTranslateListenerOverride` 实现 CGC `IAnimationListener`，保留 CGC `ModelTranslateListener` 位移语义并开放 `TranslateTransformer`；`AnimatedModelObjectMixin` 在 `supplyListeners` 返回时将 CGC 位移监听器替换为覆盖实现。
  - `MuzzleFlashRenderMixin` 在下挂模式且 `under_barrel.ignoreSilencer` 为真时取消消音对枪口焰的抑制；`ShellRenderMixin` 按当前弹种 ID 选择抛壳模型；`GunProjectileRendererMixin` 接入弹药实体/曳光弹渲染钩子；`AmmoParticleSpawnerMixin` 接入弹药粒子取消钩子。
  - `AttachmentRenderMixin` 在第一人称/LOD 阶段分发模型钩子；`GunFirstPersonRenderMixin` 在 `GunItemRenderer.renderFirstPerson` 前后分发第一人称模型钩子；`ModelObjectMixin`、`BedrockPartMixin`、`FunctionalBedrockPartMixin`、`BedrockCubeBoxMixin`、`BedrockCubePerFaceMixin` 分发模型/部件/立方体/多边形钩子。
- 生命周期：`ClientResourceReloadHooks.apply` 与 `ForgeClientOverriderEvents.onLoggingOut` 清理共面缓存；登出同时 `BeamRendererOverride.reset()`。`enableRenderFunc` 门控弹药渲染钩子、枪口焰与光束；`HandRender` 保持 CGC 原实现仅作为第一人称适配参考。
- 联动预留：`ModelRenderHooks` 与 `RenderOverrideHooks` 供 F20/F23/F32 等接入，不包含这些功能的实际实现。

### F27 物品预览、提示框与改装界面扩展

- 预览元数据：`IndexMetadata` 新增 `PreviewMetadata` 与 `getPreviewMetadata(ItemStack)`，按枪械 → 配件 → 弹药顺序读取 F01/F02 解析的 `preview`/`preview_scale`/`preview_offset_x/y/z`/`preview_title`/`preview_detail`。
- 物品预览：`ItemPreviewManager.onScreenRenderPost` 在容器界面中读取鼠标悬停槽位物品（`getSlotUnderMouse`），按元数据在界面左侧绘制 134×210 面板；无美术贴图时使用纯色背景、边框与分隔线；模型窗口 128×63、8 秒旋转周期、俯仰 15°、使用元数据缩放与三轴偏移，调用 `ItemRenderer.renderStatic(FIXED)` 并通过 `RenderSystem` 剪刀矩形限制窗口；标题/详情支持 JSON Component、翻译键回退与缺失提示文本，按 0.75/0.5 缩放和 122 像素物理宽度换行。平台事件由 `ForgeClientOverriderEvents.onScreenRenderPost` 转发。
- Tooltip 扩展：
  - `GunTooltipMixin` 在 `GunTooltip.fromItem` 返回时按 `GunExtraAmmoResolver.getCurrentAmmoId(gunItem)` 重建弹药物品，使枪械 Tooltip 的弹药名与弹药 Tooltip 跟随当前弹种。
  - `GunBaseInfoPartMixin` / `ClientGunTooltipExtensionMixin` 复用 `TooltipExtensionHelper` 显示当前弹丸数据（`displayDamage`、`bulletSplitAmount`/`OverrideBulletAmount`、`bulletSpeed`、`pierceCount`、`isFireAspect`）。
  - `GunStateInfoPartMixin` 支持新扩展 NBT 键 `Extras.HideAmmoCount`（隐藏弹药数量）与 `Extras.OverrideAmmoCount`（覆盖显示值；NORMAL 格式保留 `/上限` 后缀，非 NORMAL 格式直接显示覆盖值）。
  - `AttachmentBaseInfoPartMixin` / `ClientAttachmentTooltipExtensionMixin` 显示配件 `extras.ammo_types` 与 `switch_ammo_condition`；`AmmoEnchantmentInfoPartMixin` / `ClientAmmoTooltipExtensionMixin` 显示弹药数量、等级（>0 时）、最大堆叠、无限供弹与全类型弹药状态。
  - `TooltipExtensionHelper` 以 `WeakHashMap` 按 Context 缓存分行文本，按 BASE_INFO / ENCHANTMENT_INFO 起始 Y 渲染；`tooltip_hide_flags` 继续由 F02 既有 `ClientGunTooltipContextMixin` 处理，未重复实现。
- 改装界面扩展：`RefitScreenExtensions` 提供 `SlotOffset`、`SlotOffsetProvider`（按配件分类/背包槽位叠加按钮偏移）与 `PaintEditorEntry`（`onRefitInit/onRefitRender/beforeRefit/onRefitClose`，F20 涂装编辑器入口预留）；暴露 `PaintUiConfig` 的布局/风格只读代理。`GunRefitScreenExtensionMixin` 在改装界面 `init` 后应用偏移并通知入口，在 `render` 末尾通知渲染钩子，在安装/卸载按钮触发前通知 `beforeRefit`，在 `onClose` 通知关闭钩子。
- 库存/切枪拦截：`PaintInteractionGuard` 提供可计时 `cancelInventory(ticks)` 与每 tick 递减/重置；`InventorySwapPaintMixin`、`MinecraftKeybindMixin` 在计时内拦截滚轮切槽与背包/拾取/副手/快捷栏按键；`ForgeClientOverriderEvents.onScreenOpening` 在计时内取消打开 `InventoryScreen`；`ClientOverriderEventHandlers` 客户端 tick 递减计时，登出时重置。
- 联动：F02 的 `MODULE` 分类对齐与 `tooltip_hide_flags` 保持原实现；F20 仅预留入口，F23/F24 未在 F27 内额外耦合（各自功能仍待实现）。

## 暂缓与限制

- 运行时行为全部未验证（未启动客户端/服务端，未实机测试 Mixin 应用、模型渲染、光束、Tooltip 排版、预览模型、改装界面偏移或库存拦截）。
- 通用：`cgcmoverriderclient.mixins.json` 新增 F26 14 个与 F27 9 个 Mixin，`defaultRequire = 1`；CGC 类方法签名/方法名变化会导致启动失败，需实机确认无 `Mixin apply failed`。`GunRefitScreenExtensionMixin` 使用生产 Jar 的 SRG 名称（`m_7856_`/`m_88315_`/`m_7379_`），不适用于仍使用官方方法名的开发运行时。
- F26：
  - 共面分离只在 `ClientResourceApi.getBedrockModel` 入口执行，其他直接构造/加载 `BedrockModel` 的路径不覆盖；盒型 UV 跨整数像素时跳过该面；配置修改需资源重载后生效（缓存按 POJO 弱引用保留）；命名空间精确匹配默认 `tacz`，其他命名空间需显式配置。
  - `ModelRenderHooks` 在静态烘焙路径的状态段/几何段分别触发对应回调，修改节点状态的回调需幂等；`before` 取消仅对即时渲染入口有效，静态烘焙路径可能仍继续几何渲染。
  - `BeamRendererOverride` 使用 `RenderSystem.getModelViewMatrix()` 逆与相机位置而非上游事件缓存矩阵；第一人称射线使用方块 clip，不包含实体命中；`BeamRenderAR` 的 stub 渲染被绕过；`enableRenderFunc`/`enableAdvancedBeamRendering` 关闭时回退 CGC 原渲染；Iris 阴影阶段与无第一人称手臂收集器时跳过。
  - `ModelTranslateListenerOverride`：CGC 本体已有 `ModelTranslateListener`，覆盖实现仅增加扩展变换；CGC 的 `AmmoModelObject` 不继承 `AnimatedModelObject`，因此上游面向弹药模型的位移监听覆盖无对应目标，弹药模型位移钩子未接入。
  - `AttachmentRenderMixin` 入口 pose 尚未执行 `translate(0, -1.5, 0)`，LOD 判定与 CGC 采用相同策略但回调参数/位置需实测；`GunFirstPersonRenderMixin` 传入 `OverlayTexture.NO_OVERLAY`；`HandRender` 未改动，第一人称手臂沿用 CGC。
  - F20/F23/F32 仅提供接口/钩子，未实现涂装材质、瞄具后处理或 Iris 管线接入；未新增调试指令（钩子需通过 Java API/测试 addon 验证）。
- F27：
  - 预览面板未引入上游 `preview_back.png`/`preview_front.png` 贴图，改为纯色面板；模型窗口使用 `RenderSystem` 原始剪刀与 `RenderSystem.applyModelViewMatrix()`，在 GUI 缩放、光影或 CGC 静态烘焙渲染路径下的变换/裁剪需实机确认；模型随时间旋转，无动画/装备槽渲染配置；`preview_title`/`preview_detail` 缺失时显示 `No description`，非 JSON 文本按翻译键回退；面板位置沿用上游 `guiLeft - 136, guiTop - 50`，小屏幕或极窄窗口可能超出屏幕。
  - 枪械 Tooltip 的自定义子弹数据行依赖 CGC 空 `GunBaseInfoPart`，仅显示核心字段（伤害、弹丸数/覆盖、弹速、穿透、点火）；`HideAmmoCount` 与 `OverrideAmmoCount` 为本分支新增的 `Extras` NBT 扩展键（上游无对应键），覆盖值在 PERCENT 显示模式下直接显示整数文本（CGC `GunStateInfoPart` 不暴露百分比上限）；隐藏弹药数量时 CGC 已执行的最大宽度扩展不会被撤销，可能保留少量空白宽度；隐藏/覆盖发生在 CGC `build` 之后，若 `tooltip_hide_flags` 隐藏 STATE_INFO 则整个部分不渲染。
  - 配件/弹药扩展行仅在对应 CGC Part 可见时计入高度与渲染；文本换行宽度固定 190，与其他扩展模组注入同一 Part 时可能重叠；`tooltip_hide_flags` 仍仅支持枪械（沿用 F02）。
  - 改装界面槽位偏移对分类按钮、背包配件槽位及卸载/翻页按钮生效；偏移基于已创建控件坐标累加，若其他模组在 `init` 后再次重建控件需自行重新应用；F20 涂装编辑器未实现，仅提供 `PaintEditorEntry` 回调与 `PaintUiConfig` 代理，未接入实际的涂装状态/部件事件。
  - `PaintInteractionGuard` 为客户端计时器，仅拦截滚轮切槽、背包/拾取/副手/快捷栏按键与打开 `InventoryScreen`，不拦截其他容器界面（如箱子）或服务端行为；计时需由 F20 或调用方设置，当前无按键/指令触发；`onScreenOpening` 仅处理原版 `InventoryScreen`。
  - 与 F23（瞄具）/F24（HUD）没有新增渲染/数据耦合；两者待后续功能接入。预览与 Tooltip 扩展均未新增网络消息。

## 待测试项与测试状态

> 状态说明：`[ ]` 未测试 / 待测试；`[x]` 已测试通过；`[!]` 测试失败（请在条目下附现象）。
> 以下测试项同时写入根目录 `TESTING.md` 的 `## 当前测试`，通过后从根清单移除并归档到本节。

### F26 模型渲染增强与兼容钩子（待测试）

> 需要客户端与服务端同时使用本分支构建；建议准备带重合面模型、激光/下挂枪、多弹种与动画的枪包。模型/光束/粒子钩子无调试指令，可用测试 addon 或 Java 调用注册后观察，全部仅完成编译与静态检查，**未运行时验证**。

- [ ] 启动日志无 `Mixin apply failed`（尤其 F26 新增 14 个 Mixin：`ClientResourceApiMixin`、`ModelObjectMixin`、`BedrockPartMixin`、`FunctionalBedrockPartMixin`、`BedrockCubeBoxMixin`、`BedrockCubePerFaceMixin`、`AnimatedModelObjectMixin`、`BeamRenderMixin`、`MuzzleFlashRenderMixin`、`ShellRenderMixin`、`GunProjectileRendererMixin`、`AttachmentRenderMixin`、`GunFirstPersonRenderMixin`）；`core` 无平台 import
- [ ] 共面分离：准备命名空间为 `tacz` 且含重合面的模型，默认 `coplanarFaceSeparation=0.002` 时重合面不再 z-fighting/闪烁；将 `coplanarFaceSeparation` 设为 `0` 或从 `coplanarFaceSeparationNamespaces` 移除该命名空间并执行资源重载后恢复原渲染，无崩溃；非目标命名空间模型不受影响
- [ ] 模型/部件钩子：通过测试 addon 注册 `ModelRenderHooks` 的模型/部件/立方体/多边形钩子，确认渲染前/后与 `renderStatus`/`renderGeometry` 回调按模型与部件实际类型触发；模型/部件 `before` 返回 `true` 时即时渲染被取消；回调抛异常时仅告警一次且游戏不崩溃
- [ ] 第一人称与 LOD：注册第一人称/LOD 钩子后，持枪第一人称与远距离低模渲染分别触发对应回调且不重复；`GunFirstPersonRenderMixin` 与 `AttachmentRenderMixin` 参数/调用顺序稳定，手部与枪模位置不偏移
- [ ] 光束渲染覆盖：主手激光枪在 `enableRenderFunc=true` 且 `enableAdvancedBeamRendering=true` 时显示光束（颜色/长度/宽度与枪包一致，淡出开启时末端透明）；第一人称对准方块时按命中点截断并出现光点；关闭任一配置或 Iris 阴影阶段回退 CGC 原渲染；退出世界后 `BeamRendererOverride.reset()` 无残留状态
- [ ] 位移监听覆盖：注册 `ModelTranslateListenerOverride.TranslateTransformer` 后，带动画模型位移通道值可被修改且默认行为与 CGC `ModelTranslateListener` 一致；transform 抛异常只告警一次；无动画弹药模型不触发（已知限制）
- [ ] 枪口焰与弹壳：安装消音器且下挂打开 `under_barrel.ignore_silencer` 时下挂开火仍显示枪口焰；`ignore_silencer=false` 时保持抑制；切换到 `extras.ammo_types` 中另一弹种后抛壳模型使用当前弹种对应模型
- [ ] 弹药实体/粒子钩子：通过测试 addon 注册 `RenderOverrideHooks.ProjectileRenderHook` 与 `AmmoParticleHook`，确认弹药实体渲染 before 返回 `true` 可取消原始渲染、after 被调用，弹药粒子 before 返回 `true` 可阻止粒子生成；`enableRenderFunc=false` 时所有覆盖/钩子回退原行为
- [ ] 资源重载与登出：重载资源包后共面分离缓存重建（重合面仍正确分离）；登出/重新进入世界后共面缓存与光束状态清理正常

### F27 物品预览、提示框与改装界面扩展（待测试）

> 需要客户端与服务端同时使用本分支构建；建议准备含 `preview`/`preview_scale`/`preview_offset_*`/`preview_title`/`preview_detail` 的枪械、配件、弹药索引与含 `extras.ammo_types`、`switch_ammo_condition` 的配件。槽位偏移/涂装入口/库存拦截通过测试 addon 或后续 F20 接入触发，全部仅完成编译与静态检查，**未运行时验证**。

- [ ] 启动日志无 `Mixin apply failed`（尤其 F27 新增 9 个 Mixin：`GunTooltipMixin`、`GunStateInfoPartMixin`、`GunBaseInfoPartMixin`、`ClientGunTooltipExtensionMixin`、`AttachmentBaseInfoPartMixin`、`ClientAttachmentTooltipExtensionMixin`、`AmmoEnchantmentInfoPartMixin`、`ClientAmmoTooltipExtensionMixin`、`GunRefitScreenExtensionMixin`）；无网络消息 ID 变更/解码错误；`core` 无平台 import
- [ ] 物品预览面板：在创造/背包/容器界面悬停开启 `preview: true` 的枪械、配件、弹药槽位，左侧显示纯色 134×210 面板、标题 `Preview`（中文 `预览`）与旋转模型；模型按 `preview_scale` 缩放、按 `preview_offset_x/y/z` 偏移，超出 128×63 模型窗口的部分被裁剪；未设置 `preview: true` 或悬停空槽位不显示面板
- [ ] 预览标题/详情：`preview_title`/`preview_detail` 为 JSON Component 时按缩放 0.75/0.5 与 122 像素物理宽度换行显示；非 JSON 字符串按翻译键显示；缺失详情显示 `No description`（中文 `暂无描述`）；长文本不溢出面板；关闭界面/断开世界无渲染残留或异常
- [ ] 枪械 Tooltip 当前弹种：为枪械配置 `extras.ammo_types` 并用指令/按键切换到另一弹种，悬停 Tooltip 的弹药名称与弹药图标/物品显示当前弹种而非默认弹种
- [ ] 枪械 Tooltip 子弹数据：枪械 Tooltip 的 `BASE_INFO` 显示当前弹种 `_BulletData` 的伤害、弹丸数、弹速、穿透与点火（若启用）；写入 `Extras.OverrideBulletAmount`（如 `7`）后弹丸数显示 `7`，移除后恢复 `bulletSplitAmount`；`tooltip_hide_flags: ["base_info"]` 时整个基础信息不显示且无多余高度
- [ ] 弹药数量隐藏/覆盖：枪械写入 `Extras.HideAmmoCount: true` 后 Tooltip 不显示弹药数量；写入 `Extras.OverrideAmmoCount: 12`（NORMAL 显示）显示 `12/上限`；移除键值或设为负数后恢复；`tooltip_hide_flags` 其他 F02 隐藏项仍生效
- [ ] 配件 Tooltip：含 `extras.ammo_types` 或 `switch_ammo_condition` 的配件 Tooltip 在 `BASE_INFO` 显示可用弹种列表与切弹条件；无相关 extras 的配件不增加空行/空白高度
- [ ] 弹药 Tooltip：弹药 Tooltip 在 `ENCHANTMENT_INFO` 显示弹药数量、等级（>0 时）、最大堆叠；设置无限供弹/全类型弹药 NBT 后显示对应文本，移除后恢复；无异常或文本重叠
- [ ] 改装界面槽位偏移与入口：通过测试 addon 注册 `RefitScreenExtensions.SlotOffsetProvider`（如分类/背包槽位 x/y 偏移）后打开改装界面，分类按钮、配件列表、卸载/翻页按钮按偏移显示且点击区域跟随；关闭重开/切换分类偏移不累积；注册 `PaintEditorEntry` 后 `init`、`render`、安装/卸载前、`onClose` 回调按顺序触发；`getPaintEditorLayout/Style` 返回 `PaintUiConfig` 值；F02 `MODULE` 分类对齐不回归
- [ ] 库存/切枪拦截：在测试 addon 或 F20 中调用 `PaintInteractionGuard.cancelInventory(20)` 后，滚轮切换快捷栏、背包键、拾取键、副手键与快捷栏数字键被拦截，打开 `InventoryScreen` 被取消；约 20 tick 后自动恢复；退出世界/重新登录后计时清零且行为恢复；普通箱子等非 `InventoryScreen` 容器不被该 Opening 拦截（已知范围）
