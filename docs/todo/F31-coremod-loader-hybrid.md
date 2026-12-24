# F31 核心加载器与混合包构建

## 功能

- `loader` 模块：coremod `TACZExpandsPlugin` 与 ASM transformers——`AmmoBoxItemDataAccessorTransformer`、`AmmoItemDataAccessorTransformer`、`AttachmentTypeTransformer`（注入 `MODULE`）、`GunItemDataAccessorTransformer`、`TACZTweaksTransformer`；`ModLocator` 从 `META-INF/mod.jar` 解出临时 jar 加载。
- 根 Gradle 构建任务：`buildClientJar`、`buildServerJar`、`buildHybridJar`；`zHybrid` 打包混合 jar（同一 jar 同时承载客户端与服务端组件）。
- 面向 TaCZ 的类访问器/ASM 改写与混合包加载机制。

## TaCZ Arcana 源码

- `loader/src/main/java/group/taczexpands/loader/TACZExpandsPlugin.kt`、`AmmoBoxItemDataAccessorTransformer.kt`、`AmmoItemDataAccessorTransformer.kt`、`AttachmentTypeTransformer.kt`、`GunItemDataAccessorTransformer.kt`、`TACZTweaksTransformer.kt`、`ModLocator.kt`。
- `zHybrid/` 模块。
- 根 `build.gradle`（`buildClientJar` / `buildServerJar` / `buildHybridJar`）。
- `0server-bukkit/` 等模块的打包配置。

## 当前状态

- 上游已实现；coremod transformers 直接读取/改写 TaCZ 类（访问器、枚举注入），`zHybrid` 解决客户端/服务端分离分发问题。
- 这些组件依赖 TaCZ 类名与结构，属于 TaCZ 版本/分发适配层；与 F02（`MODULE` 注入）、F33（TaCZ Tweaks 适配）交叉。

## 能否接到 CGC

**结论：不适用。此模块仅服务于 TaCZ 类结构改写与 TaCZ 双端分发，不属于 CGC 迁移范围。**

依据：

- CGC 是独立模组（`CustomGun` 自己的类与 API），不存在 TaCZ 的访问器类/TaCZ Tweaks 目标；ASM 改写 TaCZ 类的 transformer 在 CGC 环境下无目标可改。
- CGC 自有跨版本/平台兼容层与构建体系；Overrider 作为 CGC Mixin 扩展 mod，应直接依赖 CGC 的公开 API/事件与 Mixin，而不是移植 Arcana 的 coremod 加载器。
- 如果 `MODULE` 枚举确实需要扩展 `AttachmentCategory`（F02），应在 Overrider 中按 CGC 结构与 mixin/扩展机制单独实现，而不是移植 Arcana 的 `AttachmentTypeTransformer`。
- `zHybrid` 混合 jar 属于 Arcana 的分发方案；Overrider 可沿用自身仓库现有构建配置，无需迁移。
- 未做运行时验证。
