# TaCZ 问题修复与开关补齐清单

> 用途：供 CGC 统一集中修复/查看上游 TaCZ 缺陷与缺失开关。仅收录「修复 TaCZ 问题」与「为 TaCZ 无法禁用/缺少开关的行为添加开关」两类功能；全新功能不在本清单内。
>
> 路径约定：Mixin 路径均相对 `core/src/main/java/dev/xcolorful/cgcmixin/overrider/`。下列通用/基础设施 Mixin 被多项功能共用，不计入条目内的功能 Mixin 数，仅在条目中注明依赖：`core/mixin/ResourcePojoMixin`、`core/mixin/GunDataMixin`（枪械 `extras` 解析与同步）、`client/mixin/LocalShooterAspectAccessor`、`core/mixin/LivingShooterAspectAccessor`（射手主体字段访问器）。本模组没有 Forge 侧 Mixin（`forge-compat/src/main/resources/cgcmoverriderforge*.mixins.json` 为空）。

## 一、修复 TaCZ 问题 / Bug

### 1. 共面分离（Coplanar Face Separation）
- **配置项**：客户端 `coplanarFaceSeparation`（默认 `0.002` 模型像素，`0` 关闭）；`coplanarFaceSeparationNamespaces`（默认 `["tacz"]`，按模型 ID 命名空间精确匹配）。资源重载后生效。
- **TaCZ 问题**：TaCZ 基岩模型（`com.tacz.guns.client.model.bedrock.BedrockModel` / `BedrockPart` / `BedrockCubeBox` / `BedrockCubePerFace`）直接按立方体面渲染，多个部件共用同一平面且重叠时会产生 z-fighting/闪烁（尤其涂装/贴图表面）；TaCZ 没有共面分离处理或关闭/调整该表现的配置。CGC 对应 `client/api/resource/ClientResourceApi#getBedrockModel` 返回的 `BedrockModel`。
- **实现方式**：Mixin 1 个（`client/mixin/ClientResourceApiMixin.java`，在 `ClientResourceApi#getBedrockModel` RETURN 调用 `CoplanarFaceSeparation#separateOnce`）；几何算法位于非 Mixin 类 `client/model/CoplanarFaceSeparation.java`、`client/model/CoplanarFaceLayers.java`；CGC API：使用 CGC `ClientResourceApi#getBedrockModel` 与 `BedrockModel` / `_GeometryModel` / `_Bone` / `_Cube` 模型数据，配置通过 CGC `IModConfigSpecBuilder` 注册，无 CGC 事件。

## 二、为 TaCZ 无法禁用 / 缺少开关的行为添加开关

### 1. 瞄准时禁用滚轮（`disable_scroll_on_aim`）
- **配置项**：无全局配置；枪包枪械 `extras.disable_scroll_on_aim`（布尔，默认 `false`）。触发方式：主手持有该枪并处于瞄准状态时滚动鼠标滚轮。
- **TaCZ 缺失开关**：TaCZ 没有瞄准期间拦截滚轮的开关，其 `com.tacz.guns.client.input.ZoomKey` 只绑定按键（默认 `V`），瞄准时滚轮仍走原版切换快捷栏/物品，无法按枪械或全局禁用（CGC 对应 `client/input/shooter/ZoomKey#onMouseScrolling` 将瞄准时的滚轮用于倍镜切换，也只有全局 `ZoomConfig.ENABLE_SCROLLING_ZOOM`，无按枪械开关）。
- **实现方式**：Mixin 0 个（功能逻辑为纯 CGC API：`client/event/GunExtrasClientEventHandlers` 通过 CGC `IEventRegister` 以 `HIGHEST` 优先级订阅 `EventType.MOUSE_SCROLLING_EVENT`，用 `IMouseScrollingEvent#setCanceled(true)` 取消滚轮，并用 `ILocalShooterGetter#fromLocalPlayer(...).cgc$isAim()` 判断瞄准；枪包 `extras` 字段读取复用共享数据 Mixin `ResourcePojoMixin` / `GunDataMixin`，不计入）。

### 2. 仅在松开开火键时拉栓（`only_bolt_on_release`）
- **配置项**：枪包枪械 `extras.only_bolt_on_release`（布尔，默认 `false`）。触发方式：主手持有拉栓式枪械并按住开火键。
- **TaCZ 缺失开关**：TaCZ 客户端 `com.tacz.guns.client.gameplay.LocalPlayerBolt#tickAutoBolt` 每 tick 直接调用 `bolt()`，按住开火键期间也会自动拉栓；TaCZ 没有禁止/延迟自动拉栓的开关（`com.tacz.guns.config.client.KeyConfig` 仅 `HoldToAim` / `HoldToCrawl` / `AutoReload`）。CGC 已有全局客户端配置 `client/config/KeyConfig#HOLD_SHOOT_PREVENT_BOLT`（默认开启），本功能补充按枪械的 `extras` 开关（显式 `true` 时阻止按住开火键自动拉栓）。
- **实现方式**：Mixin 1 个（`client/mixin/LocalShooterBoltMixin.java`，`HEAD` 注入 CGC `LocalShooterBolt#canAutoBolt`，射击键按下时返回 `false`）；另依赖共用访问器 `client/mixin/LocalShooterAspectAccessor`；CGC API：`ShootKey.get().getKeyMapping().get().isDown()` 输入 API，其余为 Overrider 自身 `GunExtrasNbt` / `ExtrasLookup`（`extras` 解析复用共享数据 Mixin）。

### 3. 换弹时禁止瞄准（`block_aim_while_reloading` / `defaultBlockAimWhileReloading`）
- **配置项**：服务端 `defaultBlockAimWhileReloading`（布尔，默认 `false`，经 `S2CMessageConfig` 同步到客户端运行时）；枪包枪械 `extras.block_aim_while_reloading`（布尔，可覆盖服务端默认，显式配置优先）。触发方式：换弹进行中尝试瞄准或已处于瞄准状态。
- **TaCZ 缺失开关**：TaCZ 只在枪械数据中提供逐枪字段 `GunData#isForceAimExitOnReload`（`force_aim_exit_on_reload`，默认 `false`），由 `LocalPlayerAim#shouldBlockAim` / `LivingEntityAim#shouldBlockAim` 检查，没有全局默认开关；CGC `GunData` 没有该字段，`LocalShooterAim` / `LivingShooterAim` 瞄准流程也不检查换弹状态。本功能新增服务端全局默认与逐枪 `extras` 覆盖，并在双端强制退出/阻止瞄准。
- **实现方式**：Mixin 2 个（`client/mixin/LocalShooterAimMixin.java` 注入 `LocalShooterAim#tickAimingProgress` 清空本地瞄准并发送 `C2SMessageShooterAim(false)`；`core/mixin/LivingShooterAimMixin.java` 注入 `LivingShooterAim#tickAimingProgress` 在服务端调用 `aim(false)`）；另依赖共用访问器 `client/mixin/LocalShooterAspectAccessor`、`core/mixin/LivingShooterAspectAccessor`；CGC API：`ILivingShooter#cgc$getSynReloadState()`、CGC 公开消息 `C2SMessageShooterAim`、`LivingShooterAim#aim`，配置同步经 CGC `IMessage` / `INetworkAdapter` / `SendUtils` 发送 Overrider `S2CMessageConfig`；`extras` 解析复用共享数据 Mixin。

### 4. 禁用内置配件属性修饰（`apply_builtin_attachments_modifiers`）
- **配置项**：枪包枪械 `extras.apply_builtin_attachments_modifiers`（布尔；显式 `false` 跳过内置配件属性修饰；未配置时保持 CGC 默认应用，即 `true`）。
- **TaCZ 缺失开关**：TaCZ 通过 `com.tacz.guns.util.DefaultGunAttachments#defaults` 把 `builtin_attachments` 默认件作为虚拟原厂配件写入枪械 NBT（`GunItemBuilder#putAllVirtualAttachment` / `#installAttachments`，见 `AbstractGunItem#fillItemCategory`、`RawGunTableResult`），随后属性计算按已安装配件读取其修饰；TaCZ 没有「保留内置配件外观/槽位但跳过其属性修饰」的开关。CGC 对应 `core/api/entity/shooter/modifier/ShooterGunModifierCache#initAttachmentModifiers` 在槽位无已安装配件时回退到 `IGun#getBuiltinAttachmentLocation` 读取内置配件修饰，同样无跳过开关。
- **实现方式**：Mixin 1 个（`core/mixin/ShooterGunModifierCacheMixin.java`，重定向 `ShooterGunModifierCache#initAttachmentModifiers` 中的 `IGun#getBuiltinAttachmentLocation` 调用，配置关闭时返回 CGC `ResourceTag.NULL_LOCATION`）；CGC API：`IGun#getBuiltinAttachmentLocation`、`ResourceTag.NULL_LOCATION`，无公开事件可跳过内置配件修饰，注入点依赖 Mixin；`extras` 解析复用共享数据 Mixin。

### 5. 按枪械隐藏枪械 HUD（`show_hud`）
- **配置项**：枪包枪械 `extras.show_hud`（布尔，默认 `true`；`false` 隐藏主手枪械的 HUD）。
- **TaCZ 缺失开关**：TaCZ `com.tacz.guns.client.gui.overlay.GunHudOverlay#render` 只检查全局客户端配置 `com.tacz.guns.config.client.RenderConfig#GUN_HUD_ENABLE`（`GunHUDEnable`），无法按枪械隐藏；CGC `client/gui/overlay/gunhud/DefaultGunHud#onPrepareRenderGui` / `#onRenderGui` 同样只受全局客户端配置（如 `client/config/RenderConfig#ENABLE_GUN_HUD`）控制，没有逐枪开关。
- **实现方式**：Mixin 1 个（`client/mixin/DefaultGunHudMixin.java`，`HEAD` 注入并取消 CGC `DefaultGunHud#onPrepareRenderGui` 与 `#onRenderGui`，隐藏 action bar 枪械 HUD 与归零距离文字）；自身 F24 弹药图标/过热条覆盖层在 `client/gui/CustomGunHudOverlay.java` 中按 `show_hud` 跳过绘制，经 CGC `RENDER_GUI_EVENT` 注册（`client/event/HudClientEventHandlers`）；CGC API：`IRenderGuiEvent`、`RenderConfig.ENABLE_GUN_HUD`（自身覆盖层），隐藏 CGC `DefaultGunHud` 需 Mixin；`extras` 解析复用共享数据 Mixin。

### 6. 过热条显示开关（`show_overheat_bar` / `showOverheatBarByDefault`）
- **配置项**：客户端 `showOverheatBarByDefault`（布尔，默认 `true`）；枪包枪械 `extras.show_overheat_bar`（布尔，显式配置优先并覆盖客户端默认）。
- **TaCZ 缺失开关**：TaCZ `com.tacz.guns.client.gui.overlay.HeatBarOverlay#render` 在枪械有 `heat_data` 时始终绘制过热条，只随全局 `RenderConfig#GUN_HUD_ENABLE` 一起开关，无法单独或按枪械隐藏；CGC 1.20.1 的 `client/gui/overlay/sub/GunHeatOverlay` 为空占位、尚未渲染过热条，本功能以简化过热条实现该开关。
- **实现方式**：Mixin 0 个（功能逻辑为纯 CGC API：`client/gui/CustomGunHudOverlay.java` 通过 `client/event/HudClientEventHandlers` 订阅 CGC `RENDER_GUI_EVENT`/`IRenderGuiEvent` 绘制简化过热条，读取 `ClientConfig#getShowOverheatBarByDefault()` 与 `extras.show_overheat_bar`，关闭时不绘制；CGC API：`IRenderGuiEvent`、`GunData#getHeatData()`、`_HeatData#getMaxHeat()`、`IGun#getHeatCount()`）；枪包 `extras` 字段读取复用共享数据 Mixin。

### 7. 枪械 Tooltip 弹药数量隐藏（`Extras.HideAmmoCount`）
- **配置项**：无配置文件项。触发方式：枪械物品 NBT `Extras.HideAmmoCount`（布尔；`true` 时隐藏显示）。
- **TaCZ 缺失开关**：TaCZ 枪械 Tooltip 的弹药数量固定在 `com.tacz.guns.client.tooltip.ClientGunTooltip` 的 `AMMO_INFO` 部分渲染，只能通过 `com.tacz.guns.item.GunTooltipPart` 的 `HideFlags`（或 `/tacz hide_tooltip_part`）隐藏整个弹药信息部分，没有仅隐藏弹药数量、保留弹药名称/其余信息的开关；CGC 对应 `client/gui/tooltip/gun/GunStateInfoPart#build` 只支持整体隐藏 `GunTooltipMask.STATE_INFO`。
- **实现方式**：Mixin 1 个（`client/mixin/GunStateInfoPartMixin.java`，`TAIL` 注入 CGC `GunStateInfoPart#build`，`Extras.HideAmmoCount` 为真时清空 `context.view.ammoCount`；该 Mixin 同时实现 `Extras.OverrideAmmoCount` 显示值覆盖，后者属附加显示能力、不计入本清单分类）；CGC API：读取/修改 CGC `ClientGunTooltip.Context.view.ammoCount` 需注入内部字段，无公开事件；NBT 读写使用 Overrider `GunExtrasNbt`。

## 备注：非活跃 / 不列入条目

- 瞄具着色器闪烁修复（`enableScopeShaderFlickerFix`）：上游 TaCZ Arcana 用于分离主视图与放大瞄具的 shader 历史以减少闪烁；本构建无瞄具 shader 资源，`client/scope/ScopeShaderSupport.java` 仅读取并记录该配置，降级屏幕覆盖层没有 shader 历史可切换，无实际修复效果，未列为活跃功能。
- 服务端 `defaultLaserState` 当前未被消费（激光相关逻辑尚未接入），未列为活跃功能。
- TaCZ 已有等价开关/能力，不作为缺失开关列入：`tooltip_hide_flags`（TaCZ `GunTooltipPart` `HideFlags` + `/tacz hide_tooltip_part`）、`render_normal_bullet_hole`（TaCZ `GunAmmo` / `AmmoDisplay` 的 `enable_bullet_hole`，由 `BulletHoleParticle#isBulletHoleEnabled` 读取）、`shouldDestroyBlock`（TaCZ `AmmoConfig.DestroyGlass` / `DestroyBlocks`）、`enableDefaultStateMachineReplacement`（默认状态机脚本替换扩展，属扩展能力而非禁用/开关补齐）。
