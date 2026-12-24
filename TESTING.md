# 测试清单（TESTING）

> 本文件只列出**你可以手动在游戏中验证**的项目；日志、编译与 Mixin 注入等由 Agent 检查，不列在这里。
> 本文件只保留待验证项：`- [ ]` 待测试，`- [!]` 未通过（在条目下补充现象）；已测试通过的项目移出并记录在 [docs/branches/feat/bukkit-integration.md](docs/branches/feat/bukkit-integration.md)、[docs/branches/feature/config-commands-scoreboard.md](docs/branches/feature/config-commands-scoreboard.md) 与 [docs/branches/feature/extras-data-sync.md](docs/branches/feature/extras-data-sync.md)。
> 分支处理记录、提交记录与审查状态见对应分支文档。
> 2026-12-24：纯 Forge 启动与状态指令已从日志验证并归档；混合端插件集成测试暂时搁置。F30 配置/指令/计分板尚未做运行时验证。F01 扩展枪包数据解析与同步尚未做运行时验证。

## 调试与数据指令

服务端指令需要权限等级 2：

| 指令 | 用途 |
| --- | --- |
| `/cgcmoverrider debug status` | 输出 Bukkit / MythicMobs / PlaceholderAPI 探测与可用状态，并以 `[cgcmoverrider-debug]` 写入日志 |
| `/cgcmoverrider version` | 输出版本信息 |
| `/cgcmoverrider dump` | 将信号与计分板数据写入服务端工作目录 `cgcmoverrider_dump.txt`，并写入 `[cgcmoverrider-debug]` 日志 |
| `/cgcmoverrider signal <name> <duration>` | 记录/刷新全局信号（持续 tick，负数表示瞬时，不保留状态） |
| `/cgcmoverrider score string\|float create\|remove\|set\|get\|unset ...` | 管理字符串/浮点计分板数据 |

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

## 搁置测试

### F34 混合端插件集成（暂时搁置）

> 需要 Bukkit 混合端（Mohist/Arclight）与 MythicMobs / PlaceholderAPI 插件环境；待后续 F14/F24 接入实际触发点后再测。
> `callSkill` / `setPlaceholders` 尚未接入玩法入口，目前只能通过状态指令验证探测与可用性。

- [ ] 混合端（如 Mohist/Arclight，未装 MythicMobs/PlaceholderAPI）执行 status：`bukkit=true`，其余 `false`，无异常
- [ ] 混合端安装并启用 MythicMobs 后执行 status：`mythicMobs=true` 且 `mythicMobsUsable=true`；禁用/卸载插件后恢复 `false` 或优雅降级且不影响服务端
- [ ] 混合端安装并启用 PlaceholderAPI 后执行 status：`placeholderAPI=true` 且 `placeholderAPIUsable=true`；禁用/卸载插件后恢复 `false` 或优雅降级且不影响服务端
