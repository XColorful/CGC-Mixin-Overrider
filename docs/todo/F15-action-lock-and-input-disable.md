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
