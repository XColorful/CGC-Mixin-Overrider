# F22 手电筒与体积光渲染

## 功能

- `Flashlight` 数据（`AttachmentExtraHolder.flashlight`）定义枪械/配件手电筒：颜色、亮度、范围、体积光参数、状态切换。
- 客户端渲染：`FlashlightData`、`TextureCache`、`FlashlightComposition`、`add/onRenderLevel/composite/renderHand`；发光体/眩光/LOD/视图/深度状态（`FlashlightDepthState`、`FlashlightDepthTarget`、`FlashlightEmitterRenderer`、`FlashlightGlareOverlay`、`FlashlightLodRenderer`、`FlashlightViews`）。
- 后处理 shader：`assets/taczexpands/shaders/program/flashlight.*` 与 `shaders/post/flashlight.json`；Embeddium 兼容（`FlashlightEmbeddium`）与 Iris 管线（`FlashlightShaderState`，见 F32）。
- 按键切换（`toggle_flashlight`、`ON_SWITCH_FLASHLIGHT`）、NBT 键 `FLASHLIGHT`、默认状态（`defaultLaserState` 相关配置）。
- 与 F01（数据）、F12/F14（技能/动作）、F26（模型渲染）、F32（光影）联动。

## TaCZ Arcana 源码

- `0common/src/main/java/group/taczexpands/common/data/Flashlight.java`、`AttachmentExtraHolder.java`。
- `client/src/main/java/group/taczexpands/client/render/flashlight/`：`FlashlightDepthState`、`FlashlightDepthTarget`、`FlashlightEmbeddium`、`FlashlightEmitterRenderer`、`FlashlightGlareOverlay`、`FlashlightLodRenderer`、`FlashlightViews`。
- `client/src/main/kotlin/group/taczexpands/client/render/Flashlight.kt`。
- `client/src/main/resources/assets/taczexpands/shaders/program/flashlight.*`、`client/src/main/resources/assets/taczexpands/shaders/post/flashlight.json`。
- `client/src/main/java/group/taczexpands/client/compat/iris/FlashlightShaderState.java`（F32）、`client/.../mixin/` 手电筒 chunk stage 相关 Mixin。
- `0common/src/main/kotlin/group/taczexpands/common/nbt/GunKeys.kt`、`server/.../skill/TriggerType.kt`。

## 当前状态

- 上游已实现；手电筒是 Arcana 独有的世界空间体积光渲染特性，包含 chunk 渲染阶段注入、深度预渲染、后处理合成与光影兼容。
- 依赖自定义 shader 资源与 Embeddium/Iris 兼容代码；状态通过 NBT 与网络同步。
- F32 仅提供 `client/compat/iris/FlashlightShaderState` 能力查询与降级原因（无深度视图/状态捕获），见 [F32](F32-iris-integration.md)。

## 能否接到 CGC

**结论：CGC 具备对应结构，可接入（待办），但渲染与后处理需要按 CGC 管线体系重适配。**

依据：

- CGC 有自定义渲染管线注册 `ClientRenderRegistry` / `ClientPipelineModifierRegistry` / `PipelineModifier` / `RenderTypePipelineBake` 与 `IRenderLevelStageEvent`、`ISubmitCustomGeometryEvent`、`ClientRenderHelper`、`ClientSetup.onConfigureMainRenderTarget`（`client/src/main/java/dev/xcolorful/customgun/client/`）；可承载手电筒深度/后处理与自定义几何。
- CGC 有 `IrisCompat` 与 `IrisCompat.registerRenderPipelines` 兼容钩子；Embeddium 兼容可参考 CGC 的模组兼容框架（`client/compat/ClientModCompat`）或按 Overrider 独立处理（F32）。
- 手电筒数据与切换逻辑可迁移；切换按键可注册 `CustomInputKey` 并接入 CGC 输入事件；状态 NBT/同步可复用 F01 数据与自定义网络包。
- 风险：体积光后处理需要稳定的深度缓冲与渲染时序，CGC 已重构为静态烘焙/模板渲染，且 1.20.1 与光影下深度缓冲行为不同（参考 CGC 光影手部/深度相关处理经验）；需 Mixin 世界渲染阶段；未做运行时验证。
