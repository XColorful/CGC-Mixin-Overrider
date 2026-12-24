[English](#English)

# Iris / 光影兼容
> wiki 版本：`0.0.0`.0

本模组为 Forge 1.20.1 提供可选的 Iris / Oculus 光影兼容能力，**不新增任何第三方依赖或 shader/美术/音频资源文件**；未安装光影模组时不改变任何渲染行为。

## 支持范围

- 1.20.1 支持 Oculus 1.7.0（`net.irisshaders.iris` 内部包）与 Oculus Legacy 1.6.13（`net.coderbot.iris` 内部包）；1.21.1+ 的 Iris 本体沿用同一 `net.irisshaders.iris` 布局，能力探测按相同契约校验。
- 模组存在性由 CGC 既有模组加载检测判定（`oculus` / `iris` / `embeddium` / `sodium` / `simplebedrockmodel`），不硬依赖任何 Iris/Oculus 类。
- 启动时读取目标类字节码校验 Iris API、PBR 加载器与纹理跟踪成员签名；契约不符时自动降级为普通渲染并记录原因，不会导致崩溃。

## 实际生效的能力

启用光影包（且光影包支持 LabPBR PBR 贴图）时：

- **涂装 PBR**：模组会把涂装合成得到的法线/高光贴图（或显示 JSON 指定的外部 `_n`/`_s` 伴随贴图）注册为 Oculus/Iris 的 PBR 纹理加载器；未合成 PBR 贴图时按光影包默认值处理。
- **屏幕画面自发光**：屏幕 Feed 纹理会注册为 1×1 LabPBR 自发光高光贴图（alpha 254，最大自发光），使屏幕画面在光影包中保持可见；同时把离屏 framebuffer 颜色纹理登记到 Iris 纹理跟踪器，释放/重建时清理旧句柄。

## 降级与限制

以下能力因本模组不内置 shader、深度 FBO 或后处理资源而未实现，仅保留能力探测、接口与明确的日志原因：

- **屏幕相机画面**：光影包启用时，离屏相机世界画面仍不可用，降级为纯色/HUD 回退；`/cgcmoverrider_surface stats` 会显示 `camera unavailable: ... (F32 degraded) ...` 原因。关闭光影包后恢复原版离屏相机画面。
- **辅助 Iris 世界管线与地形绑定**：不创建/切换 Iris 辅助世界管线，也不重绑定 Embeddium/Sodium 地形程序。
- **手电筒**：仍使用加色几何近似灯头与光锥，在 Iris 阴影阶段跳过，不执行深度视图的 Iris 状态捕获。
- **瞄具夜视 / 热成像 / 单色**：仍使用屏幕中心半透明染色覆盖层，没有瞄具后处理 shader 管线或历史预热。
- 未注册 `MixinIris` / `MixinIrisApiV0Impl` 等光影内部 Mixin，也不使用动态 Mixin 插件。
- 未调用 CGC 的 `IrisCompat.registerRenderPipelines`（1.20.1 后端无 RenderPipeline 注册需求且该方法为空实现）。

## 日志

客户端启动（模组 Setup 阶段）会输出以下 `[cgcmoverrider-debug]` 日志，便于确认当前环境：

- `iris capabilities mod=... package=... api=... paintPbr=... surfacePbr=... views=... terrain=...`
- `iris modules paintPbr=... surfacePbr=... viewPipelines=... terrainBindings=... scopeShader=... flashlightState=...`
- 光影模组存在时另输出 `iris degraded modules ...` 及各降级原因。
- PBR 加载器注册成功输出 `paint Iris PBR loader registered ...` / `surface Iris PBR loader registered ... tracking=true`；契约不符或注册失败时输出 `... not registered (F32 degraded): ...` 或 `... degraded: ...`。

未安装 Oculus/Iris 时，仅有一条 `mod=none` 的能力日志，其余模块保持降级，游戏内无可观察渲染差异。

相关页面：[配置项](https://github.com/XColorful/CGC-Mixin-Overrider/wiki/Configuration) · [调试指令](https://github.com/XColorful/CGC-Mixin-Overrider/wiki/Debug-command)

# English
> wiki version: `0.0.0`.0

This mod provides optional Iris / Oculus shader compatibility for Forge 1.20.1 **without adding any third-party dependency or shader/art/audio asset file**. Rendering is unchanged when no shader mod is installed.

## Supported environments

- On 1.20.1, Oculus 1.7.0 (`net.irisshaders.iris` internal package) and Oculus Legacy 1.6.13 (`net.coderbot.iris` internal package) are supported; Iris on 1.21.1+ uses the same `net.irisshaders.iris` layout and is checked against the same contract.
- Mod presence is detected through CGC's existing mod loading checks (`oculus` / `iris` / `embeddium` / `sodium` / `simplebedrockmodel`) without hard-referencing any Iris/Oculus class.
- At startup the target class bytecode is inspected to verify the Iris API, PBR loader and texture tracking member signatures; any contract mismatch degrades to plain rendering with a logged reason instead of crashing.

## Capabilities that actually take effect

While a shader pack is active (and the pack supports LabPBR PBR textures):

- **Paint PBR**: normal/specular maps composed by the paint system (or external `_n`/`_s` companion textures specified by the display JSON) are registered as Oculus/Iris PBR texture loaders; when no painted PBR maps exist, shader defaults are used.
- **Screen emissive**: screen feed textures are registered with a 1×1 LabPBR emissive specular texture (alpha 254, maximum emission) so screens remain visible under the shader pack; the offscreen framebuffer color texture is also registered with the Iris texture tracker, clearing stale handles on release/reallocation.

## Degradations and limitations

The following are not implemented because this mod bundles no shader, depth FBO or post-process resources; only capability probes, interfaces and explicit logged reasons are kept:

- **Surface camera views**: with a shader pack active, the offscreen camera world view stays unavailable and falls back to solid-color/HUD rendering; `/cgcmoverrider_surface stats` reports the `camera unavailable: ... (F32 degraded) ...` reason. Disabling the shader pack restores the vanilla offscreen camera view.
- **Auxiliary Iris world pipelines and terrain bindings**: no Iris auxiliary world pipeline is created/switched and no Embeddium/Sodium terrain program rebinding is performed.
- **Flashlight**: the additive lamp/cone geometry approximation is still used and skipped during the Iris shadow pass; no depth-view Iris state capture is performed.
- **Scope night vision / thermal / monochrome**: the circular translucent HUD tint overlay is still used; there is no scope post-process shader pipeline or history prewarming.
- No internal shader Mixins such as `MixinIris` / `MixinIrisApiV0Impl` are registered, and no dynamic Mixin plugin is used.
- CGC's `IrisCompat.registerRenderPipelines` is not called (the 1.20.1 backend has no RenderPipeline registration need and the hook is an empty stub).

## Logs

At client startup (mod setup) the following `[cgcmoverrider-debug]` lines are written to help verify the environment:

- `iris capabilities mod=... package=... api=... paintPbr=... surfacePbr=... views=... terrain=...`
- `iris modules paintPbr=... surfacePbr=... viewPipelines=... terrainBindings=... scopeShader=... flashlightState=...`
- When a shader mod is present, `iris degraded modules ...` lists each degraded reason.
- Successful PBR registration logs `paint Iris PBR loader registered ...` / `surface Iris PBR loader registered ... tracking=true`; contract mismatch or registration failure logs `... not registered (F32 degraded): ...` or `... degraded: ...`.

Without Oculus/Iris, only the `mod=none` capability line is logged and the remaining modules stay degraded, with no observable in-game rendering difference.

Related pages: [Configuration](https://github.com/XColorful/CGC-Mixin-Overrider/wiki/Configuration#English) · [Debug command](https://github.com/XColorful/CGC-Mixin-Overrider/wiki/Debug-command#English)
