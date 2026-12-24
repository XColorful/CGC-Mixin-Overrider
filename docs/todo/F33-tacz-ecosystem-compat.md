# F33 TaCZ 生态兼容

## 功能

- TaCZ Addon 兼容：`MixinAddonExternalRefit`、`MixinLiberatedInstall`、`MixinLiberatedUnload`（改装/安装/卸载路径适配）。
- TaCZ Tweaks 兼容：`TACZTweaksCompat`、`TACZTweaksTransformer`（F31），`server/compat/` 与 `client/compat/CompatHelper` 的兼容判定。
- SimpleBedrockModel（SBM）兼容：`SbmFirstPersonCompat`、`ExternalGunRenderBridge`、coremod 动态选择 SBM legacy/modern mixin（粒子部分见 F19）。
- SuperbWarfare 兼容：`server/compat/SuperbWarfareCompat`。
- `ClientConfig.enableModsCompatibilityCheck` 控制兼容检查开关。

## TaCZ Arcana 源码

- `server/src/main/java/group/taczexpands/server/mixin/compat/MixinAddonExternalRefit.java`、`MixinLiberatedInstall.java`、`MixinLiberatedUnload.java`。
- `server/src/main/java/group/taczexpands/server/compat/TACZTweaksCompat.java`、`SuperbWarfareCompat.java`、`CompatHelper.java`。
- `client/src/main/java/group/taczexpands/client/compat/CompatHelper.java`。
- `client/src/main/java/group/taczexpands/client/compat/sbm/SbmFirstPersonCompat.java`、`ExternalGunRenderBridge.java`。
- `loader/src/main/java/group/taczexpands/loader/TACZTweaksTransformer.kt`。
- `client/src/main/java/group/taczexpands/client/config/ClientConfig.java`。

## 当前状态

- 上游已实现；这些兼容层针对 TaCZ 生态中的其他模组（Addon/Tweaks/SBM/SuperbWarfare），通过 Mixin/ASM 与反射判定。
- 与 F19（SBM 粒子）、F26（SBM 模型渲染）交叉；在 CGC 环境中这些模组是否/如何共存需要单独判断。

## 能否接到 CGC

**结论：不适用。此模块仅服务于 TaCZ 与其他模组（TaCZ Addon / TaCZ Tweaks / SBM / SuperbWarfare）的生态适配，不属于 CGC 迁移范围。**

依据：

- CGC 的兼容框架为 `core/src/main/java/dev/xcolorful/customgun/core/compat/ModCompat.java` 与 `client/compat/ClientModCompat.java`，内置/预留的兼容目标为 `ar`、`emf`、`firstperson`、`iris`、`itemphysic`、`optifine`、`playeranimator`、`playerrevive`、`shouldersurfing` 等，没有也无从适配 TaCZ Addon/Tweaks/SBM/SuperbWarfare 的 CGC 对应物。
- CGC 本身是独立模组，不存在 TaCZ 的 `GunItem` / `AttachmentItem` 类路径，TaCZ Addon/Tweaks 兼容 Mixin 没有目标类；SBM 相关渲染桥接（`SbmFirstPersonCompat`、`ExternalGunRenderBridge`）依赖 SBM 模型类，CGC 不使用 SBM。
- 若未来确有其他模组需要在 CGC 上兼容，应按 CGC 的 `ModCompat` 约定与反射/兼容层单独设计，而不是移植 Arcana 的 TaCZ 生态兼容代码。
- 说明：CGC 已有自己的镐/资源/脚本/渲染兼容基础，Overrider 只需关注 CGC 侧兼容；Snowstorm 粒子因依赖 SBM 另在 F19 标记阻塞。
- 未做运行时验证。
