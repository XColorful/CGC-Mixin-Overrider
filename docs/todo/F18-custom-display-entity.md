# F18 自定义展示实体

## 功能

- 注册 `custom_display` 实体，用于在技能动作（`CustomDisplay`）或枪械表现中动态展示模型/特效。
- `CustomDisplayEntity`（common 逻辑）、`CustomDisplayManager`（服务端实例管理、tick/死亡委托、免疫表）、`CustomDisplay*`（客户端渲染）。
- 支持服务端下发创建/更新/销毁与参数（位置、动画、可见性等），客户端按实体数据渲染。
- 与 F12/F14（技能/动作）、F08（弹道）联动。

## TaCZ Arcana 源码

- `0common/src/main/kotlin/group/taczexpands/common/entity/CustomDisplayEntity.kt`。
- `server/src/main/kotlin/group/taczexpands/server/skill/CustomDisplayManager.kt`（及 `CustomDisplayInstance`）。
- `client/src/main/kotlin/group/taczexpands/client/entity/CustomDisplay*.kt`（实体渲染与客户端管理）。
- `server/src/main/kotlin/group/taczexpands/server/config/action/CustomDisplay.kt`。
- `0common/src/main/kotlin/group/taczexpands/common/TACZExpandsCommon.kt`（实体注册）。

## 当前状态

- 上游已实现；展示实体是 Arcana 自建实体，不依赖 TaCZ 实体结构，但客户端渲染会复用模型/粒子能力（Snowstorm 粒子部分见 F19）。
- 服务端委托机制允许外部（技能/其他模块）控制展示实体行为。

## 能否接到 CGC

**结论：CGC 具备对应结构，可接入（待办）；注意自定义展示实体的主体可迁移，Snowstorm 粒子特效部分单独受 F19 阻塞。**

依据：

- CGC 提供实体注册扩展：`IRegistrarFactory.createEntityTypes` / `IRegistrar.registerEntity`（`core/src/main/java/dev/xcolorful/customgun/core/api/init/registry/IRegistrarFactory.java`、`CustomGun.getRegistrarFactory()`），可由 Overrider 注册自己的展示实体。
- 客户端渲染可使用 CGC 的渲染事件 `IRenderLevelStageEvent`、自定义几何提交 `ISubmitCustomGeometryEvent`、`ClientRenderRegistry`（`client/api/event/*`、`client/init/registry/ClientRenderRegistry.java`），或直接实现原版实体渲染器；CGC 模型系统中 `BedrockPart` / `ModelObject` 可承载展示模型渲染。
- 服务端实例管理与委托为纯逻辑，可迁移 `CustomDisplayManager` 并用 `IServerTickEvent` 驱动；与技能动作的同步可走 `INetworkAdapter` 或实体数据。
- 若展示效果涉及 Snowstorm 粒子运行时（`SnowstormParticles`），则受 F19 阻塞，需要移除或替换粒子实现。
- 风险：自定义实体渲染需与 CGC 的渲染管线/光影兼容；实体注册需遵守 CGC 的 `IRegistrar` 与数据同步约定；未做运行时验证。
