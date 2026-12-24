[English](#English)

# 调试指令
> wiki 版本：`0.0.0`.3

## 服务端指令

以下指令需要权限等级 2，执行结果会以 `[cgcmoverrider-debug]` 前缀写入日志。

### 查看集成状态
> _/cgcmoverrider debug status_

输出 Bukkit / Spigot 混合端探测结果及 MythicMobs / PlaceholderAPI 插件启用与可用状态：
`compat{bukkit=..., mythicMobs=..., mythicMobsUsable=..., placeholderAPI=..., placeholderAPIUsable=...}`。
纯 Forge 环境下 `bukkit` 为 `false`，相关外部插件集成自动禁用。

### 触发镜头抖动
> _/cgcmoverrider shake trigger \<player\> \<amplitudeYRot\> \<amplitudeXRot\> \<durationMillis\> [frequencyHz] [randomness]_

向指定玩家下发一次服务端镜头抖动；`durationMillis` 为持续时间（毫秒），`frequencyHz` 默认 `0.5`，`randomness` 默认 `0.1`。日志记录 `[cgcmoverrider-debug] shake trigger ...`。

### 停止镜头抖动
> _/cgcmoverrider shake stop \<player\>_

清除指定玩家当前由服务端触发的抖动（不影响瞄准抖动）。日志记录 `[cgcmoverrider-debug] shake stop ...`。

### 释放钩爪
> _/cgcmoverrider hook release \<player\>_

释放指定玩家发出的全部钩爪连接；连接会在下一服务端 tick 断开并同步客户端，日志记录 `[cgcmoverrider-debug] hook release ...`。

### 触发冲刺
> _/cgcmoverrider dash \<mode\> \<entity\> \<yaw\> \<pitch\> \<speed\> \<durationTicks\> [cooldownTicks] [drag] [impactDamage] [selfImpactDamage]_

直接为目标玩家或生物触发一次冲刺；`mode` 为 `omni_directional` / `ground_follow` / `blink`，`durationTicks` 为 `0` 时不限制持续时间（直到速度衰减、撞到方块或实体失效）。`cooldownTicks` 默认 `0`，`drag` 默认 `0.95`，`impactDamage` / `selfImpactDamage` 默认 `0`，伤害类型固定为 `minecraft:in_wall`。日志记录 `[cgcmoverrider-debug] dash ...`。

### 施加致盲
> _/cgcmoverrider blind \<entity\> \<ticks\>_

使目标生物在指定 tick 数内无法选取新攻击目标并通过视线判定；`ticks` 为 `0` 时清除致盲。日志记录 `[cgcmoverrider-debug] blind ...`。

# English
> wiki version: `0.0.0`.3

## Server commands

The following commands require permission level 2 and log with the `[cgcmoverrider-debug]` prefix.

### Show integration status
> _/cgcmoverrider debug status_

Prints Bukkit / Spigot hybrid detection results and MythicMobs / PlaceholderAPI plugin availability:
`compat{bukkit=..., mythicMobs=..., mythicMobsUsable=..., placeholderAPI=..., placeholderAPIUsable=...}`.
On a pure Forge server `bukkit` is `false` and the related plugin integrations are disabled automatically.

### Trigger camera shake
> _/cgcmoverrider shake trigger \<player\> \<amplitudeYRot\> \<amplitudeXRot\> \<durationMillis\> [frequencyHz] [randomness]_

Sends one server-triggered camera shake to the target player; `durationMillis` is the duration in milliseconds, `frequencyHz` defaults to `0.5` and `randomness` to `0.1`. Logs `[cgcmoverrider-debug] shake trigger ...`.

### Stop camera shake
> _/cgcmoverrider shake stop \<player\>_

Clears the target player's current server-triggered shakes without affecting aim shake. Logs `[cgcmoverrider-debug] shake stop ...`.

### Release hooks
> _/cgcmoverrider hook release \<player\>_

Releases all hook links created by the target player; links detach on the next server tick and sync to clients. Logs `[cgcmoverrider-debug] hook release ...`.

### Trigger dash
> _/cgcmoverrider dash \<mode\> \<entity\> \<yaw\> \<pitch\> \<speed\> \<durationTicks\> [cooldownTicks] [drag] [impactDamage] [selfImpactDamage]_

Triggers a dash for the target player or mob. `mode` is `omni_directional` / `ground_follow` / `blink`; `durationTicks` of `0` means no fixed duration (until speed decays, a block collision, or the entity becomes invalid). `cooldownTicks` defaults to `0`, `drag` to `0.95`, `impactDamage` / `selfImpactDamage` to `0`, and the damage type is fixed to `minecraft:in_wall`. Logs `[cgcmoverrider-debug] dash ...`.

### Apply blindness
> _/cgcmoverrider blind \<entity\> \<ticks\>_

Prevents the target mob from selecting a new attack target and failing line-of-sight checks for the given number of ticks; `ticks` of `0` clears blindness. Logs `[cgcmoverrider-debug] blind ...`.
