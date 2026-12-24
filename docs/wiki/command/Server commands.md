[English](#English)

# 服务端指令
> wiki 版本：`0.0.0`.11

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

## 枪械状态与切换

> _/cgcmoverrider gun info_
> _/cgcmoverrider gun switchammo \<ammoId\>_
> _/cgcmoverrider gun underbarrel on|off|toggle_
> _/cgcmoverrider gun flashlight on|off|toggle_
> _/cgcmoverrider gun scope nightvision|thermal|monochrome on|off|clear_
> _/cgcmoverrider gun paint info|clear_

- `info`：输出主手枪械 ID、`uuid`、是否使用下挂、当前弹种、弹匣/上限、枪管弹、可选弹种列表、手电筒与瞄具高级渲染状态（`flashlight`/`flashlightAttachment`/`scopeAdvanced`/`nightVision`/`thermalImaging`/`monochrome`）以及涂装状态 `paint`，并写入 `[cgcmoverrider-debug] gun info ...` 日志。
- `switchammo <ammoId>`：调用服务端切弹逻辑并回复成功/拒绝；切换条件、库存统计与旧弹归还规则见[枪包扩展数据](https://github.com/XColorful/CGC-Mixin-Overrider/wiki/Extras-data)。
- `underbarrel on|off|toggle`：调用服务端下挂切换逻辑并回复成功/拒绝；切换会取消瞄准并重置射手动作属性。
- `flashlight on|off|toggle`：写入/切换枪械 NBT `Extras.Flashlight`、刷新物品同步并触发 `ON_SWITCH_FLASHLIGHT`，写入 `[cgcmoverrider-debug] switch flashlight ...` 日志。
- `scope nightvision|thermal|monochrome on|off|clear`：写入/清除枪械 NBT `Extras.OverrideNightVision`/`OverrideThermalImaging`/`OverrideMonochrome`，覆盖配件瞄具配置并写入 `[cgcmoverrider-debug] gun scope override ...` 日志。
- `paint info`：输出主手枪械 MODULE 配件的涂装状态（是否默认、模块位置与 15 维量化值）并写入 `[cgcmoverrider-debug] gun paint info ...` 日志。
- `paint clear`：清除主手枪械 MODULE 配件的涂装状态（`Extras.Paint`）并同步物品栏，写入 `[cgcmoverrider-debug] gun paint cleared ...` 日志。
- 客户端默认按键为 `K`（选弹）、`I`（下挂切换）、`L`（手电筒切换）。

## 屏幕画面

> `/cgcmoverrider surface camera set world <player> <identifier> <x> <y> <z> <yaw> <pitch> <roll> <fov> <distance> <vision> <durationMillis>`
> `/cgcmoverrider surface camera set player <player> <identifier> <x> <y> <z> <yaw> <pitch> <roll> <fov> <distance> <vision> <durationMillis>`
> `/cgcmoverrider surface camera set entity <player> <identifier> <anchor> <x> <y> <z> <yaw> <pitch> <roll> <fov> <distance> <vision> <durationMillis>`
> `/cgcmoverrider surface camera set bone <player> <identifier> <bone> <x> <y> <z> <yaw> <pitch> <roll> <fov> <distance> <vision> <durationMillis>`
> `/cgcmoverrider surface camera remove <player> <identifier>`
> `/cgcmoverrider surface camera clear <player>`
> `/cgcmoverrider surface camera state <player>`

- `set`：为玩家的屏幕画面 `identifier`（合法 `namespace:path`）合并下发相机覆盖，经 `S2CMessageSurfaceCamera`（1031）同步客户端；`world` 使用世界坐标，`player`/`entity` 为锚点眼睛空间偏移（`anchor` 为实体目标，选区为空时发送 `-1`），`bone` 使用接收者主手枪械骨骼名；`vision` 为 `normal`/`night`/`thermal`；`durationMillis` 为过渡时间（0 立即生效）。
- `remove`：移除指定屏幕画面的覆盖，客户端恢复资源定义相机；`clear`：清除该玩家全部覆盖；`state`：输出覆盖数量与 `[cgcmoverrider-debug] surface op=state ...` 日志。
- 服务端配置 `enableSurfaceSystem=false` 时拒绝 `set`/技能动作并记录 `surface op=apply_rejected ...`；登录、重生、切换维度后自动重发已有覆盖。1.20.1 中 `night`/`thermal` 仅以 HUD 染色近似（无真实后处理），光影包启用时相机画面降级为纯色/HUD 回退并报告 `camera unavailable: ... (F32 degraded) ...` 原因（屏幕 PBR 自发光由 F32 注册；详见 [Iris / 光影兼容](https://github.com/XColorful/CGC-Mixin-Overrider/wiki/Iris-compatibility)）。


# English
> wiki version: `0.0.0`.11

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

## Gun state and switching

> _/cgcmoverrider gun info_
> _/cgcmoverrider gun switchammo \<ammoId\>_
> _/cgcmoverrider gun underbarrel on|off|toggle_
> _/cgcmoverrider gun flashlight on|off|toggle_
> _/cgcmoverrider gun scope nightvision|thermal|monochrome on|off|clear_
> _/cgcmoverrider gun paint info|clear_

- `info`: prints the main-hand gun ID, `uuid`, whether the under-barrel is active, current ammo, magazine/limit, barrel ammo, selectable ammo list, flashlight/scope advanced rendering state (`flashlight`/`flashlightAttachment`/`scopeAdvanced`/`nightVision`/`thermalImaging`/`monochrome`), and paint state `paint`; logs `[cgcmoverrider-debug] gun info ...`.
- `switchammo <ammoId>`: runs the server-side ammo switch logic and replies with success/rejection; see [Gunpack extras](https://github.com/XColorful/CGC-Mixin-Overrider/wiki/Extras-data#English) for switch conditions, stock counting, and old-ammo return rules.
- `underbarrel on|off|toggle`: runs the server-side under-barrel switch logic and replies with success/rejection; switching cancels aiming and resets shooter action properties.
- `flashlight on|off|toggle`: writes/toggles gun NBT `Extras.Flashlight`, refreshes item sync, and triggers `ON_SWITCH_FLASHLIGHT`; logs `[cgcmoverrider-debug] switch flashlight ...`.
- `scope nightvision|thermal|monochrome on|off|clear`: sets/clears gun NBT `Extras.OverrideNightVision`/`OverrideThermalImaging`/`OverrideMonochrome`, overriding scope attachment config, and logs `[cgcmoverrider-debug] gun scope override ...`.
- `paint info`: prints the main-hand gun MODULE attachment paint state (default flag, module location, and 15 quantized values) and logs `[cgcmoverrider-debug] gun paint info ...`.
- `paint clear`: clears the main-hand gun MODULE attachment paint state (`Extras.Paint`) and synchronizes the inventory, logging `[cgcmoverrider-debug] gun paint cleared ...`.
- Default client keys are `K` (ammo selection), `I` (under-barrel switch), and `L` (flashlight toggle).

## Surface

> `/cgcmoverrider surface camera set world <player> <identifier> <x> <y> <z> <yaw> <pitch> <roll> <fov> <distance> <vision> <durationMillis>`
> `/cgcmoverrider surface camera set player <player> <identifier> <x> <y> <z> <yaw> <pitch> <roll> <fov> <distance> <vision> <durationMillis>`
> `/cgcmoverrider surface camera set entity <player> <identifier> <anchor> <x> <y> <z> <yaw> <pitch> <roll> <fov> <distance> <vision> <durationMillis>`
> `/cgcmoverrider surface camera set bone <player> <identifier> <bone> <x> <y> <z> <yaw> <pitch> <roll> <fov> <distance> <vision> <durationMillis>`
> `/cgcmoverrider surface camera remove <player> <identifier>`
> `/cgcmoverrider surface camera clear <player>`
> `/cgcmoverrider surface camera state <player>`

- `set`: merges a camera override for the player's surface `identifier` (valid `namespace:path`) and sends it via `S2CMessageSurfaceCamera` (1031); `world` uses world coordinates, `player`/`entity` use eye-space offsets from an anchor (`anchor` entity argument; an empty selection sends `-1`), and `bone` uses the receiver's main-hand gun bone name; `vision` is `normal`/`night`/`thermal`; `durationMillis` is the transition time (0 for immediate).
- `remove`: removes one surface override and restores its resource camera; `clear`: removes every override for the player; `state`: prints the override count and logs `[cgcmoverrider-debug] surface op=state ...`.
- With server `enableSurfaceSystem=false`, `set` and skill actions are rejected with `surface op=apply_rejected ...`; existing overrides are re-sent after login, respawn, and dimension changes. In 1.20.1 `night`/`thermal` vision is only approximated with a HUD tint (no real post-process), and with an Iris/Oculus shader pack active the camera view falls back to solid-color/HUD rendering and reports a `camera unavailable: ... (F32 degraded) ...` reason (screen PBR emission is registered by F32; see [Iris compatibility](https://github.com/XColorful/CGC-Mixin-Overrider/wiki/Iris-compatibility#English)).

