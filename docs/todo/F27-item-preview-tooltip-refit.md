# F27 物品预览、提示框与改装界面扩展

## 功能

- `ItemPreviewManager` 与索引元数据 `preview`、`preview_scale`、`preview_offset_x/y/z`、`preview_title`、`preview_detail` 在界面中渲染枪械/配件/弹药物品预览模型与标题/详情。
- Tooltip 扩展：`tooltip_hide_flags` 隐藏项；`MixinClientGunTooltip` 显示自定义子弹数据（custom bullet data）、`OVERRIDE_BULLET_AMOUNT`、隐藏/覆盖弹药数量；配件与弹药 Tooltip 增强。
- 改装界面扩展：`MixinGunRefitScreen` 接入涂装编辑器（F20）、槽位偏移与布局；`MixinInventory` 取消切枪时拦截涂装/库存操作。
- 与 F01/F02（元数据）、F20（涂装）、F23（瞄具）、F24（HUD）联动。

## TaCZ Arcana 源码

- `client/src/main/kotlin/group/taczexpands/client/gui/ItemPreviewManager.kt`。
- `0common/src/main/java/group/taczexpands/common/mixin/MixinGunIndexPOJO.java`、`MixinAmmoIndexPOJO.java`。
- `client/src/main/java/group/taczexpands/client/mixin/MixinClientGunTooltip.java`。
- `client/src/main/java/group/taczexpands/client/mixin/MixinGunRefitScreen.java`、`MixinInventory.java`。
- `0common/src/main/kotlin/group/taczexpands/common/nbt/GunKeys.kt`、`GunExtras.kt`。
- `client/src/main/kotlin/group/taczexpands/client/gui/` 其他相关界面类。

## 当前状态

- 上游已实现；依赖 TaCZ `ClientGunTooltip`、`GunRefitScreen` 与库存界面实现，通过 Mixin 注入。
- 预览元数据同时由 F01/F02 解析与索引，本项负责客户端渲染与 Tooltip/界面交互。
- 本分支（`feature/model-render-and-item-preview`，commit `e1103be`）已实现 `ItemPreviewManager`（纯色占位面板，不引入上游贴图）、枪械/配件/弹药 `preview` 元数据展示、枪械 Tooltip 当前弹种/自定义子弹数据/`OverrideBulletAmount`/`HideAmmoCount`/`OverrideAmmoCount`、配件与弹药 Tooltip 增强、改装界面槽位偏移与 F20 `PaintEditorEntry` 入口、库存/切枪拦截（`PaintInteractionGuard`）；F02 的 `tooltip_hide_flags` 与 `MODULE` 分类对齐保持原实现；F20 涂装编辑器本身未实现，F23/F24 未额外耦合；未做运行时验证，详见 `docs/branches/feature/model-render-and-item-preview.md`。

## 能否接到 CGC

**结论：CGC 具备对应结构，可接入（待办）。**

依据：

- CGC 有完整的 Tooltip 体系：`client/src/main/java/dev/xcolorful/customgun/client/api/gui/tooltip/`（`BaseTooltipContext`、`BaseTooltipView`、`TooltipPart`）及内部实现 `client/gui/tooltip/`（`GunTooltip`、`ClientGunTooltip`、`GunBaseInfoPart`、`Detail`、`Description`、`StateInfoPart`、`GuideTipPart`、`AttachmentTooltip`、`AmmoTooltip`），可扩展自定义子弹数据、隐藏 flags 与弹药显示。
- CGC 有改装界面 `GunRefitScreen`、工作台 `GunSmithTableScreen`、`RefitScreenTransformState`（`client/gui/` 与 `client/api/`），以及 GUI/渲染事件 `IRenderGuiEvent` / `IPrepareRenderGuiEvent`、物品预览相关可挂 `ItemPreviewManager`（预览模型渲染可复用 CGC 的 `BlockEntityWithoutLevelRenderer` / `IAnimateGeoItemRenderer` 与模型系统）。
- 库存切换拦截可通过平台事件或 Mixin CGC/原版物品栏实现；涂装入口对应 F20。
- 索引元数据字段由 F01/F02 扩展；`OVERRIDE_BULLET_AMOUNT` 等 NBT 键由 F11 承载。
- 风险：CGC Tooltip API 的 Part 扩展顺序与 TaCZ `ClientGunTooltip` 不同，需要按 CGC API 重写；预览渲染与 CGC 物品渲染/光影交互未验证。
