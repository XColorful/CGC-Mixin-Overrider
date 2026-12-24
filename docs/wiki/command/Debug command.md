[English](#English)

# 调试指令
> wiki 版本：`0.0.0`.1

## 服务端指令

以下指令需要权限等级 2，执行结果会以 `[cgcmoverrider-debug]` 前缀写入日志。

### 查看集成状态
> _/cgcmoverrider debug status_

输出 Bukkit / Spigot 混合端探测结果及 MythicMobs / PlaceholderAPI 插件启用与可用状态：
`compat{bukkit=..., mythicMobs=..., mythicMobsUsable=..., placeholderAPI=..., placeholderAPIUsable=...}`。
纯 Forge 环境下 `bukkit` 为 `false`，相关外部插件集成自动禁用。

# English
> wiki version: `0.0.0`.1

## Server commands

The following commands require permission level 2 and log with the `[cgcmoverrider-debug]` prefix.

### Show integration status
> _/cgcmoverrider debug status_

Prints Bukkit / Spigot hybrid detection results and MythicMobs / PlaceholderAPI plugin availability:
`compat{bukkit=..., mythicMobs=..., mythicMobsUsable=..., placeholderAPI=..., placeholderAPIUsable=...}`.
On a pure Forge server `bukkit` is `false` and the related plugin integrations are disabled automatically.
