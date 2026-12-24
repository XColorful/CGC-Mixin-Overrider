# 测试清单（TESTING）

> 本文件只列出**你可以手动在游戏中验证**的项目；日志、编译与 Mixin 注入等由 Agent 检查，不列在这里。
> 本文件只保留待验证项：`- [ ]` 待测试，`- [!]` 未通过（在条目下补充现象）；已测试通过的项目移出并记录在 [docs/branches/feat/bukkit-integration.md](docs/branches/feat/bukkit-integration.md)、[docs/branches/feature/config-commands-scoreboard.md](docs/branches/feature/config-commands-scoreboard.md)、[docs/branches/feature/extras-data-sync.md](docs/branches/feature/extras-data-sync.md)、[docs/branches/feature/aim-shake-and-gun-shield.md](docs/branches/feature/aim-shake-and-gun-shield.md)、[docs/branches/feature/gun-durability-and-metadata.md](docs/branches/feature/gun-durability-and-metadata.md)、[docs/branches/feature/hook-and-dash-melee.md](docs/branches/feature/hook-and-dash-melee.md) 与 [docs/branches/feature/script-api-and-action-lock.md](docs/branches/feature/script-api-and-action-lock.md) 与 [docs/branches/feature/rotation-and-camera.md](docs/branches/feature/rotation-and-camera.md)。
> 分支处理记录、提交记录与审查状态见对应分支文档。
> 2026-12-24：纯 Forge 启动与状态指令已从日志验证并归档；混合端插件集成测试暂时搁置。F30 配置/指令/计分板尚未做运行时验证。F01 扩展枪包数据解析与同步尚未做运行时验证。F06 瞄准抖动与 F07 枪械护盾尚未做运行时验证。F05 枪械耐久与 F02 模块配件/物品元数据尚未做运行时验证。F08 子弹扩展弹道与 F29 可视化方块破坏进度尚未做运行时验证。F10 抓钩弹与拉拽与 F28 冲刺与近战等状态扩展尚未做运行时验证。F11 枪械脚本 API 与 NBT 属性修饰与 F15 动作锁与输入/交互禁用尚未做运行时验证。F03 多弹种与临时切换弹药与 F04 下挂枪械切换尚未做运行时验证。F16 视角旋转限制与强制转向与 F17 镜头路径、远程相机与视角状态尚未做运行时验证。F22 手电筒与体积光渲染与 F23 瞄具夜视/热成像/单色尚未做运行时验证（受资源限制为降级实现）。F20 涂装系统尚未做运行时验证（Iris PBR 加载器与附件变体等部分为降级实现）。F32 Iris/光影兼容尚未做运行时验证（仅 PBR 加载器/纹理跟踪可真实注册，辅助管线/后处理保持降级）。

## 调试与数据指令

服务端指令需要权限等级 2：

| 指令 | 用途 |
| --- | --- |
| `/cgcmoverrider debug status` | 输出 Bukkit / MythicMobs / PlaceholderAPI 探测与可用状态，并以 `[cgcmoverrider-debug]` 写入日志 |
| `/cgcmoverrider version` | 输出版本信息 |
| `/cgcmoverrider dump` | 将信号与计分板数据写入服务端工作目录 `cgcmoverrider_dump.txt`，并写入 `[cgcmoverrider-debug]` 日志 |
| `/cgcmoverrider signal <name> <duration>` | 记录/刷新全局信号（持续 tick，负数表示瞬时，不保留状态） |
| `/cgcmoverrider score string\|float create\|remove\|set\|get\|unset ...` | 管理字符串/浮点计分板数据 |
| `/cgcmoverrider shake trigger <player> <amplitudeYRot> <amplitudeXRot> <durationMillis> [frequencyHz] [randomness]` | 通过 S2C 消息触发指定玩家镜头抖动（写入 `[cgcmoverrider-debug]` 日志） |
| `/cgcmoverrider shake stop <player>` | 通过 S2C 消息停止指定玩家的服务端触发抖动 |
| `/cgcmoverrider hook release <player>` | 释放指定玩家发出的全部钩爪连接（下一服务端 tick 断开并同步客户端，写入 `[cgcmoverrider-debug]` 日志） |
| `/cgcmoverrider dash <mode> <entity> <yaw> <pitch> <speed> <durationTicks> [cooldownTicks] [drag] [impactDamage] [selfImpactDamage]` | 直接为玩家或生物触发一次冲刺；`mode` 为 `omni_directional` / `ground_follow` / `blink`，`durationTicks` 为 `0` 时不限制持续时间；`drag` 默认 `0.95`，伤害类型固定 `minecraft:in_wall`；写入 `[cgcmoverrider-debug]` 日志 |
| `/cgcmoverrider blind <entity> <ticks>` | 设置指定生物的致盲时长（`0` 清除；写入 `[cgcmoverrider-debug]` 日志） |
| `/cgcmoverrider actionlock <lock\|statuslock\|internal\|remove\|removestatus\|removeinternal\|statusenter\|statusleave\|clear\|disableitem\|get> ...` | 管理服务端权威动作锁（`lock <player> <action> <ticks> [id]`、`get <player>` 等；动作名 `sprint`/`aim`/`walk`/`jump`/`fire`/`reload`/`missile_fire`/`zoom`/`rotate`/`shoot_key`/`inventory`/`inspect`/`drop`；写入 `[cgcmoverrider-debug] actionlock ...` 日志） |
| `/cgcmoverrider gun info` / `switchammo <ammoId>` / `underbarrel on\|off\|toggle` | 查询主手枪械状态并切换弹种/下挂枪（写入 `[cgcmoverrider-debug] gun info ...` 与 `switch ammo ...` / `switch underbarrel ...` 日志） |
| `/cgcmoverrider gun flashlight on\|off\|toggle` 与 `/cgcmoverrider gun scope nightvision\|thermal\|monochrome on\|off\|clear` | 切换主手手电筒开关；写入/清除瞄具夜视、热成像、单色 NBT 覆盖（写入 `[cgcmoverrider-debug] switch flashlight ...` / `gun scope override ...` 日志） |
| `/cgcmoverrider gun paint info\|clear` | 查看主手枪械 MODULE 配件涂装状态（`[cgcmoverrider-debug] gun paint info ...` 日志）；清除涂装状态并同步物品栏（`gun paint cleared ...` 日志） |
| `/cgcmoverrider rotation <limit\|statuslock\|unlock\|unlockstatus\|statusenter\|statusleave\|force\|stopforce\|clear\|get> ...` | 管理旋转范围限制、状态限制与强制转向（写入 `[cgcmoverrider-debug] rotation op=...` 日志） |
| `/cgcmoverrider camera <path\|remote\|stop\|state\|trace> ...` | 触发镜头路径/远程相机、停止并恢复视角、查询服务端解析视角、按视角射线追踪（写入 `[cgcmoverrider-debug] camera op=...` 日志） |
| `/cgcmoverrider display <spawn\|update\|remove\|list> ...` | 生成/更新/移除/列出 F18 自定义展示实体（写入 `[cgcmoverrider-debug] display ...` 日志） |
| `/cgcmoverrider hud <add\|remove\|clear\|flash\|frostbite\|tv\|tvstop> ...` | 下发/移除自定义 HUD 元素并触发闪光、冻伤与 TV 覆盖层（写入 `[cgcmoverrider-debug] hud ...` 日志） |
| `/cgcmoverrider skill reload\|list` | 事务重载本地/数据包技能定义并列出已加载技能、命名条件/动作数量 |
| `/cgcmoverrider skill trigger\|reverse <player> <trigger> [magicNum]` | 手动触发/反向触发指定玩家的技能触发器（写入 `[cgcmoverrider-debug] skill ...` 日志） |
| `/cgcmoverrider skill cancel <player> <skill> [duration] [runRemaining]` | 取消指定玩家的技能或设置取消持续时间，可选择立即执行剩余调度任务 |
| `/cgcmoverrider skill eval <player> <expression>` | 以指定玩家为上下文求值 F13 表达式并返回字符串结果 |
| `/cgcmoverrider skill conditions\|actions` | 列出已加载的命名条件/动作 |

## F30 配置、指令与计分板（待测试）

### 配置生成与重载

- [ ] 纯 Forge 服务端启动后生成 `config/cgcmoverrider-server.toml`，包含 Bullet Settings / Missile Settings / Other Settings 下的 9 项配置；启动后文件不被反复改写（无回写循环）；服务端日志无配置错误
- [ ] 客户端启动后生成 `config/cgcmoverrider-client.toml`，包含 Visual Settings / Other Settings / PreLoad Settings / Paint Editor Settings（枚举 `WORKSHOP`/`TACZ`、`LEFT`/`RIGHT`）/ Scope Shader Settings；修改枚举与列表项后重启或触发配置重载，值正确保留且无回写循环
- [ ] 服务端运行中修改 `config/cgcmoverrider-server.toml` 触发配置重载：在线客户端不报错，服务端日志无异常；`/cgcmoverrider version` 仍正常

### 指令

- [ ] 权限等级 2 执行 `/cgcmoverrider version`：返回带 `[CGC Mixin Overrider]` 前缀的 `CGC Mixin Overrider: v...`；权限等级 0/1 无法执行该根指令下任何子指令
- [ ] `/cgcmoverrider debug status` 仍正常输出 F34 集成状态并写入 `[cgcmoverrider-debug]` 日志
- [ ] `score string create/remove/set/get/unset`：创建、重复创建提示已存在、设置/读取、取消设置后 get 返回空串、移除、对不存在计分板 get/remove/set/unset 提示不存在；中文/英文客户端反馈正确
- [ ] `score float create/remove/set/get/unset`：创建、重复创建提示已存在、设置浮点值（如 `1.5`）后 get 显示 `1.5`、unset 后 get 显示 `0.0`、移除后提示不存在
- [ ] `/cgcmoverrider signal test_sig 40` 返回成功；立刻 `/cgcmoverrider dump` 生成服务端工作目录 `cgcmoverrider_dump.txt`，`signals:` 下出现 `test_sig remainingTicks<=40`；等待超过 40 tick 后再次 dump 不再出现；日志含 `[cgcmoverrider-debug] dump written to ...`
- [ ] `/cgcmoverrider dump` 的 `floatScores:` / `stringScores:` / `compoundTagScores:` 列出已创建的计分板及玩家数据；`compoundTagScores` 含 `__BUILTIN_PLAYER_EXTRA__`

### 持久化与同步生命周期

- [ ] 设置字符串与浮点计分板值后重启服务端/重新进入世界，`score ... get` 仍能读回原值（SavedData 持久化）
- [ ] 服务端在线时客户端登录/登出/重新进入世界、玩家死亡重生、切换下界/末地维度：服务端日志无异常，客户端无未知消息/解码错误，`/cgcmoverrider debug status` 与 `version` 仍正常；客户端断开世界后缓存被重置（后续 F11 接入后可进一步验证同步值）
- [ ] 服务端设置 `defaultBlockAimWhileReloading=true` 并触发配置重载后，在线客户端不报错；具体瞄准行为需待 F11/F14 接入后验证

## F01 扩展枪包数据解析与同步（待测试）

> F01 仅完成解析与同步挂载，无独立玩法入口；可通过服务端/客户端日志与资源重载观察。数值消费随 F02–F10 接入。

- [ ] 服务端加载含合法 `extras` 的枪械/配件/子弹数据（如 `durability`、`shield`、`deflection`、`block_table.table` 内联条目）后无异常/无 Mixin 应用失败，枪械可正常使用
- [ ] `extras` 字段类型错误（如 `durability: "abc"`、`shield.blocking_angle: "x"`、未知枚举值）时，日志出现 `[cgcmoverrider] Malformed extras field ...` 警告，其余字段与该枪包仍正常加载
- [ ] 枪械/配件/弹药索引加入 `misc`、`preview`、`preview_scale`、`preview_offset_x/y/z`、`preview_title`、`preview_detail`、`tooltip_hide_flags` 及 `hidden`/`hide_in_game`：服务端与客户端加载/重载无报错（展示效果待 F02/F27）
- [ ] `ammo_types` 内嵌 `bullet` / `hidden_attachment` 与 `block_table.table` 内联条目在服务端、客户端同步解析无报错；仅填写 `reference` 的条目当前不会加载外部 `AMMO_DATA`/`RESISTANCE_TABLE_DATA` 文件（暂缓项）
- [ ] 服务端执行资源重载或客户端重连后，客户端通过 CGC 数据包同步获得 extras 且无解析错误/无 `extras` 丢失告警

## F06 瞄准抖动（待测试）

> 需要含 `extras.aim_shake` 的枪械数据，例如 `amplitude_y_rot: 2.0`、`amplitude_x_rot: 1.5`、`frequency_hz: 0.5`、`randomness: 0.1`、`delay: 0`。服务端与客户端均需加载同一枪包。

- [ ] 手持含 `aim_shake` 的枪械并进入瞄准状态：镜头开始按配置幅度/频率持续抖动，停止瞄准或切到手枪后抖动立即停止；再次瞄准会重新等待 `delay` 后开始抖动
- [ ] 修改 `aim_shake` 的 `delay` / `frequency_hz` / `randomness` / `dynamic_phase_offset` / `phase_offset_*` 后重载资源：瞄准抖动时序与幅度符合配置，无报错
- [ ] 在开镜/机瞄与第三人称视角下抖动均只影响镜头画面，不改变玩家实际开火方向与 CGC 归零/后坐力计算；启用光影或 F3 调试界面时无崩溃/渲染异常
- [ ] 使用带 `Extras.AimShakeXModifier` / `AimShakeYModifier` / `AimShakeFrequencyModifier` 浮点标签的枪械（或玩家扩展数据）：对应方向幅度/频率按 枪械倍率 × 玩家倍率 叠加（当前玩家扩展数据写入待 F11，可先验证枪械 NBT 或直接修改数据文件）
- [ ] 服务端执行 `/cgcmoverrider shake trigger <player> 2 1 1500 0.5 0.1`：目标客户端看到约 1.5 秒抖动，日志出现 `[cgcmoverrider-debug] shake trigger ...`；执行 `/cgcmoverrider shake stop <player>` 后抖动立即停止，日志出现 `shake stop`；瞄准抖动不受 `shake stop` 影响
- [ ] 抖动期间退出世界/重新连接：客户端无残留抖动或异常，日志无解码错误

## F07 枪械护盾（待测试）

> 需要含 `extras.shield`（以及 `durability`、`aim_shake` 等测试项按需）与 `extras.penetration` 的枪械/子弹数据。

- [ ] `blocking_condition: when_aiming`：仅完全进入瞄准时正面受击被格挡（受击者不受伤；近战/箭矢/火焰弹等可拦截伤害来源）；未瞄准或来自背后的攻击正常受伤；格挡方向角度随 `blocking_angle` 变化
- [ ] `blocking_condition: when_not_aiming` 与 `always`：分别在未瞄准/任意状态触发格挡，行为与配置一致
- [ ] 枪械 `Extras.OverrideBlockingPower`（浮点）覆盖 `shield.blocking_power`：带不同 `extras.penetration` 的子弹命中时，穿透值低于有效威力上限被格挡、达到或超过上限不格挡；`penetration` 位于 `[0.5 × 上限, 上限)` 时按上游公式不取消伤害但仍触发格挡与耐久扣除
- [ ] 格挡后枪械 NBT `Extras.DurabilityDamage` 增加 `base_durability_damage + extra_durability_damage_on_blocked`（有格挡因子）或 `base_durability_damage`（因子为 0）；达到 `extras.durability` 上限后护盾失效不再格挡（后续技能系统可通过 `ON_SHIELD_BREAK` 接收）
- [ ] 斧类（玩家或生物手持斧）在格挡正面近战且 `can_be_disabled_by_axes: true` 时：枪械进入 `cooldown` tick 物品冷却，冷却期间无法格挡；`can_be_disabled_by_axes: false` 时不进入冷却；投射物攻击不会触发破盾冷却
- [ ] 服务端/客户端无异常日志，近战、箭矢、CGC 子弹、爆炸/自定义来源伤害均按上述规则拦截，未被格挡的伤害数值与未装护盾时一致

## F05 枪械耐久（待测试）

> 需要含 `extras.durability`、`damage_probability`、`show_vanilla_damage_bar`、`remove_on_damaged`、`remove_delay` 的枪械数据；服务端与客户端使用同一枪包。

- [ ] 枪械 `extras.durability: 3`、`damage_probability: 1.0`：每次成功开火后枪械 NBT `Extras.DurabilityDamage` 增加 1（物品栏同步刷新），第 3 次开火后耐久达到上限；第 4 次开火被拦截且不再消耗弹匣子弹/生成子弹；日志无异常
- [ ] 连发模式枪械 `durability: 1`：首发后损坏，本次连发后续子弹不再生成、不再消耗弹匣子弹；非连发模式损坏后无法开火
- [ ] `damage_probability: 0` 时开火永不扣耐久；`damage_probability: 0.5` 时多次开火后耐久伤害按概率增长（非每次必增）
- [ ] `show_vanilla_damage_bar: true` 且已受损时，客户端物品栏/手持物品显示原版耐久条，宽度随 `DurabilityDamage / durability` 缩短、颜色由绿变红；`show_vanilla_damage_bar: false` 时不显示原版耐久条；其他原版/模组物品耐久条不受影响
- [ ] 任何 `durability > 0` 的枪械物品 Tooltip 均追加灰色 `耐久：剩余 / 上限`（英文客户端 `Durability: remaining / max`），且不破坏 CGC 原有枪械 Tooltip；耐久为 0 时不追加
- [ ] `remove_on_damaged: true`、`remove_delay: 20`：损坏后主手持有约 20 tick 后枪械数量减少 1/消失（延迟 0 时损坏后很快移除）；延迟期间切换副手/切枪不再持有主手时，待执行任务仍按原定时间移除该枪械物品
- [ ] 损坏后延迟移除执行前登出再重新进入世界：不会误移除其他槽位枪械，重新登录后主手若仍是损坏枪械可再次触发延迟移除
- [ ] 与 F07 护盾联动：格挡后 `Extras.DurabilityDamage` 按护盾配置增加并触发耐久条更新；达到 `durability` 上限后护盾失效且 `ON_SHIELD_BREAK` 行为保留；未出现重复扣减或异常日志
- [ ] 资源重载/客户端重连后枪械 `Extras.DurabilityDamage`、损坏拦截、耐久条与 Tooltip 保持正确

## F02 模块配件与物品元数据（待测试）

> 需要 `category: "module"` 的配件索引、枪械 `allow_attachment_types` 包含 `"module"`，以及按 CGC `attachment_tags` / `gun_attachments` modtags 配置的安装关系；`misc`、`hidden`、`tooltip_hide_flags` 按索引测试。

- [ ] 含 `category: "module"` 的配件索引在服务端/客户端加载无报错；该配件显示在 `cgcmoverrider:module`（模块）创造页，不在原版 CGC 配件分类页中；隐藏或 `misc: true` 的 module 配件不在模块页
- [ ] `misc: true` 的枪械/配件从 CGC 对应分类创造页消失并出现在 `cgcmoverrider:misc`（杂项）页，按 `slot_sort` 排序；枪械使用首个开火模式与默认弹匣构建；`hidden`/`hide_in_game` 的物品不出现在杂项页或任何 CGC 页
- [ ] 创造页标题与 `MODULE` 分类名称中英文正确（`杂项`/`Misc`、`模块`/`Module`）；两个新页图标与搜索栏正常，启动/切页/资源重载无异常日志
- [ ] `allow_attachment_types` 包含 `"module"` 的枪械打开改装界面，显示模块分类槽位（图标复用未知配件图标）并可安装/拆卸模块配件，枪械 NBT 使用 `attachment_module` 键保存；未声明安装关系的模块配件不可安装；`allow_attachment_types` 不含 `module` 时不显示模块槽位
- [ ] 改装界面可选配件列表与各个分类按钮对齐，模块分类的配件列表不越界/不偏移；安装弹匣仍按 CGC 既有逻辑卸载枪内弹药
- [ ] 枪械索引 `tooltip_hide_flags`（如 `["description", "state_info"]`，大小写混用）隐藏 CGC 枪械 Tooltip 对应部分（`description` / `state_info` / `base_info` / `enchantment_info` / `guide_tip` / `detail_info`），其他部分正常显示；未知 flag 不报错；未配置时 Tooltip 与原版 CGC 一致
- [ ] 弹药索引 `hidden` 隐藏行为正常；弹药 `misc` 字段不改变弹药创造页归类（当前不消费）
- [ ] 资源重载/客户端重连后 `MODULE` 分类、新创造页与元数据行为保持正常；无 Mixin 应用失败/枚举相关异常日志

## F08 子弹扩展弹道与命中效果（待测试）

> 需要含子弹 `extras` 的枪械/弹药数据与服务端 `config/cgcmoverrider-server.toml` 的 Bullet Settings；建议准备内联 `block_table.table` 条目，例如 `oak_planks`（`resistance: 1, destroyable: true, show_particle: true, deflectable: false`）、`stone`（`resistance: 2, destroyable: true, show_particle: true, deflectable: false`）、`#minecraft:logs`（`resistance: 3, destroyable: false, show_particle: true, deflectable: true`）。全局 `blockResistanceTable` 每行格式为 `键,resistance,destroyable,showParticle,accumulateDamage,deflectable`。服务端与客户端使用同一枪包。

- [ ] 穿透足够（如 `penetration: 2`）射击 `oak_planks`（抗性 1）：方块被破坏并发出破坏粒子/音效，子弹继续穿透；剩余穿透为 1 后命中 `stone`（抗性 2）时不再直接穿透，而是进入累积破坏
- [ ] `penetration_decay: true` 穿透方块后：子弹速度与后续伤害按“剩余穿透 / 初始穿透”比例下降（剩余为 0 时低于速度阈值停止），弹道明显变慢/停住；`penetration_decay: false` 时速度与后续伤害不衰减
- [ ] 关闭 `shouldDestroyBlock`（`false`）时：`destroyable: true` 的方块不再被直接破坏或累积进度，穿透时仅按 `show_particle` 显示粒子并按 `render_penetration_bullet_hole` 显示弹孔；内联条目标记 `bypass_global_destroy_limit: true` 时仍可破坏方块与累积进度
- [ ] 全局 `blockResistanceTable` 添加 `minecraft:stone,2,true,true,true,false` 与 `#minecraft:logs,3,false,true,true,true`：对应方块按配置生效；配置触发重载后新表立即生效；写入格式错误行（字段数不足/非布尔/非法方块 ID）时日志输出 `[cgcmoverrider] Invalid blockResistanceTable entry ...` 警告并忽略该行，其余条目仍生效
- [ ] 穿透不足（如 `penetration: 1` 对 `resistance: 2`）：每次命中不破坏方块而累积 `0.5` 进度，画面出现原版方块裂纹并逐次加深；第二次命中累计满后方块破坏，子弹按溢出伤害继续穿透（未破坏前子弹停在方块处）
- [ ] 偏转：`deflection: true`、`max_deflection_count: 2`、`deflection_speed_factor: 0.5`、`deflection_damage_factor: 0.5`、`min_incidence_angle: 30` 射击 `deflectable: true` 方块：擦射（入射角 ≥ 30°）发生反射、速度减半、后续命中实体伤害逐次减半，超过 2 次后不再偏转；接近垂直命中（入射角 < 30°）不偏转；`render_deflection_bullet_hole` 控制偏转弹孔显示
- [ ] 近炸引信：启用 CGC 爆炸的子弹设置 `proximity_fuze_range > 0`、`proximity_fuze_arming_ticks` / `proximity_fuze_arming_distance`、`proximity_fuze_min_speed`：子弹达到解锁 tick 与距离且速度足够后，从目标附近掠过会在范围内引爆；未解锁、速度不足或超出范围时不会触发；未启用爆炸的子弹不触发
- [ ] `start_explosion_delay_on_impact: true`：向空中射击并等待超过引信时长，子弹不在命中前空中起爆；随后命中实体或方块时正常爆炸；设为 `false` 时引信超时在原行为下起爆
- [ ] 弹孔开关：`render_normal_bullet_hole: false` 时普通方块命中不显示 CGC 默认弹孔；`render_penetration_bullet_hole: false` / `render_deflection_bullet_hole: false` 分别关闭穿透（含出口）与偏转弹孔，设为 `true` 时对应弹孔正常显示且不重复
- [ ] 未配置抗性表的方块保持 CGC 默认命中行为（单次命中、普通弹孔/爆炸/丢弃正常），无重复粒子、重复弹孔或重复破坏；服务端/客户端日志无异常
- [ ] 与 F07 护盾联动：`penetration: 2` 子弹先穿透 `oak_planks`（消耗 1）后再命中 `blocking_power: 2` 的护盾时，按剩余穿透 1（小于上限）被格挡；未穿透方块的同种子弹（穿透 2，达到上限）不被格挡
## F29 可视化方块破坏进度（待测试）

> 与 F08 共用抗性表与方块破坏流程；需要客户端与服务端同时进入世界，并准备另一名位于同一区块的玩家用于观察同步。

- [ ] 子弹多次命中 `destroyable: true` 方块且穿透不足时：方块保持存在，附近玩家看到原版破坏裂纹按进度从阶段 0 逐步加深到 9；进度打满后方块破坏并产生粒子/音效，裂纹清除
- [ ] 进度未满时停止射击：方块裂纹保留；超过约 100 tick（5 秒）未再受击后，在每 50 tick（2.5 秒）检查的时机裂纹自动清除；期间再次命中会刷新计时并从当前进度继续累积
- [ ] 多玩家同步：同一区块内的其他玩家看到相同的裂纹阶段；远离方块或位于其他维度的玩家不显示该裂纹；中途新登录/进入跟踪范围的玩家不会立即看到已有裂纹（需下一次命中或清理）
- [ ] 进度不持久化：存在未满进度时重启服务端或退出重进世界，原方块进度归零且无残留裂纹；服务端停止后重新启动无异常
- [ ] `shouldDestroyBlock: false` 时打不破可破坏方块且不出现累积裂纹；内联抗性条目 `bypass_global_destroy_limit: true` 仍可正常累积进度、显示裂纹并破坏
- [ ] 与 CGC 默认流程协调：同一方块只触发一次破坏（无重复粒子/音效/破坏事件），无抗性条目的方块保持 CGC 默认行为；带爆炸的子弹仍按 CGC 爆炸逻辑破坏方块且不与累积进度冲突

## F10 抓钩弹与拉拽（待测试）

> 需要含 `extras.hook` 的子弹数据（如 `is_hook: true, max_length: 32, type: chasing, force: 1.0, acceleration: 2.0`）；服务端与客户端使用同一枪包。`pulling` / `chasing` / `converging` 可用不同弹药或枪械分别准备。调试指令需权限等级 2。

- [ ] `is_hook: true`、`type: chasing` 命中生物：子弹消失且不对目标造成普通伤害/方块效果，服务端/客户端日志无异常；客户端看到射手到目标的绳索与线框钩头；射手被拉向目标、目标不被拉拽；接触目标附近或距离超过 `max_length` 后连接断开且绳索消失
- [ ] `type: pulling` 命中生物：目标被拉向射手，射手不被拉拽；命中方块时不建立连接且子弹消失，不产生方块破坏/弹孔/爆炸；`converging` 命中生物时双方以半力相向拉拽，命中方块时射手被拉向命中点
- [ ] 断开条件：射手或目标死亡/移除、目标切换维度、距离超过 `max_length`、中间出现遮挡方块、锚点方块被破坏或变成液体、主动释放 → 连接断开、客户端绳索消失且无残留拉拽力
- [ ] 服务端执行 `/cgcmoverrider hook release <player>`：返回释放数量并写入 `[cgcmoverrider-debug] hook release player=... count=...` 日志，下一 tick 客户端绳索清除且不再拉拽；玩家携带连接登出再登录无残留；服务端停止无异常
- [ ] 非钩爪子弹（`is_hook: false` 或未配置 `hook`）保持原版/F08/F07 命中流程且不建立连接；钩爪弹命中实体不触发普通伤害、护盾格挡或方块默认效果；服务端/客户端日志无 Mixin 应用失败或解码错误
- [ ] 客户端渲染限制确认：绳索起点位于实体持有点而非第一人称枪口；飞行中子弹不显示绳索；附近其他玩家也能看到连接与断开同步；连接建立时目标实体未加载的极端情况下不崩溃

## F28 冲刺与近战等状态扩展（待测试）

> 冲刺与致盲可通过服务端调试指令验证；近战事件/趴下事件/倍率事件需要后续 F12 订阅器（或临时监听代码）观察事件载荷与取消效果，当前先验证原流程回归与无 Mixin 报错。

- [ ] 服务端执行 `/cgcmoverrider dash omni_directional <player> 0 -30 1.5 10 20 0.95`：玩家沿视线方向（含俯仰）冲刺，约 10 tick 后停止控制；冷却约 20 tick 内再次执行被拒绝（回复拒绝且日志 `started=false`），冷却结束后可再次触发；日志出现 `[cgcmoverrider-debug] dash ...`
- [ ] `/cgcmoverrider dash ground_follow <player> 0 0 1.0 10 0 0.95`：玩家水平冲刺；正前方为一格高障碍时抬升越过（Y 速度 `0.42`），正前方两格高实心墙时水平碰撞并结束冲刺；配置 `selfImpactDamage > 0` 时撞墙受到一次自伤
- [ ] `/cgcmoverrider dash blink <player> 0 0 1.5 5 0 0.95`：冲刺期间穿过方块无碰撞，约 5 tick 后恢复物理碰撞且速度清零，不卡在方块内、不穿出世界边界；无异常日志
- [ ] `impactDamage > 0` 时对路径上的生物（如僵尸）执行冲刺：接触到的生物受到伤害且冲刺继续直到结束；无碰撞时不受 `selfImpactDamage`；对已移除目标或冷却中目标触发被拒绝（日志 `started=false`）
- [ ] 冲刺期间退出世界/死亡/停服：无残留冲刺、冷却或 `noPhysics` 状态；重新登录后玩家可正常移动并可再次冲刺
- [ ] 近战流程回归：使用枪械近战命中生物仍正常造成伤害/击退/目标效果，击杀生物时正常死亡，原 `ShooterMeleeEvent` 行为不变；服务端日志无 Mixin 异常（`MeleeHitEvent`/`MeleeDamageEvent` 改伤害或取消、`MeleeKillEvent` 的观察与取消语义待 F12 订阅器接入后验证）
- [ ] 趴下与倍率回归：CGC 趴下/起身切换、开镜滚轮切换倍率仍正常工作，趴下状态实际变化时 `LivingEntityCrawlSetEvent` 仅发布一次（需 F12 监听观察）；`LivingEntityZoomSetEvent` 被监听取消后倍率 NBT 不被写入、恢复正常（需 F12 监听观察）
- [ ] 致盲：对僵尸执行 `/cgcmoverrider blind <zombie> 100`，日志出现 `[cgcmoverrider-debug] blind ...`；致盲期间僵尸无法将玩家设为目标、无法通过视线判定追击；约 100 tick 后恢复正常索敌；`/cgcmoverrider blind <zombie> 0` 立即清除；对非生物目标提示“目标不是生物”，无异常日志
- [ ] 启动日志无 `Mixin apply failed`（尤其 `LivingShooterAspectAccessor`、`LivingShooterProneMixin`、`LivingShooterZoomMixin`、`DefaultGunAttackMixin`、`LivingEntityBlindMixin`、`MobBlindMixin`），refmap 映射正常应用

## F11 枪械脚本 API 与 NBT 属性修饰（待测试）

> 需要枪包内使用 Lua 脚本的枪械，在脚本中调用本次新增的 `GunScriptApi` 方法（并观察服务端/客户端日志）；NBT 修饰键可直接写入枪械物品 NBT 的 `Extras` 复合标签（如 `/give` 带 NBT 的枪械）或由脚本 `setGunExtraFloat` 写入。服务端与客户端使用同一枪包。

- [ ] 脚本调用 `getGunExtrasTag()` / `getGunExtraFloat/Int/String/Boolean(key[, default])`：有键时返回对应值，缺失键返回传入默认值（未传时返回 0/空串/false）；调用 `setGunExtra*` 写入后读回一致，`removeGunExtra` 移除后恢复默认；写入浮点/布尔键后下一条属性缓存读取立即反映新值
- [ ] 玩家扩展数据：服务端脚本 `setPlayerExtraFloat/String/Boolean` 后 `getPlayerExtra*` 读回一致，重新登录后仍保留，且其他客户端/重连客户端能读取到同步值；客户端脚本写入仅更新本地状态，重启/重连后不保留（当前限制）
- [ ] 计分板 getter/setter：服务端脚本对 `Var_<name>` / `VarFloat_<name>` / `VarString_<name>` 调用 `setPlayerScore*` 返回 `true`，随后 `/cgcmoverrider score float|string get ...` 或原版计分板 `tacz_<name>` 可读到相同值；前缀不匹配时返回 `false` 且不写入；`getPlayerScore*` 在服务端读回同一值，客户端可读取已同步整数计分板，浮点/字符串客户端读取按当前限制返回默认值
- [ ] 脚本调用 `dispatchSignal("test_sig", 40)` 后 `/cgcmoverrider dump` 的 `signals:` 出现 `test_sig`；`getWindowWidth/Height/GuiScaledWidth/GuiScaledHeight/GuiScale` 客户端脚本返回与窗口/界面缩放一致的数值，服务端脚本均返回 `0`
- [ ] `getUsingUnderBarrel` / `setUsingUnderBarrel`、`getCurrentExtraAmmoId` / `setCurrentExtraAmmoId`（空字符串清除）、`getUnderBarrelRootTag` / `getOrCreateUnderBarrelRootTag` / `deleteUnderBarrelRootTag` 读写结果与枪械 NBT 一致，删除后重新读取为空标签
- [ ] 枪械 `Extras.RPMModifier: 0.5`（或脚本/玩家同名乘数）：射速明显减半；枪械与玩家扩展数据同名键同时存在时按“枪械值 × 玩家值”叠加；`AimTimeModifier` 缩放完全进入瞄准所需时间；极值（如 `0` 或过大值）不会导致除零/卡死，RPM 处于合理上下限
- [ ] `ReloadTimeModifier` / `BoltSpeedModifier` 缩放默认换弹/拉栓各阶段时长（默认换弹枪械与默认拉栓枪械均生效）；`DrawSpeedModifier` 缩放服务端切枪/收枪延迟；脚本自定义 `TICK_RELOAD` / `TICK_BOLT` 时脚本自行调用 `getReloadTimeModifier()` / `getBoltTimeModifier()` 能取得相同乘数
- [ ] `Stand/Move/Sneak/Lie/Aim` 前缀的 `RecoilModifier` 与 `SpreadModifier`：在各射击状态开火时后坐力与散布按对应键缩放；仅配置 `AllRecoilModifier` / `AllSpreadModifier` 时以上状态均回退生效；趴下状态读取 `Lie` 键；`getRecoilModifier()` / `getSpreadModifier()` 返回当前状态有效值
- [ ] `JumpSpreadModifier`（枪械/玩家 NBT 或脚本）与枪械 `extras.jump_spread_modifier` 叠加影响空中散布：跳跃/空中开火时散布按乘积变化，地面开火不受跳跃倍率影响；两者缺失时保持 CGC 默认
- [ ] 行为开关 `block_aim_while_reloading`：换弹期间按住瞄准键无法进入瞄准（完全进入瞄准被打断/阻止）；枪械未配置时跟随服务端 `defaultBlockAimWhileReloading`，配置 `true`/`false` 可覆盖该全局默认；换弹结束后恢复正常瞄准，服务端与客户端表现一致
- [ ] 行为开关 `only_bolt_on_release: true`：按住开火键不自动拉栓，松开开火键后才开始拉栓；设为 `false` 时保持 CGC 原拉栓时机；`disable_scroll_on_aim: true` 时瞄准期间滚轮不再切换倍镜/快捷栏，取消瞄准后恢复
- [ ] 行为开关 `apply_builtin_attachments_modifiers: false` 时枪械不再应用内置配件属性修饰（对比未配置/`true` 时的 RPM、ADS 等差异）；未配置该键的枪械保持 CGC 默认行为不变
- [ ] `refreshVariable` / `refreshAllVariable` / `parseExpression` / `modify` / `storeLockingTarget` 在 Lua 中调用不报错（当前为预留占位/空实现）；写玩家扩展数据、枪械扩展数据、计分板后不产生并发修改/重入异常，服务端/客户端日志无脚本错误或 Mixin 报错

## F15 动作锁与输入/交互禁用（待测试）

> 使用权限等级 2 的服务端指令 `/cgcmoverrider actionlock ...` 验证；需要一名在线客户端玩家。动作名见调试指令表，指令执行记录 `[cgcmoverrider-debug] actionlock ...` 日志。

- [ ] `/cgcmoverrider actionlock lock <player> fire 100 testid`：`get <player>` 显示 `FIRE`；锁定期内客户端无法开火，约 100 tick 后自动解锁可恢复开火；日志出现 `op=lock ... ticks=100 id=testid` 与解锁后的同步；`remove <player> fire testid` 可立即解锁；`lock ... 0 testid` 也可移除
- [ ] 分别锁定 `aim` / `shoot_key` / `reload` / `inspect` / `zoom`：客户端与服务端均阻止对应操作；其中 `aim` 锁定时正在瞄准会被立即取消瞄准，`reload` 锁定时无法开始换弹且正在进行的换弹被中断并恢复 `NOT_RELOADING`，`zoom` 锁定无法切换倍率，`shoot_key` 阻止开火；解锁后对应操作恢复正常
- [ ] 分别锁定 `sprint` / `walk` / `jump`：客户端锁定期间无法冲刺、前进/后退/左右移动被阻止（`walk`）、无法跳跃；服务端状态同步一致；解锁后移动与跳跃立即恢复
- [ ] 锁定 `rotate`：锁定期内本地玩家鼠标/视角转动被阻止（外部传送或强制转向不受影响）；解锁后视角恢复正常；`missile_fire` 锁定不报错且当前无实际拦截（保留枚举）
- [ ] 锁定 `drop`：锁定期内按丢弃键（Q/双击 Q/Ctrl+Q）不会掉落物品；在背包界面内用丢弃键、拖出/快捷移动（Shift 点击）与数字键丢弃同样被阻止，背包内容与服务端一致无不同步/回弹异常
- [ ] 锁定 `inventory`：锁定期内无法切换快捷栏数字键、滚轮/副手交换键无效、无法点击/拖拽背包物品、无法使用右键交互与打开容器；服务端 `inventory` 锁定期间玩家掉线与重连后状态一致；解锁后背包操作与交互恢复
- [ ] 状态锁：`statuslock <player> aim <status> sid` 后在未进入状态前 `get` 不生效；`statusenter <player> <status>` 后进入锁定，`get` 显示 `AIM`，`statusleave` 或 `removestatus` 后解除；重复进入/离开不产生重复条目或异常日志
- [ ] 内部锁：`internal <player> sprint iid` 后持续生效（不随 tick 过期），`removeinternal` 后解除；`clear <player>` 清空全部定时/状态/内部锁并同步客户端；对无锁定玩家执行 `clear` 不报错
- [ ] `disableitem <player> 100`：目标玩家主手物品进入约 100 tick 冷却，冷却期间无法使用/右键交互（原版与 CGC 枪械均被拦截）；冷却结束后恢复正常；`ticks` 参数必须 ≥1；日志出现 `op=disableitem ... ticks=100`
- [ ] 网络与状态同步：多次连续锁定/解锁时客户端以 revision 递增应用（旧 revision 消息不会覆盖新状态），`get` 与服务端日志一致；被锁玩家重新登录、死亡重生、切换下界/末地维度后锁状态按服务端重新初始化且不残留客户端拦截；服务端停止/重启后无残留锁与异常
- [ ] 启动日志无 `Mixin apply failed`（尤其 `ServerGamePacketListenerImplMixin`、`LivingShooterZoomLockMixin`、`LivingShooterBoltLockMixin`、`LocalShooter*LockMixin`、`KeyboardInputMixin`、`MinecraftKeybindMixin`、`InventorySwapPaintMixin`、`EntityTurnMixin`），refmap 映射正常应用

## F03 多弹种与临时切换弹药（待测试）

> 准备带 `extras.ammo_types` 多弹种的枪械与对应弹药（至少两种，可分别配置 `switch_ammo_condition`），服务端与客户端使用同一枪包；默认按键 `K`，调试指令需权限等级 2。

- [ ] 未持枪或枪械未配置多弹种时按 `K` 不打开界面；配置多弹种时按 `K` 打开环形选弹界面并显示弹种图标/名称/数量，鼠标移动高亮扇区，左键或再次按 `K` 发送切换请求，Esc 可关闭；创造与生存模式均验证
- [ ] 切换成功后枪械 NBT `Extras.ExtraAmmo` 写入目标弹种（切回默认弹种时移除），服务端日志出现 `[cgcmoverrider-debug] switch ammo ...`；HUD/弹匣/备弹/开火弹丸数据与数量/枪声随新弹种变化，客户端触发一次切枪动画
- [ ] `switch_ammo_condition`：`not_full` 满弹匣时拒绝、消耗部分弹药后可切；`empty` 弹匣有弹时拒绝、打空后（闭膛枪还需枪管无已上膛弹）可切；`none` 随时可切；换弹/拉栓中、目标弹种无效或与当前相同、非创造且无备弹时拒绝并提示，创造模式跳过库存检查
- [ ] 归还与库存：生存模式切弹按 CGC 卸弹规则归还旧弹匣弹药（闭膛枪未击发的枪管弹退回 1 发）；全类型创造弹药箱默认不归还，配置 `returnAmmoAllTypeCreativeAmmoBox: true` 后归还；创造模式切弹后新弹匣补满并在需要时补 1 发枪管弹
- [ ] 换弹/卸弹/掉落只使用当前弹种的备弹与容量（含扩容弹匣）；`OverrideBulletAmount > 0`（脚本或 NBT）时单发弹丸数量按覆盖值变化，`< 0` 恢复默认；`ammo_types` 的 `inherit` / `hide` / 配件内置来源合并去重正确，外部 `reference` 条目跳过且不崩溃
- [ ] `hidden_attachment`、`trigger_base_ammo_reload_event`、`auto_model_control`、`change_model_delay` 不驱动附件/模型切换或额外换弹（仅写入 `GunAmmoSwitchEvent`），无相关日志异常；切弹期间退出、切维度或死亡重进后无残留选弹界面/pending 动画
- [ ] `/cgcmoverrider gun info` 输出的 `ammo/mag/limit/barrel/available` 与 NBT 一致并写入日志；`/cgcmoverrider gun switchammo <ammoId>` 成功/拒绝反馈正确且与按键结果一致
- [ ] 启动日志无 `Mixin apply failed`（尤其 `GunExtraAmmoMixin`、`GunProjectileConstructorMixin`、`GunInventoryAmmoMixin`、`DefaultGunFireMixin`），refmap 映射正常应用

## F04 下挂枪械切换（待测试）

> 准备带 `under_barrel` 的主枪与下挂枪资源（含 `gun_display_namespace/prefix` 或主显示回退）；分别验证握把已安装配件、主枪内置握把、枪械自身三种下挂来源。服务端与客户端使用同一枪包；默认按键 `I`，调试指令需权限等级 2。

- [ ] 手持带有效下挂主枪按 `I`：切换为下挂枪（枪械位置/显示、HUD、开火模式、弹匣/枪管弹均为下挂数据），再次按 `I` 切回主枪且主枪弹匣/开火模式/配件保留；日志出现 `[cgcmoverrider-debug] switch underbarrel ...`
- [ ] 来源优先级与显示回退：握把已安装配件下挂优先于内置握把配件，再优先于枪械自身；下挂显示资源存在时显示 `gun_display_prefix + 主显示路径`（命名空间按 `gun_display_namespace`），缺失时回退主枪原显示且不崩溃；`gun` 无效或缺少下挂时按 `I` 无效、指令拒绝
- [ ] 下挂独立状态：在下挂模式切换开火模式、射击/换弹、安装/卸下配件、修改配件自定义数据、产生热量/过热/附件锁、调整激光颜色与获得经验，切回主枪后主枪这些状态不受影响，再切回下挂保留；NBT 位于 `Extras.UnderBarrelRoot`，主枪状态位于物品根标签，`Extras.UsingUnderBarrel` 正确切换
- [ ] F03 联动：下挂配置独立 `ammo_types` 时，下挂模式按 `K` 切换下挂弹种，主枪与下挂的 `Extras.ExtraAmmo` 互不覆盖；`/cgcmoverrider gun info` 的 `gun` 为当前下挂且 `ammo/mag/available` 为下挂数据
- [ ] `ignore_silencer: true` 进入下挂后射击恢复普通枪声距离并关闭消音；`ignore_silencer: false` 时保持消音效果（对比听觉或调试日志）
- [ ] `animation_lock_time`（例如 `1.0`）：进入下挂后锁定时间内无法瞄准/开火/蓄力/换弹/拉栓/切倍率/切换开火模式，正在瞄准会立即退出；时间结束后操作恢复；切回主枪无锁定残留
- [ ] 拒绝条件：换弹中、拉栓中按 `I` 或执行 `/cgcmoverrider gun underbarrel toggle` 被拒绝且状态不变；瞄准中切换会取消瞄准并重置动作状态，无卡死/残留瞄准
- [ ] `/cgcmoverrider gun underbarrel on|off|toggle` 成功/拒绝提示正确，重复 on/off 返回拒绝；`info` 的 `usingUnderBarrel` 与实际一致；登出重进后 `UsingUnderBarrel` 持久化且客户端动作锁不残留
- [ ] 限制确认：卸下握把不会自动清理原 `UnderBarrelRoot`（切回主枪正常，重装同下挂保留旧状态）；`UnderBarrelRoot` 无 `manager_group` 走默认组；启动日志无 `Mixin apply failed`（尤其 `GunItemUnderBarrelMixin`、`LocalShooterSwitchFireModeLockMixin`、F15 各 `LocalShooter*LockMixin`、`DefaultGunFireMixin`）

## F16 视角旋转限制与强制转向（待测试）

> 需要客户端与服务端同时使用本分支构建；服务端指令需要权限等级 2。建议准备另一名观察者玩家/实体或第三人称视角确认服务端 yaw/pitch 同步。

- [ ] 范围限制：`/cgcmoverrider rotation limit <player> 200 -30 30 -60 60 cmd1` 后玩家视角被限制在当前水平朝向 ±30°、俯仰 -60..60，继续移动鼠标在边界处停住且不会抖动；`/cgcmoverrider rotation get <player>` 返回限制与 `forcing=false`，日志出现 `[cgcmoverrider-debug] rotation op=limit ...`；`unlock <player> cmd1` 后视角恢复自由
- [ ] 定时与多来源：`ticks` 到期后限制自动解除，`limit <player> 0 ... cmd1` 移除同 `identifier` 的定时限制；同时添加两个不同 `identifier` 的限制时取交集（例如两个 ±30° 限制交集更窄，无交集时保持原视角不抖动）；`clear <player>` 立即清除全部限制；玩家死亡重生、退出重进、切换维度后限制不残留
- [ ] 状态限制与 F15 联动：先 `statusenter <player> focus` 再 `statuslock <player> focus -45 45 -30 30 sid1`，限制在当前状态存在期间生效（同 `(focus, sid1)` 的 F15 `ROTATE` 状态锁被范围限制替换），`statusleave <player> focus` 后限制自动解除；`statusenter` + `statuslock` + `unlockstatus <player> focus sid1` 立即解除；未进入状态时 `statuslock` 不生效；再配合 `actionlock lock <player> rotate 100` 时鼠标完全不可转动
- [ ] 立即强制转向：`/cgcmoverrider rotation force <player> 90 0 false 0` 后玩家视角立即朝向 yaw=90、pitch=0，客户端与观察者看到的服务端朝向一致，日志 `op=force ... started=true`；强制期间鼠标无法改变视角；`get` 显示 `forcing=true`（平滑期间）
- [ ] 平滑强制转向：`/cgcmoverrider rotation force <player> 90 -20 false 20` 时视角在大约 20 tick 内以 smoothstep 平滑转到目标（跨 ±180° 走最短弧），到达后保持约 10 tick；中途 `stopforce <player>` 立即停在当前角度并可重新控制视角；`relative=true` 时按当前角度叠加偏移
- [ ] 强制与限制/瞄准共存：存在限制时执行 `force`，强制期间可超出限制角度，结束后限制重新生效并把视角钳回范围；强制转向期间 CGC 开镜/瞄具/后坐力/抖动无崩溃，射击方向与服务端实际朝向一致；`started=false`（玩家不存活/无效参数）时给出拒绝反馈
- [ ] 网络与启动：快速连续执行限制/解锁/状态切换时仅接受递增 revision，同实体/同维度校验不误拒绝；进入下界/末地后旧限制不残留；启动日志无 `Mixin apply failed`（尤其 `EntityTurnMixin`），refmap 正常应用

## F17 镜头路径、远程相机与视角状态（待测试）

> 需要带 `rayTraceDistance` 配置（默认 128）的服务端与客户端构建；远程相机目标可先使用原版生物/盔甲架/掉落物。建议在有方块与实体的环境中测试 `state`/`trace`。

- [ ] 世界空间镜头路径：`/cgcmoverrider camera path <player> WORLD_SPACE 3000 10 70 10 90 -30 0 false false` 后相机在约 3 秒内沿 Catmull-Rom 样条平滑移动到目标坐标并转向 yaw=90/pitch=-30（切为第三人称背面视角），期间移动与鼠标转向被锁定；结束后恢复原视角、原相机类型与输入；日志 `[cgcmoverrider-debug] camera op=path ... session=...`
- [ ] 模型空间路径：分别以 `MODEL_SPACE_NO_ROTATION` / `MODEL_SPACE_Y_ROTATION_ONLY` / `MODEL_SPACE_WITH_ROTATION` 执行 `path`，相机终点相对玩家当前位置与朝向偏移符合命名（含玩家转动视角后的偏移）；`allowMove=true` / `allowRotate=true` 时可在镜头路径期间移动/转动；`<type>` 非法或坐标非有限时拒绝
- [ ] 路径中断与清理：路径播放中途执行 `/cgcmoverrider camera stop <player>` 或 `S2CMessageCameraPath` 空路径时立即恢复视角并通知服务端解绑；路径播放中退出重进、切换维度、死亡重生后无残留相机偏移/输入锁；`state` 显示 `pathSession=none`
- [ ] 远程相机：`/cgcmoverrider camera remote <player> <entity> 100 false false` 后玩家以第一人称跟随指定实体，移动/转向锁定，日志 `op=remote ... started=true`；目标实体移动时相机朝向随运动方向变化（静止时使用实体视线方向）；`allowMove`/`allowRotate` 为 `true` 时允许对应输入；`durationTicks` 到期、目标死亡/移除/跨维度或 `stop` 后恢复玩家相机并解绑
- [ ] 视角状态与射线追踪：镜头路径或远程相机激活时，`/cgcmoverrider camera state <player>` 输出的 `pathSession`/`remoteEntity` 与服务端解析视角 `origin`/`dir` 随相机变化并写入日志；`/cgcmoverrider camera trace <player>` 使用当前相机视角命中前方方块/实体并输出 `type`/`distance`/`entity`/`block`；无相机激活或客户端停止上报超过 5 tick 后回退为玩家自身眼位与视线
- [ ] 协同与相机回归：镜头路径/远程相机激活时执行 `rotation force`/限制，不崩溃且强制转向仅作用于玩家实体逻辑视角，停止相机后恢复正常；CGC 开镜/瞄具/手部渲染/第一人称显示在相机路径结束、远程相机结束及异常退出后均正常；`/cgcmoverrider camera stop` 后 `state` 无残留会话
- [ ] 启动与网络：启动日志无 `Mixin apply failed`（尤其 `CameraAccessMixin`、`KeyboardInputMixin`、`EntityTurnMixin`），refmap 含 `Camera#setPosition` 映射；客户端上报 `C2SMessageViewState` 与 `UPDATE_CLIENT_CAMERA` 无解码异常/日志刷屏；消息 ID 1010–1015 与服务端注册一致

## F18 自定义展示实体（待测试）

> 需要客户端与服务端同时使用本分支构建；服务端指令需要权限等级 2。展示实体参数通过原版实体同步发送，建议在客户端 `F3` 观察实体与日志；模型资源 ID 可先用不存在值验证退化线框。

- [ ] `/cgcmoverrider display spawn <player> "<modelId>" "<textureId>"` 在玩家位置生成展示实体，日志出现 `[cgcmoverrider-debug] display spawn ... entityId=...`；`/cgcmoverrider display list` 列出该实体 ID 与坐标；默认 `life=40` 后约 2 秒实体自动消失且列表为空
- [ ] 使用不存在的模型/贴图 ID 生成：客户端显示橙色线框调试盒（无模型时），`visible`、`scale` 更新后盒子立即隐藏/显示或缩放；`/cgcmoverrider display update <entity> visible false`、`scale 2.0`、`animation "idle"` 分别返回成功并写入对应日志，客户端同步变化
- [ ] 使用 CGC 可加载的模型与贴图资源 ID 生成：客户端按实体位置/朝向渲染模型与贴图，`life=-1` 时持续存在直到 `/cgcmoverrider display remove <entity>`；移除后实体消失、映射清理且日志记录 `display remove entityId=...`
- [ ] `spawn` 参数链：先 `life`，再 `animationId animationName`，再 `scale`，最后 `visible`；`visible=false` 时生成后不渲染模型但仍可被 `list`/`update`/`remove` 操作；缺省值时 `life=40`、`scale=1.0`、`visible=true`、无动画
- [ ] 多实体与生命周期：连续生成多个展示实体后 `list` 数量与坐标正确；登出重进/切换维度后实体不持久化（重启/重载后无残留）；服务端停止无异常；`display remove` 对非展示实体提示“目标不是自定义展示实体”
- [ ] 启动与同步：客户端/服务端启动日志无 `Mixin apply failed`、无实体类型/属性注册异常；`custom_display` 实体同步参数无解码错误；死亡动画、最大生命、免疫表、观看者过滤与粒子接口（F19 空实现）当前未由指令暴露，需结合后续 F12/F14 或自定义调用验证

## F24 附加 HUD 与状态覆盖层（待测试）

> 需要客户端与服务端同时使用本分支构建；服务端指令需要权限等级 2。建议准备带 `extras.ammo_types`、`extras.show_hud`、`extras.show_overheat_bar` 的枪械数据用于 HUD 扩展测试。

- [ ] `/cgcmoverrider hud add <player> test1 screen center top_left 10 10 0 1 "Hello"`：客户端屏幕左上角显示带阴影白色文字，日志出现 `[cgcmoverrider-debug] hud add ...`；`hud remove <player> test1` 后消失；`hud clear <player>` 清空该玩家全部 HUD，重复 remove 不报错
- [ ] 变量与格式：`hud add <player> var1 screen center top_left 10 40 0 1 "%VarName% %VarX$2% %VarID$1$(N/A)% %VarNotExist% %VarNotExist$(fallback)%"` 后在客户端显示玩家名、两位小数 X 坐标、默认值/未知回退；服务端日志无变量解析异常；`/cgcmoverrider score ...` 改变可观察变量后约 5 秒内刷新；`Var_/VarFloat_/VarString_` 计分板变量可通过 `hud add` 读取
- [ ] HUD 锚点/对齐/缩放/图片：分别使用 `screen/world`、`left/center/right` 与九宫格锚点及不同 `scale` 添加元素，位置随锚点/对齐变化；带 `imagePath`（已注册贴图资源位置）与 `imageWidth/imageHeight` 的 HUD 显示贴图；非法 `renderSpace`/`alignment`/`anchor` 返回无效参数提示且不添加
- [ ] 世界空间 HUD：`hud add <player> w1 world center center <x> <y> <z> 1 "World"`（坐标位于玩家前方约 5 格）显示在对应世界位置，转动视角时跟随投影移动、背对时隐藏；距离超过约 128 格或相机后方不显示；客户端无投影/矩阵异常
- [ ] HUD 同步生命周期：添加若干 HUD 后玩家死亡重生、切换维度、退出重进，客户端重新收到并显示已保存元素；`hud clear` 后重进不再出现；登出后服务端记录清除；隐藏 GUI（F1）时 HUD 与覆盖层不渲染
- [ ] 闪光覆盖层：`/cgcmoverrider hud flash <player> 1000 200 400 80` 后客户端全屏白色按 200ms 淡入、持续 1000ms、400ms 淡出，最大不透明度约 80%；`duration/strength` 边界（`strength 1/100`、`fadeIn 0`、`fadeOut 0`）不崩溃/不除零；日志记录 `[cgcmoverrider-debug] hud flash ...`
- [ ] 冻伤覆盖层：`/cgcmoverrider hud frostbite <player> 100` 后客户端显示细雪轮廓贴图并在约 5 秒后消失；玩家自身进入细雪/冻结状态（`getTicksFrozen()>0`）时不显示额外轮廓；`ticks 0` 立即清除；日志记录 `hud frostbite ...`
- [ ] TV 覆盖层：`/cgcmoverrider hud tv <player> 90 5.0 10.0 20.0` 后客户端显示左侧速度条、右侧高度条、顶部罗盘与右侧数值；`hud tv ... /invalid/path.png` 时背景贴图安全忽略不崩溃；`hud tvstop <player>` 立即停止绘制；日志记录 `hud tv ...` 与 `hud tvstop ...`
- [ ] 枪械 HUD 开关：主手枪械 `extras.show_hud: false` 时 CGC 默认 action bar 枪械 HUD 与归零文字不显示（`DefaultGunHudMixin`），F24 弹药图标与过热条也不显示；`show_hud: true`（或未配置）时恢复显示；`SelectAmmoScreen`（F03）与耐久条（F05）不受影响
- [ ] 附加弹药图标与淡出：主手持带 `extras.ammo_types` 的枪械显示当前弹种图标于屏幕右下角；切换弹种后图标位置/物品变化，客户端 `hudAmmoFadeOut` 设为如 `2000` 时切换后约 2 秒开始淡出并在 1 秒内消失，设为 `0` 时始终不淡出且不受开火/切枪干扰
- [ ] 过热条：持带 `heat_data` 且 `show_overheat_bar: true`（或未配置时跟随 `showOverheatBarByDefault=true`）的枪械开火后显示右下方过热条，颜色随热量由绿变红；配置 `show_overheat_bar: false` 或 `showOverheatBarByDefault=false` 时不显示；无 `heat_data` 的枪械不显示
- [ ] 启动与网络：启动日志无 `Mixin apply failed`（尤其 `DefaultGunHudMixin`），refmap 正常；消息 ID 1016–1022 与服务端注册一致；客户端 `C2SMessageGetVariable` 定期请求无解码错误/日志刷屏；断开世界后 HUD/覆盖层/变量缓存清空，重新连接无残留或重复元素

## 搁置测试

### F34 混合端插件集成（暂时搁置）

> 需要 Bukkit 混合端（Mohist/Arclight）与 MythicMobs / PlaceholderAPI 插件环境；待后续 F14/F24 接入实际触发点后再测。
> `callSkill` / `setPlaceholders` 尚未接入玩法入口，目前只能通过状态指令验证探测与可用性。

- [ ] 混合端（如 Mohist/Arclight，未装 MythicMobs/PlaceholderAPI）执行 status：`bukkit=true`，其余 `false`，无异常
- [ ] 混合端安装并启用 MythicMobs 后执行 status：`mythicMobs=true` 且 `mythicMobsUsable=true`；禁用/卸载插件后恢复 `false` 或优雅降级且不影响服务端
- [ ] 混合端安装并启用 PlaceholderAPI 后执行 status：`placeholderAPI=true` 且 `placeholderAPIUsable=true`；禁用/卸载插件后恢复 `false` 或优雅降级且不影响服务端

## 当前测试

> 本节记录 `feature/missile-and-sound-hooks` 分支新增的 F09 / F25 待测试项；均未做运行时验证。需要客户端与服务端同时使用本分支构建，服务端指令需要权限等级 2。

### F12 / F13 技能系统、条件与表达式（待测试）

> 需要服务端使用本分支构建；调试指令需要权限等级 2。准备 `config/cgcmoverrider/` 本地技能/条件/动作/值文件或数据包 `expansions/`/`cgcmoverrider/` 路径下的 YAML 资源包，以及可触发射击/换弹/瞄准/护盾/弹丸/近战事件的测试环境。首版动作库仅有 TriggerSignal/Message/RunCommand/Modify 子集/CancelSkill/Chain/Branch/Timer，未知动作会在首次执行时输出告警。

- [ ] 服务端启动日志出现 `Initial skill reload: success=true`，无技能加载异常；无 `config/cgcmoverrider` 目录时正常空载
- [ ] 在 `config/cgcmoverrider/skills/` 放置含 `Name`/`Trigger`/`Flags`/`Conditions`/`Actions`（如 `ON_PLAYER_TICK` + `TriggerProbability: 100` + `Message`/`TriggerSignal`）的 YAML：`/cgcmoverrider skill reload` 返回本地/数据包计数，`/cgcmoverrider skill list` 列出技能；放入非法 YAML 后重载失败并保留旧技能（事务回滚）且日志有错误来源
- [ ] `/cgcmoverrider skill trigger <player> <trigger> [magicNum]` 与 `reverse`：手动触发目标技能与反向动作，日志出现 `[cgcmoverrider-debug] skill ...`；`cancel <player> <skill> <duration> [runRemaining]` 取消状态与调度任务符合预期
- [ ] 可逆触发联动：`ON_AIM`、`ON_CROUCH`/`ON_STAND`、`ON_SPRINT`/`ON_STOP_SPRINT`、`ON_MOVE`/`ON_STOP_MOVE`、`ON_MAIN_HAND`、`ON_OFF_HAND`、`ON_HOT_BAR`、`ON_CHARGE`、`ON_LOCKING_TARGET` 进入触发技能、离开触发 `ReverseActions`；同时 `/cgcmoverrider actionlock statusenter/statusleave` / `get` 可观察到状态锁
- [ ] 实际事件：射击（`ON_SHOOT`）、开火前置/换弹（`ON_PRE_RELOAD`/`ON_POST_RELOAD`/`ON_RELOAD`）、瞄准（`ON_AIM`）、切枪（`ON_SWITCH_TO_GUN`）、切弹（`REQUEST_CHANGE_AMMO` 与 `ON_SWITCH_AMMO`）、下挂切换（`ON_SWITCH_TO_UNDER_BARREL`）、切开火模式、检视、近战攻击/命中/击杀、受击/死亡、弹丸命中实体/方块/击杀、子弹生成/丢弃/穿透/偏转/爆炸命中/爆炸击杀、护盾格挡/破盾、钩爪附着/脱离、倍率切换、爬行、改装（配件缓存变化）等触发对应技能
- [ ] `ON_SIGNAL`：`/cgcmoverrider signal test_signal 40` 后，对应快捷栏槽位持有匹配枪械的技能触发；`SignalState` 条件与 `SignalLife` 表达式读取剩余 tick 与预期一致；负时长瞬时触发后 `SignalState` 为 false
- [ ] 冷却与频率：同一技能 `Cooldown`/`CooldownGroup` 在冷却内不重复触发；`Frequency` 与 `KeepCheckTimes` 按 tick 周期检查；`TriggerProbability` 与 `RepeatTimes`/`RepeatDelay` 行为符合配置；`ReverseTriggerConditions` 冲突配置（NEED_TRIGGER_ONCE 与 NEED_NO_FAIL 同时存在）加载时报错
- [ ] 条件匹配：`Guns`/`Attachments`/`Lore`/`Name`（含 `UseRegex: true` 正则）分别匹配对应枪械、配件、描述文本与 `gunpack_skills.json` 映射；`StrictSourceMode` 对子弹来源枪械的判定与主手一致
- [ ] 内置条件：逐个验证 `AmmoCount`、`AmmoType`、`ArmorType`、`Biome`、`BulletFlyingTime`、`Chain`、`DamageType`、`EntityInRange`、`HasAttachment`、`HasEffect`、`HasItem`/`ConsumeItem`、`HasMod`、`HasNBT`、`HasPermission`、`HitBlockType`、`IsBraced`、`IsChangeAttachment`、`SelfStandsOn`、`SignalState`、`TargetIsEntities`、`TargetIsPlayer`、`Time`、`Variables`、`Weather`、`WorldType`；缺失上下文时返回 false 不抛异常
- [ ] `ConditionExpression`：`ALL_TRUE`、`ALL_FALSE` 与自定义 `C1 && !C2` 等组合表达式结果正确，条件结果通过 `C1..Cn` 注入
- [ ] 表达式求值：`/cgcmoverrider skill eval <player> "<expression>"` 验证算术/比较/逻辑/三目/字符串/函数（`str/double/int/bool/signalLife/getMainHandNBT/getSelfNBT/genUUID` 等）与变量前缀优先级（`Val_`、`VarFloat_`/`VarString_`、`Var_`、`PAPI_`/`VarPAPI_`、`Self`/`Target`/`VarSelf`/`VarTarget`/`Var`/裸变量）；模板 `$1..$n` 替换正确
- [ ] 选择器：`self`/`raw_target`/`target`/`bullet`/`raycast`/`entity`/`fixed_pos`/`vanilla`/`locking_target` 在有/无相机状态与目标上下文下返回预期实体列表；无相机状态时按玩家/实体视角 fallback 的射线追踪结果合理
- [ ] `values.json` / `values.yml` 的 `Val_` 值生效，资源包优先级与本地覆盖符合预期；`volatile_variables.yml` 可被解析且无异常
- [ ] F11 脚本 API 贯通：枪械脚本调用 `parseExpression` 返回求值结果、`modify` 修改 `HP`/`MaxHP`/`Hunger`/`AmmoCount` 或修饰键可观测、`storeLockingTarget` 后在 `/cgcmoverrider missile lock` 出现技能锁定目标
- [ ] 资源重载：运行中修改/新增本地技能或资源包 `expansions/{skills,conditions,actions}`/`cgcmoverrider/{skills,conditions,actions}` YAML 后触发 `/reload` 或数据包重载，服务端在下一 tick 事务重载且无异常；客户端无新增消息/解码错误
- [ ] 登出/重生/切换维度/服务端停止后技能冷却、反向动作、保持检查、调度任务与 `ActionLockManager` 状态清理正常；重进后登录主/副手/快捷栏技能按配置触发
- [ ] 启动日志无本分支新增 Mixin 失败；`core` 无平台 import；无新增网络消息 ID 冲突；未知动作出现 `[cgcmoverrider] Action '...' is not implemented yet (F14 ...)` 告警且服务端不崩溃

### F09 导弹制导与锁定对抗

> 准备带 `extras.missile` 的枪械与多类可用弹丸（至少覆盖 `semi_active_laser`、`tv`、`drone`、`active_radar` 及不同飞行剖面）；建议在有目标生物/玩家与遮挡物的开阔场景测试。调试指令输出写入 `[cgcmoverrider-debug] missile ...` 日志。

- [ ] `/cgcmoverrider missile info`：主手不是导弹枪时回复 `mainHandMissile=false`；持导弹枪时输出制导方式、`simpleLocking`、`mustLocking`、`lockingTime`、`maxSpeed`、`thrust`、`fuel`、`delay`、`profile`、`jammableAngle`、`maxJammingDistance`、`jammingRules` 与 NBT 覆盖状态，日志记录 `missile info ...`；数值与枪包 `missile` 字段及枪械 NBT 一致
- [ ] `/cgcmoverrider missile lock` 输出 `raw` / `simple` / `effective` / `skill` 目标与 `lockingTime`（无目标显示 `none`）；瞄准目标持续超过 `locking_time` 后 `simple`/`effective` 解析到目标，失去瞄准超过 `locking_remaining_time` 后清空；`clear` 清空全部锁定状态并回复成功
- [ ] `/cgcmoverrider missile enforcing true|false`、`profile -1|0|1|2|3`：写入/清除主手 NBT `Extras.EnforcingSimpleLockMode` 与 `Extras.MissileFlightProfileType`，再次 `info` 输出同步变化；`enforcing true` 时 `is_simple_locking: false` 的导弹也改走简单锁定；`profile 0..3` 覆盖飞行剖面而 `-1` 恢复枪包配置
- [ ] `/cgcmoverrider missile skilltarget <entity>` / `skillpos <x> <y> <z>` 与对应 `clear`：`lock` / `skill` 解析与技能锁定引导使用目标/坐标；`clear` 后回退为空；无权限或参数非法时返回正常指令错误而非崩溃
- [ ] 简单锁定与 `must_locking`：`must_locking: true` 且未满足锁定时无法发射并触发 F15 `MISSILE_FIRE` 内部锁，满足锁定后立即恢复可发射；`must_locking: false` 未锁定也能发射；`SKILL` 锁定模式使用技能目标而非简单锁定目标；被 `actionlock lock <player> missile_fire <ticks>` 锁定时无法发射，解锁后恢复
- [ ] 半主动激光制导（`semi_active_laser` / `semi_active_laser_2`）：持续瞄准目标发射后导弹追踪目标，失去瞄准后按解析规则失去目标并继续直飞；无目标时 `semi_active_laser_2` 的准星落点/最大距离方向作为引导点；`targetable_entity_types`（实体 ID、`#` 标签、`any` / `otherteamplayers` / `offtheground` / `riding` / `isnotdragonparts`）过滤生效
- [ ] 主动雷达制导（`active_radar`）：无锁定目标时按 `radarCheckDelay` 搜索 `max_locking_distance` / `max_off_axis_angle_on_locking` 内最近可瞄准目标并转向；无目标或目标丢失时直飞；目标超出 `max_off_axis_angle_on_guidance` 后解除跟踪
- [ ] TV / 无人机制导：发射后玩家进入导弹远程相机视角，`/cgcmoverrider camera state <player>` 可看到会话，`/cgcmoverrider missile camera` 输出绑定信息与 yaw/pitch/input；TV 模式移动鼠标改变导弹方向，无人机模式 WASD/跳跃/潜行输入驱动导弹；`tv_rotation_lock: true` 时相机锁定无法主动转向，`tv_rotation_clamp: true` 时按 `tv_rotation_clamp_modifier` 钳制视角偏转；引导期间再次开火被取消，导弹命中/丢弃/燃料耗尽/`/cgcmoverrider missile unbind <player>` 后退出相机并恢复玩家视角
- [ ] TV 覆盖层联动：TV/无人机引导期间 F24 `TVOverlay` 显示速度、高度、罗盘与 `tv_overlay_texture` 背景（缺失贴图不崩溃），结束后自动关闭；服务端日志/客户端无 1023/1024 消息解码错误
- [ ] 飞行剖面：`pure_pursuit` 直接追踪；`height_offset_pure_pursuit` 保持 `height_offset` 高度差；`proportional_navigation` 按 `navigation_gain` 提前量截击移动目标；`top_attack` 在 `climb_distance` 内爬升并按 `ascent_angle`/`strike_angle` 转入俯冲攻击；`fuel` 耗尽后停止制导；`acceleration_limit`/`max_speed`/`thrust` 影响转向与速度上限
- [ ] 干扰规则：在 `config/cgcmoverrider-server.toml` 配置 `jammingEntities`（如 `minecraft:zombie,1.0,8.0`）或在枪械 `extras.jamming_entities` 配置局部规则，导弹接近符合规则且处于 `jammable_angle` / `max_jammable_distance` 内的实体时按 `jammingCheckDelay` 概率被干扰并转向干扰实体；被遮挡目标提高概率、`guidance_stability` 越高越难被干扰；全局规则优先于局部规则；非法规则行被忽略
- [ ] 近炸与爆炸伤害：导弹 `proximity_fuze_range > 0` 且满足 `proximity_fuze_arming_ticks` / `proximity_fuze_arming_distance` 后在接近目标时起爆，造成 CGC 爆炸伤害并触发可取消/可改伤的 `ON_BULLET_EXPLOSION_HURT` 与击杀时的 `ON_BULLET_EXPLOSION_KILL`；未解锁或爆炸数据未启用时不提前起爆
- [ ] 生命周期与清理：导弹被丢弃/命中/超时、玩家登出、切换维度、死亡重生或服务端停止后无残留状态/相机绑定/TV 覆盖层；重进后锁定状态与 TV 相机正常重置；启动日志无 `Mixin apply failed`（尤其 `ProjectileMissileMixin`、`EntityTurnMixin`），消息 ID 1023/1024 与服务端注册一致

### F25 动态音效与动画/声音钩子

> 需要客户端与服务端同时使用本分支构建；准备带有效 CGC 音效资源的枪包、可调 `ReloadTimeModifier`/`AimTimeModifier`/`BoltSpeedModifier`/`DrawSpeedModifier` 的枪械，以及用于默认状态机替换/贴图覆盖测试的文件与资源包。调试指令输出写入 `[cgcmoverrider-debug] sound ...` 日志。

- [ ] `/cgcmoverrider sound play <player> test1 <sound>`：客户端播放对应 CGC 枪声资源，日志出现 `sound play ...`；`/cgcmoverrider sound stop <player> test1` 后立即停止并记录 `sound stop ...`；`sound` 为非法资源位置时返回无效名称提示且不发送；缺失资源时客户端跳过并仅输出一次 `[cgcmoverrider-sound] Missing CGC sound resource ...` 警告
- [ ] 动态音效参数与分组：指定 `distance`、`volume`、`pitch`、`mono` 后效果变化符合参数；同一 `group` 连续播放超过 8 次时最旧实例被停止，不同分组互不影响；离开范围后音量按距离衰减至 0；断开连接/退出世界后所有动态音效停止且缓存清空；消息 ID 1025 编解码无异常
- [ ] 声音替换：通过 `SoundReplacementHooks.registerReplacement` 注册替换器后，CGC 枪声与 `stopMainTrackSound` 使用替换后的资源位置，`unregisterReplacement`/`clear` 后恢复原声；下挂枪主枪声回退规则不报错（F04 路由下多数情况预期为原声）；资源重载后动态音效资源存在性缓存刷新
- [ ] 动画时间修饰：设置枪械/玩家 `ReloadTimeModifier`、`AimTimeModifier`、`BoltSpeedModifier`、`DrawSpeedModifier`（如 `2.0` 与 `0.5`）后，对应 `reload` / `aim` 或 `ads` / `bolt` / `draw` 状态机动画与对象动画运行器速度按 `1 / modifier` 缩放且过渡目标动画同步缩放；乘数非有限或 ≤0 时回退 1；无关动画不加速
- [ ] 下挂动画名与重定向：使用下挂枪时非旁路动画自动加 `sub_` 前缀，`idle`/移动/ADS/近战/滑铲等旁路动画不加前缀；已以 `sub_` 开头的名称不重复添加；F24 动画重定向表生效后优先使用重定向名称
- [ ] 状态机脚本 API：在枪械动画 Lua 脚本中通过 `GunAnimStateContext` 调用 `getPlayerScoreInt/Float/String`，返回值与 `/cgcmoverrider score`/原版计分板一致；无客户端玩家时返回 `0`/`0.0`/空串；无 Lua 反射/签名异常
- [ ] 默认状态机替换关闭：`enableDefaultStateMachineReplacement: false` 时修改 `config/cgcmoverrider/default_state_machine.lua` 不影响默认状态机，行为与未启用一致
- [ ] 默认状态机替换开启且无替代：开启后不提供任何替代脚本时，日志仅警告一次 `enableDefaultStateMachineReplacement is enabled but no valid replacement script was found ...` 并回退原默认状态机，枪械动画正常
- [ ] 默认状态机替换来源：依次验证显式 `DefaultStateMachineReplacement.setReplacementScriptLocation`、`config/cgcmoverrider/default_state_machine.lua`、资源包 `cgcmoverrider:default_state_machine` 生效且优先级正确；修改配置脚本文件（mtime/size 变化）并重载资源/刷新显示后加载新脚本；无效 Lua 记录 error 并回退原脚本；自定义枪械脚本不被替换
- [ ] 登录提示：客户端 `enableRenderFunc: false` 时登录收到 `message.cgcmoverrider.advanced_rendering_notify` 提示，`true` 时不提示；`enableModsCompatibilityCheck: true` 且安装 `tacztweaks` 主版本 ≥3 时登录收到 `incompatible.downgrade` 提示，未安装或主版本 <3 时不提示，`false` 时始终不提示
- [ ] 贴图覆盖：对主手枪械写入 NBT `Extras.OverrideTexture` 为已存在的贴图资源位置，物品栏/第一人称/基模型渲染使用覆盖贴图；资源不存在或格式非法时保留原贴图且不崩溃；资源重载后缓存刷新、断开连接清理；LOD 独立贴图/涂装/附件贴图不受影响
- [ ] 启动与重载：客户端启动日志无 `Mixin apply failed`（尤其 `ObjectAnimationRunnerMixin`、`AnimationStateContextMixin`、`GunAnimationStateContextMixin`、`SoundPlayManagerMixin`、`GunDisplayInstanceMixin`、`GunItemRendererMixin`）；资源重载监听器成功注册并执行缓存清理；退出重载/断开世界无残留音效或覆盖缓存；`core` 无平台 import

### F14 技能动作库（待测试）

> 需要服务端与客户端同时使用本分支构建；准备 `config/cgcmoverrider/skills/` 示例 YAML 与可触发的测试枪械/目标生物，调试/技能指令需要权限等级 2。以下全部仅完成编译与静态检查，**未运行时验证**。

- [ ] `/cgcmoverrider skill actions` 列出全部 40 个已注册动作类型（含 `ChainAction` 别名）；未知动作类型在执行时输出 `[cgcmoverrider] Action '...' is not implemented yet (F14 ...)` 告警且不崩溃
- [ ] `/cgcmoverrider skill trigger <player> <trigger> [magicNum]` 触发技能时动作上下文包含来源枪械（主手或 `magicNum` 槽位）、射手、目标与变量；`Chain`/`ChainAction` 引用、`Branch`、`Timer`、`InvalidateCache` 组合执行符合配置
- [ ] `Modify`：验证 `Damage`（set/reset、`entities` 类型过滤、命中实体/近战伤害写回）、`HP`、`MaxHP`、`Hunger`、`DeltaSpeed`、`AmmoCount`，以及 RPM/Recoil/Spread/JumpSpread/Reload/Aim/Draw/Bolt 修饰键、GunNightVision/ThermalImaging/Monochrome、GunFlightProfileType、GunEnforcingSimpleLocking、GunBulletAmount、GunShieldBlockingPower、子弹物理/爆炸字段、MovementSpeed、Locking/LockingTime、CurrentDurabilityDamage、IsBlocked、BlockingFactor、`VarFloat_`/`VarString_`/`Var_` 写入；未知/只读变量产生告警
- [ ] `Dash` 各模式、`ForceRotation`（绝对/相对/平滑）、`CancelAction`（定时/状态/移除、Rotate 限制）、`DisableItem`、`Frostbite`、`FlashEmitter` 与 F15/F16/F24 状态同步正确且能恢复
- [ ] `ForceFire`（SHOOT/MELEE_ATTACK）在 CGC 枪械上触发开火/近战；`triggerAnimation=false` 首次告警一次并仍走正常路径；`GenerateBullet` 按坐标/角度/散布/速度/曳光生成弹丸，音效、`bypassSpawnTrigger`、TV 引导与锁定目标参数生效，不破坏 CGC 冷却/状态机
- [ ] `Hurt`（VALUE/PERCENTAGE、伤害类型、direct/indirect 来源、按组 tick 冷却）与 `Ignite`（燃烧 tick + 额外燃烧伤害在 `baseTick` 生效）符合预期，服务端停止后记录清理
- [ ] `Summon` 生成指定实体并合并 NBT、主人视为盟友不主动攻击；`Effect` GIVE/CLEAR 与带时间周期清除正确；`MythicMobsSkill` 在 MythicMobs 不可用时告警跳过、可用时调用
- [ ] `SetAmmoType`（`index`、`ammoType`、`preserveLoadedAmmo`、`triggerSwitchAmmoEvent`）与 `SetAttachment`（各槽位校验、remove/enforce、旧件回背包、弹匣卸弹、改装缓存事件）行为符合预期
- [ ] `SetLockingPos`（`clear`、`fromSimpleMode`、坐标表达式）与 `SetLockingTarget`（raw/simple/selector）在 `/cgcmoverrider missile lock` 中可见对应技能锁定状态
- [ ] `Animation`（PLAY/STOP/ADD_REDIRECT/REMOVE_REDIRECT、track/playMode/transitionTime）客户端动画正确且 `volatile` 作用域符合预期；`SetHUD`、`SetCamera`、`Shake`、`Sound`、`RenderUtil`、`SudoAction` 与 F17/F24/F25 联动正常，消息 ID 1026/1027 无编解码错误；`SudoAction` 的 BindCamera/BindTarget/BindLockingTime/BindCurrentLockingTime/Hook 首次告警并忽略
- [ ] `CustomDisplay` 生成展示实体并应用模型/贴图/动画/寿命/尺寸/血量/名称/免疫表/观看者过滤/死亡动作；坐标在生成时静态求值、`ambientSound` 首次告警忽略
- [ ] `SetTexture` 仅对主手整枪 `Extras.OverrideTexture` 生效并首次告警限制；`ParticleEmitter`/`ParticleUpdate`（F19）可解析并注册，执行时首次告警忽略且服务端不崩溃；`SetSurfaceCamera` 表达式求值后按 selector 目标下发 F21 屏幕相机覆盖（日志 `surface op=apply ...`），`remove`/`anchor`/`bone`/空间切换按 F21 测试项验证
- [ ] 启动日志无 `EntitySkillCompatMixin` 等新增 Mixin 失败；`core` 无平台 import；消息 ID 1026/1027 与 `ForgeNetworkRegistry` 一致；无既有 Mixin/事件重复注入冲突

### F26 模型渲染增强与兼容钩子（待测试）

> 需要客户端与服务端同时使用本分支构建；建议准备带重合面模型、激光/下挂枪、多弹种与动画的枪包。模型/光束/粒子钩子无调试指令，可用测试 addon 或 Java 调用注册后观察；以下全部仅完成编译与静态检查，**未运行时验证**。

- [ ] 启动日志无 `Mixin apply failed`（尤其 F26 新增 14 个 Mixin：`ClientResourceApiMixin`、`ModelObjectMixin`、`BedrockPartMixin`、`FunctionalBedrockPartMixin`、`BedrockCubeBoxMixin`、`BedrockCubePerFaceMixin`、`AnimatedModelObjectMixin`、`BeamRenderMixin`、`MuzzleFlashRenderMixin`、`ShellRenderMixin`、`GunProjectileRendererMixin`、`AmmoParticleSpawnerMixin`、`AttachmentRenderMixin`、`GunFirstPersonRenderMixin`）；`core` 无平台 import
- [ ] 共面分离：准备命名空间为 `tacz` 且含重合面的模型，默认 `coplanarFaceSeparation=0.002` 时重合面不再 z-fighting/闪烁；将 `coplanarFaceSeparation` 设为 `0` 或从 `coplanarFaceSeparationNamespaces` 移除该命名空间并执行资源重载后恢复原渲染且无崩溃；非目标命名空间模型不受影响
- [ ] 模型/部件钩子：通过测试 addon 注册 `ModelRenderHooks` 的模型/部件/立方体/多边形钩子，确认渲染前/后与 `renderStatus`/`renderGeometry` 回调按模型与部件实际类型触发；模型/部件 `before` 返回 `true` 时即时渲染被取消；回调抛异常时仅告警一次且游戏不崩溃
- [ ] 第一人称与 LOD：注册第一人称/LOD 钩子后，持枪第一人称与远距离低模渲染分别触发对应回调且不重复；`GunFirstPersonRenderMixin` 与 `AttachmentRenderMixin` 参数/调用顺序稳定，手部与枪模位置不偏移
- [ ] 光束渲染覆盖：主手激光枪在 `enableRenderFunc=true` 且 `enableAdvancedBeamRendering=true` 时显示光束（颜色/长度/宽度与枪包一致，淡出开启时末端透明）；第一人称对准方块时按命中点截断并出现光点；关闭任一配置或 Iris 阴影阶段回退 CGC 原渲染；退出世界后光束状态无残留
- [ ] 位移监听覆盖：注册 `ModelTranslateListenerOverride.TranslateTransformer` 后，带动画模型位移通道值可被修改且默认行为与 CGC `ModelTranslateListener` 一致；transform 抛异常只告警一次；无动画弹药模型不触发（已知限制）
- [ ] 枪口焰与弹壳：安装消音器且下挂打开 `under_barrel.ignore_silencer` 时下挂开火仍显示枪口焰；`ignore_silencer=false` 时保持抑制；切换到 `extras.ammo_types` 中另一弹种后抛壳模型使用当前弹种对应模型
- [ ] 弹药实体/粒子钩子：通过测试 addon 注册 `RenderOverrideHooks.ProjectileRenderHook` 与 `AmmoParticleHook`，确认弹药实体渲染 before 返回 `true` 可取消原始渲染、after 被调用，弹药粒子 before 返回 `true` 可阻止粒子生成；`enableRenderFunc=false` 时所有覆盖/钩子回退原行为
- [ ] 资源重载与登出：重载资源包后共面分离缓存重建（重合面仍正确分离）；登出/重新进入世界后共面缓存与光束状态清理正常

### F27 物品预览、提示框与改装界面扩展（待测试）

> 需要客户端与服务端同时使用本分支构建；建议准备含 `preview`/`preview_scale`/`preview_offset_x/y/z`/`preview_title`/`preview_detail` 的枪械、配件、弹药索引与含 `extras.ammo_types`、`switch_ammo_condition` 的配件。槽位偏移/涂装入口/库存拦截通过测试 addon 或后续 F20 接入触发；以下全部仅完成编译与静态检查，**未运行时验证**。

- [ ] 启动日志无 `Mixin apply failed`（尤其 F27 新增 9 个 Mixin：`GunTooltipMixin`、`GunStateInfoPartMixin`、`GunBaseInfoPartMixin`、`ClientGunTooltipExtensionMixin`、`AttachmentBaseInfoPartMixin`、`ClientAttachmentTooltipExtensionMixin`、`AmmoEnchantmentInfoPartMixin`、`ClientAmmoTooltipExtensionMixin`、`GunRefitScreenExtensionMixin`）；无网络消息 ID 变更/解码错误；`core` 无平台 import
- [ ] 物品预览面板：在创造/背包/容器界面悬停开启 `preview: true` 的枪械、配件、弹药槽位，左侧显示纯色 134×210 面板、标题 `Preview`（中文 `预览`）与旋转模型；模型按 `preview_scale` 缩放、按 `preview_offset_x/y/z` 偏移，超出 128×63 模型窗口的部分被裁剪；未设置 `preview: true` 或悬停空槽位不显示面板
- [ ] 预览标题/详情：`preview_title`/`preview_detail` 为 JSON Component 时按缩放 0.75/0.5 与 122 像素物理宽度换行显示；非 JSON 字符串按翻译键显示；缺失详情显示 `No description`（中文 `暂无描述`）；长文本不溢出面板；关闭界面/断开世界无渲染残留或异常
- [ ] 枪械 Tooltip 当前弹种：为枪械配置 `extras.ammo_types` 并切换到另一弹种，悬停 Tooltip 的弹药名称与弹药图标/物品显示当前弹种而非默认弹种
- [ ] 枪械 Tooltip 子弹数据：枪械 Tooltip 的 `BASE_INFO` 显示当前弹种 `_BulletData` 的伤害、弹丸数、弹速、穿透与点火（若启用）；写入 `Extras.OverrideBulletAmount`（如 `7`）后弹丸数显示 `7`，移除后恢复 `bulletSplitAmount`；`tooltip_hide_flags: ["base_info"]` 时整个基础信息不显示且无多余高度
- [ ] 弹药数量隐藏/覆盖：枪械写入 `Extras.HideAmmoCount: true` 后 Tooltip 不显示弹药数量；写入 `Extras.OverrideAmmoCount: 12`（NORMAL 显示）显示 `12/上限`；移除键值或设为负数后恢复；`tooltip_hide_flags` 其他 F02 隐藏项仍生效
- [ ] 配件 Tooltip：含 `extras.ammo_types` 或 `switch_ammo_condition` 的配件 Tooltip 在 `BASE_INFO` 显示可用弹种列表与切弹条件；无相关 extras 的配件不增加空行/空白高度
- [ ] 弹药 Tooltip：弹药 Tooltip 在 `ENCHANTMENT_INFO` 显示弹药数量、等级（>0 时）、最大堆叠；设置无限供弹/全类型弹药 NBT 后显示对应文本，移除后恢复；无异常或文本重叠
- [ ] 改装界面槽位偏移与入口：通过测试 addon 注册 `RefitScreenExtensions.SlotOffsetProvider`（如分类/背包槽位 x/y 偏移）后打开改装界面，分类按钮、配件列表、卸载/翻页按钮按偏移显示且点击区域跟随；关闭重开/切换分类偏移不累积；注册 `PaintEditorEntry` 后 `init`、`render`、安装/卸载前、`onClose` 回调按顺序触发；`getPaintEditorLayout/Style` 返回 `PaintUiConfig` 值；F02 `MODULE` 分类对齐不回归
- [ ] 库存/切枪拦截：在测试 addon 或 F20 中调用 `PaintInteractionGuard.cancelInventory(20)` 后，滚轮切换快捷栏、背包键、拾取键、副手键与快捷栏数字键被拦截，打开 `InventoryScreen` 被取消；约 20 tick 后自动恢复；退出世界/重新登录后计时清零且行为恢复；普通箱子等非 `InventoryScreen` 容器不被该 Opening 拦截（已知范围）

### F22 手电筒与体积光渲染（待测试）

> 需要客户端与服务端同时使用本分支构建；准备带节点 `flashlight` 且 `extras.flashlight.enable=true` 的配件与枪械。默认可按 `L` 键或 `/cgcmoverrider gun flashlight on|off|toggle` 切换。以下全部仅完成编译与静态检查，**未运行时验证**。

- [ ] 启动日志无 `Mixin apply failed`（重点确认 F26 `AttachmentRenderMixin` 修改后仍正常应用）；`core` 无平台 import；消息 ID 1028/1029 无编解码错误
- [ ] NBT 与默认值：`/cgcmoverrider gun info` 显示 `flashlight`/`flashlightAttachment`；`/cgcmoverrider gun flashlight on|off|toggle` 写入/切换 `Extras.Flashlight` 并输出 `[cgcmoverrider-debug] switch flashlight ...`；`defaultFlashlightState=true` 时未写键的枪械按开启处理（服务端），`false` 时默认关闭；状态变化后装备与 HUD 同步
- [ ] 按键切换：主手为枪时按 `L` 键触发 C2S 1028 并收到 S2C 1029；旁观、界面打开、切枪锁定、主手非枪时无请求/不崩溃；`K`/`I` 键功能不受影响
- [ ] 触发与事件：切换手电筒时触发 `ON_SWITCH_FLASHLIGHT` 技能（用 `skill trigger` 或切换按键验证对应技能日志/动作执行）；`FlashlightSwitchEvent` 订阅方可收到状态；无手电筒配件时服务端仍可切换 NBT 但不崩溃
- [ ] 渲染降级：第三人称可见灯头光点与暖白半透明光锥从 `flashlight` 节点发出，锥体随 `angle/range/luminance` 变化（视觉长度上限 32 格），第一人称光锥跟随枪体；无 `flashlight` 节点、节点不可见、`flashlight.enable=false`、NBT 关闭、非第一/第三人称、`enableRenderFunc=false` 或 Iris 阴影阶段不渲染且不崩溃
- [ ] 眩光覆盖层：第三人称观察开着手电筒的枪械且灯头面向镜头时屏幕出现眩光；打开界面或 `hideGui` 时不绘制；每帧/登出后队列清空无残留
- [ ] 生命周期与清理：切换物品/丢弃枪械/退出重进世界/登出后 `FlashlightClientState`、`FlashlightGlareOverlay`、`FlashlightLodRenderer` 缓存清空；资源重载后路径缓存不持有旧模型；无异常（已知限制：无后处理体积光/深度遮挡/真实场景照明）

### F23 瞄具夜视 / 热成像 / 单色（待测试）

> 需要客户端与服务端同时使用本分支构建；准备带 `extras.advanced_rendering: true` 及 `night_vision`/`thermal_imaging`/`monochrome` 的 SCOPE 配件（模型带目镜/准心节点），以及可瞄准的枪械。可用 `/cgcmoverrider gun scope nightvision|thermal|monochrome on|off|clear` 写入/清除覆盖。以下全部仅完成编译与静态检查，**未运行时验证**。

- [ ] 启动日志无 `Mixin apply failed`（重点确认新增 `AttachmentModelRenderMixin` 成功注入 `_AttachmentModelRender.render/renderOcularAndDivision/renderDivisionOnly/renderDivision`）；`core` 无平台 import
- [ ] 配置与解析：`/cgcmoverrider gun info` 显示 `scopeAdvanced/nightVision/thermalImaging/monochrome`；`advanced_rendering` 缺省时按 `enableAdvancedRenderingByDefault` 生效（`true/false` 切换验证）；`enableRenderFunc=false` 时所有瞄具视觉状态为 false 且覆盖层不显示；无 SCOPE 配件时 `scopeAdvanced=false`
- [ ] NBT 覆盖：`/cgcmoverrider gun scope nightvision|thermal|monochrome on|off|clear` 写入/清除 `Extras.Override*` 并输出 `[cgcmoverrider-debug] gun scope override ...`；覆盖优先于配件配置（如配件 `night_vision=false` 时 override `on` 仍亮）；`clear` 恢复配件配置；重新登录后覆盖值保留
- [ ] 瞄具门控：仅第一人称、未隐藏 GUI（`hideGui=false`）、非旁观、非睡眠、相机为本地玩家、主手为启用了 scope 的瞄具且瞄准进度 > 0 时覆盖层出现；第三人称、停止瞄准、切枪、打开 GUI/隐藏 GUI、旁观、睡眠时不显示
- [ ] 视觉降级：热成像显示紫蓝染色圆面、夜视显示绿色染色圆面、单色显示灰色染色圆面（无真实去色/热成像/亮度提升）；圆面随瞄准进度由中心扩展并带外环；热成像/夜视优先于单色；切换模式无异常；覆盖层同时染色圆面内准心/HUD（已知限制）
- [ ] 状态接口：`ScopeLensComposition.isComposing()/isTrackingDraw()` 在瞄具镜片/准心渲染期间状态变化符合预期（可用调试 addon/日志验证）；`ScopeManager.lastScopeModel/lastScopeViewPath/lastProjectionMatrix/lastViewMatrix/lastCameraPos` 在开镜渲染/`AFTER_ENTITIES` 后更新；登出后重置
- [ ] 配置消费：`preloadScopeShaderResources=true` 进入世界日志出现一次 shader 资源不可用降级提示；`false` 时首次显示覆盖层才出现惰性初始化日志；`enableScopeShaderFlickerFix` 值被读取并写入日志（无 shader 历史，预期无视觉差异）
- [ ] 生命周期：退出世界/重新登录后 `ScopeManager`、`ScopeLensComposition`、`ScopeShaderSupport` 状态清理正常；资源重载后瞄具渲染正常；无 `ScopeVisionOverlay`/`AttachmentModelRenderMixin` 异常

### F20 涂装系统（待测试）

> 需要客户端与服务端同时使用本分支构建；准备含涂装定义（`paint.mask` / `paint.channels` / `paint.bases`）的枪械或 MODULE 配件，以及 `category: "module"` 且配置了涂装配方/蒙版的 MODULE 配件与匹配的枪械显示贴图/蒙版 PNG。可用 `/cgcmoverrider gun paint info|clear` 与 `gun info` 辅助观察。全部仅完成编译与静态检查，**未运行时验证**。

- [ ] 启动日志无 `Mixin apply failed`（重点确认新增 `GunRefitScreenPaintMixin`、`PaintAttachmentRenderMixin`、`AssetsInstanceManagerPaintMixin` 及修改后的 `GunItemRendererMixin` 成功注入）；服务端生成 `enablePaintSystem` 配置（默认 `true`）；`core` 无平台 import；网络 ID 1030 无编解码错误
- [ ] UUID 与 NBT：首次登录/主手持有枪械后 `Extras.GunUUID` 生成并同步到客户端，日志出现 `[cgcmoverrider-debug] paint uuid assigned ...`；已有 `Gun_UUID` 的旧物品迁移为 `GunUUID` 并保留值，日志出现 `paint uuid migrated ...`；重启后 UUID 不变化；`/cgcmoverrider gun info` 显示 `uuid` 与 `paint` 字段
- [ ] 服务端校验：`enablePaintSystem=false` 时客户端涂装更新被拒绝并记录 `paint update rejected reason=disabled`；切换槽位后提交被 `reason=slot` 拒绝；非枪械/无 MODULE 配件/UUID 不匹配/配件位置不匹配/缺少配件标签分别按对应 reason 拒绝且不写入 NBT；合法更新写入 MODULE 配件标签 `Extras.Paint`（`Version:2`、15 项 `Q`）并同步到其他观察者，恢复默认后移除 `Paint` 且保留其他 `Extras` 标签
- [ ] 服务端配置同步：服务端修改 `enablePaintSystem` 并触发配置重载/重新登录后，客户端 `RuntimeConfig` 同步该值；为 `false` 时改装界面不显示涂装入口/面板不打开（同步前客户端按默认 `true` 处理，需重新登录或重载后确认）
- [ ] 指令：`/cgcmoverrider gun paint info` 输出涂装状态并记录 `[cgcmoverrider-debug] gun paint info ...`；`/cgcmoverrider gun paint clear` 清除涂装、同步物品栏并记录 `gun paint cleared ...`；主手非枪械或无 MODULE 配件时给出对应中英文提示；`paint clear` 后涂装恢复原贴图
- [ ] 涂装渲染合成：枪械与已安装配件按 `cgc_display/<guns|attachments>/<path>.json` 的 `paint.mask`/`channels`/`scale`/`mix`/`bases` 与 `paint_defaults/` 回退生成涂装贴图（生成位置 `cgcmoverrider:paint/generated/N`），切换 R/G/B 区域颜色/纹样/缩放后第一人称、第三人称与物品栏显示对应变化；`Extras.OverrideTexture` 仍优先于涂装；默认状态（无 `Extras.Paint` 或 `clear`）不生成贴图、保持原贴图
- [ ] LOD 与配件：普通/LOD 贴图切换时涂装正确跟随；独立 LOD 配置 `paint.lod_mask` 时远距离使用 LOD 蒙版与贴图，未配置时保留原贴图并记录诊断日志；配件 `AttachmentRender` 普通/LOD 路径应用涂装；独立配件物品模型（无枪械上下文）保持原贴图且不崩溃
- [ ] 编辑器入口与布局：主手持有带 MODULE 配件且涂装配方至少有一个可编辑区域的枪械，打开改装界面切换到 MODULE 分类后出现涂装开关；点击展开面板（`paintEditorLayout` 为 `LEFT`/`RIGHT` 时分别位于左右侧），面板覆盖区域的改装界面组件被隐藏且收起/关闭后恢复；点击其他分类、切枪、关闭界面后编辑器正确会话失效/提交/清理
- [ ] 编辑器编辑与提交：拖动 R/G/B 区域颜色/HSV/混合/缩放滑块与颜色选择器实时刷新预览物品模型；修改停止约 200ms 或关闭面板/界面时提交一次（ID 1030），重复相同值不重复提交；重置按钮清空涂装；预览仅作用于复制的 `ItemStack`，不污染实际手持物品 NBT；安装/卸载 MODULE 配件前草稿提交或失效，不出现错配提交
- [ ] 资源生命周期与性能：资源重载（F3+T/枪包重载）后日志出现 `paint reload epoch=...`，旧生成贴图释放、涂装按新资源重建；多次切换颜色/枪械后 GPU 贴图与预算回收无无限增长/崩溃；退出世界/重新登录后资源清空并重建，无异常日志
- [ ] 降级与限制确认：未安装 Oculus/Iris 时日志出现 `paint Iris PBR loader not registered (F32 degraded): Oculus/Iris is not installed ...`；安装 Oculus/Iris 且契约匹配时出现 `paint Iris PBR loader registered ...`（详见 F32 测试项）；`PaintExternalOwners` 无外部快照行为；无新增 shader/美术/音频资源；编辑器无 TaCZ 属性示意图列且预览渲染正常不崩溃

### F21 屏幕画面与监控台系统（待测试）

> 需要客户端与服务端同时使用本分支构建；准备含 `expansions/surfaces/<name>.json` 或 `surfaces/<name>.json` 的测试资源包（含相机与 HUD 配置），以及带 `faces` 数组的枪械/配件显示 JSON（`bone`/`cube`/`face`/`feed`/`rotation`/`mirror`）。服务端指令需要权限等级 2；调试日志前缀 `[cgcmoverrider-debug]`。以下全部仅完成编译、reobfJar 与静态检查，**未运行时验证**。

- [ ] 启动与注册：日志无 `Mixin apply failed`（重点确认新增 `GameRendererSurfaceMixin`、`MinecraftSurfaceMixin`、`LevelRendererSurfaceMixin`、`LightTextureAccessMixin` 及修改后的 `ModelObjectMixin`/`BedrockCubeBoxMixin`/`BedrockCubePerFaceMixin`/`GunFirstPersonRenderMixin`/`AssetsInstanceManagerPaintMixin`）；服务端配置生成 `enableSurfaceSystem`（默认 `true`）；`core` 无平台 import；网络 ID 1031 `S2CMessageSurfaceCamera` 编解码无异常
- [ ] 资源与本地覆盖：`expansions/surfaces` 与 `surfaces` 下同名 JSON 均可加载，`/cgcmoverrider_surface reload` 输出 `[cgcmoverrider-debug] surface reload feeds=... sources=... shaderpack=...`；在 `config/cgcmoverrider-surfaces.json` 覆写同名 Feed 后重载生效，删除该文件并放置 `arcana-surfaces.json` 可兼容加载；非法 JSON/字段记录 `[cgcmoverrider-debug] surface:` 错误且不崩溃；`SurfaceResources` 在 CGC 客户端资源重载/枪包重载后重建 Feed 与面绑定
- [ ] 显示 JSON 面绑定：在枪械或配件显示 JSON 顶层添加 `faces`（合法 `bone`/`cube`/`face`/`feed`/`rotation`/`mirror`）后，对应立方体面在第一人称、第三人称与物品展示中显示 Feed 纹理；UV 旋转（90 倍数）与镜像方向正确，未绑定面保持原纹理；重复/非法绑定输出告警并忽略；纯服务端模型/AR 接管模型无屏幕面且不崩溃
- [ ] HUD 与 HudRouting：服务端 `AddHUD` 下发带 `feed` 字段的元素时，元素显示对应 Feed 帧缓冲（V 方向正确、不上下颠倒）；标识符为 `surface:<feedId>/<name>` 的元素不在主 HUD 绘制而是进入对应 Feed 画布，最长前缀匹配多个 Feed 正确；主 HUD 中普通 HUD 元素行为不变；Feed 静态元素 `hud.elements` 按 `stretch`/`contain`/`cover`/`center_crop` 画布适配；仅 HUD（无相机）Feed 背景透明，退出世界后元素与 Feed 清理
- [ ] 相机画面（无光影）：Feed 配置 `camera.space` 为 `player`/`world` 时，绑定面/self HUD 显示对应视角真实场景（含天空、实体、方块、粒子可见），不同 `fov`/`distance`/`yaw`/`pitch`/`roll` 与偏移生效；仅当 Feed 画面可见（面在视锥内或 HUD 引用）时按 `fps` 调度更新，离开视野约 2 帧后停止；`/cgcmoverrider_surface stats` 显示更新次数与平均 CPU 提交耗时；离屏渲染后主画面投影/视口/深度/光照/混合恢复，无黑屏/残留状态
- [ ] 相机覆盖服务端指令：`/cgcmoverrider surface camera set world|player|entity|bone <player> <identifier> ...` 分别验证世界坐标、玩家/实体锚点眼空间偏移、骨骼相机；`remove` 恢复资源定义相机、`clear` 清除该玩家全部覆盖、`state` 输出覆盖数量及 `surface op=state` 日志；非法 identifier/space/fov/distance/vision 返回失败提示并记录 `surface op=command_rejected`；玩家重生、切换维度、重新登录后自动重发覆盖；服务端关闭 `enableSurfaceSystem=false` 时 `set` 被拒绝并记录 `surface op=apply_rejected`，客户端也停止更新屏幕画面与 Feed HUD
- [ ] 相机 override 与过渡：`durationMillis>0` 时相机位置/角度/镜头从当前位姿平滑过渡到目标（smoothstep），0 立即切换；`<player>` 与 `<entity>` 覆盖字段逐项合并保持先前未覆盖字段；`bone` 相机仅在第一人称主手模型动画更新后解析骨骼位姿（移动、开火、换弹、瞄具/配件偏移下正确），无有效骨骼/非第一人称时不显示相机并记录 `camera unavailable: ...`；`vision=night`/`thermal` 日志出现 `using HUD tint fallback`，画面分别叠加绿色/橙色染色，切回 `normal` 恢复
- [ ] F14 `SetSurfaceCamera` 动作：技能 YAML 配置表达式坐标/角度/duration/fov/distance/vision/shaders、`space`、`bone`、`anchor` selector、`selector` 多目标与 `remove:true`，触发后对应玩家收到 1031 覆盖并在 `/cgcmoverrider surface camera state` 可见；空 anchor 选区发送 `-1`；非法表达式/范围被拒绝并记录 `surface op=action_rejected`；`ParticleEmitter`/`ParticleUpdate` 仍首次告警忽略
- [ ] 降级路径：Iris/Oculus 启用光影包时日志/`stats` 显示 `camera unavailable: ... F32 degraded ... using solid-color/HUD fallback`，相机 Feed 降级为深色纯色/HUD 画面而非崩溃，主画面与光影正常；关闭光影后相机画面可恢复（按帧检测）且无角色残影；`enableSurfaceSystem=false` 时面/HUD 回退为原模型与普通 HUD；F22 手电筒不合成进表面画面、F19 粒子画面不支持（文档已记录）
- [ ] 生命周期与 F17 联动：退出世界/重登后离屏纹理解放、相机覆盖与 `SurfaceCameraOverride` 清空、`RuntimeConfig.enableSurfaceSystem` 重置为 `true`，重新进入世界无残留相机/黑块；`/cgcmoverrider_surface clear` 释放目标且后续渲染仍可重新分配；离屏相机世界 pass 期间 `ViewStateManager` 不上报 F17 视角、`CustomHUDOverlay.captureMatrices` 不覆盖主 HUD 世界矩阵；主 HUD 世界空间元素与本分支改动前行为一致；`SurfaceBoneAnchor` 捕获不改变正常第一人称枪模位置/动画


## F32 Iris / 光影兼容（待测试）

> 需要客户端使用本分支构建；请分别在未安装 Oculus/Iris、安装 Oculus 1.7.0（配合 Embeddium）、安装 Oculus Legacy 1.6.13 三种环境启动客户端，并在安装环境中分别验证关闭/开启支持 LabPBR 的光影包（涂装 PBR 需要自备 `_n`/`_s` 伴随贴图或涂装合成 PBR 数据）。日志前缀 `[cgcmoverrider-debug]`。以下全部仅完成编译、`reobfJar` 与静态检查，**未运行时验证**。
>
> **无运行时可见行为说明**：未安装 Oculus/Iris 时，F32 只在客户端启动日志输出一条 `iris capabilities mod=none ...` 与一条 `iris modules ...=false ...` 日志，不注册任何外部内容、不改变 F20/F21/F22/F23 的渲染结果；安装 Oculus/Iris 但未启用光影包时，PBR 加载器虽注册成功也不产生额外画面变化（仍为原版渲染）；只有启用支持 LabPBR 的光影包后，涂装法线/高光与屏幕自发光才会出现可观察差异；屏幕相机在光影包启用时仍保持原有纯色/HUD 降级。

- [ ] **未安装场景**：启动日志出现 `iris capabilities mod=none version=none embeddium=false sodium=false sbm=... package=none api=unavailable(Oculus/Iris is not installed) paintPbr=unavailable(...) surfacePbr=unavailable(...) views=unavailable(...) terrain=unavailable(...)` 与 `iris modules paintPbr=false surfacePbr=false viewPipelines=false terrainBindings=false scopeShader=false flashlightState=false`；无 `paint Iris PBR`/`surface Iris PBR` 警告、无 `iris degraded modules`、无 `Mixin apply failed`/异常；游戏内无可观察渲染差异，F20 涂装普通贴图、F21 屏幕相机、F22 手电筒、F23 瞄具覆盖层行为与改动前一致
- [ ] **Oculus 1.7.0 未开光影**：日志出现 `mod=oculus version=1.7.0`、`package=net.irisshaders.iris.`、`api=ok`、`paintPbr=ok`、`surfacePbr=ok`（`views`/`terrain` 显示 `unavailable(...)` 或缺少地形模组时的 `No supported terrain adapter is installed` 原因）；`paint Iris PBR loader registered package=net.irisshaders.iris. texture=PaintResidentTexture` 与 `surface Iris PBR loader registered package=net.irisshaders.iris. texture=SurfaceFeed tracking=true` 各出现一次；无 `not registered (F32 degraded)`/`degraded:` 警告；画面与未安装 Oculus 时基本一致
- [ ] **Oculus Legacy 1.6.13 未开光影**：日志 `package=net.coderbot.iris.` 且 `api=ok`、`paintPbr=ok`、`surfacePbr=ok`，两处 `PBR loader registered` 使用 `net.coderbot.iris` 包，无 `ClassNotFoundException`/`NoSuchMethodError`/`Mixin apply failed` 失败
- [ ] **降级场景**：未安装 Embeddium/Sodium 或使用契约不匹配的光影版本时，能力日志与 `iris degraded modules` 输出明确原因（如 `Iris auxiliary view pipelines are not implemented...` / `... unavailable as a public instance method`），PBR 注册失败时出现 `paint Iris PBR loader not registered (F32 degraded): ...` 或 `... degraded: ...`，客户端正常进入世界且无崩溃、F20–F23 原有降级渲染不受影响
- [ ] **涂装 PBR（开启支持 LabPBR 的光影包）**：为带涂装定义与 `_n`/`_s`（或涂装合成 PBR）的枪械/已安装配件打开光影包，枪械与配件表面显示对应法线/高光/自发光变化；切换 R/G/B 涂装颜色或 PBR 开关后光影效果随贴图刷新；无 `paint Iris PBR degraded` 日志；退出重进世界/F3+T 后仍正常，原版未开光影时普通贴图不受影响
- [ ] **屏幕自发光与纹理跟踪（光影包开启）**：带 `faces` 屏幕面的枪械/配件屏幕画面在光影包中保持可见（不出现整面变黑/消失），日志包含 `surface Iris PBR loader registered ... tracking=true`；执行 `/cgcmoverrider_surface reload`、切换 Feed、`/cgcmoverrider_surface clear` 后重建、退出重进世界后无 GL 错误/缺失纹理，屏幕仍可见；关闭光影包后屏幕面恢复普通自发光材质渲染
- [ ] **屏幕相机降级（光影包开启）**：配置 `camera` 的 Feed 在 `/cgcmoverrider_surface stats` 中显示 `camera unavailable: Iris shader pack surface camera views are unavailable (F32 degraded): ...; using solid-color/HUD fallback`；绑定面/HUD 显示深色纯色 + HUD 回退而非崩溃/黑屏，主画面与光影包正常渲染；关闭光影包后相机画面按帧恢复真实场景且无残影；再次开启光影包重新降级且不崩溃
- [ ] **手电筒与瞄具（光影包开启）**：F22 第三人称/第一人称灯头光晕与加色光锥正常绘制、在 Iris 阴影阶段不重复/不报错，第三人称眩光覆盖层正常；F23 夜视/热成像/单色 HUD 染色覆盖层正常显示且不要求后处理 shader；`iris degraded modules viewPipelines=(...) scopeShader=(...) flashlightState=(...)` 原因与文档一致
- [ ] **资源重载与重复初始化**：F3+T/枪包重载或重载 Oculus 光影包后，`iris capabilities ...` 不重复刷屏、两处 `PBR loader registered` 不重复出现也不抛 `IllegalStateException`；涂装贴图与屏幕 Feed 重新合成后 PBR/跟踪仍正常；退出世界/重新登录无残留 holder 错误或 `NoSuchMethodError`
- [ ] **静态与配置约束**：`enableRenderFunc=false` 时 F22/F23 仍按既有降级行为跳过渲染；测试期间无新增 shader/美术/音频资源被本模组加载（PBR `_n`/`_s` 由测试资源包/光影包自备）；`core` 无平台 import；客户端日志无 F32 相关异常堆栈
