[English](#English)

# 枪包扩展数据
> wiki 版本：`0.0.0`.4

本模组在 CGC 原有枪包数据格式上额外解析以下扩展字段，字段会随 CGC 资源同步在服务端与客户端之间传输。其中 `shield` 与 `aim_shake` 的行为已生效（见“已生效的扩展行为”），其余字段的具体玩法行为随 F02–F10 等后续功能接入生效。

字段类型错误时会在日志输出 `[cgcmoverrider] Malformed extras field ...` 警告并回退默认值，其余字段与整个枪包仍会继续加载。原始 JSON 会保留并随资源同步原样回传。

## 数据文件 `extras`

枪械数据（`GunData`）、配件数据（`AttachmentData`）与子弹数据（`_BulletData`）均可添加 `extras` 对象。

### 枪械 `extras`

| 字段 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `switch_ammo_condition` | `none` / `not_full` / `empty` | `none` | 允许切换弹种的条件 |
| `ammo_types` | 对象数组 | 无 | 额外弹种列表，条目见“extra ammo” |
| `under_barrel` | 对象 | 无 | 下挂枪械配置 |
| `apply_builtin_attachments_modifiers` | 布尔 | `false` | 应用内置配件属性 |
| `durability` | 整数 | `0` | 枪械耐久上限 |
| `damage_probability` | 小数 | `1.0` | 受击损坏概率 |
| `show_vanilla_damage_bar` | 布尔 | `false` | 显示原版耐久条 |
| `remove_on_damaged` | 布尔 | `false` | 损坏后移除 |
| `remove_delay` | 整数 | `0` | 损坏后移除延迟 |
| `show_overheat_bar` | 布尔 | 无 | 是否显示过热条 |
| `show_hud` | 布尔 | `true` | 显示枪械 HUD |
| `disable_scroll_on_aim` | 布尔 | `false` | 瞄准时禁用滚轮 |
| `only_bolt_on_release` | 布尔 | `false` | 仅在松开按键时拉栓 |
| `block_aim_while_reloading` | 布尔 | 无 | 换弹时禁止瞄准 |
| `shield` | 对象 | 无 | 护盾配置 |
| `aim_shake` | 对象 | 无 | 瞄准抖动配置 |
| `jump_spread_modifier` | 小数 | `1.0` | 跳跃散布倍率 |
| `jamming_entities` | 字符串数组 | 无 | 可干扰该枪械的实体表 |

### 配件 `extras`

| 字段 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `advanced_rendering` | 布尔 | 无 | 启用高级渲染 |
| `flashlight` | 对象 | 全部默认值 | 手电筒配置 |
| `thermal_imaging` | 布尔 | `false` | 热成像 |
| `monochrome` | 布尔 | `false` | 单色镜片 |
| `night_vision` | 布尔 | `false` | 夜视 |
| `under_barrel` | 对象 | 无 | 下挂枪械配置 |
| `switch_ammo_condition` | `none` / `not_full` / `empty` | `none` | 切换弹种条件 |
| `ammo_types` | 对象数组 | 无 | 额外弹种列表 |

### 子弹 `extras`

| 字段 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `penetration` | 整数 | `0` | 穿透次数 |
| `penetration_decay` | 布尔 | `true` | 穿透衰减 |
| `missile` | 对象 | 全部默认值 | 导弹配置 |
| `hook` | 对象 | 全部默认值 | 钩爪配置 |
| `block_table` | 对象 | 全部默认值 | 方块抗性表 |
| `proximity_fuze_range` | 小数 | `0.0` | 近炸引信范围 |
| `proximity_fuze_arming_ticks` | 整数 | `0` | 近炸引信解锁 tick |
| `proximity_fuze_arming_distance` | 小数 | `0.0` | 近炸引信解锁距离 |
| `proximity_fuze_min_speed` | 小数 | `0.0` | 近炸引信最低速度 |
| `start_explosion_delay_on_impact` | 布尔 | `false` | 命中后延迟引爆 |
| `deflection` | 布尔 | `false` | 启用跳弹 |
| `max_deflection_count` | 整数 | `1` | 最大跳弹次数 |
| `deflection_speed_factor` | 小数 | `0.5` | 跳弹速度倍率 |
| `deflection_damage_factor` | 小数 | `0.5` | 跳弹伤害倍率 |
| `min_incidence_angle` | 小数 | `0.0` | 最小入射角 |
| `render_penetration_bullet_hole` | 布尔 | `true` | 穿透弹孔渲染 |
| `render_deflection_bullet_hole` | 布尔 | `true` | 跳弹弹孔渲染 |
| `render_normal_bullet_hole` | 布尔 | `true` | 普通弹孔渲染 |

### 嵌套对象

- **extra ammo**：`reference`、`inherit`、`override_gun_base_ammo`、`trigger_base_ammo_reload_event`、`ammo`、`ammo_amount`、`extended_mag_ammo_amount`、`bullet`、`hide`、`auto_model_control`、`change_model_delay`、`hidden_attachment`。
- **`under_barrel`**：`gun`、`gun_display_namespace`、`gun_display_prefix`（默认 `sub_`）、`ignore_silencer`（默认 `true`）、`animation_lock_time`。
- **`shield`**：`blocking_angle`（默认 `90`）、`blocking_condition`（`when_aiming` / `when_not_aiming` / `always`，默认 `when_aiming`）、`can_be_disabled_by_axes`、`blocking_power`、`cooldown`、`base_durability_damage`、`extra_durability_damage_on_blocked`。
- **`aim_shake`**：`delay`、`amplitude_y_rot`、`amplitude_x_rot`、`frequency_hz`、`randomness`、`dynamic_phase_offset`、`phase_offset_y_rot`、`phase_offset_x_rot`。
- **`flashlight`**：`enable`、`angle`（默认 `30`）、`range`（默认 `128`）、`luminance`（默认 `8`）。
- **`missile`**：`is_missile`、`guidance_type`（`none` / `semi_active_laser` / `semi_active_laser_2` / `tv` / `drone` / `active_radar`）、`guidance_stability`、`guidance_delay`、`tv_overlay_texture`、`tv_rotation_lock`、`tv_rotation_clamp`、`tv_rotation_clamp_modifier`、`flight_profile_type`（`pure_pursuit` / `height_offset_pure_pursuit` / `proportional_navigation` / `top_attack`）、`height_offset`、`climb_distance`、`ascent_angle`、`strike_angle`、`navigation_gain`、`max_speed`、`min_input`、`thrust`、`fuel`、`acceleration_limit`、`proximity_fuze_range`、`proximity_fuze_arming_ticks`、`proximity_fuze_arming_distance`、`targetable_entity_types`、`is_simple_locking`、`must_locking`、`locking_time`、`locking_remaining_time`、`max_locking_distance`、`jammable_angle`、`max_jammable_distance`、`max_off_axis_angle_on_locking`、`max_off_axis_angle_on_guidance`。
- **`hook`**：`is_hook`、`max_length`、`type`（`pulling` / `chasing` / `converging`）、`force`、`run_lock`、`jump_lock`、`reload_lock`、`inspect_lock`、`move_lock`、`inventory_lock`、`acceleration`。
- **`block_table`**：`reference` 或 `table` 数组；条目字段 `key`、`resistance`、`destroyable`、`show_particle`、`accumulate_damage`、`deflectable`、`bypass_global_destroy_limit`。

> 当前仅内联条目可用；通过 `reference` 引用外部 `AMMO_DATA` / `RESISTANCE_TABLE_DATA` 文件的功能暂未接入。

## 已生效的扩展行为

### 瞄准抖动 `aim_shake`

- 主手枪械含 `aim_shake` 且进入瞄准状态时，镜头按 `amplitude_y_rot`、`amplitude_x_rot`、`frequency_hz`、`randomness`、`dynamic_phase_offset`、`phase_offset_y_rot`、`phase_offset_x_rot` 与 `delay` 持续抖动；停止瞄准或切换物品后立即停止。
- 抖动仅叠加相机角度，不改变实际射击方向，并与 CGC 后坐力、归零及光影相机事件兼容。
- 枪械物品 NBT 的 `Extras` 复合标签与玩家扩展数据中的浮点键 `AimShakeXModifier`、`AimShakeYModifier`、`AimShakeFrequencyModifier`（默认均为 `1.0`）按“枪械值 × 玩家值”缩放对应方向的幅度与频率。

### 枪械护盾 `shield`

- 格挡条件 `blocking_condition`：`when_aiming`（完全进入瞄准）、`when_not_aiming`（未瞄准且瞄准进度为 0）、`always`。
- 攻击方向需位于 `blocking_angle` 定义的正面范围内（默认 `90` 度）；`blocking_power` 为威力上限，可被枪械 `Extras` 中的浮点键 `OverrideBlockingPower` 覆盖。枪射物按子弹 `extras.penetration` 与此上限比较：小于上限可格挡，达到或超过上限不格挡。
- 每次格挡按 `base_durability_damage + extra_durability_damage_on_blocked`（有效格挡因子大于 0 时）增加枪械的 `Extras.DurabilityDamage`；当 `extras.durability` 大于 0 且 `DurabilityDamage` 达到上限时护盾失效（`durability` 为 `0` 表示不限耐久）。
- 手持斧类武器正面攻击正在格挡的护盾时，若 `can_be_disabled_by_axes` 为真，枪械进入 `cooldown` tick 的物品冷却，冷却期间无法格挡；投射物攻击不会触发该冷却。

## 索引元数据

枪械索引、配件索引与弹药索引支持以下顶层字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `hidden` / `hide_in_game` | 布尔 | 从创造模式物品栏与 JEI 中隐藏（沿用 CGC 已有字段） |
| `misc` | 布尔 | 归类为杂项物品 |
| `preview` | 布尔 | 启用物品预览（展示随 F27 接入） |
| `preview_scale` | 小数 | 预览缩放，枪械默认 `40`、弹药默认 `30` |
| `preview_offset_x` / `preview_offset_y` / `preview_offset_z` | 小数 | 预览偏移 |
| `preview_title` | 字符串 | 预览标题 |
| `preview_detail` | 字符串 | 预览详情 |
| `tooltip_hide_flags` | 字符串数组 | 需要隐藏的 Tooltip 项 |

# English
> wiki version: `0.0.0`.4

This mod additionally parses the following extension fields on top of CGC's gunpack data format. They are transmitted between server and client through CGC resource sync. The behavior of `shield` and `aim_shake` is active now (see "Active extension behavior"); other fields take effect as F02–F10 and related features are ported.

Fields with a wrong type log a `[cgcmoverrider] Malformed extras field ...` warning and fall back to their defaults; other fields and the whole pack still load. The original JSON is preserved and sent back as-is through resource sync.

## `extras` in data files

Gun data (`GunData`), attachment data (`AttachmentData`) and bullet data (`_BulletData`) may contain an `extras` object.

### Gun `extras`

| Field | Type | Default | Description |
| --- | --- | --- | --- |
| `switch_ammo_condition` | `none` / `not_full` / `empty` | `none` | Condition required to switch ammo |
| `ammo_types` | object array | none | Extra ammo types; entries described under "extra ammo" |
| `under_barrel` | object | none | Under-barrel gun configuration |
| `apply_builtin_attachments_modifiers` | boolean | `false` | Apply built-in attachment modifiers |
| `durability` | int | `0` | Gun maximum durability |
| `damage_probability` | number | `1.0` | Damage probability when hit |
| `show_vanilla_damage_bar` | boolean | `false` | Show vanilla durability bar |
| `remove_on_damaged` | boolean | `false` | Remove when damaged |
| `remove_delay` | int | `0` | Delay before removal when damaged |
| `show_overheat_bar` | boolean | none | Whether to show the overheat bar |
| `show_hud` | boolean | `true` | Show gun HUD |
| `disable_scroll_on_aim` | boolean | `false` | Disable scroll wheel while aiming |
| `only_bolt_on_release` | boolean | `false` | Bolt only on key release |
| `block_aim_while_reloading` | boolean | none | Block aiming while reloading |
| `shield` | object | none | Shield configuration |
| `aim_shake` | object | none | Aim shake configuration |
| `jump_spread_modifier` | number | `1.0` | Jump spread multiplier |
| `jamming_entities` | string array | none | Entities that can jam this gun |

### Attachment `extras`

| Field | Type | Default | Description |
| --- | --- | --- | --- |
| `advanced_rendering` | boolean | none | Enable advanced rendering |
| `flashlight` | object | all defaults | Flashlight configuration |
| `thermal_imaging` | boolean | `false` | Thermal imaging |
| `monochrome` | boolean | `false` | Monochrome lens |
| `night_vision` | boolean | `false` | Night vision |
| `under_barrel` | object | none | Under-barrel gun configuration |
| `switch_ammo_condition` | `none` / `not_full` / `empty` | `none` | Ammo switch condition |
| `ammo_types` | object array | none | Extra ammo types |

### Bullet `extras`

| Field | Type | Default | Description |
| --- | --- | --- | --- |
| `penetration` | int | `0` | Penetration count |
| `penetration_decay` | boolean | `true` | Penetration decay |
| `missile` | object | all defaults | Missile configuration |
| `hook` | object | all defaults | Hook configuration |
| `block_table` | object | all defaults | Block resistance table |
| `proximity_fuze_range` | number | `0.0` | Proximity fuze range |
| `proximity_fuze_arming_ticks` | int | `0` | Proximity fuze arming ticks |
| `proximity_fuze_arming_distance` | number | `0.0` | Proximity fuze arming distance |
| `proximity_fuze_min_speed` | number | `0.0` | Proximity fuze minimum speed |
| `start_explosion_delay_on_impact` | boolean | `false` | Delay explosion on impact |
| `deflection` | boolean | `false` | Enable deflection |
| `max_deflection_count` | int | `1` | Maximum deflection count |
| `deflection_speed_factor` | number | `0.5` | Deflection speed factor |
| `deflection_damage_factor` | number | `0.5` | Deflection damage factor |
| `min_incidence_angle` | number | `0.0` | Minimum incidence angle |
| `render_penetration_bullet_hole` | boolean | `true` | Render penetration bullet holes |
| `render_deflection_bullet_hole` | boolean | `true` | Render deflection bullet holes |
| `render_normal_bullet_hole` | boolean | `true` | Render normal bullet holes |

### Nested objects

- **extra ammo**: `reference`, `inherit`, `override_gun_base_ammo`, `trigger_base_ammo_reload_event`, `ammo`, `ammo_amount`, `extended_mag_ammo_amount`, `bullet`, `hide`, `auto_model_control`, `change_model_delay`, `hidden_attachment`.
- **`under_barrel`**: `gun`, `gun_display_namespace`, `gun_display_prefix` (default `sub_`), `ignore_silencer` (default `true`), `animation_lock_time`.
- **`shield`**: `blocking_angle` (default `90`), `blocking_condition` (`when_aiming` / `when_not_aiming` / `always`, default `when_aiming`), `can_be_disabled_by_axes`, `blocking_power`, `cooldown`, `base_durability_damage`, `extra_durability_damage_on_blocked`.
- **`aim_shake`**: `delay`, `amplitude_y_rot`, `amplitude_x_rot`, `frequency_hz`, `randomness`, `dynamic_phase_offset`, `phase_offset_y_rot`, `phase_offset_x_rot`.
- **`flashlight`**: `enable`, `angle` (default `30`), `range` (default `128`), `luminance` (default `8`).
- **`missile`**: `is_missile`, `guidance_type` (`none` / `semi_active_laser` / `semi_active_laser_2` / `tv` / `drone` / `active_radar`), `guidance_stability`, `guidance_delay`, `tv_overlay_texture`, `tv_rotation_lock`, `tv_rotation_clamp`, `tv_rotation_clamp_modifier`, `flight_profile_type` (`pure_pursuit` / `height_offset_pure_pursuit` / `proportional_navigation` / `top_attack`), `height_offset`, `climb_distance`, `ascent_angle`, `strike_angle`, `navigation_gain`, `max_speed`, `min_input`, `thrust`, `fuel`, `acceleration_limit`, `proximity_fuze_range`, `proximity_fuze_arming_ticks`, `proximity_fuze_arming_distance`, `targetable_entity_types`, `is_simple_locking`, `must_locking`, `locking_time`, `locking_remaining_time`, `max_locking_distance`, `jammable_angle`, `max_jammable_distance`, `max_off_axis_angle_on_locking`, `max_off_axis_angle_on_guidance`.
- **`hook`**: `is_hook`, `max_length`, `type` (`pulling` / `chasing` / `converging`), `force`, `run_lock`, `jump_lock`, `reload_lock`, `inspect_lock`, `move_lock`, `inventory_lock`, `acceleration`.
- **`block_table`**: either `reference` or a `table` array; entry fields are `key`, `resistance`, `destroyable`, `show_particle`, `accumulate_damage`, `deflectable`, `bypass_global_destroy_limit`.

> Only inline entries are supported for now; external `AMMO_DATA` / `RESISTANCE_TABLE_DATA` files referenced through `reference` are not wired yet.

## Active extension behavior

### Aim shake `aim_shake`

- While aiming with a main-hand gun that has `aim_shake`, the camera shakes continuously according to `amplitude_y_rot`, `amplitude_x_rot`, `frequency_hz`, `randomness`, `dynamic_phase_offset`, `phase_offset_y_rot`, `phase_offset_x_rot` and `delay`; it stops immediately when aiming ends or the item is switched.
- Shake only offsets camera angles and does not change the actual shooting direction, staying compatible with CGC recoil, zeroing and shader camera events.
- Float keys `AimShakeXModifier`, `AimShakeYModifier` and `AimShakeFrequencyModifier` (default `1.0`) in the gun item's `Extras` compound tag and in the player extras data scale the corresponding amplitude/frequency by `gun value × player value`.

### Gun shield `shield`

- `blocking_condition`: `when_aiming` (fully aiming), `when_not_aiming` (not aiming and aiming progress is 0), `always`.
- The attack direction must fall inside the frontal `blocking_angle` (default `90` degrees). `blocking_power` is the power limit and can be overridden by the float key `OverrideBlockingPower` in the gun's `Extras`. On gun projectiles, the bullet's `extras.penetration` is compared against the limit: below it blocks, at or above it does not block.
- Each block adds `base_durability_damage + extra_durability_damage_on_blocked` (when the blocking factor is greater than 0) to the gun's `Extras.DurabilityDamage`. When `extras.durability` is greater than 0 and `DurabilityDamage` reaches it, the shield stops working (`durability` of `0` means unlimited durability).
- Striking a blocking shield in melee with an axe (when `can_be_disabled_by_axes` is true) puts the gun on a `cooldown`-tick item cooldown during which it cannot block; projectile hits do not trigger this cooldown.

## Index metadata

Gun, attachment and ammo indexes support the following top-level fields:

| Field | Type | Description |
| --- | --- | --- |
| `hidden` / `hide_in_game` | boolean | Hide from creative inventory and JEI (existing CGC field) |
| `misc` | boolean | Categorize as a misc item |
| `preview` | boolean | Enable item preview (rendering wired with F27) |
| `preview_scale` | number | Preview scale; defaults to `40` for guns and `30` for ammo |
| `preview_offset_x` / `preview_offset_y` / `preview_offset_z` | number | Preview offset |
| `preview_title` | string | Preview title |
| `preview_detail` | string | Preview detail |
| `tooltip_hide_flags` | string array | Tooltip parts to hide |
