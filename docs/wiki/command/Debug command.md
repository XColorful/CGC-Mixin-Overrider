[English](#English)

# 调试指令
> wiki 版本：`0.0.0`.5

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

### 动作锁
> _/cgcmoverrider actionlock ..._

管理服务端权威动作锁并通过 `S2CActionLockState` 同步客户端；`action` 可取 `sprint` / `aim` / `walk` / `jump` / `fire` / `reload` / `missile_fire` / `zoom` / `rotate` / `shoot_key` / `inventory` / `inspect` / `drop`。日志记录 `[cgcmoverrider-debug] actionlock ...`。

| 子指令 | 说明 |
| --- | --- |
| `lock <player> <action> <ticks> [identifier]` | 添加定时锁（`ticks` 为 `0` 时移除同 identifier 定时锁） |
| `statuslock <player> <action> <status> <identifier>` | 添加状态锁，状态存在时生效 |
| `internal <player> <action> <identifier>` | 添加内部锁，直到显式移除 |
| `remove <player> <action> <identifier>` | 移除定时锁 |
| `removestatus <player> <action> <status> <identifier>` | 移除状态锁 |
| `removeinternal <player> <action> <identifier>` | 移除内部锁 |
| `statusenter <player> <status>` / `statusleave <player> <status>` | 进入/离开状态，刷新状态锁 |
| `clear <player>` | 清空该玩家全部动作锁并同步 |
| `disableitem <player> <ticks>` | 通过物品冷却禁用主手物品使用 |
| `get <player>` | 查询当前生效的动作锁 |

`fire` / `shoot_key` 阻止开火，`reload` 同时阻止拉栓并中断当前换弹，`inventory` 阻止背包/快捷栏/滚轮/交互，`drop` 阻止丢弃物品，`rotate` 阻止本地玩家视角转动。

### 视角旋转限制
> _/cgcmoverrider rotation limit \<player\> \<ticks\> \<yawMin\> \<yawMax\> \<pitchMin\> \<pitchMax\> [identifier]_
> _/cgcmoverrider rotation statuslock \<player\> \<status\> \<yawMin\> \<yawMax\> \<pitchMin\> \<pitchMax\> [identifier]_
> _/cgcmoverrider rotation unlock \<player\> \<identifier\>_
> _/cgcmoverrider rotation unlockstatus \<player\> \<status\> \<identifier\>_
> _/cgcmoverrider rotation statusenter|statusleave \<player\> \<status\>_
> _/cgcmoverrider rotation get|clear \<player\>_

以当前水平视角为中心添加旋转限制，偏航为相对当前视角的偏移、俯仰为绝对范围（-90..90）；`limit` 的 `ticks` 为 `0` 时移除同 `identifier` 的定时限制，添加限制会移除同来源/`identifier` 的 F15 `ROTATE` 动作锁。状态锁需先通过 `statusenter`（或 F12 状态）进入对应状态，状态离开时自动释放；`statusenter` / `statusleave` 同时刷新 F15 状态锁；`get` 输出当前限制与强制转向状态。日志记录 `[cgcmoverrider-debug] rotation ...`。

### 强制转向
> _/cgcmoverrider rotation force \<player\> \<yaw\> \<pitch\> [relative] [ticks]_
> _/cgcmoverrider rotation stopforce \<player\>_

将目标玩家视角转向指定绝对角度（`relative` 为 `true` 时按相对偏移）；`ticks` 大于 `0` 时以 smoothstep 平滑过渡，否则立即生效。强制转向期间覆盖鼠标转向并暂时绕过旋转范围限制。日志记录 `[cgcmoverrider-debug] rotation ...`。

### 镜头路径与远程相机
> _/cgcmoverrider camera path \<player\> \<type\> \<durationMillis\> \<x\> \<y\> \<z\> \<yaw\> \<pitch\> \<roll\> \<allowMove\> \<allowRotate\>_
> _/cgcmoverrider camera remote \<player\> \<entity\> \<durationTicks\> [allowMove] [allowRotate]_
> _/cgcmoverrider camera stop|state|trace \<player\>_

- `path`：从玩家当前眼位与视角出发，在 `durationMillis` 毫秒内沿 Catmull-Rom 样条平滑移动到指定坐标与角度；`type` 为 `WORLD_SPACE` / `MODEL_SPACE_NO_ROTATION` / `MODEL_SPACE_Y_ROTATION_ONLY` / `MODEL_SPACE_WITH_ROTATION`；`allowMove` / `allowRotate` 为 `false` 时锁定移动/转向输入；路径结束后恢复原视角并通知服务端。
- `remote`：通过原版相机实体切换让玩家观察指定实体，`durationTicks` 为 `0` 时不限时（目标失效或切换维度自动结束）；`allowMove` / `allowRotate` 默认 `false`。
- `stop`：停止远程相机、清除镜头路径并恢复玩家原视角。
- `state`：输出当前镜头路径会话、远程相机实体与服务端解析出的观察视角。
- `trace`：按当前观察视角执行服务端射线追踪并输出命中类型、距离、实体与方块。

以上指令均写入 `[cgcmoverrider-debug] camera ...` 日志。

# English
> wiki version: `0.0.0`.5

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

### Action lock
> _/cgcmoverrider actionlock ..._

Manages server-authoritative action locks and syncs them to the client through `S2CActionLockState`; `action` accepts `sprint` / `aim` / `walk` / `jump` / `fire` / `reload` / `missile_fire` / `zoom` / `rotate` / `shoot_key` / `inventory` / `inspect` / `drop`. Logs `[cgcmoverrider-debug] actionlock ...`.

| Subcommand | Description |
| --- | --- |
| `lock <player> <action> <ticks> [identifier]` | Add a timed lock (`ticks` of `0` removes the timed lock with the same identifier) |
| `statuslock <player> <action> <status> <identifier>` | Add a status lock active while the status exists |
| `internal <player> <action> <identifier>` | Add an internal lock until explicitly removed |
| `remove <player> <action> <identifier>` | Remove a timed lock |
| `removestatus <player> <action> <status> <identifier>` | Remove a status lock |
| `removeinternal <player> <action> <identifier>` | Remove an internal lock |
| `statusenter <player> <status>` / `statusleave <player> <status>` | Enter/leave a status and refresh status locks |
| `clear <player>` | Clear and resync all action locks for the player |
| `disableitem <player> <ticks>` | Disable main-hand item use via item cooldown |
| `get <player>` | Query the currently active action locks |

`fire` / `shoot_key` block firing, `reload` also blocks bolting and interrupts an active reload, `inventory` blocks inventory/hotbar/scroll/interaction, `drop` blocks item dropping, and `rotate` blocks local player view rotation.

### View rotation limits
> _/cgcmoverrider rotation limit \<player\> \<ticks\> \<yawMin\> \<yawMax\> \<pitchMin\> \<pitchMax\> [identifier]_
> _/cgcmoverrider rotation statuslock \<player\> \<status\> \<yawMin\> \<yawMax\> \<pitchMin\> \<pitchMax\> [identifier]_
> _/cgcmoverrider rotation unlock \<player\> \<identifier\>_
> _/cgcmoverrider rotation unlockstatus \<player\> \<status\> \<identifier\>_
> _/cgcmoverrider rotation statusenter|statusleave \<player\> \<status\>_
> _/cgcmoverrider rotation get|clear \<player\>_

Adds a rotation limit centered on the current horizontal view; yaw bounds are offsets from the current view and pitch bounds are absolute (-90..90). For `limit`, a `ticks` value of `0` removes the timed limit with the same `identifier`; adding a limit removes the F15 `ROTATE` action lock with the same source/`identifier`. A status lock requires the matching status to be active first via `statusenter` (or an F12 status) and releases when the status leaves; `statusenter` / `statusleave` also refresh F15 status locks. `get` prints the active limits and force-rotation state. Logs `[cgcmoverrider-debug] rotation ...`.

### Force rotation
> _/cgcmoverrider rotation force \<player\> \<yaw\> \<pitch\> [relative] [ticks]_
> _/cgcmoverrider rotation stopforce \<player\>_

Turns the target player's view to the given absolute angles (`relative` of `true` interprets them as offsets). A `ticks` value above `0` smooths the turn with smoothstep; otherwise it applies immediately. While active, mouse turning is ignored and rotation limits are bypassed. Logs `[cgcmoverrider-debug] rotation ...`.

### Camera path and remote camera
> _/cgcmoverrider camera path \<player\> \<type\> \<durationMillis\> \<x\> \<y\> \<z\> \<yaw\> \<pitch\> \<roll\> \<allowMove\> \<allowRotate\>_
> _/cgcmoverrider camera remote \<player\> \<entity\> \<durationTicks\> [allowMove] [allowRotate]_
> _/cgcmoverrider camera stop|state|trace \<player\>_

- `path`: moves the camera from the player's current eye position and view to the given coordinates and angles over `durationMillis` milliseconds along a Catmull-Rom spline; `type` is `WORLD_SPACE` / `MODEL_SPACE_NO_ROTATION` / `MODEL_SPACE_Y_ROTATION_ONLY` / `MODEL_SPACE_WITH_ROTATION`; `allowMove` / `allowRotate` of `false` lock movement/rotation input. On completion the original view is restored and the server is notified.
- `remote`: switches the vanilla camera entity so the player observes the target entity; `durationTicks` of `0` has no time limit (ends when the target becomes invalid or changes dimension). `allowMove` / `allowRotate` default to `false`.
- `stop`: stops the remote camera, clears the camera path, and restores the player's view.
- `state`: prints the current camera path session, remote camera entity, and the view resolved by the server.
- `trace`: runs a server-side ray trace from the current view and prints the hit type, distance, entity, and block.

All of these log with the `[cgcmoverrider-debug] camera ...` prefix.
