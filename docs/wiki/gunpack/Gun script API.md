[English](#English)

# 枪械脚本 API
> wiki 版本：`0.0.0`.2

本模组在 CGC `GunScriptApi`（Lua 枪械脚本中脚本 API 对象）上追加以下可调用方法，用于读写枪械/玩家扩展数据、计分板变量与属性修饰乘数。NBT 键名与行为开关说明见[枪包扩展数据](https://github.com/XColorful/CGC-Mixin-Overrider/wiki/Extras-data)。

## 计分板与变量

- `getPlayerScoreInt(name)` / `getPlayerScoreFloat(name)` / `getPlayerScoreString(name)`：读取玩家计分板或变量。
  - `Var_<name>` 对应原版计分板目标 `tacz_<name>`；`VarFloat_<name>` / `VarString_<name>` 对应 `/cgcmoverrider score` 的浮点/字符串计分板。
  - 服务端可直接读取计分板与 `DataStorage`；客户端目前只能读取同步到客户端的整数计分板，浮点/字符串客户端变量缓存将在后续变量系统接入。
- `setPlayerScoreInt(name, value)` / `setPlayerScoreFloat(name, value)` / `setPlayerScoreString(name, value)`（仅服务端）：分别要求名称以 `Var_` / `VarFloat_` / `VarString_` 开头；成功返回 `true`。
- `dispatchSignal(signal, duration)`（仅服务端）：触发全局信号，等价于 `/cgcmoverrider signal`。
- `refreshVariable(variable)` / `refreshAllVariable()`：预留的变量刷新入口，客户端变量缓存接入后生效。
- `parseExpression(expression)` / `modify(name, action, expression)` / `storeLockingTarget()`：为后续条件表达式与技能动作预留；当前 `parseExpression` 原样返回表达式字符串，`modify` / `storeLockingTarget` 为空实现。
- 客户端枪械动画状态上下文（`GunAnimStateContext`）也可直接调用 `getPlayerScoreInt(name)` / `getPlayerScoreFloat(name)` / `getPlayerScoreString(name)`，按当前客户端玩家读取计分板或变量；玩家不存在时分别返回 `0` / `0.0` / 空串。

## 扩展数据读写

- `getGunExtrasTag()` / `getPlayerExtrasTag()`：返回枪械 `Extras` 或玩家扩展数据的 `CompoundTag`（缺失时返回空标签）。
- 枪械扩展数据：`getGunExtraFloat/Int/String/Boolean(key[, default])`、`setGunExtraFloat/Int/String/Boolean(key, value)`、`removeGunExtra(key)`；写入浮点键或布尔键后会刷新枪械属性缓存。
- 玩家扩展数据：`getPlayerExtraFloat/String/Boolean(key[, default])`、`setPlayerExtraFloat/String/Boolean(key, value)`（仅服务端持久化并同步客户端）。
- 下挂与临时弹药：`getUsingUnderBarrel()` / `setUsingUnderBarrel(value)`、`getCurrentExtraAmmoId()` / `setCurrentExtraAmmoId(ammoId)`（空字符串清除）、`getUnderBarrelRootTag()` / `getOrCreateUnderBarrelRootTag()` / `deleteUnderBarrelRootTag()`。

## 多弹种与下挂

- `getCurrentAmmoId()`：返回当前启用枪械（主枪或下挂）的弹种 ID 字符串；未切换时返回默认弹种，无数据时返回空串。
- `getCurrentAmmoAmount()`：返回当前弹种的基础弹匣容量（`ammo_amount` 或枪械默认弹匣容量）。
- `getAvailableAmmoIds()`：返回当前启用枪械可选弹种 ID 的 Lua 数组表（下标从 `1` 开始，元素为字符串）；无数据时返回空表，反射构造失败时返回 `nil`。
- `getConsumableAmmoCount()` / `consumeAmmoOnce()`：读取当前弹种可消耗备弹数量，或尝试消耗一次备弹并返回消耗数量（无射手或枪械数据时返回 `0`）。
- `getOverrideBulletAmount()` / `setOverrideBulletAmount(value)`：读取/写入 `Extras.OverrideBulletAmount`（单发弹丸数量覆盖值）；`value < 0` 时移除该键并刷新枪械属性缓存。
- `hasUnderBarrel()` / `getUnderBarrelGunId()`：判断当前枪械是否有有效下挂，并返回下挂枪械 ID 字符串（无下挂时为空串）。
- 注意：已有方法 `setUsingUnderBarrel(value)` 直接写入 NBT 键，不执行 `/cgcmoverrider gun underbarrel` 的服务端切换校验、瞄准取消、属性重置与 S2C 同步；需要完整切换流程时优先使用按键 `I` 或指令。

## 属性修饰读取

- `getRPMModifier()`、`getAimTimeModifier()`、`getDrawTimeModifier()`、`getReloadTimeModifier()`、`getBoltTimeModifier()`、`getJumpSpreadModifier()`、`getRecoilModifier()`、`getSpreadModifier()`。
- 返回值已叠加“枪械 `Extras` × 玩家扩展数据”乘数；后坐力/散布按当前射击状态读取对应键，缺失时回退 `All`。
- 默认换弹/拉栓/切枪流程与属性缓存会自动应用这些乘数；脚本自定义 `TICK_RELOAD` / `TICK_BOLT` 可自行调用 `getReloadTimeModifier()` / `getBoltTimeModifier()`。
- 客户端状态机中名称包含 `reload` / `aim` 或 `ads` / `bolt` / `draw` 的动画会自动按对应时间乘数缩放运行器速度（倍率 `1 / modifier`）；下挂模式下的非旁路动画名会自动加 `sub_` 前缀。

## 窗口信息（仅客户端）

- `getWindowWidth()`、`getWindowHeight()`、`getGuiScaledWidth()`、`getGuiScaledHeight()`、`getGuiScale()`；服务端调用返回 `0`。

# English
> wiki version: `0.0.0`.2

This mod exposes the following callable methods on CGC `GunScriptApi` (the script API object in Lua gun scripts) for reading/writing gun/player extras data, scoreboard variables and attribute multipliers. See [Gunpack extras](https://github.com/XColorful/CGC-Mixin-Overrider/wiki/Extras-data#English) for NBT key names and behavior switches.

## Scoreboard and variables

- `getPlayerScoreInt(name)` / `getPlayerScoreFloat(name)` / `getPlayerScoreString(name)`: read a player scoreboard or variable.
  - `Var_<name>` maps to the vanilla scoreboard objective `tacz_<name>`; `VarFloat_<name>` / `VarString_<name>` map to float/string scoreboards managed by `/cgcmoverrider score`.
  - The server can read scoreboards and `DataStorage` directly; the client currently reads only synced integer scoreboards, and client float/string variable caches will arrive with the later variable system.
- `setPlayerScoreInt(name, value)` / `setPlayerScoreFloat(name, value)` / `setPlayerScoreString(name, value)` (server only): require the name to start with `Var_` / `VarFloat_` / `VarString_` respectively and return `true` on success.
- `dispatchSignal(signal, duration)` (server only): fires a global signal, equivalent to `/cgcmoverrider signal`.
- `refreshVariable(variable)` / `refreshAllVariable()`: reserved variable refresh entry points that take effect once the client variable cache is wired.
- `parseExpression(expression)` / `modify(name, action, expression)` / `storeLockingTarget()`: reserved for the upcoming condition expression and skill action systems; currently `parseExpression` returns the expression string unchanged and `modify` / `storeLockingTarget` are no-ops.
- The client-side gun animation state context (`GunAnimStateContext`) can also call `getPlayerScoreInt(name)` / `getPlayerScoreFloat(name)` / `getPlayerScoreString(name)` directly, reading the scoreboard or variable for the current client player; when no player is available these return `0` / `0.0` / an empty string respectively.

## Extras data access

- `getGunExtrasTag()` / `getPlayerExtrasTag()`: return the gun `Extras` or player extras `CompoundTag` (an empty tag when absent).
- Gun extras: `getGunExtraFloat/Int/String/Boolean(key[, default])`, `setGunExtraFloat/Int/String/Boolean(key, value)`, `removeGunExtra(key)`; writing float or boolean keys refreshes the gun modifier cache.
- Player extras: `getPlayerExtraFloat/String/Boolean(key[, default])`, `setPlayerExtraFloat/String/Boolean(key, value)` (server side persists and syncs to the client).
- Under-barrel and extra ammo: `getUsingUnderBarrel()` / `setUsingUnderBarrel(value)`, `getCurrentExtraAmmoId()` / `setCurrentExtraAmmoId(ammoId)` (an empty string clears it), `getUnderBarrelRootTag()` / `getOrCreateUnderBarrelRootTag()` / `deleteUnderBarrelRootTag()`.

## Extra ammo and under-barrel

- `getCurrentAmmoId()`: returns the current ammo ID string of the active gun (main gun or under-barrel); returns the default ammo when not switched, or an empty string when no data is available.
- `getCurrentAmmoAmount()`: returns the base magazine size of the current ammo (`ammo_amount` or the gun's default magazine size).
- `getAvailableAmmoIds()`: returns a Lua array table (1-based string elements) of selectable ammo IDs for the active gun; returns an empty table when no data is available and `nil` if reflection construction fails.
- `getConsumableAmmoCount()` / `consumeAmmoOnce()`: reads the consumable reserve count for the current ammo, or attempts to consume one reserve round and returns the consumed amount (`0` when the shooter or gun data is unavailable).
- `getOverrideBulletAmount()` / `setOverrideBulletAmount(value)`: reads/writes `Extras.OverrideBulletAmount` (per-shot projectile count override); `value < 0` removes the key and refreshes the gun modifier cache.
- `hasUnderBarrel()` / `getUnderBarrelGunId()`: reports whether the gun has a valid under-barrel and returns the under-barrel gun ID string (empty string when absent).
- Note: the existing `setUsingUnderBarrel(value)` writes the NBT key directly and does not run the server-side validation, aim cancellation, property reset, or S2C sync of `/cgcmoverrider gun underbarrel`; prefer key `I` or the command for the full switch flow.

## Attribute multiplier getters

- `getRPMModifier()`, `getAimTimeModifier()`, `getDrawTimeModifier()`, `getReloadTimeModifier()`, `getBoltTimeModifier()`, `getJumpSpreadModifier()`, `getRecoilModifier()`, `getSpreadModifier()`.
- Returned values already combine the gun `Extras` and player extras multipliers; recoil/spread read the key for the current shoot state and fall back to `All`.
- The default reload/bolt/draw flow and modifier cache apply these multipliers automatically; custom `TICK_RELOAD` / `TICK_BOLT` scripts can call `getReloadTimeModifier()` / `getBoltTimeModifier()` themselves.
- Client state-machine animations whose names contain `reload` / `aim` or `ads` / `bolt` / `draw` automatically scale the runner speed with the corresponding time multiplier (`1 / modifier`); under-barrel non-bypass animation names automatically receive the `sub_` prefix.

## Window information (client only)

- `getWindowWidth()`, `getWindowHeight()`, `getGuiScaledWidth()`, `getGuiScaledHeight()`, `getGuiScale()`; calls on the server return `0`.
