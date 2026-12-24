[English](#English)

# 枪械脚本 API
> wiki 版本：`0.0.0`.0

本模组在 CGC `GunScriptApi`（Lua 枪械脚本中脚本 API 对象）上追加以下可调用方法，用于读写枪械/玩家扩展数据、计分板变量与属性修饰乘数。NBT 键名与行为开关说明见[枪包扩展数据](https://github.com/XColorful/CGC-Mixin-Overrider/wiki/Extras-data)。

## 计分板与变量

- `getPlayerScoreInt(name)` / `getPlayerScoreFloat(name)` / `getPlayerScoreString(name)`：读取玩家计分板或变量。
  - `Var_<name>` 对应原版计分板目标 `tacz_<name>`；`VarFloat_<name>` / `VarString_<name>` 对应 `/cgcmoverrider score` 的浮点/字符串计分板。
  - 服务端可直接读取计分板与 `DataStorage`；客户端目前只能读取同步到客户端的整数计分板，浮点/字符串客户端变量缓存将在后续变量系统接入。
- `setPlayerScoreInt(name, value)` / `setPlayerScoreFloat(name, value)` / `setPlayerScoreString(name, value)`（仅服务端）：分别要求名称以 `Var_` / `VarFloat_` / `VarString_` 开头；成功返回 `true`。
- `dispatchSignal(signal, duration)`（仅服务端）：触发全局信号，等价于 `/cgcmoverrider signal`。
- `refreshVariable(variable)` / `refreshAllVariable()`：预留的变量刷新入口，客户端变量缓存接入后生效。
- `parseExpression(expression)` / `modify(name, action, expression)` / `storeLockingTarget()`：为后续条件表达式与技能动作预留；当前 `parseExpression` 原样返回表达式字符串，`modify` / `storeLockingTarget` 为空实现。

## 扩展数据读写

- `getGunExtrasTag()` / `getPlayerExtrasTag()`：返回枪械 `Extras` 或玩家扩展数据的 `CompoundTag`（缺失时返回空标签）。
- 枪械扩展数据：`getGunExtraFloat/Int/String/Boolean(key[, default])`、`setGunExtraFloat/Int/String/Boolean(key, value)`、`removeGunExtra(key)`；写入浮点键或布尔键后会刷新枪械属性缓存。
- 玩家扩展数据：`getPlayerExtraFloat/String/Boolean(key[, default])`、`setPlayerExtraFloat/String/Boolean(key, value)`（仅服务端持久化并同步客户端）。
- 下挂与临时弹药：`getUsingUnderBarrel()` / `setUsingUnderBarrel(value)`、`getCurrentExtraAmmoId()` / `setCurrentExtraAmmoId(ammoId)`（空字符串清除）、`getUnderBarrelRootTag()` / `getOrCreateUnderBarrelRootTag()` / `deleteUnderBarrelRootTag()`。

## 属性修饰读取

- `getRPMModifier()`、`getAimTimeModifier()`、`getDrawTimeModifier()`、`getReloadTimeModifier()`、`getBoltTimeModifier()`、`getJumpSpreadModifier()`、`getRecoilModifier()`、`getSpreadModifier()`。
- 返回值已叠加“枪械 `Extras` × 玩家扩展数据”乘数；后坐力/散布按当前射击状态读取对应键，缺失时回退 `All`。
- 默认换弹/拉栓/切枪流程与属性缓存会自动应用这些乘数；脚本自定义 `TICK_RELOAD` / `TICK_BOLT` 可自行调用 `getReloadTimeModifier()` / `getBoltTimeModifier()`。

## 窗口信息（仅客户端）

- `getWindowWidth()`、`getWindowHeight()`、`getGuiScaledWidth()`、`getGuiScaledHeight()`、`getGuiScale()`；服务端调用返回 `0`。

# English
> wiki version: `0.0.0`.0

This mod exposes the following callable methods on CGC `GunScriptApi` (the script API object in Lua gun scripts) for reading/writing gun/player extras data, scoreboard variables and attribute multipliers. See [Gunpack extras](https://github.com/XColorful/CGC-Mixin-Overrider/wiki/Extras-data#English) for NBT key names and behavior switches.

## Scoreboard and variables

- `getPlayerScoreInt(name)` / `getPlayerScoreFloat(name)` / `getPlayerScoreString(name)`: read a player scoreboard or variable.
  - `Var_<name>` maps to the vanilla scoreboard objective `tacz_<name>`; `VarFloat_<name>` / `VarString_<name>` map to float/string scoreboards managed by `/cgcmoverrider score`.
  - The server can read scoreboards and `DataStorage` directly; the client currently reads only synced integer scoreboards, and client float/string variable caches will arrive with the later variable system.
- `setPlayerScoreInt(name, value)` / `setPlayerScoreFloat(name, value)` / `setPlayerScoreString(name, value)` (server only): require the name to start with `Var_` / `VarFloat_` / `VarString_` respectively and return `true` on success.
- `dispatchSignal(signal, duration)` (server only): fires a global signal, equivalent to `/cgcmoverrider signal`.
- `refreshVariable(variable)` / `refreshAllVariable()`: reserved variable refresh entry points that take effect once the client variable cache is wired.
- `parseExpression(expression)` / `modify(name, action, expression)` / `storeLockingTarget()`: reserved for the upcoming condition expression and skill action systems; currently `parseExpression` returns the expression string unchanged and `modify` / `storeLockingTarget` are no-ops.

## Extras data access

- `getGunExtrasTag()` / `getPlayerExtrasTag()`: return the gun `Extras` or player extras `CompoundTag` (an empty tag when absent).
- Gun extras: `getGunExtraFloat/Int/String/Boolean(key[, default])`, `setGunExtraFloat/Int/String/Boolean(key, value)`, `removeGunExtra(key)`; writing float or boolean keys refreshes the gun modifier cache.
- Player extras: `getPlayerExtraFloat/String/Boolean(key[, default])`, `setPlayerExtraFloat/String/Boolean(key, value)` (server side persists and syncs to the client).
- Under-barrel and extra ammo: `getUsingUnderBarrel()` / `setUsingUnderBarrel(value)`, `getCurrentExtraAmmoId()` / `setCurrentExtraAmmoId(ammoId)` (an empty string clears it), `getUnderBarrelRootTag()` / `getOrCreateUnderBarrelRootTag()` / `deleteUnderBarrelRootTag()`.

## Attribute multiplier getters

- `getRPMModifier()`, `getAimTimeModifier()`, `getDrawTimeModifier()`, `getReloadTimeModifier()`, `getBoltTimeModifier()`, `getJumpSpreadModifier()`, `getRecoilModifier()`, `getSpreadModifier()`.
- Returned values already combine the gun `Extras` and player extras multipliers; recoil/spread read the key for the current shoot state and fall back to `All`.
- The default reload/bolt/draw flow and modifier cache apply these multipliers automatically; custom `TICK_RELOAD` / `TICK_BOLT` scripts can call `getReloadTimeModifier()` / `getBoltTimeModifier()` themselves.

## Window information (client only)

- `getWindowWidth()`, `getWindowHeight()`, `getGuiScaledWidth()`, `getGuiScaledHeight()`, `getGuiScale()`; calls on the server return `0`.
