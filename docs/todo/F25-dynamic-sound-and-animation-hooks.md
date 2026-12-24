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
