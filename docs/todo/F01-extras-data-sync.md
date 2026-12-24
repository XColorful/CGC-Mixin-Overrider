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

## 实现进展（feature/extras-data-sync）

### 已完成

- 新增 `core/extras/` 数据模型与容错解析：`GunExtraHolder`、`AttachmentExtraHolder`、`BulletExtraHolder`、`GunExtraAmmo`、`ResistanceTable` / `BlockEntry`、`MissileData`、`HookData`、`Shield`、`AimShake`、`Flashlight`、`UnderBarrel`、枚举与 `ExtrasJson` 容错读取器；错误字段记录 `[cgcmoverrider] Malformed extras field ...` 警告并回退默认值，原始 JSON 保留在 holder 中。
- 新增 `ExtrasCapture` 与 `forge/mixin/` 下 7 个 Mixin：`ResourcePojoMixin` 接管 `readCustomKey`/`writeCustomValue`，`GunData`、`AttachmentData`、`_BulletData`、`GunIndex`、`AttachmentIndex`、`AmmoIndex` 各自 Mixin 在 `fromJsonReader` 中挂载解析结果、在 `copyTo` 中复制扩展数据。
  - CGC 具体 Pojo 的 `fromJsonReader` 实际在静态 `PARSER` 上调用 `readCustomKey`（并非新建 Pojo），因此使用线程局部解析帧暂存自定义字段，在 `fromJsonReader` 返回时挂载到真正的 Pojo，避免并发与嵌套解析互相污染。
  - `writeCustomValue` 写回原始 `extras` 与索引元数据 JSON，使 CGC `S2CMessageSyncDataPack` 双端同步自动携带这些字段。
- 索引元数据 `misc`、`preview`、`preview_scale`、`preview_offset_x/y/z`、`preview_title`、`preview_detail`、`tooltip_hide_flags` 通过同一机制解析并同步；`hidden` 复用 CGC 既有 `hide_in_game`（旧键 `hidden`）解析结果，由 `Extras.isHidden` 统一读取。
- 查询入口 `Extras` 对缺失 `extras` 的数据返回默认值对象；内嵌 `bullet` / `hidden_attachment` 使用 CGC 现有 `_BulletData::fromJson` / `AttachmentData::fromJson` 解析（嵌套 extras 同样生效）。

### 暂缓与限制

- `AMMO_DATA` 与 `RESISTANCE_TABLE_DATA` 资源管理器及双端同步暂缓：CGC `SyncDataType` 是编译期枚举，`S2CMessageSyncDataPack` 使用 `NetworkUtils.writeEnumMap`（按 ordinal 序列化），客户端 `SyncDataCache.rebuildFromNetworkAsync` 对 `SyncDataType` 做穷举 switch；在不修改 CGC 类的前提下，通过 Mixin 扩展枚举常量需同时改写 `_AllDataManager` 私有缓存列表与客户端 switch 映射，属于推测性侵入改动，且另建同步通道违反“不建平行网络系统”约定。
- 因此 `GunExtraAmmo.reference` 与 `ResistanceTable.reference` 目前仅保存引用标识；内联 `ammo_types` 与 `block_table.table` 条目可正常解析并随 `extras` 同步，引用外部文件的解析待 CGC 提供扩展同步类型后接入。
- 未移植 TaCZ `CommonGunIndex` / `CommonAttachmentIndex` 的 `checkData` 强校验（不合法即丢弃资源）；本实现改为字段级容错解析并记录警告，避免单个错误字段导致整个枪包失效。
- 未做运行时验证（未启动游戏/服务端）。
