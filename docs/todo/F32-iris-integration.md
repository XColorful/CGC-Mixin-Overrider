# F32 Iris / 光影兼容

## 功能

- 渲染能力探测与契约：`RendererCapabilities`、`RendererCapabilitiesContract`、`RendererCapabilitiesPresence` 判定当前渲染环境（Iris/Embeddium/SBM 等）并选择兼容路径。
- Iris 兼容模块：`IrisCompat`、`IrisViewPipelines`、`IrisTerrainBindings`、`IrisPaintPbr`、`IrisSurfacePbr`、`IrisSurfacePipeline`、`ScopeShaderPipelines`、`FlashlightShaderState`。
- `MixinIris` / `MixinIrisApiV0Impl` 注入 Iris API，注册自定义管线/着色器状态；coremod `TACZExpandsClientMixinPlugin` 动态选择 Iris/SBM Mixin。
- 服务于 F20（涂装 PBR）、F21（屏幕 PBR）、F22（手电筒）、F23（瞄具后处理）。

## TaCZ Arcana 源码

- `client/src/main/java/group/taczexpands/client/compat/`：`RendererCapabilities.java`、`RendererCapabilitiesContract.java`、`RendererCapabilitiesPresence.java`。
- `client/src/main/java/group/taczexpands/client/compat/iris/`：`IrisCompat.java`、`IrisViewPipelines.java`、`IrisTerrainBindings.java`、`IrisPaintPbr.java`、`IrisSurfacePbr.java`、`IrisSurfacePipeline.java`、`ScopeShaderPipelines.java`、`FlashlightShaderState.java`。
- `client/src/main/java/group/taczexpands/client/mixin/`：`MixinIris.java`、`MixinIrisApiV0Impl.java` 等。
- `client/src/main/java/group/taczexpands/client/coremod/TACZExpandsClientMixinPlugin.java`（或同包 MixinPlugin 类）。

## 当前状态

- 上游已实现；通过反射/兼容层接入 Iris 自定义渲染管线与着色器状态，支持涂装/屏幕/手电筒/瞄具在光影下正确显示。
- 与 Arcana 自有渲染模块（F20–F23）深度绑定，能力探测决定是否启用高级渲染。

## 能否接到 CGC

**结论：CGC 具备对应结构，可接入（待办），但具体管线需随 F20–F23 一同设计并接入 CGC 的 Iris 兼容框架。**

依据：

- CGC 已有 Iris 兼容框架：`client/src/main/java/dev/xcolorful/customgun/client/compat/iris/IrisCompat.java`，提供 `IrisCompat.registerRenderPipelines` 等 hook；CGC 还有 `ClientRenderRegistry` / `ClientPipelineModifierRegistry` / `PipelineModifier` / `RenderTypePipelineBake` 与 `ClientModCompat`（`client/src/main/java/dev/xcolorful/customgun/client/compat/ClientModCompat.java`）用于模组兼容判定。
- Arcana 的 `RendererCapabilities` 探测思路可迁移，但需改为使用 CGC 的 `ClientModCompat` / 模组加载检测；Iris mixin 目标需按 CGC 使用的 Iris 版本与类结构调整。
- 涂装/屏幕/手电筒/瞄具各自需要注册自定义管线/着色器状态到 CGC 的 Iris 兼容钩子；注意 CGC 已有的 Iris 管线注册、深度/模板/手部重放等经验（多版本差异明显）。
- 风险：Iris 版本与 API 跨版本变化大，CGC 已在核心中处理自己的 Iris 兼容；Overrider 需确认 `IrisCompat` 是否为稳定公开 API 以及其注册时序；未做运行时验证。
