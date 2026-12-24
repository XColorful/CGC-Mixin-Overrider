# 分支处理记录：feature/aim-shake-and-gun-shield

> 本文件保存 `feature/aim-shake-and-gun-shield` 分支的处理记录、待测试项、测试状态与 PR 进度。
> 后续测试与 PR 进展请直接更新本文件，不要只留在对话记录中。
> 游戏内测试主清单见根目录 [TESTING.md](../../../TESTING.md)（可直接勾选）；本文件的测试项为分支备份记录。
> Wiki 位于 `docs/wiki/` 并已同步到本地 `../CGC-Mixin-Overrider.wiki/`（CC-BY-SA-4.0）。

## 基本信息

- 分支：`feature/aim-shake-and-gun-shield`
- 基线：`0c94688 Merge pull request #3 from XColorful/feature/extras-data-sync`（已包含 F01、F30、F34）
- 范围：`TODO.md` 中 F06 瞄准抖动与 F07 枪械护盾（基于 F01 已解析的 `aim_shake` / `shield` / 子弹 `penetration` extras）
- 提交：
  - `3164577` feat: implement aim shake and S2C shake sync (F06)
  - `aaaa368` feat: implement gun shield blocking and trigger events (F07)
  - 本次文档提交：TODO / TESTING / 分支记录 / docs/todo / Wiki 同步
  - 本地 wiki 提交：`c26d6a6` wiki: document F06 aim shake and F07 gun shield behavior（`D:\Github\CGC-Mixin-Overrider.wiki`，已推送）
- 编译验证：提交前执行 `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`，`BUILD SUCCESSFUL in 12s`（F06 与 F07 各自提交前均执行；最终文档提交前再次执行，结果一致）
- 运行时验证：未执行（未启动服务端/客户端，未做游戏内验证）
- 新增 AI 标记：`@PureAiGenerated` 99 处、`@NeedHumanReview` 99 处（20 个新文件；修改已有代码的新增行未额外标注；record 组件 accessor 与构造器受注解 Target 限制未标注）
- 依赖变更：无新增依赖
- 待审查平台 API 使用：无新平台 API；F06 客户端事件通过 CGC `IEventRegister` 注册 `CLIENT_TICK_EVENT` / `COMPUTE_CAMERA_ANGLES_EVENT`，网络通过 CGC `INetworkAdapter` + `IMessage` + `SendUtils`；F07 伤害通过 CGC `ILivingAttackEvent` / `ProjectileHitEntityEvent` 与 CGC 枪械数据 API；`core` 未引入平台 import（`core` 仅使用 Minecraft 原版 API、CGC API 与 Gson）
- 推送状态：已推送 `origin/feature/aim-shake-and-gun-shield`
- PR 状态：https://github.com/XColorful/CGC-Mixin-Overrider/pull/4（待审查）

## 提交记录

| 顺序 | commit | 编号 | 功能 | 主要新增/修改 |
| --- | --- | --- | --- | --- |
| 1 | `3164577` | F06 | 瞄准抖动与 S2C 抖动同步 | `core/extras/ExtrasLookup`、`GunExtrasNbt`；`core/shake/ShakeSpec`、`OverriderShakeService`；`core/network/message/S2CMessageShake`、`S2CMessageStopShake`；`client/shake/Shake`、`ShakeManager`；`client/event/ClientOverriderEventHandlers`；`client/network/message/_S2CMessageShake`、`_S2CMessageStopShake`；`core/command/sub/ShakeCommand`；`forge/ForgeNetworkRegistry`（ID 1002/1003）；`forgeclient/ForgeClientOverriderSetup`、`ForgeClientOverriderEvents`；`OverriderCommands` 与中英 lang |
| 2 | `aaaa368` | F07 | 枪械护盾与事件总线 | `core/event/OverriderEventBus`；`core/shield/ShieldManager`、`ShieldEvent`、`ShieldTriggerType`、`ShieldAttackEventHandler`、`ShieldProjectileEventHandler`、`ShieldEventHandlers`；`GunExtrasNbt` 增加耐久/覆盖威力读写；`ForgeOverriderSetup` 注册护盾事件处理器 |
| 3 | 本次提交 | 文档 | F06/F07 状态、测试项与 Wiki | 更新 `TODO.md`、`docs/todo/F06-aim-shake.md`、`docs/todo/F07-gun-shield.md`、`TESTING.md`、新增本分支记录、更新 `docs/wiki/` 并同步本地 wiki |

## 实现摘要

### F06 瞄准抖动

- 客户端每 tick 读取主手枪械 `extras.aim_shake` 与 CGC 同步瞄准状态，主手不受支持/未瞄准/切枪时清除瞄准抖动；创建持续抖动并按枪械与玩家扩展数据 `Extras` 中的 `AimShakeXModifier` / `AimShakeYModifier` / `AimShakeFrequencyModifier` 浮点倍率（两者相乘，默认 1.0）实时更新幅度与频率。
- 抖动参数与上游一致：`delay` 延迟启动、`frequency_hz` 频率、`randomness` 随机噪声、`dynamic_phase_offset` 每周期切换随机相位、`phase_offset_y_rot` / `phase_offset_x_rot` 初始相位。
- 渲染阶段在 CGC `COMPUTE_CAMERA_ANGLES_EVENT`（`EventPriority.LOW`，位于 CGC 后坐力/镜头动画之后、归零修正之前）仅叠加相机事件 `pitch` / `yaw`，不修改玩家实际朝向，保留 CGC 归零计算与光影相机事件链；服务端触发的抖动列表与瞄准抖动分离，`StopShake` 仅清空服务端触发列表。
- 服务端触发入口 `OverriderShakeService` + S2C 消息 `S2CMessageShake` / `S2CMessageStopShake` 经 CGC `SendUtils` 发送，消息 ID 1002/1003 避开 CGC 自增 ID；新增调试指令 `/cgcmoverrider shake trigger|stop` 用于验证网络链路。

### F07 枪械护盾

- 格挡判定：`blocking_condition`（`when_aiming` / `when_not_aiming` / `always`）、`blocking_angle` 视角阈值、`blocking_power`（可被枪械 `Extras.OverrideBlockingPower` 浮点覆盖）、主手枪械耐久未耗尽（`extras.durability > 0` 时校验 `Extras.DurabilityDamage < durability`）、`ServerPlayer` 物品冷却未生效。
- 伤害拦截：近战/原版/自定义伤害走 `LIVING_ATTACK_EVENT`（忽略 `customgun` / `tacz` 命名空间，CGC 枪械伤害走枪射物路径），全格挡取消 `LivingAttackEvent`；枪械枪射物走 `PROJECTILE_HIT_ENTITY_EVENT`，全格挡取消事件、部分格挡按 `1 - blockingFactor` 缩放 `Context.baseDamage`；穿透值读取 F01 子弹 `extras.penetration`。
- 耐久与冷却：格挡扣除 `base_durability_damage + (blockingFactor > 0 ? extra_durability_damage_on_blocked : 0)`，写入枪械 NBT `Extras.DurabilityDamage`；斧类正面近战命中时若 `can_be_disabled_by_axes` 为真，为主手物品添加 `cooldown` tick 冷却并发布破盾事件。
- 事件总线：`OverriderEventBus`（按事件具体类型分发）+ `ShieldEvent` / `ShieldTriggerType`，发布 `ON_SHIELD_BLOCK_VANILLA`、`ON_SHIELD_BLOCK_BULLET`、`ON_SHIELD_DISABLED`、`ON_SHIELD_BREAK`；`ON_SHIELD_BLOCK` 作为上位触发器通过 `matches` 匹配前两者；格挡事件在取消/减伤/扣耐久前发布，监听者可修改 `blocked` / `blockingFactor` / `damageAmount`。
- 与上游差异：`OverrideBlockingPower` 直接参与有效威力上限（上游仅在技能变量中使用）；新增 `ON_SHIELD_BREAK` 耐久耗尽触发器（上游无独立触发器）；未移植技能表达式变量与 HUD。

## 暂缓与限制

- F06：NBT/脚本写入接口随 F11 接入；技能动作 `Shake` 与触发器分发随 F12/F14 接入 `OverriderShakeService`；镜片后处理（F23）与 Iris 光影（F32）下抖动联调未验证。
- F07：技能系统消费（F12/F14）与表达式变量（F13 `GunShieldBlockingPower`）待后续接入；HUD/客户端状态表现与可能的专用状态同步待 F24；完整枪械耐久系统（受击概率、`remove_on_damaged`、耐久条、F05）待 F05；子弹穿透衰减（F08）待接入，当前为静态 `extras.penetration`；上游 `Shield` 无能量字段，未设计能量护盾。
- 护盾部分格挡公式严格保留上游实现（穿透位于 `[0.5 × blockingPower, blockingPower)` 时因子为 0，不取消伤害但触发格挡与基础耐久扣除），如审查确认需线性过渡再调整。
- 未做游戏内运行时验证。

## 待测试项与测试状态

> 状态说明：`[ ]` 未测试 / 待测试；`[x]` 已测试通过；`[!]` 测试失败（请在条目下附现象）。
> 以下为分支创建时的原始测试清单备份；通过项请从根目录 `TESTING.md` 移出并归档到本节。

### F06 瞄准抖动

- [ ] 手持含 `aim_shake` 的枪械并进入瞄准状态：镜头开始按配置幅度/频率持续抖动，停止瞄准或切到手枪后抖动立即停止；再次瞄准会重新等待 `delay` 后开始抖动
- [ ] 修改 `aim_shake` 的 `delay` / `frequency_hz` / `randomness` / `dynamic_phase_offset` / `phase_offset_*` 后重载资源：瞄准抖动时序与幅度符合配置，无报错
- [ ] 在开镜/机瞄与第三人称视角下抖动均只影响镜头画面，不改变玩家实际开火方向与 CGC 归零/后坐力计算；启用光影或 F3 调试界面时无崩溃/渲染异常
- [ ] 使用带 `Extras.AimShakeXModifier` / `AimShakeYModifier` / `AimShakeFrequencyModifier` 浮点标签的枪械（或玩家扩展数据）：对应方向幅度/频率按 枪械倍率 × 玩家倍率 叠加（当前玩家扩展数据写入待 F11，可先验证枪械 NBT 或直接修改数据文件）
- [ ] 服务端执行 `/cgcmoverrider shake trigger <player> 2 1 1500 0.5 0.1`：目标客户端看到约 1.5 秒抖动，日志出现 `[cgcmoverrider-debug] shake trigger ...`；执行 `/cgcmoverrider shake stop <player>` 后抖动立即停止，日志出现 `shake stop`；瞄准抖动不受 `shake stop` 影响
- [ ] 抖动期间退出世界/重新连接：客户端无残留抖动或异常，日志无解码错误

### F07 枪械护盾

- [ ] `blocking_condition: when_aiming`：仅完全进入瞄准时正面受击被格挡（受击者不受伤；近战/箭矢/火焰弹等可拦截伤害来源）；未瞄准或来自背后的攻击正常受伤；格挡方向角度随 `blocking_angle` 变化
- [ ] `blocking_condition: when_not_aiming` 与 `always`：分别在未瞄准/任意状态触发格挡，行为与配置一致
- [ ] 枪械 `Extras.OverrideBlockingPower`（浮点）覆盖 `shield.blocking_power`：带不同 `extras.penetration` 的子弹命中时，穿透值低于有效威力上限被格挡、达到或超过上限不格挡；`penetration` 位于 `[0.5 × 上限, 上限)` 时按上游公式不取消伤害但仍触发格挡与耐久扣除
- [ ] 格挡后枪械 NBT `Extras.DurabilityDamage` 增加 `base_durability_damage + extra_durability_damage_on_blocked`（有格挡因子）或 `base_durability_damage`（因子为 0）；达到 `extras.durability` 上限后护盾失效不再格挡（后续技能系统可通过 `ON_SHIELD_BREAK` 接收）
- [ ] 斧类（玩家或生物手持斧）在格挡正面近战且 `can_be_disabled_by_axes: true` 时：枪械进入 `cooldown` tick 物品冷却，冷却期间无法格挡；`can_be_disabled_by_axes: false` 时不进入冷却；投射物攻击不会触发破盾冷却
- [ ] 服务端/客户端无异常日志，近战、箭矢、CGC 子弹、爆炸/自定义来源伤害均按上述规则拦截，未被格挡的伤害数值与未装护盾时一致

## 审查关注点

- F07 上游公式 `(penetration - blockingPower) / (blockingPower * 0.5f)` 在部分区间恒为 0，是否为上游 Bug 需用户确认。
- F07 `OverrideBlockingPower` 在格挡判定中直接生效（上游仅用于技能变量）是否符合预期。
- F07 新增 `ON_SHIELD_BREAK` 触发语义（耐久跨过上限时触发）是否符合后续技能系统预期。
- F06 相机事件优先级 `EventPriority.LOW` 与 CGC 归零（`LOWEST`）及光影相机钩子的叠加顺序需实机确认。
- F06 瞄准抖动不改变玩家实际朝向（上游会直接改写 `xRot/yRot`），以兼容 CGC 归零/后坐力计算；如需抖动影响实际弹道需另行设计。
- F06 服务端 S2C 抖动仅提供 `OverriderShakeService` 与调试指令入口，无上游“服务端自动触发瞄准抖动”逻辑（上游瞄准抖动为纯客户端计算）。
