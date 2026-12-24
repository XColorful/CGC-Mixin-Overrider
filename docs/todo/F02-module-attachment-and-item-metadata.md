# F02 模块配件与物品元数据

## 功能

- 通过配置向 `AttachmentType` 枚举注入 `MODULE` 类型，使枪包可使用「模块」配件；在客户端以 ASM transformer 注入枚举常量（对应 F31，但此处为玩法侧表现）。
- 新增「杂项」与「模块」两个创造模式物品页（misc / module tabs），并扩展枪械、配件、弹药物品的创造页归类。
- 为枪械索引 / 弹药索引添加 `hidden`、`misc`、`preview`、`preview_scale`、`preview_offset_x/y/z`、`preview_title`、`preview_detail`、`tooltip_hide_flags` 字段，控制物品隐藏、归类、预览展示与 Tooltip 隐藏项。
- 扩展 `AbstractGunItem` / `AttachmentItem` / `AmmoItem` / `ModCreativeTabs`：耐久条与 tooltip 图片、允许配件安装判定、卸载弹药掉落等物品行为。

## TaCZ Arcana 源码

- `0common/src/main/java/group/taczexpands/common/mixin/MixinAttachmentType.java`：配置注入 `MODULE` 枚举。
- `0common/src/main/java/group/taczexpands/common/mixin/MixinAbstractGunItem.java`、`MixinAttachmentItem.java`、`MixinAmmoItem.java`、`MixinModCreativeTabs.java`。
- `0common/src/main/java/group/taczexpands/common/mixin/MixinGunIndexPOJO.java`、`MixinAmmoIndexPOJO.java`：索引元数据字段。
- `0common/src/main/kotlin/group/taczexpands/common/TACZExpandsCommon.kt`：创造页注册。
- `loader/src/main/java/group/taczexpands/loader/AttachmentTypeTransformer.kt`：ASM 注入 `MODULE`（枚举不可在运行时扩展）。

## 当前状态

- 上游已实现；`MODULE` 枚举通过加载期字节码注入，依赖 loader coremod。
- 杂项/模块页与物品元数据由 `0common` Mixin 实现，服务端与客户端均有逻辑。
- 与 F27（预览界面/Tooltip）共享同一批索引字段：F02 负责数据与创造页，F27 负责预览渲染与 Tooltip 定制。

## 能否接到 CGC

**结论：CGC 具备对应结构，可接入（待办）；其中 `MODULE` 枚举注入方式需按 CGC 结构重做。**

依据：

- CGC 的配件分类为枚举 `AttachmentCategory`，只有 `MUZZLE / LASER / GRIP / MAGAZINE / SCOPE / STOCK / NONE`：`core/src/main/java/dev/xcolorful/customgun/core/api/item/attachment/AttachmentCategory.java`，没有 `MODULE`。需要扩展该枚举或由 Overrider 以 Mixin/ASM 注入，具体方式取决于 CGC 是否允许新增分类及其序列化逻辑。
- CGC 已有创造页与分类框架：`core/src/main/java/dev/xcolorful/customgun/core/init/registry/ModCreativeTabs.java`、`core/src/main/java/dev/xcolorful/customgun/core/api/minecraft/tab/*Tab.java`（含分类与搜索栏），可新增 tab；但 Arcana 的 misc/module 页行为需按 CGC tab 实现重写，不能直接复制 TaCZ `ModCreativeTabs` 的 Mixin。
- CGC 的物品体系为 `core/src/main/java/dev/xcolorful/customgun/core/item/gun/GunItem.java`、`AttachmentItem`、`AmmoItem` 及 `IGun` / `IAttachment` / `IAmmo` / `IGunAttachmentDataAccess` 接口；CGC 没有耐久/伤害条实现，但有 `IClientItemExtensionProvider` / `ClientItemExtension` 钩子可扩展物品渲染与界面。
- CGC 索引类目前没有上述元数据字段，可沿用 F01 的 `ResourcePojo` 扩展/Mixin 方案。
- 风险：`AttachmentCategory` 被 CGC 内部多处直接按枚举分支处理，新增值需排查；`hidden`/`misc` 字段用 `mixin/ASM` 注入枚举的跨版本代价高，未做运行时验证。

## 实现状态（F02）

**结论：物品元数据与 `MODULE` 分类核心功能已完成，预览相关随 F27 暂缓。**

已实现：

- `MODULE` 分类：`forge/mixin/AttachmentCategoryMixin` 在 `AttachmentCategory` 静态初始化末尾通过 `@Invoker("<init>")` 追加 `MODULE`（ordinal 7，排在 `NONE` 后以保持既有 ordinal 与网络序列化兼容），并写入 CGC `CATEGORIES` 查找表；`fromString("module")`、索引解析、`allow_attachment_types`、配件 NBT 键 `attachment_module` 因此可用。
- 改装界面兼容：`AttachmentCategorySlotMixin` 为 `MODULE` 复用 `NONE`（未知配件）槽位贴图，`GunRefitScreenMixin` 修正 `MODULE` 在可选配件列表中的横向对齐；未新增美术资产。
- 创造页：`core/feature/OverriderCreativeTabs` 通过 CGC `IRegistrarFactory` 注册 `cgcmoverrider:misc`（按 `slot_sort` 收集 `misc: true` 且未隐藏的枪械/配件，枪械使用首个开火模式与默认弹匣）与 `cgcmoverrider:module`（收集 `category: "module"` 且未隐藏/未 misc 的配件）；图标暂用原版箱子与红石。`GunTabMixin` / `AttachmentTabMixin` 从 CGC 正常分类页过滤 `misc: true` 物品。
- `tooltip_hide_flags`：`ClientGunTooltipContextMixin` 在 `ClientGunTooltip.Context` 构造后按 `description` / `state_info` / `base_info` / `enchantment_info` / `guide_tip` / `detail_info`（大小写不敏感，未知项忽略）从可见部分移除对应枪械 Tooltip。
- `hidden` / `hide_in_game` 继续由 CGC 既有索引逻辑过滤；安装判定复用 CGC `canInstallAttachment`（需枪械 `allow_attachment_types` 含 `module`，且 `attachment_tags` / `gun_attachments` modtags 声明可装性）；弹匣安装卸载弹药复用 CGC `C2SMessageShooterRefit_install` 现有逻辑。
- 未新增配置项。

暂缓/限制：

- `preview` / `preview_scale` / `preview_offset_x/y/z` / `preview_title` / `preview_detail` 的渲染与 Tooltip 定制由 F27 接入。
- 上游 `gunpack_allow_attachments.json`（按枪包扩展允许配件）未单独移植，使用 CGC 既有 `attachment_tags` / `gun_attachments` modtags 作为等价安装关系声明；上游 `dropAllAmmo` 多弹种归还依赖 F03，当前仅保留 CGC 默认弹种卸载逻辑。
- 弹药索引的 `misc` 字段已解析但上游没有弹药杂项页，当前不消费（`hidden` 仍由 CGC 隐藏）；`tooltip_hide_flags` 仅作用于枪械 Tooltip（与上游消费范围一致）。
- `AttachmentCategory` 新增值后，CGC 相关枚举遍历（模型节点、属性缓存、网络枚举等）使用动态 `values()` 长度可兼容；`MODULE` 槽位图标复用 `NONE`、改装界面分类栏会多出一格向左侧扩展一格，未做额外 UI 定制。
