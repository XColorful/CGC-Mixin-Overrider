# F23 瞄具夜视 / 热成像 / 单色

## 功能

- 配件通过 `AttachmentExtraHolder` 的 `advanced_rendering`、`thermal_imaging`、`monochrome`、`night_vision` 定义瞄具高级渲染效果。
- 客户端描镜后处理：`ScopeLensComposition`、`ScopeVisibility`、热成像/夜视/单色 shader 与 Mixin（`ScopeLens*` / `Thermal*`）；NBT 覆盖键 `OVERRIDE_THERMAL_IMAGING`、`OVERRIDE_NIGHT_VISION`、`OVERRIDE_MONOCHROME`、`OVERRIDE_TEXTURE`。
- 配置：`ScopeShaderConfig`（`enableScopeShaderFlickerFix`、`preloadScopeShaderResources`，见 F30）与 `ClientConfig` 的 `enableAdvancedRenderingByDefault`。
- Iris 瞄具管线（`ScopeShaderPipelines`，见 F32）；与 F01（数据）、F11（脚本 API）、F20（涂装）联动。

## TaCZ Arcana 源码

- `0common/src/main/java/group/taczexpands/common/data/AttachmentExtraHolder.java`。
- `client/src/main/java/group/taczexpands/client/render/scope/ScopeLensComposition.java`、`ScopeVisibility.java`。
- `client/src/main/java/group/taczexpands/client/mixin/` 瞄具 lens / thermal / overrideTexture 相关 Mixin（如 `MixinScopeLens*`、`MixinThermal*`、`MixinTimelessAPI`）。
- `client/src/main/java/group/taczexpands/client/config/ScopeShaderConfig.java`。
- `client/src/main/java/group/taczexpands/client/compat/iris/ScopeShaderPipelines.java`（F32）。
- `0common/src/main/kotlin/group/taczexpands/common/nbt/GunKeys.kt`。

## 当前状态

- 上游已实现；瞄具高级渲染依赖 TaCZ 瞄具渲染流程与客户端 shader/后期管线，支持 flicker 修复与资源预加载。
- 与 Iris 光影兼容（`ScopeShaderPipelines`）和 CGC 自身瞄具渲染（F26/F27 相关）耦合。
- F32 仅提供 `client/compat/iris/ScopeShaderPipelines` 能力查询与降级原因（无后处理 shader 资源，保持 HUD 染色覆盖层），见 [F32](F32-iris-integration.md)。

## 能否接到 CGC

**结论：CGC 具备对应结构，可接入（待办），但需要 Mixin CGC 瞄具渲染并重写后期管线。**

依据：

- CGC 有瞄具渲染基础与光影兼容：`client/renderer/model/AttachmentRender`、瞄具相关渲染与 `client/compat/iris/IrisCompat`（`client/src/main/java/dev/xcolorful/customgun/client/compat/iris/IrisCompat.java`），以及 `ClientRenderRegistry` / `ClientPipelineModifierRegistry`。
- CGC 的配件渲染走 `AttachmentModelObject` 与 `_AttachmentModelRender.renderModelPart`（`client/model/`、`client/renderer/model/`），夜视/热成像/单色需要在镜片渲染时替换/后处理，可能需要 Mixin CGC 瞄具渲染管线。
- 数据字段由 F01 扩展；NBT 覆盖键与行为开关可复用 F11 的扩展；配置项由 F30 承载。
- 风险：瞄具后处理与 Iris 光影管线、模板测试/深度、CGC 已重构的渲染体系相互影响；参考 CGC 既有光影兼容经验（如手部重放/深度/模板测试问题）；未做运行时验证。
