# F25 动态音效与动画/声音钩子

## 功能

- `DynamicSoundManager` / `DynamicSoundInstance` 管理分组动态音效（按实例控制音量/音高/停止/淡出），`MixinSoundPlayManager` 挂接 TaCZ `SoundPlayManager` 的全部声音创建/播放钩子，实现自定义声音替换与动态音效。
- 动画扩展：`MixinObjectAnimationRunner`、`MixinAnimationStateContext`、`MixinGunAnimationStateContext` 为枪械动画状态机与对象动画运行器提供扩展。
- 默认状态机替换：`MixinGunPackLoader` 重定向默认状态机 Lua 脚本；`MixinTimelessAPI` 适配 `overrideTexture` 等；`ClientConfig` 的 `enableModsCompatibilityCheck` 与 `PreLoadConfig.enableDefaultStateMachineReplacement`（F30）。
- 与 F23（贴图覆盖）、F26（模型/动画渲染）、F30（配置）联动。

## TaCZ Arcana 源码

- `client/src/main/kotlin/group/taczexpands/client/sound/DynamicSoundManager.kt`（及 `DynamicSoundInstance`）。
- `client/src/main/java/group/taczexpands/client/mixin/MixinSoundPlayManager.java`。
- `client/src/main/java/group/taczexpands/client/mixin/MixinObjectAnimationRunner.java`、`MixinAnimationStateContext.java`、`MixinGunAnimationStateContext.java`。
- `client/src/main/java/group/taczexpands/client/mixin/MixinGunPackLoader.java`、`MixinTimelessAPI.java`。
- `client/src/main/java/group/taczexpands/client/config/ClientConfig.java`、`PreLoadConfig.java`。

## 当前状态

- 上游已实现；依赖 TaCZ 的 `SoundPlayManager`、`ObjectAnimationRunner`、`AnimationStateContext`、`GunPackLoader`、`TimelessAPI` 等内部类，通过 Mixin 注入。
- 动态音效实例的服务端同步走 F01/F12 相关网络包；默认状态机替换在加载期重定向 Lua。

## 能否接到 CGC

**结论：CGC 具备对应结构，可接入（待办）。**

依据：

- CGC 有对应的声音基础设施：`core/src/main/java/dev/xcolorful/customgun/core/sound/SoundManager.java`、`client/src/main/java/dev/xcolorful/customgun/client/resource/assets/SoundManager.java`、`client/src/main/java/dev/xcolorful/customgun/client/sound/SoundPlayManager.java`、`ResourceSound`、`ResourceSoundInstance`、`EntityTrackingSoundInstance`、`GunSoundType` / `AttachmentSoundType`，可在其声音播放流程上做 Mixin/事件扩展。
- CGC 有动画运行器与状态机：`core/src/main/java/dev/xcolorful/customgun/client/animation/`（或 client 包下）`ObjectAnimationRunner`、`AnimationHelper`、`ObjectAnimation`、`LuaAnimStateContext`、`LuaAnimStateMachine`、`GunAnimStateContext`、`LuaAnimationLib` / `LuaGunAnimationLib`，可挂动画/状态机钩子与默认状态机替换。
- CGC 有资源与脚本系统可承载 `overrideTexture` 与默认状态机 Lua 重定向（`DataScript` / 资源管理器）。
- 风险：Arcana 的 `MixinSoundPlayManager` 覆盖 TaCZ 全部钩子，CGC 音效流程和 API 不同（`ResourceSound`/`ResourceSoundInstance`、并发限制配置等），需要重新定位 Mixin 点；状态机替换需确认 CGC 的 Lua 状态机加载路径；未做运行时验证。

## 实现进度（feature/missile-and-sound-hooks）

- 已实现：`client/sound/` 的 `DynamicSoundInstance`/`DynamicSoundManager`/`SoundReplacementHooks`；`client/texture/TextureOverrideResolver`；`client/animation/AnimationHooks`/`AnimationSpeedAccess`/`statemachine/AnimationStateContextAccess`/`statemachine/DefaultStateMachineReplacement`；`client/event/ClientResourceReloadHooks`；`core/sound/DynamicSoundService`、`S2CMessageDynamicSound`（1025）、`_S2CMessageDynamicSound` 与 `DynamicSoundCommand`；`forge-compat` 的 6 个客户端 Mixin（`ObjectAnimationRunnerMixin`、`AnimationStateContextMixin`、`GunAnimationStateContextMixin`、`SoundPlayManagerMixin`、`GunDisplayInstanceMixin`、`GunItemRendererMixin`）；`ClientConfig` 安全读取、`ForgeClientOverriderEvents` 登录提示/登出清理与 `ForgeClientOverriderSetup` 重载监听。
- 已实现子项：分组动态音效播放/停止/每组 8 实例上限/距离衰减/资源缺失仅警告一次；`/cgcmoverrider sound play|stop`；`SoundPlayManager#playClientSound` 声音替换与 `stopMainTrackSound` 重定向；`ObjectAnimationRunner` 速度缩放、动画重定向与下挂 `sub_` 前缀、`reload`/`aim`/`ads`/`bolt`/`draw` 动画时间乘数、额外轨道接口；`GunAnimStateContext` 的 `getPlayerScoreInt/Float/String`；`enableDefaultStateMachineReplacement`（显式 API、`config/cgcmoverrider/default_state_machine.lua`、资源包 `cgcmoverrider:default_state_machine`，失败回退并告警）；`enableModsCompatibilityCheck`（`tacztweaks` 主版本 ≥3 登录提示）与 `enableRenderFunc` 登录提示；`OverrideTexture` 基模型/第一人称/物品渲染静态贴图覆盖；资源重载与断开连接清理缓存。
- 未完成/限制：不内置替代默认状态机 Lua 文本；配置目录脚本不注册 `package.preload`；仅替换精确匹配 CGC 默认状态机位置的脚本；内置下挂声音替换规则在 CGC F04 显示路由下多数为 no-op；自定义声音替换仅提供 Java API，未提供配置/指令入口；`ObjectAnimationRunnerMixin` 依赖 CGC 编译保留 `alphaProgress` 局部变量名；`GunAnimStateContext` score getter 对 LuaJ 的暴露需实机确认；`enableModsCompatibilityCheck` 按 Forge `ModList` 版本字符串检测 `tacztweaks`；`TextureOverrideResolver` 仅基模型静态覆盖，LOD/涂装/附件级覆盖留待 F23/F26；动态音效尚未接入 F12/F14 技能动作；未做游戏内运行时验证。
- 分支记录：[feature/missile-and-sound-hooks.md](../branches/feature/missile-and-sound-hooks.md)。
