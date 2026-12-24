# F20 涂装系统

## 功能

- `PaintState`（15 维量化状态，NBT 读写）与 `PaintUpdate`（protocol record type 3）定义枪械/配件涂装参数及同步协议。
- 客户端渲染：`PaintCompositor`、`PaintConfig`、`PaintParameters`、`PaintPbr` 承载涂装材质合成与 PBR 参数。
- 资源与缓存：`PaintAttachmentMaterials`、`PaintAttachmentSelection`、`PaintBudget`、`PaintExternalOwners`、`PaintInput` / `PaintInputs`、`PaintMaterialKeys`、`PaintPreviewCache`、`PaintQueries`、`PaintResolver`、`PaintResources`、`PaintResidentTexture`、`PaintTexture`、`PaintTextureCache`。
- 涂装编辑器 GUI（`PaintButton` / `ColorPicker` / `EditorController` / `EditorPanel` / `Slider` / `Theme` / `Thumbnails`），接入改装界面 `MixinGunRefitScreen`；玩家涂装更新走 `PaintClient` / `PaintUpdateHandler`。
- 与 F27（改装界面）、F26（模型渲染）、F32（Iris PBR）联动；配置项 `PaintUiConfig`（F30）。

## TaCZ Arcana 源码

- `0common/src/main/java/group/taczexpands/common/paint/PaintState.java`、`PaintUpdate.java`。
- `client/src/main/java/group/taczexpands/client/paint/PaintClient.java`、`PaintCompositor.java`、`PaintConfig.java`、`PaintParameters.java`、`PaintPbr.java`。
- `client/src/main/java/group/taczexpands/client/render/paint/`：`PaintAttachmentMaterials`、`PaintAttachmentSelection`、`PaintBudget`、`PaintExternalOwners`、`PaintInput`、`PaintInputs`、`PaintMaterialKeys`、`PaintPreviewCache`、`PaintQueries`、`PaintResolver`、`PaintResources`、`PaintResidentTexture`、`PaintTexture`、`PaintTextureCache`。
- `client/src/main/java/group/taczexpands/client/gui/` 下的涂装编辑器组件（`PaintButton`、`ColorPicker`、`EditorController`、`EditorPanel`、`Slider`、`Theme`、`Thumbnails`）。
- `client/src/main/java/group/taczexpands/client/mixin/MixinGunRefitScreen.java`、`MixinInventory.java`、`client/.../mixin/` 涂装相关 Mixin。
- `server/src/main/java/group/taczexpands/server/paint/PaintUpdateHandler.java`。
- `client/src/main/java/group/taczexpands/client/compat/iris/IrisPaintPbr.java`（F32）。

## 当前状态

- 上游已实现；涂装是客户端重度渲染特性，涉及材质选择、纹理缓存、合成与 PBR，并与改装界面、库存切换和 Iris 光影兼容。
- 涂装状态通过 NBT/协议存储，服务端校验更新。
- 与 F26（模型 material 钩子）、F27（改装界面）强耦合。

## 能否接到 CGC

**结论：CGC 具备对应结构，可接入（待办），但渲染层需要按 CGC 静态烘焙/模板渲染体系重适配。**

依据：

- CGC 有模型渲染基础：`client/model/GunModelObject`、`AttachmentModelObject`、`BedrockPart`、`StaticBake`、`BakedMesh`、`_GunModelRender`、`_AttachmentModelRender`（`client/src/main/java/dev/xcolorful/customgun/client/model/`、`client/renderer/model/`），以及渲染管线注册 `ClientRenderRegistry` / `ClientPipelineModifierRegistry` / `PipelineModifier` / `RenderTypePipelineBake`（`client/init/registry/`、`client/api/`）。
- CGC 有 `IRenderLevelStageEvent`、`ISubmitCustomGeometryEvent` 与 `BakedSubmitNodeCollector` / 模板渲染；涂装材质需要在模型 bake/render 时按面替换材质/纹理，可能需要 Mixin CGC 模型渲染或扩展 `ModelObject` material 解析。
- 涂装数据与 NBT 协议、涂装编辑器逻辑（GUI 纯客户端）可迁移，编辑器可挂在 CGC 的改装界面 `GunRefitScreen` / GUI 事件上；玩家涂装更新使用 `INetworkAdapter` 或 CGC 数据同步。
- Iris PBR 部分见 F32（`IrisCompat` / `IrisCompat.registerRenderPipelines`）。
- 风险：CGC 的渲染已重构为静态烘焙/模板渲染，涂装的逐面材质合成与缓存需要深度接入烘焙流程；涂装与光影管线耦合；未做运行时验证。

## 当前实现状态（CGC 适配）

状态：🚧 部分完成（未做运行时验证）。分支记录见 [feature/paint-system](../branches/feature/paint-system.md)，游戏内测试项见根目录 [TESTING.md](../../TESTING.md)。

### 已实现

- **数据与 NBT**：`core/paint/PaintState`（15 维量化，`-1..65535`，v2 写入配件自定义标签 `Extras.Paint` 并保留 `Extras` 同级标签，默认状态移除 `Paint`，兼容读取 v1 12 项数组）；`GunKeys.GUN_UUID = "GunUUID"`、`GunExtrasNbt` 的读写/迁移辅助与 `PaintUuidService`（登录及主手 tick 分配 UUID，兼容迁移旧键 `Gun_UUID`）。
- **协议与服务端**：`core/paint/PaintUpdate`（type 3、protocol v2 字节布局）与 `core/network/message/C2SMessagePaintUpdate`（网络 ID 1030）；`PaintUpdateHandler` 校验 `enablePaintSystem`、选中槽位、枪械物品、枪械 UUID、`MODULE` 配件位置与标签存在性，写入 `Extras.Paint` 后经 `IGun#setAttachmentCustomDataTag` 持久化并同步物品栏；`ServerConfig.enablePaintSystem`（默认 `true`）经 `S2CMessageConfig` 同步到客户端 `RuntimeConfig.enablePaintSystem`。
- **指令与语言**：`/cgcmoverrider gun paint info|clear`，`gun info` 增加 `uuid` 与 `paint` 字段，更新 `[cgcmoverrider-debug]` 日志；中英文语言键已补。
- **客户端涂装合成**：`client/paint/PaintConfig`、`PaintParameters`、`PaintPbr`、`PaintCompositor` 迁入上游合成逻辑；`client/render/paint` 下的 `PaintInput`/`PaintInputs`（2 线程异步准备与 128 MiB 空闲预算）、`PaintResources`（从 `cgc_display/<guns|attachments>/<path>.json`、旧 `display/` 目录与 `paint_defaults/` 编译表面与 MODULE 配方）、`PaintTexture`/`PaintResidentTexture`/`PaintTextureCache`/`PaintPreviewCache`/`PaintBudget`/`PaintMaterialKeys`/`PaintResolver`/`PaintQueries`。
- **渲染接入**：扩展 F25 `GunItemRendererMixin`（普通贴图与 LOD 贴图解析），新增 `PaintAttachmentRenderMixin`（`AttachmentRender.renderAttachment` 普通/LOD 贴图重定向与上下文栈）与 `AssetsInstanceManagerPaintMixin`（CGC 客户端资源重建时清理/重载涂装资源）。
- **生命周期**：`PaintClient` 注册渲染帧预算回收、登录重载与登出清理；`ForgeClientOverriderSetup` 注册客户端事件。
- **涂装编辑器**：`PaintRefitEditor` 实现 F27 `PaintEditorEntry`，`PaintEditorController` 管理草稿、预览物品（复制枪械并在副本写入草稿标签）与延迟/关闭提交；`PaintEditorPanel`/`PaintButton`/`PaintColorPicker`/`PaintSlider`/`PaintTheme`/`PaintThumbnails` 迁入并移除 TaCZ 专属渲染依赖；`GunRefitScreenPaintMixin` 提供宿主组件增删、重建、指针释放与界面移除清理；布局/风格读取 `PaintUiConfig`（`LEFT`/`RIGHT`、`WORKSHOP`/`TACZ`）。

### 降级与未完成项（保留接口）

- 未新增任何 shader、贴图、模型或音频资源；涂装通过替换 CGC 现有静态烘焙 `RenderType` 的贴图实现，不创建独立 shader 管线。
- Iris PBR：原 `PaintIrisPbr` 占位已由 F32 的 `client/compat/iris/IrisPaintPbr` 替换，通过反射向 Oculus/Iris 注册 `PBRTextureLoader<PaintResidentTexture>`（需光影模组且契约匹配；未安装/不符时输出一次降级日志），原版管线不消费法线/高光贴图；详见 [F32](F32-iris-integration.md)。
- CGC 没有 TaCZ 的配件变体/槽位适配器与外部展示网格快照：`PaintAttachmentSelection` 仅枚举已安装/内置配件位置，`PaintAttachmentMaterials` 为轻量组合键，`PaintExternalOwners` 为空操作；独立 `AttachmentItemRenderer` 无枪械上下文，配件物品展示保持原贴图。
- 配件 LOD 独立表面要求配置 `paint.lod_mask`；缺失时保留原贴图并输出诊断日志。
- 编辑器未迁移 TaCZ 的属性示意图列，面板固定在 `PaintUiConfig` 左侧或右侧，并会隐藏被面板覆盖的改装界面组件；预览渲染改用 `RenderSystem`/`Lighting`/`ItemRenderer.renderStatic` 适配，预览效果需实机确认。
- 涂装配置直接读取资源 JSON 的 `paint` 字段与 `paint_defaults/`，未扩展 F01 的显示 POJO 字段。
- 全部运行时行为（Mixin 注入、贴图合成/上传、缓存回收、编辑器交互、网络同步、指令与配置）尚未验证。

