[English](#English)

# 服务端指令
> wiki 版本：`0.0.0`.2

## 根指令

所有指令挂载在 `/cgcmoverrider` 下，需要权限等级 2（上游 `/taczexpands` 已适配为本模组根名称）：

> `/cgcmoverrider`

调试指令 `/cgcmoverrider debug status` 仍保留在根指令下，详见 [调试指令](https://github.com/XColorful/CGC-Mixin-Overrider/wiki/Debug-command)。

## 版本

> _/cgcmoverrider version_

输出本模组版本信息。

## 导出数据

> _/cgcmoverrider dump_

将当前信号与计分板数据写入服务端工作目录的 `cgcmoverrider_dump.txt`，并在日志中记录 `[cgcmoverrider-debug] dump written to ...`。

当前导出内容包含版本、活动信号及剩余 tick、`floatScores` / `stringScores` / `compoundTagScores` 计分板数据；上游导出的技能触发器与变量目录需等待技能系统接入后补充。

## 信号

> _/cgcmoverrider signal \<name\> \<duration\>_

记录名为 `name` 的全局信号，持续 `duration` tick；`duration` 为负数时不保留信号状态（瞬时触发）。信号会在到期后由服务端 tick 自动清理。当前尚未接入技能触发器消费（待技能系统），可通过 `/cgcmoverrider dump` 查看活动信号。

## 计分板

字符串与浮点计分板使用相同的子指令结构，数据按玩家 UUID 保存在世界数据中并随世界持久化：

> `/cgcmoverrider score string create <name>`
> `/cgcmoverrider score string remove <name>`
> `/cgcmoverrider score string set <name> <player> <value>`
> `/cgcmoverrider score string get <name> <player>`
> `/cgcmoverrider score string unset <name> <player>`

> `/cgcmoverrider score float create <name>`
> `/cgcmoverrider score float remove <name>`
> `/cgcmoverrider score float set <name> <player> <value>`
> `/cgcmoverrider score float get <name> <player>`
> `/cgcmoverrider score float unset <name> <player>`

- `create`：创建计分板；已存在时提示失败。
- `remove`：移除计分板；不存在时提示失败。
- `set`：为在线玩家设置值；字符串接受字符串参数，浮点接受浮点参数。
- `get`：读取在线玩家的值；未设置时字符串返回空串、浮点返回 `0.0`。
- `unset`：移除该玩家的值。

# English
> wiki version: `0.0.0`.2

## Root command

All commands are mounted under `/cgcmoverrider` and require permission level 2 (the upstream `/taczexpands` root has been adapted to this mod's root name):

> `/cgcmoverrider`

The debug command `/cgcmoverrider debug status` remains under the same root; see [Debug command](https://github.com/XColorful/CGC-Mixin-Overrider/wiki/Debug-command#English).

## Version

> _/cgcmoverrider version_

Prints the mod version.

## Dump data

> _/cgcmoverrider dump_

Writes current signal and scoreboard data to `cgcmoverrider_dump.txt` in the server working directory and logs `[cgcmoverrider-debug] dump written to ...`.

The dump currently contains the version, active signals with remaining ticks, and `floatScores` / `stringScores` / `compoundTagScores` data. The upstream skill trigger and variable catalogs will be added once the skill system is ported.

## Signal

> _/cgcmoverrider signal \<name\> \<duration\>_

Records a global signal named `name` for `duration` ticks; a negative `duration` does not retain signal state (instant trigger). Signals expire and are cleaned up by the server tick. No skill trigger consumer is wired yet (pending the skill system); use `/cgcmoverrider dump` to inspect active signals.

## Scoreboard

String and float scoreboards share the same subcommand layout. Data is stored per player UUID in world data and persists with the world:

> `/cgcmoverrider score string create <name>`
> `/cgcmoverrider score string remove <name>`
> `/cgcmoverrider score string set <name> <player> <value>`
> `/cgcmoverrider score string get <name> <player>`
> `/cgcmoverrider score string unset <name> <player>`

> `/cgcmoverrider score float create <name>`
> `/cgcmoverrider score float remove <name>`
> `/cgcmoverrider score float set <name> <player> <value>`
> `/cgcmoverrider score float get <name> <player>`
> `/cgcmoverrider score float unset <name> <player>`

- `create`: creates a scoreboard; fails if it already exists.
- `remove`: removes a scoreboard; fails if it does not exist.
- `set`: sets a value for an online player; string accepts a string argument and float accepts a float argument.
- `get`: reads an online player's value; unset values return an empty string for string and `0.0` for float.
- `unset`: removes that player's value.
