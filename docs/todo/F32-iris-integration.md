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

**结论：CGC 具备对应结构，已按 CGC 结构接入（部分完成，未做运行时验证）。**

依据：

- CGC 已有 Iris 兼容框架：`client/src/main/java/dev/xcolorful/customgun/client/compat/iris/IrisCompat.java`，提供 `IrisCompat.registerRenderPipelines` 等 hook；CGC 还有 `ClientRenderRegistry` / `ClientPipelineModifierRegistry` / `PipelineModifier` / `RenderTypePipelineBake` 与 `ClientModCompat`（`client/src/main/java/dev/xcolorful/customgun/client/compat/ClientModCompat.java`）用于模组兼容判定。
- Arcana 的 `RendererCapabilities` 探测思路可迁移，但需改为使用 CGC 的 `ClientModCompat` / 模组加载检测；Iris mixin 目标需按 CGC 使用的 Iris 版本与类结构调整。
- 涂装/屏幕/手电筒/瞄具各自需要注册自定义管线/着色器状态到 CGC 的 Iris 兼容钩子；注意 CGC 已有的 Iris 管线注册、深度/模板/手部重放等经验（多版本差异明显）。
- 风险：Iris 版本与 API 跨版本变化大，CGC 已在核心中处理自己的 Iris 兼容；Overrider 需确认 `IrisCompat` 是否为稳定公开 API 以及其注册时序；未做运行时验证。


## 当前实现状态（CGC 适配）

状态：🚧 部分完成（未做运行时验证）。分支记录见 [feature/iris-compat](../branches/feature/iris-compat.md)，游戏内测试项见根目录 [TESTING.md](../../TESTING.md)。

### 已实现

- **能力探测与契约**：`client/compat/RendererCapabilitiesPresence` 通过 CGC `ModInfoProvider` 检测 `oculus`/`iris`/`embeddium`/`sodium`/`simplebedrockmodel`（不引用 Forge 加载器或第三方渲染类）；`RendererCapabilitiesContract` 使用 Mixin 字节码提供器读取 `ClassNode`，在不加载渲染类的前提下校验 Iris API v0、PBR 加载器（`PBRTextureLoaderRegistry`/`PBRTextureLoader`/`PBRTextureConsumer`）、屏幕纹理跟踪（`TextureTracker`/`PBRTextureManager`）、世界管线与地形绑定成员签名；`RendererCapabilities` 缓存结果，兼容 Oculus 1.7.0（`net.irisshaders.iris`）与 Oculus Legacy 1.6.13（`net.coderbot.iris`）两套内部包，契约不符时降级并输出原因。
- **Iris 查询入口**：`client/compat/iris/IrisCompat` 优先读取 CGC `dev.xcolorful.customgun.client.compat.iris.IrisCompat` 注入点，1.20.1 为空实现时反射调用 Iris API v0（`isShaderPackInUse`/`isRenderingShadowPass`），缓存失败状态；`IrisClientCompat` 在 `ForgeClientOverriderSetup` 的客户端 Setup（`FMLCommonSetupEvent.enqueueWork`）初始化能力探测、注册 PBR 加载器、安装屏幕降级后端并输出模块状态/降级日志。
- **涂装 PBR**：`client/compat/iris/IrisPaintPbr` 通过动态代理实现 Oculus/Iris `PBRTextureLoader<PaintResidentTexture>` 并反射注册到 `PBRTextureLoaderRegistry.INSTANCE`；借用 `PaintResidentTexture#normal()/specular()`（以只读 `Borrowed` 包装避免 PBR 缓存回收释放 resident 贴图），缺失预合成贴图时回退加载显示 JSON 指向的外部 `_n`/`_s` 伴随贴图；移除 F20 的 `PaintIrisPbr` 降级占位，由 `IrisClientCompat` 注册。
- **屏幕 PBR 与纹理跟踪**：`client/compat/iris/IrisSurfacePbr` 反射注册 `PBRTextureLoader<SurfaceFeed>`，返回 1×1 LabPBR 高光贴图（alpha 254 最大自发光）使屏幕画面在光影下保持可见；`SurfaceFeed.allocate` 每次分配后调用 `SurfaceIrisPbr.track`，可用时经 `TextureTracker.INSTANCE.trackTexture(id, feed)` 登记并在登记前调用 `PBRTextureManager.INSTANCE.onDeleteTexture(id)` 清理旧句柄；`SurfaceIrisPbr` 保留 F21 调用点并委托新模块。
- **屏幕 Iris 后端**：`client/compat/iris/IrisSurfacePipeline` 实现 `SurfaceBackend`，在 `IrisClientCompat` 中安装为 F21 后端；未启用光影包时走 F21 原版离屏相机；启用光影包时报告 `Iris shader pack surface camera views are unavailable (F32 degraded): ...; using solid-color/HUD fallback`，相机 Feed 仍降级为纯色/HUD 回退，`/cgcmoverrider_surface stats` 可查看原因。
- **降级能力接口**：`IrisViewPipelines`、`IrisTerrainBindings`、`ScopeShaderPipelines`、`FlashlightShaderState` 提供 `isAvailable()`/`unavailableReason()`（瞄具含 `hasShaderResources()`/`isLightweightScope()`）并接入能力日志；`ScopeShaderSupport.areShaderResourcesAvailable()` 委托 `ScopeShaderPipelines.hasShaderResources()`。这些模块明确返回不可用原因，不伪造管线/状态捕获实现。
- **无依赖与无资源**：无新增第三方依赖、无 `.fsh`/`.vsh`/shader json/图片/音频资源；所有 Iris/Oculus 交互均通过反射、字节码契约或 CGC 既有入口；`core` 无 Forge/NeoForge/Bukkit import。

### 降级与未完成项（保留接口/原因）

- **辅助 Iris 世界管线与地形绑定**：未实现上游 `IrisViewPipelines` 的管线创建/切换、帧计数/计时暂停、chunk 程序快照隔离，以及 `IrisTerrainBindings` 的扩展顶点绑定与地形程序重绑定。原因：需要 Mixin Iris/Oculus 内部 `PipelineManager`/`WorldRenderingPipeline`/Sodium 类，且 1.20.1 的 F21 屏幕相机、F22 手电筒、F23 瞄具均未引入需要独立世界管线的深度/后处理 pass；F21 光影下相机保持降级。
- **瞄具后处理 shader 管线**：`ScopeShaderPipelines` 未创建/预热管线，`ScopeShaderConfig` 的 flicker fix/preload 仍只读取并记录降级日志，F23 继续使用 HUD 染色覆盖层；原因：禁止新增 shader/后处理资源。
- **手电筒深度视图与 Iris 状态捕获**：`FlashlightShaderState` 未捕获/恢复 gbuffer 矩阵或帧时钟，F22 继续使用加色几何近似并在 Iris 阴影阶段跳过；原因：无深度 FBO 与 flashlight shader。
- **`MixinIris` / `MixinIrisApiV0Impl` 与 coremod `TACZExpandsClientMixinPlugin`**：未迁移。上游 `MixinIris` 在深度渲染时把 `Iris.getPipelineManager()` 替换为 vanilla pipeline，`MixinIrisApiV0Impl` 在热成像时为 `isShaderPackInUse` 返回 false；本模组没有对应的深度/热成像世界 pass，且 Oculus 1.7.0（`net.irisshaders.iris.Iris`/`IrisApiV0Impl`）与 Legacy 1.6.13（`net.coderbot.iris...` 不同类布局、无 `VanillaRenderingPipeline`）无法用单一 `@Pseudo` Mixin 稳定覆盖，因此不新增 Mixin、不改动现有 mixin 配置，也无需动态 Mixin 插件。CGC 既有 `IrisCompat.isRenderShadow` 等查询点仍由 Overrider `IrisCompat` 优先调用。
- **CGC `IrisCompat.registerRenderPipelines`**：1.20.1 分支无自定义 `RenderPipeline` 注册需求且该方法为空实现（注释注明仅 1.21.6+ 需要），未调用；涂装/屏幕 PBR 通过 Oculus/Iris 的 `PBRTextureLoaderRegistry` 接入。
- **CGC `IrisCompat` 注入点**：当前 1.20.1 CGC 包中 `isUsingRenderPack`/`isRenderShadow` 等为空实现，Overrider 在 `client/compat/iris/IrisCompat` 中增加 Iris API v0 反射回退；后续 CGC 实现注入点后仍优先走 CGC。
- **运行时限制与风险**：PBR 加载器真实效果依赖光影包支持 LabPBR；涂装需 `PaintResidentTexture` 被 Iris `TextureTracker` 自动跟踪（`getId()` 生成 GL id）/合成完成时序，屏幕自发光为 1×1 纯自发光近似；契约仅按 Oculus 1.7.0 与 Legacy 1.6.13 类结构静态核对，**全部行为未做运行时验证**。
