# F19 Snowstorm 粒子特效同步

## 功能

- 技能/枪械通过 `S2CParticleEffect` 通知客户端播放 Snowstorm 粒子效果（粒子定义、位置、参数）。
- `SnowstormParticles` 负责加载 SimpleBedrockModel（SBM）的 `ParticleDefinitionLoader` 与 `WorldEmitterManager`、世界发射器注册与粒子渲染。
- 与 F14（动作 `ParticleEmitter` / `ParticleUpdate` / `FlashEmitter`）、F18（展示实体）联动。

## TaCZ Arcana 源码

- `client/src/main/kotlin/group/taczexpands/client/render/particle/SnowstormParticles.kt`。
- `0common/src/main/kotlin/group/taczexpands/common/network/v2/s2c/S2CParticleEffect.kt`。
- `server/src/main/kotlin/group/taczexpands/server/skill/ParticleManager.kt`。
- `server/src/main/kotlin/group/taczexpands/server/config/action/ParticleEmitter.kt`、`ParticleUpdate.kt`、`FlashEmitter.kt`。
- `client/src/main/resources/` 相关粒子资源（若存在）与 `client/.../mixin/` 粒子渲染 Mixin。

## 当前状态

- 上游已实现，但强依赖 SimpleBedrockModel（SBM）的粒子运行时（`ParticleDefinitionLoader`、`WorldEmitterManager` 及对应的粒子渲染/资源加载器）。
- CGC 不使用 SBM，其粒子体系为原版粒子与自身动画/渲染基础设施；Arcana 的粒子定义格式（SBM 粒子 JSON）与 Snowstorm 发射器运行时在 CGC 中不存在。
- 同步包 `S2CParticleEffect` 本身结构简单，可独立实现，但播放端阻塞。

## 能否接到 CGC

**结论：阻塞。客户端播放端依赖 SimpleBedrockModel 粒子运行时，CGC 不使用 SBM；暂不研究适配方式。**

依据：

- CGC 不依赖也不内置 SimpleBedrockModel；CGC 粒子注册走 `IRegistrarFactory.createParticleTypes` 与 `ModParticles`（`core/src/main/java/dev/xcolorful/customgun/core/init/registry/ModParticles.java`），没有 SBM 的 `ParticleDefinitionLoader` / `WorldEmitterManager` 等价实现。
- Arcana 的 `SnowstormParticles` 直接引用 SBM 类与资源格式，无法在仅依赖 CGC 的环境下编译/运行；若迁移需要重写一个完整的粒子定义加载/发射器运行时或改用原版粒子，这超出简单接入范围。
- 服务端 `ParticleManager` 与 `S2CParticleEffect` 同步包可迁移，但缺乏客户端播放端没有实际意义。
- 说明：F18 的自定义展示实体主体不依赖 SBM 粒子，仍可接入；依赖 Snowstorm 粒子的 `ParticleEmitter` / `ParticleUpdate` 等动作一并受此阻塞。
- 未做运行时验证。
