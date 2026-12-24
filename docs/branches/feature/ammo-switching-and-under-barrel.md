# 分支处理记录：feature/ammo-switching-and-under-barrel

> 本文件保存 `feature/ammo-switching-and-under-barrel` 分支的处理记录、待测试项、测试状态与 PR 进度。
> 后续测试与 PR 进展请直接更新本文件，不要只留在对话记录中。
> 游戏内测试主清单见根目录 [TESTING.md](../../../TESTING.md)（可直接勾选）；本文件的测试项为分支备份记录。
> Wiki 位于 `docs/wiki/` 并已同步到本地 `../CGC-Mixin-Overrider.wiki/`（CC-BY-SA-4.0）。

## 基本信息

- 分支：`feature/ammo-switching-and-under-barrel`
- 基线：`644716d Merge pull request #8 from XColorful/feature/script-api-and-action-lock`（已包含 F01、F02、F05、F06、F07、F08、F10、F11、F15、F28、F29、F30、F34）
- 范围：`TODO.md` 中 F03 多弹种与临时切换弹药、F04 下挂枪械切换
- 提交：
  - `d8610a6` feat: implement F03 multi ammo types and switching
  - `ae72f8e` feat: implement F04 under-barrel gun switching
  - 本次文档提交：TODO / TESTING / 分支记录 / docs/wiki 同步
  - 本地 wiki 提交：`0deec6e` wiki: document F03 ammo switching and F04 under-barrel gun（`D:\Github\CGC-Mixin-Overrider.wiki`）
- 编译验证：执行 `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`
  - F03 首次编译失败：`GunScriptApiCommon` 直接 import `org.luaj.vm2.LuaTable` 报 `package org.luaj.vm2 does not exist`（Overrider 编译 classpath 仅有 CGC `compileOnly` jar，无 LuaJ 传递依赖）；改为反射构造 LuaTable 后编译通过
  - F04 合并代码完成后：`BUILD SUCCESSFUL in 26s`
  - 最终文档提交前复验：`BUILD SUCCESSFUL in 11s`（`compileJava` UP-TO-DATE，`reobfJar` 重新产出）
  - 编译警告：既有 `AttachmentCategoryMixin` 的 `@Shadow` 字段告警；`FMLJavaModLoadingContext.get()` 弃用（沿用 CGC 写法）；`TempExplodeMixin` 使用/覆盖 CGC `_TempExplode` 弃用 API notice；本次新增代码无新编译警告
  - `reobfJar` 产出的 `forge-compat/build/libs/cgcmoverrider-0.0.0-forge-1.20.1.jar` 包含新增 Mixin 类、更新后的 `cgcmoverrider.mixins.json`、`cgcmoverriderclient.mixins.json` 与 refmap
- 运行时验证：未执行（未启动服务端/客户端，未做游戏内验证）
- 新增 AI 标记：`@PureAiGenerated` 204 处、`@NeedHumanReview` 204 处（按 `git diff 644716d..ae72f8e -- '*.java'` 新增行统计；F03 与 F04 代码合计 204 对；构造器按既有模式未标注，修改已有代码新增的局部行按既有模式未额外标注）
- 修改已有代码：`GunKeys`、`GunExtrasNbt`、`GunExtraAmmo`、`ExtrasLookup`、`ServerConfig`、`GunScriptApiCommon`、`GunScriptApiMixin`、`OverriderCommands`、中英文语言文件、`ForgeNetworkRegistry`、`ForgeClientOverriderSetup`、`ForgeClientOverriderEvents`、`DefaultGunFireMixin`、`cgcmoverrider.mixins.json`、`cgcmoverriderclient.mixins.json`、F15 客户端锁 Mixin（`LocalShooterAim/Shoot/Reload/Bolt/ZoomLockMixin` 合并 `ClientGunSwitchState.isLocked()`）
- 依赖与资产：无新增编译期/运行时依赖；未新增美术/音频二进制资产；未新增配置项（复用既有 `returnAmmoAllTypeCreativeAmmoBox`）
- 网络消息 ID：新增 `1007` C2S `SwitchAmmo`、`1008` S2C `GunSwitchState`、`1009` C2S `SwitchUnderBarrel`（既有 1000–1006 不变）
- 待审查平台 API 使用：
  - `core` 未引入 Forge/NeoForge/Bukkit import；新代码使用的 Minecraft 原版 API：`CompoundTag`、`ItemStack`、`ResourceLocation`、`ServerPlayer`、`Player`、`LocalPlayer`、`GuiGraphics`、`Font`、`Tesselator`/`BufferBuilder`/`VertexConsumer`、`RenderSystem`/`GameRenderer`、`KeyMapping`、`Minecraft`、`Component`、`Commands`/`ResourceLocationArgument`、`ResourceApi`/`ResourceTag`、`CustomGun`、`ClientResourceApi`（客户端桥）、`NBTUtils` 等；CGC API：`IGun`/`IGunGetter`/`IGunAmmoDataAccess`、`ILivingShooterGetter`、`ShooterProperty`、`ShooterGunModifierManager`、`ILocalShooterGetter`、`IKeyMapping`/`IInputKeyEvent`/`IClientTickEvent`、`IMessage`/`SendUtils`、`AmmoBuilder`/`AmmoProperty`、`ModItems`、`ResourceTag`、`ClientInputUtils` 等
  - `forge-compat` Mixin 注入 CGC 内部/原版方法：
    - `GunExtraAmmoMixin`：`GunItem#isMatchedAmmo/#getMagAmmoLimit`（`remap=false`，新增 public 方法覆写接口 default）
    - `GunProjectileConstructorMixin`：`_GunProjectileConstructor#constructInitData` HEAD/RETURN ThreadLocal 作用域 + `@Redirect` `GunData#getBulletData`
    - `GunInventoryAmmoMixin`：`_DefaultGunInventory#retrieveAmmoFromGun/retrieveAmmoToInventory/dropAmmoToWorld` HEAD/RETURN + `@Redirect` `GunData#getAmmoLocation`
    - `DefaultGunFireMixin`：既有 `doGunFire` 外新增 `_getGunFireContext` RETURN 注入设置弹种/弹丸数量/声音（F04 `ignore_silencer`）
    - `GunItemUnderBarrelMixin`：`GunItem` 大量状态/附件/开火模式/弹药/位置方法（`remap=false`，新增 public 方法覆写接口 default）
    - `GunScriptApiMixin`：新增 `@Unique` Lua 方法（含反射 LuaTable）
    - `LocalShooterSwitchFireModeLockMixin`：`LocalShooterSwitchFireMode#switchFireMode` HEAD 锁定判断
    - F15 既有 `LocalShooter*LockMixin`：条件合并 `ClientGunSwitchState.isLocked()`
  - 上述 API 是否需要兼容封装请审查确认
- 推送状态：已推送 `feature/ammo-switching-and-under-barrel` 与本地 wiki
- PR：https://github.com/XColorful/CGC-Mixin-Overrider/pull/9（待审查）

## 提交记录

| 顺序 | commit | 编号 | 功能 | 主要新增/修改 |
| --- | --- | --- | --- | --- |
| 1 | `d8610a6` | F03 | 多弹种与临时切换弹药 | `core/extras/`：`GunAmmoScopes`、`GunExtraAmmoResolver`；`core/ammo/`：`GunAmmoInventory`、`GunAmmoSwitchEvent`、`GunAmmoSwitchService`；`core/network/message/`：`C2SMessageSwitchAmmo`、`S2CMessageGunSwitchState`；`client/network/message/_S2CMessageGunSwitchState`；`client/input/ClientGunSwitchState`、`OverriderKeyMappings`；`client/gui/SelectAmmoScreen`；`client/event/GunSwitchClientEventHandlers`；`core/command/sub/GunCommand`；`forge/mixin/` 3 个 Mixin；`forgeclient/ForgeClientKeyMappingRegistry`；`GunExtraAmmo` 字段解析扩展；`DefaultGunFireMixin` 弹丸/声音覆盖；脚本 API 与语言/网络注册 |
| 2 | `ae72f8e` | F04 | 下挂枪械切换 | `core/underbarrel/`：`GunUnderBarrelResolver`、`GunUnderBarrelState`、`UnderBarrelSwitchEvent`、`GunUnderBarrelService`；`GunUnderBarrelClientBridge`；`core/network/message/C2SMessageSwitchUnderBarrel`；`forge/mixin/GunItemUnderBarrelMixin`；`forgeclient/mixin/LocalShooterSwitchFireModeLockMixin`；扩展 `DefaultGunFireMixin`（`ignore_silencer`）、F15 客户端锁 Mixin、脚本 API、`GunCommand` 的 `underbarrel` 子指令、`OverriderKeyMappings`（`I` 键）、语言/网络注册 |
| 3 | 本次提交 | 文档 | F03/F04 状态、测试项与 Wiki | 更新 `TODO.md`、`TESTING.md`、新增本分支记录、更新 `docs/wiki/` 四个页面并同步本地 wiki |

## 实现摘要

### F03 多弹种与临时切换弹药

- 数据解析与合并：`GunExtraAmmo` 新增 `inherit` / `override_gun_base_ammo` / `trigger_base_ammo_reload_event` / `hide` / `auto_model_control` / `change_model_delay` 读取；`GunExtraAmmoResolver` 合并枪械与已安装/内置配件的 `ammo_types`，取最高优先级 `switch_ammo_condition`，跳过 `inherit`、隐藏项与 `ammoId == null`，提供当前弹种、弹丸数据、弹匣容量/扩容容量、`isMatchedAmmo`、`getMagAmmoLimit`、`getSelectableAmmoIds`。`ExtrasLookup` 新增 `getAttachmentExtras`。
- 服务端切弹：`GunAmmoSwitchService.switchAmmo(player, ammoId[, bypassCondition])` 校验主手 IGun、`GunData`、换弹/拉栓状态、当前/目标弹种与切换条件（`not_full`/`empty`；空弹要求弹匣为空，闭膛枪还要求无枪管弹），库存由 `GunAmmoInventory.countAmmo` 统计（弹药箱/匹配弹药；`isAlmightyAmmo` 且无限供弹视为全弹种并标记 `allTypeCreative`）；非创造无库存拒绝，创造跳过库存检查。归还条件 `!allTypeCreative || returnAmmoAllTypeCreativeAmmoBox` 时调用 `iGun.unloadAmmo` 并清零弹匣；闭膛枪原有枪管弹在非创造且归还时退回 1 发。写 `Extras.ExtraAmmo`（等于默认弹种移除）；创造模式补满新弹匣并按需补 1 发枪管弹。调用 `ShooterGunModifierManager.postChangeEvent`、广播背包、发送 S2C（`animationLockTime=0`）、发布 `GunAmmoSwitchEvent` 并记录 `[cgcmoverrider-debug] switch ammo ...`。
- CGC 流程接管：`GunExtraAmmoMixin` 覆写 `GunItem#isMatchedAmmo/#getMagAmmoLimit`；`DefaultGunFireMixin` 在 `_getGunFireContext` RETURN 设置 `ammoLocation` 与 `bulletSplitAmount`（优先 `OverrideBulletAmount`，否则当前 bulletData 数量，至少 1）；`GunProjectileConstructorMixin` 在 `constructInitData` 通过 ThreadLocal + `@Redirect` 替换 `GunData.getBulletData()`；`GunInventoryAmmoMixin` 在卸弹/收回/掉落弹药三方法中通过 ThreadLocal + `@Redirect` 替换 `GunData.getAmmoLocation()`；`GunAmmoScopes` 提供 ThreadLocal 栈与深度上限 16 防泄漏。
- 网络与客户端：`C2SMessageSwitchAmmo`（1007）请求切弹；`S2CMessageGunSwitchState`（1008）同步 `entityId/usingUnderBarrel/ammoId/animationLockTime`；`ClientGunSwitchState` 记录状态、检查本地玩家 ID、关闭因下挂切换打开的选弹界面、处理 `animationLockTime` 锁定，并在切弹后等待主手 NBT 同步为目标弹种时调用 `ILocalShooterGetter.fromLocalPlayer(player).cgc$clientDraw(ItemStack.EMPTY)`（2 秒超时）。`OverriderKeyMappings` 懒初始化并注册 `K` 选弹与 `I` 下挂键，`ForgeClientKeyMappingRegistry` 在 `RegisterKeyMappingsEvent` 注册。
- 界面与事件：`SelectAmmoScreen` 为环形扇区选弹界面（12 段外环/每扇区 20 段近似），渲染弹种图标、数量与悬停名称，左键确认发送 C2S；`GunSwitchClientEventHandlers` 注册 `INPUT_KEY_EVENT`/`CLIENT_TICK_EVENT`（NORMAL），按 K 打开/确认、按 I 发送下挂切换、tick 推进 pending 动画并在锁定期间退出瞄准。
- 脚本与指令：`GunScriptApiCommon` 与 `GunScriptApiMixin` 新增 `getCurrentAmmoId/getCurrentAmmoAmount/getAvailableAmmoIds/getConsumableAmmoCount/consumeAmmoOnce/getOverrideBulletAmount/setOverrideBulletAmount`；`getAvailableAmmoIds` 在 common 通过反射构造 LuaJ `LuaTable` 并返回 `Object`，不增加依赖。`GunCommand` 提供 `/cgcmoverrider gun info|switchammo <ammoId>`；`GunKeys`/`GunExtrasNbt` 新增 `OverrideBulletAmount` 与 `ExtraAmmo` 读写；`ServerConfig` 暴露 `getReturnAmmoAllTypeCreativeAmmoBox()`。

### F04 下挂枪械切换

- 解析与位置路由：`GunUnderBarrelResolver` 按“握把已安装配件 -> 主枪内置握把配件 -> 主枪自身”顺序解析 `under_barrel`，校验 `gun` 对应枪械索引存在；提供主枪位置/`GunData`、当前启用位置/`GunData`、原显示位置、下挂显示候选（`gun_display_namespace` / `gun_display_prefix`，默认 `sub_`；客户端资源缺失回退原显示）、原始握把配件读取。`GunItemUnderBarrelMixin` 覆写 `GunItem` 的 `getGunLocation/getGunDisplayLocation/setGunLocation/setGunDisplayLocation`、`getManagerGroupTag/setManagerGroupTag`、开火模式、热量/过热/附件锁、激光颜色、Tooltip 掩码、虚拟弹药、弹匣/枪管弹、附件安装/卸下/自定义数据、枪械经验等读写，使 `gunLocation` 路由后的 CGC `IGunOperator`/修饰缓存/脚本自动使用下挂数据。
- 独立状态：`GunUnderBarrelState` 以 `Extras.UnderBarrelRoot` 保存下挂状态，主枪状态留在物品根标签，由 `Extras.UsingUnderBarrel` 切换；`ensureInitialized` 在首次进入时保留有效 `fire_mode`，否则按默认/首个可用开火模式写入。`GunExtrasNbt.getCurrentExtraAmmoId/setCurrentExtraAmmoId` 按当前启用枪械选择根标签；`GunExtraAmmoResolver.getCurrentBaseAmmo` 在启用下挂时返回 `null`，避免主枪 ammo_types 覆盖下挂。
- 服务端切换：`GunUnderBarrelService.setUsingUnderBarrel(player, using)` 校验主手 IGun、状态变化、下挂有效、非换弹/拉栓；若正在瞄准调用 `cgc$aim(false)`；写 `UsingUnderBarrel`、初始化下挂状态、`shooterProperty.resetProperty()`、`ShooterGunModifierManager.postChangeEvent`、广播背包、发送 `S2CMessageGunSwitchState`（携带当前启用枪械弹种与进入下挂时的 `animationLockTime`）、发布 `UnderBarrelSwitchEvent` 并记录 `[cgcmoverrider-debug] switch underbarrel ...`。客户端通过 `LocalShooterDraw` 的 NBT 位置检测自动执行切枪，未显式调用服务端 `cgc$draw`。
- 网络/输入/动作锁：`C2SMessageSwitchUnderBarrel`（1009）请求切换；`GunSwitchClientEventHandlers` 处理 `I` 键（主手有有效下挂且未锁定时发送）；`LocalShooterSwitchFireModeLockMixin` 与既有 F15 `LocalShooterAim/Shoot/Charge/Reload/Bolt/ZoomLockMixin` 合并 `ClientGunSwitchState.isLocked()`，在 `animation_lock_time` 内阻止本地瞄准/开火/蓄力/换弹/拉栓/倍率切换/切换开火模式并强制退出瞄准。
- 声音覆盖：`DefaultGunFireMixin` 在 `_getGunFireContext` RETURN 末尾检查启用下挂且 `ignore_silencer` 为真时，将 `context.soundDistance` 恢复为 `GunConfig.DEFAULT_GUN_FIRE_SOUND_DISTANCE.get() * gunData.getFireSoundData().getNormalMultiplier()` 并设置 `silenceSound=false`。
- 脚本与指令：新增 `hasUnderBarrel()`、`getUnderBarrelGunId()`；`GunCommand` 新增 `underbarrel on|off|toggle`，`info` 返回 `usingUnderBarrel`；语言文件新增下挂键位与反馈文案。

## 暂缓与限制

- 运行时行为全部未验证（未启动客户端/服务端，未实机测试按键/选弹渲染/下挂状态路由/ThreadLocal Redirect/覆写接口默认方法或动画锁）。
- F03：
  - `reference` 外部 `AMMO_DATA` 未接入，解析不到 `ammo_id` 的条目被跳过；`hidden_attachment`、`trigger_base_ammo_reload_event`、`auto_model_control`、`change_model_delay` 仅解析并写入 `GunAmmoSwitchEvent`，不驱动自动切换附件、基础弹药换弹事件或客户端模型切换/延迟。
  - 创造模式切换后自动补满新弹匣并按需补 1 发枪管弹（上游清空弹匣），是适配 CGC 创造模式仍消耗弹匣的偏差；需实机确认创造与生存切换手感及归还行为。
  - 选弹界面为未运行时验证的基础实现，未做背景变暗、淡入淡出或自定义贴图（未新增资产）；扇区命中与悬停/确认交互需实机验证。
  - 切弹额外阻止拉栓状态（上游只检查换弹）；`switchAmmo` 的 `bypassCondition` 当前仅内部重载提供，未暴露指令/脚本入口。
  - `GunProjectile` 中部分已弃用的直接 getter 仍读 `gunData.getBulletData()`，仅 `constructInitData` 的 stateCache 经 `@Redirect` 覆盖；依赖该弃用路径的调用需实机确认。
  - 客户端通过 NBT 同步后触发 `cgc$clientDraw` 并带 2 秒超时；网络延迟高或 NBT 合并异常时可能不触发刷新，需实机确认。
  - `getAvailableAmmoIds()` 通过反射构造 LuaJ 表，运行时返回类型为 `LuaTable` 但声明为 `Object`；若 CGC 脚本引擎 LuaJ 版本差异导致反射失败会返回 `nil`，需运行时验证。
- F04：
  - `under_barrel` 状态独立存于 `UnderBarrelRoot`，但卸下握把不会自动清理原下挂状态；客户端通过切换枪械显示位置使用下挂外观，未实现专用切枪淡出、枪口焰或独立模型特效（无新增资产）。
  - `animation_lock_time` 仅下发客户端锁，未配套服务端动作锁/动作同步；服务端切换未显式调用动作/切枪流程，依赖客户端 NBT 变化触发 `LocalShooterDraw`，需实机确认切枪动画与 F15 锁共存。
  - `GunItemUnderBarrelMixin` 通过向 `GunItem` 新增 public 同签名方法覆写接口 default 方法，编译通过但需运行时验证 Mixin 应用后 `IGun`/`GunDataAccessor` 方法分派确实命中覆写实现；`GunExtraAmmoMixin` 同理。
  - 下挂管理组在 `UnderBarrelRoot` 缺少 `manager_group` 时使用默认组；服务端 `getDisplayLocation` 可能返回候选 ID，而资源缺失回退仅客户端生效。
  - `ignore_silencer` 通过声音距离/消音标志覆盖实现，未验证与实际枪声播放数据完全一致；F04 切换不检查 `animationLockTime` 服务端动作。
  - 下挂枪的多弹种与 `UnderBarrelRoot` 的 `ExtraAmmo` 已联动，但跨主/下挂共享的附件锁/热量/经验等状态需逐项实机确认。
- 文档与测试：`TESTING.md` 已追加 F03/F04 可执行测试项但未执行；本地 wiki 页面已更新并提交，但仅本地提交未推送。

## 待测试项与测试状态

> 游戏内可执行测试项见 [TESTING.md](../../../TESTING.md) 的 `## F03 多弹种与临时切换弹药（待测试）` 与 `## F04 下挂枪械切换（待测试）` 小节。

- F03（未运行）：
  - [ ] 选弹界面打开/悬停/确认/取消与按键冲突
  - [ ] `switch_ammo_condition`（`not_full`/`empty`/`none`）、换弹/拉栓拒绝、无效弹种/无库存拒绝
  - [ ] `ExtraAmmo` 写入/清除、弹丸数据/数量、`OverrideBulletAmount`、枪声变化
  - [ ] 旧弹归还（生存/创造/全类型创造弹药箱配置）、创造补满弹匣与枪管弹
  - [ ] 换弹/卸弹/掉落/扩容弹匣、配件来源合并与 `reference` 跳过
  - [ ] `/cgcmoverrider gun info|switchammo` 反馈与日志、Mixin 应用日志
- F04（未运行）：
  - [ ] `I` 键与指令切换主枪/下挂、NBT `UsingUnderBarrel` 持久化
  - [ ] 下挂三种来源优先级、显示 `sub_` 前缀与缺失回退
  - [ ] 下挂独立状态（开火模式/弹匣/枪管弹/配件/热量/锁/激光/经验）与主枪互不污染
  - [ ] 下挂 F03 弹种切换与 `gun info` 输出
  - [ ] `ignore_silencer`、`animation_lock_time` 客户端动作锁与瞄准退出
  - [ ] 换弹/拉栓/瞄准中切换拒绝或取消、卸下握把状态残留、Mixin 应用日志

## 审查关注点

- 重点审查 `GunItemUnderBarrelMixin` 覆盖 `GunItem` 方法范围是否完整，以及新增 public 方法覆写接口 default 在 Forge/Mixin 运行时的可用性；确认下挂状态路由不漏掉 CGC 其他读取路径。
- 重点审查 `GunAmmoScopes` ThreadLocal 栈与 `@Redirect` 注入在异常路径/嵌套调用/并发下是否安全；`GunInventoryAmmoMixin` 对 `GunData.getAmmoLocation()` 的重定向是否覆盖全部弹药操作。
- 确认 `DefaultGunFireMixin` 中 `_getGunFireContext` RETURN 覆盖弹种弹丸数量及 `ignore_silencer` 与 F08 弹道、F07 护盾事件顺序无冲突。
- 确认 F03 创造模式补满弹匣策略与上游差异可接受；确认 `returnAmmoAllTypeCreativeAmmoBox` 归还边界（闭膛枪 1 发枪管弹退回、全类型创造弹药箱判断）符合预期。
- 确认 F04 客户端动画锁合并进 F15 `LocalShooter*LockMixin` 后不放大 F15 锁定语义，且 `ClientGunSwitchState` 状态在登出/重连时正确清理。
- 确认新脚本方法返回类型（`getAvailableAmmoIds` 返回 Lua 表但 Java 声明为 `Object`、`getCurrentAmmoId`/`getUnderBarrelGunId` 空串约定）与 CGC LuaJ 调用习惯一致。
- 确认中英文语言键完整、wiki 版本号与同步文件一致（`Extras-data.md` 0.0.0.9、`Gun-script-API.md` 0.0.0.1、`Configuration.md` 0.0.0.5、`Server-commands.md` 0.0.0.3）。
