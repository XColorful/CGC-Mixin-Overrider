# F11 枪械脚本 API 与 NBT 属性修饰

## 功能

- 扩展 `GunScriptAPI`（Common / Client / Server）以提供 Arcana 扩展能力：读写枪械扩展数据、临时弹药、下挂状态、计分板变量、动作控制等。
- `GunKeys` 定义 NBT modifier 键：RPM / AimShake / Reload / Aim / Draw / Bolt / JumpSpread / Recoil / Spread 修饰；运行时读取并叠乘到枪械属性。
- `apply_builtin_attachments_modifiers`、`only_bolt_on_release`、`block_aim_while_reloading`、`disable_scroll_on_aim`、`jump_spread_modifier` 等行为开关。
- 提供计分板 getter/setter（`score string|float ... create/remove/set/get/unset`）与 `GunManager` / `PlayerExtrasServer` 状态。
- 为技能/脚本（F12/F14）提供统一入口。

## TaCZ Arcana 源码

- `0common/src/main/kotlin/group/taczexpands/common/api/GunScriptAPICommon.kt`、`0common/.../nbt/GunKeys.kt`、`GunExtras.kt`、`PlayerExtras.kt`。
- `server/src/main/kotlin/group/taczexpands/server/api/GunScriptAPIServer.kt`、`server/.../nbt/DataStorage.kt`、`server/.../PlayerExtrasServer.kt`。
- `client/src/main/kotlin/group/taczexpands/client/nbt/PlayerExtrasClient.kt`。
- `0common/src/main/java/group/taczexpands/common/mixin/MixinModernKineticGunScriptAPI.java`、`MixinModernKineticGunItem.java`、`MixinLivingEntityAim.java`、`MixinLivingEntityDrawGun.java`。
- `server/src/main/java/group/taczexpands/server/mixin/MixinModernKineticGunScriptAPI.java`。
- `server/src/main/kotlin/group/taczexpands/server/commands/`（score 指令族）。

## 当前状态

- 上游已实现；属于 TaCZ 脚本 API 的扩展层，并通过 Mixin 修改瞄准/切枪/换弹/拉栓/散布/子弹数据/分数读取。
- 与 F03、F04、F12、F14、F30 紧密耦合；NBT 修饰键是全局属性乘数入口。

## 能否接到 CGC

**结论：CGC 具备对应结构，可接入（待办）。**

依据：

- CGC 有脚本系统 `GunScriptApi` / `IGunScriptManager` / `DataScript` / `ScriptManager` / `GunScriptMethodType`（`core/src/main/java/dev/xcolorful/customgun/core/script/` 与 `core/api/script/`），支持 Lua 沙箱与 `evalByScript`；可扩展脚本方法/变量读取。
- CGC 的枪械属性修改体系为 `ShooterGunModifierCache`、`GunModifierType` 与各 `I*Modifier`（`core/src/main/java/dev/xcolorful/customgun/core/gun/modifier/` 等），静态 `getValue` / `evalByScript` 计算；NBT 修饰键可通过缓存事件 `ShooterGunModifierCacheEvent` 或 Mixin 计算流程叠乘，注意 `GunModifierType` 枚举是固定的。
- CGC 已有 `IGunExpAccess`（`core/src/main/java/dev/xcolorful/customgun/core/api/item/gun/IGunExpAccess.java`）提供扩展数据访问；`GunManager` / `GunManagerGroup` 可承载玩家/枪械附加状态。
- 服务端指令与计分板可基于 CGC 的指令注册与 `IServerPlayerTickEvent` 实现；玩家数据生命周期挂在登录/登出事件（CGC 事件或平台事件）上。
- 风险：CGC 脚本 API 与 TaCZ `GunScriptApi` 签名不同，需要适配层；行为开关需覆盖 CGC 的瞄准/换弹/切枪流程，可能涉及 Mixin；未做运行时验证。
