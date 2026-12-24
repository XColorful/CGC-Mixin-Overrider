[English](#English)

# 调试指令
> wiki 版本：`0.0.0`.2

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

# English
> wiki version: `0.0.0`.2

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
