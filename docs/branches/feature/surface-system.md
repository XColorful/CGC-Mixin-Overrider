# 分支处理记录：feature/surface-system

> 本文件保存 `feature/surface-system` 分支的处理记录、待测试项、测试状态与后续进展。
> 游戏内测试主清单见根目录 [TESTING.md](../../../TESTING.md)（可直接勾选）；本文件的测试项为分支备份记录。
> Wiki 位于 `docs/wiki/` 并同步到本地 `../CGC-Mixin-Overrider.wiki/`（CC-BY-SA-4.0）。

## 基本信息

- 分支：`feature/surface-system`
- 基线：`core1.20.1`（`6f720c7`，已合并 F22/F23/F20 与 Mixin 配置审计）
- 范围：`TODO.md` 中 F21 屏幕画面与监控台系统（尽可能完整，受限制能力降级并明确记录）
- 提交：
  - `06fc0c2` feat: implement F21 surface system with degraded rendering paths
  - `851f82e` fix: bind framebuffer read/draw targets before surface blit（审查时修正 `RenderTarget.bindRead` 误用，改用 GL30 READ/DRAW framebuffer 绑定后 blit）
  - `bada4f3` docs: record F21 surface system status, tests and wiki
  - 本地 wiki 提交：`73c35b8` wiki: document F21 surface system config, commands and files（`D:\Github\CGC-Mixin-Overrider.wiki`，已推送）
- 编译验证：执行 `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8 ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`
  - 结果：退出码 `0`，`BUILD SUCCESSFUL in 48s`（修正 blit 绑定后再次执行通过；修正前为 47s）
  - 警告：编译输出 22 条警告（本分支新增 3 条 `ResourceLocation(String, String)` 构造器弃用警告，与仓库既有写法一致；其余为既有告警），无本分支编译错误；Mixin 注解处理器未报告新增 Mixin 目标错误，refmap 已映射 `GameRendererSurfaceMixin`/`MinecraftSurfaceMixin`/`LevelRendererSurfaceMixin` 的 vanilla 目标；`LightTextureAccessMixin` 的 `@Shadow` 字段映射落在生成的 `compileJava-mappings.tsrg`（与仓库既有 `EntitySkillCompatMixin` 等 `@Shadow` 字段一致）
  - `reobfJar` 产出的 `forge-compat/build/libs/cgcmoverrider-0.0.0-forge-1.20.1.jar` 已包含 F21 新增类与更新后的 `cgcmoverriderclient.mixins.json`
- 静态检查：
  - `core/src/main/java` 无 `net.minecraftforge.*` / `net.neoforged.*` / Bukkit 等平台 import
  - 资源仅修改 `en_us.json` / `zh_cn.json`（各 147 个键，JSON 解析通过）与 `cgcmoverriderclient.mixins.json`（JSON 解析通过）；**未新增 shader/美术/音频资源文件**
  - 网络消息 ID：既有 1000–1030 未改动；F21 新增 `S2CMessageSurfaceCamera = 1031`，无冲突
  - 新增 AI 标记：`@PureAiGenerated` 262 处、`@NeedHumanReview` 262 处（新 Java 文件 35 个共 246 处，已修改文件新增方法 16 处；构造器与 record 组件按注解 `Target` 未标注）
- 运行时验证：未执行（未启动服务端/客户端，未做游戏内验证；下列行为均为静态实现、编译与静态检查，**未运行时验证/待测试**）
- 修改已有代码：
  - `core`：`ServerConfig`（新增 `enableSurfaceSystem` 与安全读取）、`S2CMessageConfig` / `_S2CMessageConfig`（追加 `enableSurfaceSystem` 同步）、`RuntimeConfig`（新增/重置 `enableSurfaceSystem`）、`OverriderSyncService`（下发新配置并重同步相机覆盖）、`OverriderCommands`（挂载 `surface` 指令）、`WorldActions.SetSurfaceCamera`（表达式求值、anchor/remove 与 `SurfaceCameraService` 下发）、`CgcmOverriderClient`（调用 `SurfaceClient.init()`）、`ViewStateManager`（离屏世界 pass 跳过视角上报）、`ClientResourceReloadHooks`（调用 `SurfaceResources.reload()`）、`CustomHUDOverlay`（`surface:` 路由、`forFeed`/`reindexFeeds`/`renderElements`、Feed 纹理 V 翻转、主 HUD 过滤与离屏矩阵保护）、`ModelObjectMixin`（`StaticBake.eligible()` 重定向禁烘焙）、`BedrockCubeBoxMixin`/`BedrockCubePerFaceMixin`（实现 `SurfaceCubeAccess`、动态面顶点替换并补齐 F26 后置回调）、`GunFirstPersonRenderMixin`（骨骼相机捕获、`beginDraw`/`endDraw`）、`AssetsInstanceManagerPaintMixin`（同步 `SurfaceResources.clear/reload`）、中英文语言文件、`cgcmoverriderclient.mixins.json`
  - `forge-compat`：`ForgeNetworkRegistry`（注册 ID 1031）、`ForgeOverriderEvents`（登出/停服清理相机覆盖）、`ForgeClientOverriderSetup`（注入配置目录、调用 `SurfaceClient` 初始化链）、`ForgeClientOverriderEvents`（注册客户端 `cgcmoverrider_surface` 指令、登录刷新/登出清理）
- 依赖与资产：无新增编译期/运行时第三方依赖；未新增 shader/贴图/模型/音频资源；新增 1 个服务端配置项 `enableSurfaceSystem`（默认 `true`），计入既有 `S2CMessageConfig` 同步并新增客户端运行时 `RuntimeConfig.enableSurfaceSystem`
- 待审查平台 API 使用：
  - `core` 新代码使用的 Minecraft 原版 API：`FriendlyByteBuf`、`ResourceLocation`、`ServerPlayer`、`Minecraft`/`ClientLevel`/`Camera`/`GameRenderer`/`LevelRenderer`/`LightTexture`、`TextureTarget`/`RenderTarget`/`GlStateManager._glBlitFrameBuffer`/`_glBindFramebuffer`（GL30 READ/DRAW framebuffer）、`RenderSystem`/`VertexSorting`/`Matrix4f`/`Matrix3f`/`Vector4f`/`Quaternionf`、`PoseStack`/`BufferBuilder`/`VertexConsumer`/`MultiBufferSource`、`RenderType`/`RenderStateShard`/`DefaultVertexFormat`、`AbstractTexture`/`TextureManager`、`GuiGraphics`/`Component`、`ResourceManager`/`Resource`、`CommandDispatcher`/`Commands`、`EntityArgument`/`StringArgumentType` 等
  - `core` 新代码使用的 CGC API：`IMessage`/`NetworkContext`、`SendUtils`、`ClientResourceApi`、`GunDisplayInstance`/`ClientAttachmentIndexInstance`、`GunModelObject`/`AttachmentModelObject`/`ModelObject`/`BedrockPart`/`BedrockPolygon`/`BedrockVertex`、`BedrockCubeBox`/`BedrockCubePerFace`/`StaticBake`、`IGun`/`IGunGetter`/`IAttachment`/`IAttachmentGetter`/`AttachmentCategory`、`GunItemRenderer`/`GunModelObject.render`、`_AssetsInstanceManager`、`IrisCompat`、`HudElement`
  - 平台/事件/Mixin：新增 `GameRendererSurfaceMixin`（`GameRenderer.render` 注入主 `renderLevel` 调用前、`getMainCamera`/`getRenderDistance`）、`MinecraftSurfaceMixin`（`getMainRenderTarget`/`useShaderTransparency`）、`LevelRendererSurfaceMixin`（`shouldShowEntityOutlines`）、`LightTextureAccessMixin`（`LightTexture.updateLightTexture` Shadow 字段）；vanilla Mixin 使用默认 remap 与 refmap；CGC Mixin 沿用 `remap=false`。平台 client 指令通过 `ForgeClientOverriderEvents` 监听 `RegisterClientCommandsEvent` 调用 core 的 `SurfaceCommand.register`；配置目录通过 `FMLPaths.CONFIGDIR` 传入 `SurfaceResources.setConfigDirectory`
  - 上述 API 是否需要兼容封装请审查确认
- 推送状态：已推送 `origin/feature/surface-system`
- PR：https://github.com/XColorful/CGC-Mixin-Overrider/pull/19（已合并）

## 提交记录

| 顺序 | commit | 编号 | 功能 | 主要新增/修改 |
| --- | --- | --- | --- | --- |
| 1 | `06fc0c2` | F21 | 屏幕画面与监控台系统（含降级路径） | `core/surface/*`、`core/network/message/S2CMessageSurfaceCamera`(1031)、`core/command/sub/SurfaceCommand`、`client/network/message/_S2CMessageSurfaceCamera`、`client/render/surface/*`（26 个类）、4 个新客户端 Mixin、修改模型/立方体/第一人称/资源 Mixin 与配置/网络/指令/客户端生命周期、语言文件 |
| 2 | `851f82e` | F21 | 修正离屏画面 blit framebuffer 绑定 | `SurfaceRenderer.composite` 改为显式绑定 `GL_DRAW_FRAMEBUFFER`/`GL_READ_FRAMEBUFFER` 后调用 `_glBlitFrameBuffer` |
| 3 | `bada4f3` | 文档 | F21 状态、测试项与 Wiki | 更新 `TODO.md`、`docs/todo/F21-surface-system.md`、`TESTING.md`，新增本分支记录，更新 `docs/wiki/Home.md`、`docs/wiki/command/Server commands.md`、`docs/wiki/command/Debug command.md`、`docs/wiki/config/Configuration.md` 并同步本地 wiki |

## 实现摘要

### 定义、资源与服务端协议

- **配置与定义**：`SurfaceConfig` 支持 `feeds`（`width`/`height`/`fps`/`camera`/`hud`）与 `CanvasFit` 四种适配模式、`hud.elements` 锚点/缩放校验；`SurfaceDefinition` 在同一结构上生成不可变运行时数据；`SurfaceFace` 从多边形 UV 包围盒归一化并记录旋转/镜像。
- **资源加载**：`SurfaceResources` 扫描资源包 `expansions/surfaces` 与 `surfaces` 下 JSON，读取配置目录 `cgcmoverrider-surfaces.json`（兼容 `arcana-surfaces.json`）覆盖同名 Feed；从 `cgc_display/<guns|attachments>/<id>.json`（兼容 `display/`）读取顶层 `faces` 通过 `ModelTargets` 绑定枪械/附件模型；资源重载（`ClientResourceReloadHooks` 与 `AssetsInstanceManagerPaintMixin`）触发重建并输出 `[cgcmoverrider-debug] surface reload feeds=... sources=... shaderpack=...`。配置目录由平台层注入 `Path`，core 不引用 Forge。
- **服务端状态与下发**：`SurfaceCameraUpdate` 承载可选字段与合并/字段校验；`SurfaceCameraService` 按玩家保存已合并覆盖，校验 `enableSurfaceSystem` 与 identifier，`apply`/`remove`/`syncPlayer`/`discardPlayer`/`clearAll` 统一经 `S2CMessageSurfaceCamera`（1031）发送并记录 `[cgcmoverrider-debug] surface ...`；登录、重生、切换维度重同步。
- **配置与同步**：`ServerConfig.enableSurfaceSystem`（默认 `true`）并入 `S2CMessageConfig` 与 `RuntimeConfig`，客户端断开重置为 `true`；关闭时服务端拒绝下发/技能动作，客户端 `SurfaceEngine` 也停用 Feed 渲染与 HUD 纹理。
- **指令与技能动作**：服务端 `/cgcmoverrider surface camera set world|player|entity|bone|remove|clear|state`；客户端 `/cgcmoverrider_surface reload|stats|clear`（core 注册方法由 Forge 事件调用）；F14 `SetSurfaceCamera` 支持 `identifier`、`space`、`anchor` selector、`bone`、`x/y/z/yaw/pitch/roll/durationMillis/fov/distance/vision/shaders` 表达式、`remove`、`selector`、`delay`，按收件人求值后经 `SurfaceCameraService` 下发。

### 客户端引擎、渲染与交互

- **注册表与调度**：`SurfaceEngine` 维护 Feed 映射、相机覆盖与帧计数；`hudTexture` 标记 Feed 被引用（跳过当前绘制中的 Feed）；`render` 每帧解析相机/后端失败原因，按 `fps` 相位与近 2 帧可见性调度，多个就绪相机 Feed 每帧只渲染最久未更新者；世界切换/登出释放目标并清除覆盖。
- **离屏画面**：`SurfaceRenderer` 使用 `SurfaceRenderState` 保存主画面投影/视口/模型视图/混合/深度/逆视图矩阵；为相机 Feed 分配 `TextureTarget` 视图目标，构造独立 `Camera` 位姿与投影，刷新 `LightTexture` 后调用 `LevelRenderer.prepareCullFrustum`/`renderLevel` 渲染真实世界；`GlStateManager._glBlitFrameBuffer` 将视图 blit 到 Feed 纹理并以 alpha 通道清零技巧保证不透明，再以正交投影与 `GuiGraphics` 合成 HUD。
- **相机源**：`SurfaceCamera` 解析 `world`/`player`/`entity` 位姿（眼睛空间偏移），`SurfaceBoneAnchor` 在第一人称动画状态机更新后基于主枪模型与基础附件模型骨骼链计算眼睛空间快照与正交化位姿（`bone` 空间），`SurfaceCameraOverride` 支持合并与 smoothstep 过渡；`SurfaceCameraPose`、`SurfaceCameraUpdate` 保存镜头与 vision/shaders。
- **HUD 与面**：`SurfaceHud` 编译静态元素并按 `CanvasFit` 画布绘制，night/thermal 以半透明染色近似；`CustomHUDOverlay` 将 `surface:` 前缀元素路由到最长匹配 Feed 画布、渲染 Feed 字段纹理时做 V 翻转、在主 HUD 隐藏 `surface:` 元素，并保护离屏 world pass 不覆盖主 HUD 矩阵；`FaceRenderer`/`SurfaceCubeRenderer` 改写命中立方体面的顶点 UV（旋转/镜像/V 翻转）并写入自发光材质 `SurfaceMaterial`，`SurfaceFace` 追踪可见性；`ModelTargets` 在模型含活跃面时通过 `ModelObjectMixin` 重定向 `StaticBake.eligible()` 禁用静态烘焙，确保每帧采样动态纹理；`SurfaceBoneAnchor` 的 `beginDraw`/`endDraw` 与捕获点接入第一人称渲染。
- **生命周期与 F17 联动**：`CgcmOverriderClient` 初始化 `SurfaceClient`；登录刷新、登出释放；`ViewStateManager` 跳过离屏 world pass 的视角采样；`GameRendererSurfaceMixin` 在离屏相机 pass 暴露 `SurfaceCamera`/视距。

## 暂缓与限制（降级/未完成项）

- 运行时行为全部未验证（未启动客户端/服务端，未测试 Mixin 应用、离屏 framebuffer 渲染/blit、HUD/面纹理与 V 方向、骨骼相机矩阵、网络同步、指令与配置、gl 状态恢复；以下均需实机确认）。
- **Iris / Oculus（F32）**：未新增 shader 管线；`SurfaceIrisPbr` 通过 `IrisCompat` 与反射检测光影包/阴影 pass，启用光影包时 `SurfaceRenderer.prepare` 将相机 Feed 标记为 `camera unavailable: ... (F32 pending)`，降级为深色纯色背景 + HUD 回退，面纹理改用 `entityCutoutNoCull`；真正在 Iris 管线中渲染相机画面/PBR 留待 F32。阴影 pass 通过 `secondaryPass()` 避免表面面递归。
- **视觉模式**：`night`/`thermal` 无真实后处理/夜视/热成像 shader，仅以 HUD 半透明绿/橙染色近似并记录一次日志；`shaders` 字段仅保存，不触发光影后端合成。
- **F19 粒子画面**：未实现粒子画面源（Feed 仅支持相机与 HUD），文档与测试中标记不支持。
- **F22 手电筒合成**：上游 `FlashlightComposition` 体积光合成未接入离屏相机 pass；表面相机画面不包含 F22 手电筒体积光。
- **配件变体/槽位适配器**：CGC 无上游 `AttachmentVariant`/`SlotAdapterHelper` 等价索引；`SurfaceBoneAnchor` 与 `ModelTargets` 仅绑定枪械/基础附件模型与 LOD，配件变体/适配器模型面与骨骼相机不支持。
- **AR 接管模型**：CGC 加速渲染路径若整模型接管绘制，不走 `ModelObject.render` 即不显示屏幕面（与上游记录的限制同类）。
- **world-space HUD 在 Feed 画布**：`CustomHUDOverlay` 在离屏 HUD 合成中仍使用主视图捕获的 `lastViewMatrix/lastProjectionMatrix`，未注入当前 SurfaceCamera 矩阵，world-space 元素投影可能不精确；屏幕空间元素正常。
- **状态恢复近似**：1.20.1 无法读取私有 `GlStateManager.BlendState` 函数，`SurfaceRenderState` 仅保存混合/深度开关，关闭时用 `defaultBlendFunc()` 恢复而非原始 blend 函数；离屏渲染后主画面混合组合如非默认需实机核对。
- **F17 相机路径/远程相机**：F17 主镜头路径与远程相机位姿不注入离屏 `SurfaceCamera`；离屏 pass 期间跳过 `ViewStateManager` 上报与 HUD 矩阵捕获以避免视角互相污染；已通过 `getMainCamera` 重载支持 CGC/行为在离屏期间读取 SurfaceCamera。
- **材质/光照**：表面面使用原版 `rendertype_entity_translucent_emissive` 与 `FULL_BRIGHT` 光照，不受主画面光影/光照贴图影响；无独立 PBR/自发光资源。
- **测试**：无自动化/运行时测试；全部 F21 测试项待实机验证。

## 待测试项与测试状态

> 状态说明：`[ ]` 未测试 / 待测试；`[x]` 已测试通过；`[!]` 测试失败（请在条目下附现象）。
> 以下测试项同时写入根目录 `TESTING.md` 的 `### F21 屏幕画面与监控台系统（待测试）`；通过后从根清单移除并归档到本节。

### F21 屏幕画面与监控台系统（待测试）

> 需要客户端与服务端同时使用本分支构建；准备含 `expansions/surfaces`/`surfaces` 的测试资源包与带 `faces` 的枪械/配件显示 JSON。全部仅完成编译、reobfJar 与静态检查，**未运行时验证**。

- [ ] 启动日志无 `Mixin apply failed`（新增/修改 Mixin）；服务端生成 `enableSurfaceSystem`；`core` 无平台 import；消息 ID 1031 编解码正常
- [ ] 资源加载与本地覆盖（`/cgcmoverrider_surface reload`、`config/cgcmoverrider-surfaces.json`、`arcana-surfaces.json` 兼容、非法 JSON 告警、资源重载重建）
- [ ] 显示 JSON `faces` 绑定：面纹理替换、UV 旋转/镜像、未绑定面不变、动态面禁用烘焙、非法绑定告警
- [ ] HUD 与 `HudRouting`：`feed` 字段 V 翻转、`surface:` 前缀路由到 Feed 画布、静态元素画布适配、仅 HUD Feed 透明背景、主 HUD 过滤
- [ ] 无光影相机画面：`player`/`world` 相机、FOV/距离/朝向/偏移、按 fps 与可见性调度、`stats` 统计、离屏后主画面 GL 状态恢复
- [ ] 服务端 `/cgcmoverrider surface camera` 指令与 override 过渡/合并、透明状态日志、重生/维度/重登同步、`enableSurfaceSystem=false` 拒绝与停用
- [ ] `bone` 骨骼相机在第一人称动画后解析、无锚点/非第一人称降级；`night`/`thermal` HUD 染色近似与日志
- [ ] F14 `SetSurfaceCamera` 表达式/selector/anchor/remove 动作链路与 `surface op=action_rejected` 日志
- [ ] 降级路径：Iris/Oculus 光影下相机不可用回退纯色/HUD、关闭光影恢复、F22 手电筒不合成、F19 粒子画面不支持
- [ ] 生命周期与 F17 联动：登出/重登清理、`clear` 指令、离屏期间 `ViewStateManager` 与 HUD 矩阵不污染主视角、第一人称模型无位置/动画回归
