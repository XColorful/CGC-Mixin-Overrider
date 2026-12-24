# F15 动作锁与输入/交互禁用

## 功能

- `ActionManager` 在技能动作执行期间管理动作锁（禁止重复触发 / 禁用物品 / 锁定动作）。
- `S2CActionLockState` 下发动作锁状态到客户端；客户端 `KeyInputs` 根据锁状态屏蔽射击、瞄准、换弹、切枪、动作键等输入。
- 服务端 `MixinServerGamePacketListenerImpl` 拦截丢弃物品/背包操作，阻止锁定期内交互；`DisableItem` 动作可禁用物品使用。
- 与 F12/F14（技能/动作）、F11（脚本 API）、F16（视角）联动。

## TaCZ Arcana 源码

- `server/src/main/kotlin/group/taczexpands/server/skill/ActionManager.kt`。
- `0common/src/main/kotlin/group/taczexpands/common/network/v2/s2c/S2CActionLockState.kt`（及对应 v2 registry）。
- `client/src/main/kotlin/group/taczexpands/client/input/KeyInputs.kt`、`InputManager.kt`、`client/.../network/`。
- `server/src/main/java/group/taczexpands/server/mixin/MixinServerGamePacketListenerImpl.java`。
- `server/src/main/kotlin/group/taczexpands/server/config/action/DisableItem.kt`。

## 当前状态

- 上游已实现；动作锁状态由服务端权威下发，客户端同步屏蔽输入与服务端拦截双保险。
- 依赖 Arcana 的 v2 网络包与 `KeyInputs` 客户端输入层。

## 能否接到 CGC

**结论：CGC 具备对应结构，可接入（待办）。**

依据：

- CGC 客户端输入层为 `client/api/input/*`：`IInputKeyManager`、`IInputKeyEvent`、`IMouseButtonEvent`、`IMouseScrollingEvent`、`CustomInputKey`，可拦截或消费按键输入；`IClientTickEvent` 可用于每 tick 检查锁状态。
- CGC 有 `IInputKeyEvent` 等事件与 HUD/操作状态 `IShooterState` / `IGunOperator`（`core/src/main/java/dev/xcolorful/customgun/core/api/entity/`），动作锁可直接阻止 `cgc$shoot` / `cgc$aim` / `cgc$reload` 等操作调用。
- 服务端拦截可基于平台事件或 Mixin CGC/原版网络监听；`DisableItem` 可用 `core/api/event/` 的物品使用/交互事件或物品属性修改实现。
- 网络状态同步使用 `INetworkAdapter` 注册自建消息；如果仅影响客户端本地输入，也可走 CGC 的客户端 tick 事件与本地状态。
- 风险：CGC 的输入与操作流程可能与 TaCZ `KeyInputs` 不同，需要逐一映射；服务端丢弃/背包锁需确认 CGC 是否已有对应拦截点；未做运行时验证。


## 实现进度（feature/script-api-and-action-lock）

- 已实现：`core/action/ActionLockAction` 与 `ActionLockManager` 提供服务端权威定时锁、状态锁、内部锁及 F11/F14/F16 接口（`hasStatus` / `notifyStatusEntry` / `notifyStatusLeave`、`disableItem` / `disableMainHandItem` / `isItemDisabled`）；`S2CMessageActionLockState`（S2C ID 1006，带 revision）同步到 `ClientActionLockState`；`ActionLockEventHandlers` / `ActionLockInteractionEventHandlers` 拦截开火、瞄准、换弹、检视、交互与禁用物品；客户端 `ActionLockClientEventHandlers` 通过 CGC `IClientTickEvent` 与 `client/api/input/*` 事件屏蔽输入，并以 `LocalShooter*LockMixin`、`KeyboardInputMixin`、`MinecraftKeybindMixin`、`InventorySwapPaintMixin`、`EntityTurnMixin` 兜底实际输入/动作；服务端 `ServerGamePacketListenerImplMixin` 拦截丢弃、背包点击与快捷栏切换，`LivingShooterZoomLockMixin` / `LivingShooterBoltLockMixin` 拦截服务端倍率与拉栓；调试指令 `/cgcmoverrider actionlock ...`。
- 未完成/限制：`MISSILE_FIRE` 仅保留枚举（CGC 1.20.1 无导弹系统，未做客户端/服务端拦截）；F10 钩爪锁定字段（`run_lock` / `jump_lock` / `reload_lock` / `inspect_lock` / `move_lock` / `inventory_lock`）尚未消费，待 F10/F14 接入；定时锁使用服务端全局 tick 计数；状态锁/内部锁由 F12/F14 调用接口；客户端取消当前换弹通过反射访问 `LocalPlayer.cgc$localReload`；`inventory` 锁额外拦截副手交换、快捷栏切换与所有容器点击并触发背包重同步，`drop` 锁同时拦截容器内丢弃、快捷移动与数字键丢弃；未做游戏内运行时验证。
- 分支记录：[feature/script-api-and-action-lock.md](../branches/feature/script-api-and-action-lock.md)。
