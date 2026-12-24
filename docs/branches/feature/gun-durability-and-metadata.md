# 分支处理记录：feature/gun-durability-and-metadata

> 本文件保存 `feature/gun-durability-and-metadata` 分支的处理记录、待测试项、测试状态与 PR 进度。
> 后续测试与 PR 进展请直接更新本文件，不要只留在对话记录中。
> 游戏内测试主清单见根目录 [TESTING.md](../../../TESTING.md)（可直接勾选）；本文件的测试项为分支备份记录。
> Wiki 位于 `docs/wiki/` 并已同步到本地 `../CGC-Mixin-Overrider.wiki/`（CC-BY-SA-4.0）。

## 基本信息

- 分支：`feature/gun-durability-and-metadata`
- 基线：`9a6c063 Merge pull request #4 from XColorful/feature/aim-shake-and-gun-shield`（已包含 F01、F06、F07、F30、F34）
- 范围：`TODO.md` 中 F05 枪械耐久与 F02 模块配件/物品元数据（使用 F01 已解析的 extras 与索引元数据）
- 提交：
  - `beff035` feat: implement gun durability and damage (F05)
  - `e64308f` feat: implement module attachment and item metadata (F02)
  - 本次文档提交：TODO / TESTING / 分支记录 / docs/todo / docs/wiki 同步
  - 本地 wiki 提交：`0f5544e` wiki: document F05 gun durability and F02 module/metadata behavior（`D:\Github\CGC-Mixin-Overrider.wiki`）
- 编译验证：执行 `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`
  - F05 单独实现后：`BUILD SUCCESSFUL in 17s`
  - F02 实现后：`BUILD SUCCESSFUL in 14s`
  - 最终文档提交前复验：`BUILD SUCCESSFUL in 10s`
  - 编译警告：`AttachmentCategoryMixin` 的合成字段 `$VALUES` 触发 Mixin AP `Cannot find target for @Shadow field` 警告（与上游 `MixinAttachmentType` 相同写法，运行期需验证）；`FMLJavaModLoadingContext.get()` 在 Forge 47.4.23 标记弃用（沿用 CGC 写法）
  - `reobfJar` 已产出 `cgcmoverrider-0.0.0-forge-1.20.1.jar`，包含 `cgcmoverrider.mixins.json`、`cgcmoverriderclient.mixins.json` 与 `cgcmoverrider.refmap.json`（耐久条 Mixin 的 `isBarVisible` / `getBarWidth` / `getBarColor` 已映射到 SRG）
- 运行时验证：未执行（未启动服务端/客户端，未做游戏内验证）
- 新增 AI 标记：`@PureAiGenerated` 65 处、`@NeedHumanReview` 65 处（F05 42 + F02 23；17 个新文件 + `ForgeOverriderEvents` 新增方法；修改已有代码的新增行未额外标注；构造器受注解 Target 限制未标注）
- 依赖变更：无新增依赖
- 待审查平台 API 使用：
  - F05：CGC `IEventRegister` 注册 `SERVER_TICK_EVENT` / `SERVER_PLAYER_TICK_EVENT`，`ICustomEventRegister` 注册 `SHOOTER_FIRE_EVENT` / `GUN_FIRE_EVENT`；Mixin 注入 CGC `_DefaultGunFire#doGunFire` 与原版 `Item#isBarVisible/getBarWidth/getBarColor`；Forge `PlayerEvent.PlayerLoggedOutEvent` 清理延迟移除任务；`ServerPlayer.inventoryMenu.broadcastChanges()` 同步物品栏耐久 NBT
  - F02：CGC `IRegistrarFactory.createCreativeTabs(CgcmOverrider.MOD_ID)` 注册 `misc` / `module` 创造页，Forge 构造函数通过 `FMLJavaModLoadingContext.get().getModEventBus()` 调用 `IRegistrar.registerAll(Object)`；`CreativeModeTab.builder().withTabsBefore(ModCreativeTabs.*.getRegistryName())` 调整页序；Mixin 注入 CGC `AttachmentCategory`（`<clinit>` + `@Invoker("<init>")` + `@Shadow $VALUES/CATEGORIES`）、`GunTab#buildGunItems`、`AttachmentTab#buildAttachmentItems`、`ClientGunTooltip$Context#<init>`、`AttachmentCategorySlot#getSlotTextureXOffset`、`GunRefitScreen#_addInventoryAttachmentButtons`（`@Redirect ordinal`）
  - `core` 未引入平台 import（`core` 仅使用 Minecraft 原版 API、CGC API）
- 推送状态：已推送 `feature/gun-durability-and-metadata` 与本地 wiki
- PR：https://github.com/XColorful/CGC-Mixin-Overrider/pull/5（待审查）

## 提交记录

| 顺序 | commit | 编号 | 功能 | 主要新增/修改 |
| --- | --- | --- | --- | --- |
| 1 | `beff035` | F05 | 枪械耐久与损坏 | `core/durability/`：`GunDurabilityManager`、`GunDurabilityEvent`、`DurabilityTriggerType`、`GunDurabilityEventHandlers`、`GunDurabilityTickHandler`、`GunDurabilityFireHandler`；`client/durability/DurabilityTooltipHandler`；`forge/mixin/DefaultGunFireMixin`；`forgeclient/mixin/ItemDurabilityBarMixin`；`ShieldManager` 委托耐久管理；`ClientOverriderEventHandlers` 注册 Tooltip 事件；`ForgeOverriderSetup` 注册耐久处理器；`ForgeOverriderEvents` 登出/停服清理；Mixin 配置与中英耐久 Tooltip 文案 |
| 2 | `e64308f` | F02 | 模块配件与物品元数据 | `core/metadata/IndexMetadata`；`core/feature/OverriderCreativeTabs`；`forge/mixin/AttachmentCategoryMixin`、`GunTabMixin`、`AttachmentTabMixin`；`forgeclient/mixin/ClientGunTooltipContextMixin`、`AttachmentCategorySlotMixin`、`GunRefitScreenMixin`；`CgcmOverriderForge` 注册创造页；Mixin 配置与中英创造页/分类文案 |
| 3 | 本次提交 | 文档 | F05/F02 状态、测试项与 Wiki | 更新 `TODO.md`、`docs/todo/F05-gun-durability.md`、`docs/todo/F02-module-attachment-and-item-metadata.md`、`TESTING.md`、新增本分支记录、更新 `docs/wiki/` 并同步本地 wiki |

## 实现摘要

### F05 枪械耐久

- `GunDurabilityManager` 读取 F01 `GunExtraHolder` 的 `durability` / `damage_probability` / `remove_on_damaged` / `remove_delay` / `show_vanilla_damage_bar`，耐久伤害写入 `Extras.DurabilityDamage`（`GunExtrasNbt.DURABILITY_DAMAGE`）。
- 开火拦截与扣减：`ShooterFireEvent` 服务端取消损坏枪械的射击请求；`GunFireEvent` 服务端按 `damage_probability` 掷骰后 `damage(gunItem, 1, shooter)` 并调用 `inventoryMenu.broadcastChanges()`；`DefaultGunFireMixin` 在 `_DefaultGunFire.doGunFire` 入口对损坏枪械返回 `GunFireResult.ERROR`，阻止连发中途损坏后继续扣弹/发射。
- 延迟移除：玩家 tick 检查主手已损坏且 `remove_on_damaged` 的枪械，登记 `remove_delay` tick 任务（相同玩家/枪械栈去重）；服务端 tick 递减并在到期时 `shrink(1)` 发布 `ON_GUN_REMOVED`；玩家登出与服务端停止清理任务。
- 事件：`GunDurabilityEvent` / `DurabilityTriggerType` 定义 `ON_GUN_DAMAGED`、`ON_GUN_BROKEN`（跨越上限时）、`ON_GUN_REMOVED`，通过 `OverriderEventBus` 分发，供 F12/F14 后续订阅。
- 客户端：原版 `Item` 耐久条 Mixin 仅对 `IGun` 生效（`show_vanilla_damage_bar && durability > 0 && durabilityDamage > 0`，宽度与颜色公式同上游）；`IItemTooltipEvent` 追加剩余耐久灰色文本。
- F07 联动：`ShieldManager.isNotBroken` 与 `dispatchBlock` 改为委托 `GunDurabilityManager`，格挡扣耐久时同步发布耐久事件，保留 `ON_SHIELD_BREAK` 返回语义。
- 未新增配置项。

### F02 模块配件与物品元数据

- `MODULE` 枚举注入：`AttachmentCategoryMixin` 在 CGC `AttachmentCategory` 静态初始化尾端用 `@Invoker("<init>")` 创建 `MODULE`（ordinal 7，附在 `NONE` 后），扩展 `$VALUES` 并写入 CGC `CATEGORIES` 查找表（`attachment_module` / `module` / `MODULE`），保持 CGC 0–6 ordinal 与网络枚举序列化兼容。`attachmentcategory.module` 文案由 Overrider lang 提供。
- 改装界面兼容：`AttachmentCategorySlotMixin` 将 `MODULE` 槽位贴图映射为 `NONE`（未知配件）图标，`GunRefitScreenMixin` 重定向可选配件列表的 `ordinal()` 计算，将 `MODULE` 对齐到绘制循环跳过 `NONE` 后的实际第 6 栏。
- 创造页：`OverriderCreativeTabs` 经 CGC `IRegistrarFactory` 注册 `cgcmoverrider:misc`（按 `slot_sort` 收集 `misc: true` 且未隐藏的枪械/配件，枪械使用首个开火模式与默认弹匣）与 `cgcmoverrider:module`（收集 `category: "module"` 且未隐藏、未 misc 的配件）；图标暂用原版箱子/红石，页序按上游 `.withTabsBefore(GUN_MG_TAB)` / `.withTabsBefore(ATTACHMENT_LASER_TAB)`。
- 分类页过滤：`GunTabMixin` / `AttachmentTabMixin` 在 `buildGunItems` / `buildAttachmentItems` 返回前按 F01 索引 `misc` 移除物品；`hidden` 继续由 CGC 原逻辑过滤。
- `tooltip_hide_flags`：`ClientGunTooltipContextMixin` 在 `ClientGunTooltip.Context` 构造后按大小写不敏感的 `maskName` 从 `visibleParts` 移除枪械 Tooltip 部分（`description` 等六项）。
- 安装/卸载：复用 CGC `isAttachmentEnabled`（`allow_attachment_types` 可解析 `module`）、`canInstallAttachment`（`attachment_tags` / `gun_attachments` modtags）与 `C2SMessageShooterRefit_install` 的弹匣卸载逻辑。
- 未新增配置项。

## 暂缓与限制

- F05：
  - 技能触发消费（F12/F14）与表达式/动作（F13/F14）未接入，目前仅提供 `GunDurabilityEvent` 事件；NBT 写入/脚本接口（F11 `CurrentDurabilityDamage`）未接入。
  - CGC Lua 脚本回调 `GUN_FIRE` 返回 `TRUE` 自定义开火路径绕过默认 `GunFireEvent`，该路径暂不扣耐久；默认开火与连发路径已覆盖。
  - 延迟移除在玩家每 tick 检测主手损坏枪械后调度（较上游仅在登录/主手物品变化时触发更及时），属于行为解释，需审查确认是否接受。
  - 玩家登出会取消尚未执行的延迟移除任务（上游无对应清理，任务持有离线玩家物品栈）。
- F02：
  - 预览相关 `preview` / `preview_scale` / `preview_offset_x/y/z` / `preview_title` / `preview_detail` 仅解析同步，展示与 Tooltip 定制随 F27 接入。
  - 上游 `gunpack_allow_attachments.json` 未单独移植，使用 CGC `attachment_tags` / `gun_attachments` modtags 作为等价安装关系声明；上游 `dropAllAmmo` 多弹种归还依赖 F03，当前仅保留 CGC 默认弹种卸载。
  - 弹药索引 `misc` 已解析但不消费（上游没有弹药杂项页）；`tooltip_hide_flags` 仅作用于枪械 Tooltip（与上游消费范围一致）。
  - `MODULE` 槽位图标复用 `NONE`（未知配件）贴图，改装界面分类栏新增一格并向左扩展一格；新创造页图标为原版物品占位，未引入原项目美术资产。
  - `AttachmentCategoryMixin` 的 `$VALUES` `@Shadow` 在 Mixin AP 阶段有警告，运行期能否正常应用到 CGC 枚举需实机验证（写法与上游 `MixinAttachmentType` 一致）。
- 未做游戏内运行时验证。

## 待测试项与测试状态

> 状态说明：`[ ]` 未测试 / 待测试；`[x]` 已测试通过；`[!]` 测试失败（请在条目下附现象）。
> 以下为分支创建时的原始测试清单备份；通过项请从根目录 `TESTING.md` 移出并归档到本节。

### F05 枪械耐久

- [ ] 枪械 `extras.durability: 3`、`damage_probability: 1.0`：每次成功开火后枪械 NBT `Extras.DurabilityDamage` 增加 1（物品栏同步刷新），第 3 次开火后耐久达到上限；第 4 次开火被拦截且不再消耗弹匣子弹/生成子弹；日志无异常
- [ ] 连发模式枪械 `durability: 1`：首发后损坏，本次连发后续子弹不再生成、不再消耗弹匣子弹；非连发模式损坏后无法开火
- [ ] `damage_probability: 0` 时开火永不扣耐久；`damage_probability: 0.5` 时多次开火后耐久伤害按概率增长（非每次必增）
- [ ] `show_vanilla_damage_bar: true` 且已受损时，客户端物品栏/手持物品显示原版耐久条，宽度随 `DurabilityDamage / durability` 缩短、颜色由绿变红；`show_vanilla_damage_bar: false` 时不显示原版耐久条；其他原版/模组物品耐久条不受影响
- [ ] 任何 `durability > 0` 的枪械物品 Tooltip 均追加灰色 `耐久：剩余 / 上限`（英文客户端 `Durability: remaining / max`），且不破坏 CGC 原有枪械 Tooltip；耐久为 0 时不追加
- [ ] `remove_on_damaged: true`、`remove_delay: 20`：损坏后主手持有约 20 tick 后枪械数量减少 1/消失（延迟 0 时损坏后很快移除）；延迟期间切换副手/切枪不再持有主手时，待执行任务仍按原定时间移除该枪械物品
- [ ] 损坏后延迟移除执行前登出再重新进入世界：不会误移除其他槽位枪械，重新登录后主手若仍是损坏枪械可再次触发延迟移除
- [ ] 与 F07 护盾联动：格挡后 `Extras.DurabilityDamage` 按护盾配置增加并触发耐久条更新；达到 `durability` 上限后护盾失效且 `ON_SHIELD_BREAK` 行为保留；未出现重复扣减或异常日志
- [ ] 资源重载/客户端重连后枪械 `Extras.DurabilityDamage`、损坏拦截、耐久条与 Tooltip 保持正确

### F02 模块配件与物品元数据

- [ ] 含 `category: "module"` 的配件索引在服务端/客户端加载无报错；该配件显示在 `cgcmoverrider:module`（模块）创造页，不在原版 CGC 配件分类页中；隐藏或 `misc: true` 的 module 配件不在模块页
- [ ] `misc: true` 的枪械/配件从 CGC 对应分类创造页消失并出现在 `cgcmoverrider:misc`（杂项）页，按 `slot_sort` 排序；枪械使用首个开火模式与默认弹匣构建；`hidden`/`hide_in_game` 的物品不出现在杂项页或任何 CGC 页
- [ ] 创造页标题与 `MODULE` 分类名称中英文正确（`杂项`/`Misc`、`模块`/`Module`）；两个新页图标与搜索栏正常，启动/切页/资源重载无异常日志
- [ ] `allow_attachment_types` 包含 `"module"` 的枪械打开改装界面，显示模块分类槽位（图标复用未知配件图标）并可安装/拆卸模块配件，枪械 NBT 使用 `attachment_module` 键保存；未声明安装关系的模块配件不可安装；`allow_attachment_types` 不含 `module` 时不显示模块槽位
- [ ] 改装界面可选配件列表与各个分类按钮对齐，模块分类的配件列表不越界/不偏移；安装弹匣仍按 CGC 既有逻辑卸载枪内弹药
- [ ] 枪械索引 `tooltip_hide_flags`（如 `["description", "state_info"]`，大小写混用）隐藏 CGC 枪械 Tooltip 对应部分（`description` / `state_info` / `base_info` / `enchantment_info` / `guide_tip` / `detail_info`），其他部分正常显示；未知 flag 不报错；未配置时 Tooltip 与原版 CGC 一致
- [ ] 弹药索引 `hidden` 隐藏行为正常；弹药 `misc` 字段不改变弹药创造页归类（当前不消费）
- [ ] 资源重载/客户端重连后 `MODULE` 分类、新创造页与元数据行为保持正常；无 Mixin 应用失败/枚举相关异常日志

## 审查关注点

- F05 延迟移除触发时机（当前每 tick 检测损坏主手，较上游更及时）及登出时取消待执行任务是否符合预期。
- F05 `damage_probability` 作用在默认 `GunFireEvent` 路径；Lua `GUN_FIRE` 自定义开火绕过时是否需要在 F11 脚本 API 中补扣耐久。
- F05 新增事件命名 `ON_GUN_DAMAGED` / `ON_GUN_BROKEN` / `ON_GUN_REMOVED` 是否满足后续 F12/F14 触发器设计。
- F02 `MODULE` 追加在 `NONE` 之后（保持旧 ordinal）导致改装界面分类栏多一格、槽位图标复用未知配件；是否接受此兼容取舍。
- F02 `AttachmentCategoryMixin` 使用 `@Shadow @Mutable $VALUES` 的 Mixin AP 警告与运行期枚举注入稳定性需实机确认。
- F02 上游 `gunpack_allow_attachments.json` 改由 CGC modtags 表达是否满足枪包兼容需求。
- F02 创造页图标使用原版箱子/红石占位（避免引入受限美术资产）是否需要后续替换。
