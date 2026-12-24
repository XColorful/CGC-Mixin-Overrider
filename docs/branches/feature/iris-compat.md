# 分支处理记录：feature/iris-compat

> 本文件保存 `feature/iris-compat` 分支的处理记录、待测试项、测试状态与后续进展。
> 游戏内测试主清单见根目录 [TESTING.md](../../../TESTING.md)（可直接勾选）；本文件的测试项为分支备份记录。
> Wiki 位于 `docs/wiki/` 并已同步到本地 `../CGC-Mixin-Overrider.wiki/`（CC-BY-SA-4.0）。

## 基本信息

- 分支：`feature/iris-compat`
- 推送状态：已推送 `origin/feature/iris-compat`
- PR：https://github.com/XColorful/CGC-Mixin-Overrider/pull/20（已合并）
- 基线：`core1.20.1`（`eb32545`，已包含 F20/F21/F22/F23 与 Mixin 配置审计）
- 范围：`TODO.md` 中 F32 Iris / 光影兼容（在当前约束下尽可能完整实现，不可实现部分保留接口/能力探测/降级并明确记录）
- 提交：
  - `9b333e2` feat: implement F32 Iris compatibility capabilities and PBR loaders
  - 本次文档提交：TODO / TESTING / F32 待办文档 / 分支记录 / docs/wiki 同步
  - 本地 wiki 提交：`ef0c7d7` wiki: document F32 Iris compatibility capabilities, PBR loaders and degraded pipelines（`D:\Github\CGC-Mixin-Overrider.wiki`，已推送）
- 编译验证：执行 `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8 ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`
  - 结果：退出码 `0`，`BUILD SUCCESSFUL in 49s`
  - 警告：编译输出 22 条警告，均为仓库既有 `ResourceLocation(String, String)` 等弃用告警，无本分支新增警告/编译错误；未新增 Mixin，refmap 与现有 mixin 配置未改动；`reobfJar` 产出的 `forge-compat/build/libs/cgcmoverrider-0.0.0-forge-1.20.1.jar` 已包含 F32 新增类
- 静态检查：
  - `core/src/main/java` 无 `net.minecraftforge.*` / `net.neoforged.*` / Bukkit 等平台 import
  - 资源文件未改动；**未新增 shader/美术/音频/字体等资源文件**（无 `.fsh`/`.vsh`/shader json/png/ogg）
  - 未新增第三方依赖或 `implementation`/`runtimeOnly`（`build.gradle`、`gradle.properties` 未改动）
  - 未新增/修改 Mixin 类与 Mixin 配置
  - 新增 AI 标记：`@PureAiGenerated` 77 处、`@NeedHumanReview` 77 处（13 个新增 Java 文件；修改已有文件仅调整方法体/import，未新增构造器或方法，按既有模式保留原标记）
- 运行时验证：未执行（未启动客户端/服务端，未做游戏内验证；下列行为均为静态实现、字节码契约核对与编译验证，**未运行时验证/待测试**）
- 修改已有代码：
  - `core`：`PaintClient`（移除 `PaintIrisPbr` 占位调用与 import，注释指向 `IrisClientCompat`）、删除 `client/render/paint/PaintIrisPbr.java`、`SurfaceFeed.allocate`（每次分配后调用 `SurfaceIrisPbr.track(this)`）、`SurfaceIrisPbr`（委托 `IrisCompat`/`IrisSurfacePbr`/`IrisSurfacePipeline`，保留 F21 调用点）、`ScopeShaderSupport.areShaderResourcesAvailable()`（委托 `ScopeShaderPipelines.hasShaderResources()`）
  - `forge-compat`：`ForgeClientOverriderSetup`（客户端 Setup 调用 `IrisClientCompat.init()`）
  - `docs/wiki`：新增 `compat/Iris compatibility.md`；更新 `Home.md`、`_Sidebar.md`、`config/Configuration.md`、`command/Server commands.md`、`gunpack/Extras data.md` 并同步本地 wiki
- 依赖与资产：无新增编译期/运行时第三方依赖；无新增 shader/贴图/模型/音频资源；未新增配置项/网络消息/指令/语言键
- 待审查平台 API 使用：
  - `core` 新代码使用的非平台加载器 API：`org.spongepowered.asm.service.MixinService` 与其返回的 `org.objectweb.asm.tree.ClassNode`（字节码契约读取，Arcana 同类用法；Mixin/ASM 已在 core 编译类路径，非 Forge 专属 API）；Java 反射 `Class`/`Proxy`/`Method`（可选 Iris/Oculus 访问，未引入依赖）
  - `core` 原版 API：`AbstractTexture`、`SimpleTexture`、`DynamicTexture`、`NativeImage`、`ResourceManager`、`ResourceLocation`、`SurfaceBackend`/`SurfaceEngine`（CGC）等；`core` 无平台 import
  - `forge-compat` 未新增平台 API 用法（仅在既有 `ForgeClientOverriderSetup` 内调用 core 的 `IrisClientCompat.init()`）
  - 上述 API 是否需要兼容封装请审查确认

## 提交记录

| 顺序 | commit | 编号 | 功能 | 主要新增/修改 |
| --- | --- | --- | --- | --- |
| 1 | `9b333e2` | F32 | Iris / 光影兼容能力探测、PBR 加载器与降级后端 | `client/compat/RendererCapabilities{Presence,Contract}.java`、`client/compat/iris/*`（9 个类）、修改 `PaintClient`/`SurfaceFeed`/`SurfaceIrisPbr`/`ScopeShaderSupport`/`ForgeClientOverriderSetup`、删除 `PaintIrisPbr` |
| 2 | 本次文档提交 | 文档 | F32 状态、测试项、分支记录与 Wiki | 更新 `TODO.md`、`docs/todo/F32-iris-integration.md`、`TESTING.md`，新增本分支记录，更新 `docs/wiki/` 并同步本地 wiki `ef0c7d7` |

## 实现摘要

### 能力探测与契约

- `RendererCapabilitiesPresence`：通过 CGC `ModInfoProvider` 检测 `oculus`、`iris`、`embeddium`、`sodium`、`simplebedrockmodel`（未安装时安全返回 false，不读取第三方模组静态字段）。
- `RendererCapabilitiesContract`：用 `MixinService` 字节码提供器读取 `ClassNode` 并校验成员签名，不加载 Iris/Oculus 渲染类；覆盖：
  - Iris API v0（`net.irisshaders.iris.api.v0.IrisApi`：`getInstance` 静态方法、`isShaderPackInUse`、`isRenderingShadowPass`）；
  - PBR 加载器契约（`PBRTextureLoaderRegistry`/`PBRTextureLoader`/`PBRTextureConsumer`，兼容 `net.irisshaders.iris` 与 `net.coderbot.iris` 前缀）；
  - 屏幕纹理跟踪契约（`TextureTracker.INSTANCE.trackTexture(int, AbstractTexture)`、`PBRTextureManager.INSTANCE.onDeleteTexture(int)`）；
  - 世界管线/地形绑定契约（`PipelineManager` 字段与方法、`WorldRenderingPipeline`、现代包的 `VanillaRenderingPipeline`/`IrisRenderingPipeline.shaderStorageBufferHolder`、`IrisChunkShaderBindingPoints`/`IrisModelVertexFormats`/`WorldRenderingSettings.shouldUseExtendedVertexFormat`）。
- `RendererCapabilities`：缓存 `Result`（包前缀、API/视图/地形/PBR/屏幕 PBR 失败原因），一次输出 `iris capabilities ...` 日志；检测到光影模组但 PBR 契约失败时额外 warn。

### Iris/Oculus 接入

- `IrisCompat`：优先调用 CGC `IrisCompat.isUsingRenderPack()/isRenderShadow()`，否则反射 Iris API v0 并缓存解析结果/失败状态；`isShaderPackInUse`/`isRenderShadow` 在未安装或结构不符时返回 false。
- `IrisClientCompat`：在 `ForgeClientOverriderSetup.onCommonSetup` 的 `enqueueWork` 中初始化：计算能力、注册涂装/屏幕 PBR 加载器、安装 `IrisSurfacePipeline.INSTANCE` 为 F21 后端、输出 `iris modules ...` 与（光影模组存在时）`iris degraded modules ...` 日志；仅初始化一次。
- `IrisPaintPbr`：动态代理 `PBRTextureLoader`，反射从 `PBRTextureLoaderRegistry.INSTANCE` 注册 `PaintResidentTexture.class`；`load` 调用 `resident.requestPbr()`，法线/高光优先使用 `resident.normal()/specular()` 并以只读 `Borrowed`（`getId`/`setFilter` 委托，`close`/`releaseId` 空实现）交给 Iris，缺失时读取 `resident.pbr()` 的 `_n`/`_s` 伴随贴图（`SimpleTexture`，读取前检查资源存在性并告警不可读文件）；注册失败/契约不符输出一次降级日志。
- `IrisSurfacePbr`：反射注册 `PBRTextureLoader<SurfaceFeed>`，返回 1×1 LabPBR 最大自发光高光贴图（`NativeImage.setPixelRGBA(0,0,0xfe000000)` + `DynamicTexture`）；`track(feed)` 在 `TextureTracker.INSTANCE.trackTexture(feed.getId(), feed)` 前调用 `PBRTextureManager.INSTANCE.onDeleteTexture(feed.getId())` 清理旧句柄；跟踪失败标记降级并只告警一次；`isAvailable()` 复用能力探测结果。
- `IrisSurfacePipeline`：实现 F21 `SurfaceBackend`，`usesShaders` 恒为 false（无辅助 Iris 世界管线/后处理资源）；`cameraUnavailableReason()` 在光影包启用时返回包含具体能力原因的 `... (F32 degraded): <reason>; using solid-color/HUD fallback`；未开光影时返回 null 走原版离屏相机。
- 降级能力模块：`IrisViewPipelines.isAvailable()==false`、`IrisTerrainBindings.isAvailable()==false`、`ScopeShaderPipelines.hasShaderResources()/isAvailable()/isLightweightScope()==false`、`FlashlightShaderState.isAvailable()==false`，均返回从能力结果与约束说明拼接的 `unavailableReason()`，不伪造管线创建/状态捕获。

### 未迁移 / 降级说明

- 未迁移上游 `MixinIris`（深度渲染切换 vanilla pipeline）与 `MixinIrisApiV0Impl`（热成像时强制 `isShaderPackInUse=false`）：本模组无深度/热成像世界 pass；且 Oculus 1.7.0（`net.irisshaders.iris.Iris`/`IrisApiV0Impl`）与 Legacy 1.6.13（`net.coderbot.iris` 包、无 `VanillaRenderingPipeline`）类结构不同，单一 `@Pseudo` Mixin 无法稳定同时覆盖。未新增 Mixin 配置，未引入 coremod `MixinPlugin`。
- 未调用 CGC `IrisCompat.registerRenderPipelines`：1.20.1 无自定义 `RenderPipeline`（CGC 该分支为空实现，注释注明 1.21.6+ 才需要），Overrider 也未创建自定义 RenderPipeline。
- 未实现 `IrisViewPipelines`/`IrisTerrainBindings` 的辅助世界管线切换、帧时钟暂停、chunk 程序快照与地形程序重绑定；未实现 `ScopeShaderPipelines` 的瞄具后处理/预热；未实现 `FlashlightShaderState` 的 gbuffer 矩阵/帧时钟捕获。原因：禁止新增 shader/深度 FBO/后处理资源、缺少跨版本稳定 Iris/Sodium 内部 API，且 F21 相机在光影下继续降级、F22 使用加色几何、F23 使用 HUD 染色覆盖层。
- 全部改动未运行时验证；契约签名按本地 Oculus 1.7.0 与 `oculus_legacy` 1.6.13 jar（`D:\Github\TACZ\libs`）类结构静态核对。
- 待审查项：`PaintResidentTexture` 依赖 Iris `TextureTracker` 自动跟踪其 `getId()`（随后由 PBR 管理器按纹理 id 查找），屏幕自发光为 1×1 纯自发光近似；外部 `_n`/`_s` 为可选伴随贴图，缺失时使用光影包默认；CGC `IrisCompat` 当前 1.20.1 为空实现，后续 CGC 实现后仍优先走 CGC 注入点。

## 待测试项与测试状态

测试项已追加到根 [TESTING.md](../../../TESTING.md) 的「F32 Iris / 光影兼容（待测试）」章节（覆盖未安装 Oculus/Iris、Oculus 1.7.0、Legacy 1.6.13、契约不符降级、涂装 PBR、屏幕自发光/跟踪、屏幕相机降级、手电筒/瞄具降级、资源重载/重复初始化与静态约束，并说明无运行时可见行为）。**全部待测试，未做运行时验证。**
