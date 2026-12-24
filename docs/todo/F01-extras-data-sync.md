# F01 扩展枪包数据解析与同步

## 功能

- 通过 Mixin 向 TaCZ 数据类注入 `extras` 字段：`GunData.extras`（`GunExtraHolder`）、`AttachmentData.extras`（`AttachmentExtraHolder`）、`BulletData.extras`（`BulletExtraHolder`），并让 `CommonGunIndex` / `CommonAttachmentIndex` 校验 extras。
- `GunExtraHolder` 涵盖：`switch_ammo_condition`、`ammo_types`、`under_barrel`、`apply_builtin_attachments_modifiers`、`durability`、`damage_probability`、`show_vanilla_damage_bar`、`remove_on_damaged`、`remove_delay`、`show_overheat_bar`、`show_hud`、`disable_scroll_on_aim`、`only_bolt_on_release`、`block_aim_while_reloading`、`shield`、`aim_shake`、`jump_spread_modifier`、`jamming_entities`。
- `AttachmentExtraHolder` 涵盖：`advanced_rendering`、`flashlight`、`thermal_imaging`、`monochrome`、`night_vision`、`under_barrel`、`switch_ammo_condition`、`ammo_types`。
- `BulletExtraHolder` 涵盖：`penetration`、`penetration_decay`、`missile`、`hook`、`block_table`、近炸引信字段、`start_explosion_delay_on_impact`、`deflection`、`max_deflection_count`、`deflection_speed_factor`、`deflection_damage_factor`、`min_incidence_angle`、弹孔开关。
- 扩展资源管理器与网络缓存：新增 `AMMO_DATA`、`RESISTANCE_TABLE_DATA` 两类索引数据及其客户端/服务端同步。
- 为枪械/配件/弹药索引补充 `hidden`、`misc`、`preview`、`preview_scale`、`preview_offset_*`、`preview_title`、`preview_detail`、`tooltip_hide_flags` 字段（这些字段的玩法归属见 F02/F27）。

## TaCZ Arcana 源码

- `0common/src/main/java/group/taczexpands/common/data/`：`GunExtraHolder.java`、`AttachmentExtraHolder.java`、`BulletExtraHolder.java`、`SwitchAmmoCondition.java`、`UnderBarrel.java`、`Shield.java`、`ShieldBlockCondition.java`、`AimShake.java`、`Flashlight.java`、`MissileData.java`、`HookData.java`、`HookType.java`、`GuidanceType.java`、`FlightProfileType.java`、`ResistanceTable.java`、`AttachmentTypeAdapter.java`。
- `0common/src/main/java/group/taczexpands/common/mixin/`：`MixinGunData.java`、`MixinAttachmentData.java`、`MixinBulletData.java`、`MixinCommonGunIndex.java`、`MixinCommonAttachmentIndex.java`、`MixinCommonAssetsManager.java`、`MixinCommonNetworkCache.java`、`MixinDataType.java`、`MixinGunIndexPOJO.java`、`MixinAmmoIndexPOJO.java`。
- `0common/src/main/kotlin/group/taczexpands/common/TACZExpandsCommon.kt`：资源注册与初始化入口。

## 当前状态

- 上游功能已完整实现，是其余 Arcana 扩展模块的数据基础；数据字段通过 Gson 扩展反序列化，并参与双端资源同步。
- 依赖 TaCZ 的 `GunData` / `AttachmentData` / `BulletData` / `CommonAssetsManager` / `CommonNetworkCache` / `DataType` 内部结构，均通过 Mixin 注入。
- 公开源码不含 gunpack 保护加载组件；Extras 字段本身在公开数据类中定义。

## 能否接到 CGC

**结论：CGC 具备对应结构，可接入（待办）。**

依据：

- CGC 的 `ResourcePojo` 预留了 `readCustomKey(JsonReader, String)` 与 `writeCustomValue(JsonWriter)`：`core/src/main/java/dev/xcolorful/customgun/core/resource/ResourcePojo.java`，可作为解析 `extras` 及自定义字段的扩展点。
- CGC 的 `GunData`、`AttachmentData`、`_BulletData`、`GunIndex`、`AttachmentIndex` 当前没有 Arcana extras 字段：`core/src/main/java/dev/xcolorful/customgun/core/resource/data/data/GunData.java`、`.../AttachmentData.java`、`.../gun/_BulletData.java`、`core/src/main/java/dev/xcolorful/customgun/core/resource/data/index/GunIndex.java`、`.../AttachmentIndex.java`。
- CGC 有完整的资源管理与同步框架：`core/src/main/java/dev/xcolorful/customgun/core/resource/_AllDataManager.java`、`core/src/main/java/dev/xcolorful/customgun/core/resource/data/IndexManager.java`、`.../DataManager.java`、`core/src/main/java/dev/xcolorful/customgun/core/resource/network/SyncDataType.java`、`INetworkCacheReloadListener`、`IAddServerReloadListenerEvent`、`IDatapackSyncEvent`、`core/src/main/java/dev/xcolorful/customgun/core/api/resource/ResourceApi.java`；但尚无 `AMMO_DATA` / `RESISTANCE_TABLE_DATA` 两个同步类型。
- 接入方式：通过 Mixin/扩展在 CGC 数据类上挂载 extras 解析与字段，新增 CGC 资源类型并注册同步；也可复用 `ResourcePojo.readCustomKey` 在 CGC 层扩展字段。需注意 CGC 是独立数据结构而非 TaCZ 类，不能直接移植 Arcana 的 Mixin 目标。
- 风险：extras 字段数量多，牵动 F03–F10 全部玩法；资源同步需遵循 CGC 的 `SyncDataType` 与索引分发机制，未做运行时验证。
