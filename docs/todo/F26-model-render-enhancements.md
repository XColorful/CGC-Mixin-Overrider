# F26 模型渲染增强与兼容钩子

## 功能

- 共面分离：`coplanarFaceSeparation` 与 `coplanarFaceSeparationNamespaces` 配置（F30）控制同面/重叠面偏移，避免模型面 z-fighting。
- 基岩模型/部件渲染钩子：扩展 TaCZ 基岩枪械/配件/弹药模型、部件、LOD、第一人称渲染（`MixinBedrock*`、`Mixin*Model*` 等）。
- 渲染覆盖：`BeamRendererOverride`、`ModelTranslateListenerOverride`（光束/模型位移覆盖）；弹药粒子、弹壳、枪口焰、弹药实体与子弹渲染 Mixin。
- 兼容 Armo 附加渲染的 `ClientConfig.enableRenderFunc`、`enableAdvancedBeamRendering`；第一人称枪模/手臂适配；与 F20（涂装材质）、F23（瞄具）、F32（光影）联动。

## TaCZ Arcana 源码

- `client/src/main/java/group/taczexpands/client/override/BeamRendererOverride.java`、`ModelTranslateListenerOverride.java`。
- `client/src/main/java/group/taczexpands/client/mixin/`：基岩模型/部件/弹药粒子/弹壳/枪口焰/实体渲染/第一人称相关 Mixin（如 `MixinGunModel*`、`MixinAttachmentModel*`、`MixinAmmo*`、`MixinEntityKineticBulletRenderer*`、`MixinMuzzleFlash*`、`MixinShell*` 等）。
- `client/src/main/java/group/taczexpands/client/config/ClientConfig.java`（`enableRenderFunc`、`coplanarFaceSeparation`、`coplanarFaceSeparationNamespaces`、`enableAdvancedBeamRendering`）。
- `client/src/main/java/group/taczexpands/client/render/` 其他渲染辅助类。

## 当前状态

- 上游已实现；大量 Mixin 针对 TaCZ 渲染类，覆盖模型部件、弹药与第一人称流程；共面分离与高级光束渲染为可配置项。
- 与 F20/F23/F27/F32 共享渲染管线与模型数据。
- 本分支（`feature/model-render-and-item-preview`，commit `15038f9`）已按 CGC 结构实现共面分离、模型/部件/立方体/多边形渲染钩子、`BeamRendererOverride`、`ModelTranslateListenerOverride`、枪口焰/弹壳/弹药实体/粒子挂接与第一人称/LOD 钩子；CGC 本体已有等价 `ModelTranslateListener`，覆盖类仅扩展变换钩子，无动画 `AmmoModelObject` 无对应目标；F20/F23/F32 仅留接口；未做运行时验证，详见 `docs/branches/feature/model-render-and-item-preview.md`。

## 能否接到 CGC

**结论：CGC 具备对应结构，可接入（待办），但 Mixin 目标需全部改到 CGC 模型/渲染类。**

依据：

- CGC 有自己的模型与渲染基础设施：`client/src/main/java/dev/xcolorful/customgun/client/model/`（`GunModelObject`、`AttachmentModelObject`、`AmmoModelObject`、`AnimatedModelObject`、`ModelObject`、`BedrockPart`、`BedrockCubeBox`、`BedrockCubePerFace`、`BedrockPolygon`、`FunctionalBedrockPart`、`StaticBake`、`BakedMesh`、`_GunModelRender`、`_AttachmentModelRender`）、`client/renderer/model/`（`BeamRender`、`AttachmentRender`、`HandRender`、`LefthandRender`、`RighthandRender`、`MuzzleFlashRender`、`ShellRender`、`TextRender`）、`core/src/main/java/dev/xcolorful/customgun/core/api/model/bedrock/`、`client/api/model/gun/GunModelType`、`client/api/renderer/item/IAnimateGeoItemRenderer`。
- 共面分离可在 CGC 模型解析/烘焙阶段（`BedrockPart` cube/面编译或 `_ModelLoader`）实现，无需 TaCZ 类；高级光束/枪口焰/弹壳/弹药渲染可在 CGC 对应 Renderer 上 Mixin 或通过 `ClientRenderRegistry`/`ClientPipelineModifierRegistry` 替换管线。
- 第一人称适配可参考 CGC 现有 `HandRender` / 第一人称盔甲渲染实现（CGC 已处理多版本第一人称渲染）。
- CGC 不使用 SimpleBedrockModel（SBM），任何依赖 SBM 模型/部件类的 Mixin 都需改为 CGC 自身 `BedrockPart` / `ModelObject`。
- 风险：CGC 渲染已重构为静态烘焙/模板渲染，部分旧 TaCZ 钩子（如 `ModelTranslateListener`）不存在对应物；与涂装/手电筒/光影叠加复杂；未做运行时验证。
