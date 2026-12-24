# F21 屏幕画面与监控台系统

## 功能

- `SurfaceDefinition` / `SurfaceConfig` / `SurfaceEngine` / `SurfaceFeed` 定义屏幕画面：可显示远程相机画面（监控台）、HUD 信息、材质与面数据。
- 渲染组件：`FaceRenderer`、`SurfaceRenderer`、`SurfaceVertexConsumer`、`SurfaceRenderState`、`SurfaceResources`、`SurfaceMaterial`、`SurfaceFace`、`SurfaceBoneAnchor`、`SurfaceBackend`、`SurfaceHud`、`HudRouting`、`ModelTargets`、`CanvasFit`。
- 相机画面源：`SurfaceCamera` / `SurfaceOverride` / `SurfacePose` / `SurfaceUpdate`（与 F17 联动）。
- `SurfaceCommand` 指令、`SurfaceClient` 生命周期；Iris PBR（`IrisSurfacePbr` / `IrisSurfacePipeline` / `IrisTerrainBindings`，见 F32）。
- 与 F17（相机）、F19（Snowstorm 粒子，部分画面可能引用）、F20（涂装 PBR）联动。

## TaCZ Arcana 源码

- `client/src/main/java/group/taczexpands/client/render/surface/`：`CanvasFit`、`FaceRenderer`、`HudRouting`、`ModelTargets`、`SurfaceBackend`、`SurfaceBoneAnchor`、`SurfaceCamera`、`SurfaceOverride`、`SurfacePose`、`SurfaceUpdate`、`SurfaceConfig`、`SurfaceDefinition`、`SurfaceEngine`、`SurfaceFace`、`SurfaceFeed`、`SurfaceHud`、`SurfaceMaterial`、`SurfaceRenderState`、`SurfaceRenderer`、`SurfaceResources`、`SurfaceVertexConsumer`。
- `client/src/main/java/group/taczexpands/client/render/surface/SurfaceClient.java`、`SurfaceCommand.java`。
- `server/src/main/kotlin/group/taczexpands/server/util/CameraViewStateManager.kt`。
- `server/src/main/kotlin/group/taczexpands/server/config/action/SetSurfaceCamera.kt`。

## 当前状态

- 上游已实现；屏幕画面系统是 Arcana 独有的渲染与相机合成子系统，负责把任意相机画面/HUD/模型面渲染到屏幕实体/模型表面。
- 依赖 F17 相机、CGC/Arcana 渲染管线及 Iris 管线（F32）；配置/指令在客户端/服务端均有涉及。
- 与涂装 PBR 共享材质/管线思路。

## 能否接到 CGC

**结论：CGC 具备对应结构，可接入（待办），但需要按 CGC 渲染基础设施重写渲染后端。**

依据：

- CGC 具备自定义渲染注册与渲染阶段事件：`ClientRenderRegistry`、`ClientPipelineModifierRegistry`、`PipelineModifier`、`RenderTypePipelineBake`（`client/src/main/java/dev/xcolorful/customgun/client/init/registry/`）、`IRenderLevelStageEvent`、`ISubmitCustomGeometryEvent`、`ClientRenderHelper`、`BakedSubmitNodeCollector`、`ClientSetup.onConfigureMainRenderTarget`；可实现屏幕画面的离屏渲染/纹理合成与几何绘制。
- CGC 模型系统（`client/model/BedrockPart`、`ModelObject`、`BoneAnchor` 等）可提供屏幕附着骨骼/面（`SurfaceBoneAnchor`、`SurfaceFace` 可迁移）。
- 相机画面源依赖 F17；Iris 管线见 F32；HUD 路由 `SurfaceHud` 需要与 CGC `ClientOverlayRegistry` / `ClientRenderRegistry` 协调。
- 风险：屏幕画面涉及离屏 framebuffer、后期管线与模板渲染，CGC 已重构为静态烘焙/模板渲染，渲染后端需重新设计；跨版本/光影兼容性未验证。
