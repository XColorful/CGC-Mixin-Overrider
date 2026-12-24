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
