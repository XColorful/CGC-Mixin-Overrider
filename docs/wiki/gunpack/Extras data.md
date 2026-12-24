[English](#English)

# 枪包扩展数据
> wiki 版本：`0.0.0`.14

本模组在 CGC 原有枪包数据格式上额外解析以下扩展字段，字段会随 CGC 资源同步在服务端与客户端之间传输。其中 `shield`、`aim_shake`、`durability`、枪械 NBT 属性修饰与行为开关、多弹种与临时切弹（`ammo_types`）、下挂枪械（`under_barrel`）、子弹 `extras` 的穿透/偏转/近炸/弹孔/爆炸延迟与钩爪（`hook`）、导弹（`missile`）、静态贴图覆盖与动画/声音钩子、以及索引元数据的 `misc` / `tooltip_hide_flags` / `preview` / `module` 分类与预览行为、手电筒（`flashlight`）、瞄具高级渲染（`advanced_rendering`/`night_vision`/`thermal_imaging`/`monochrome`）与涂装（`paint`）已生效（见“已生效的扩展行为”与“物品元数据与模块配件”），其余字段的具体玩法行为随后续功能接入生效。

字段类型错误时会在日志输出 `[cgcmoverrider] Malformed extras field ...` 警告并回退默认值，其余字段与整个枪包仍会继续加载。原始 JSON 会保留并随资源同步原样回传。

## 数据文件 `extras`

枪械数据（`GunData`）、配件数据（`AttachmentData`）与子弹数据（`_BulletData`）均可添加 `extras` 对象。

### 枪械 `extras`

| 字段 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `switch_ammo_condition` | `none` / `not_full` / `empty` | `none` | 允许切换弹种的条件 |
| `ammo_types` | 对象数组 | 无 | 额外弹种列表，条目见“extra ammo” |
| `under_barrel` | 对象 | 无 | 下挂枪械配置 |
| `apply_builtin_attachments_modifiers` | 布尔 | 未配置时沿用 CGC 默认（`true`） | 应用内置配件属性；显式设为 `false` 时跳过 |
| `durability` | 整数 | `0` | 枪械耐久上限（`0` 表示不限耐久） |
| `damage_probability` | 小数 | `1.0` | 每次射击触发耐久扣减的概率（`0` 不扣减，`1` 必扣减） |
| `show_vanilla_damage_bar` | 布尔 | `false` | 显示原版耐久条（仅在已受损时显示） |
| `remove_on_damaged` | 布尔 | `false` | 损坏后在主手移除 |
| `remove_delay` | 整数 | `0` | 损坏后移除延迟（tick） |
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

> 当前仅内联条目可用；通过 `reference` 引用外部 `AMMO_DATA` / `RESISTANCE_TABLE_DATA` 文件的功能暂未接入（`ammo_types` 中解析不到 `ammo_id` 的条目会被跳过）。

## 已生效的扩展行为

### 瞄准抖动 `aim_shake`

- 主手枪械含 `aim_shake` 且进入瞄准状态时，镜头按 `amplitude_y_rot`、`amplitude_x_rot`、`frequency_hz`、`randomness`、`dynamic_phase_offset`、`phase_offset_y_rot`、`phase_offset_x_rot` 与 `delay` 持续抖动；停止瞄准或切换物品后立即停止。
- 抖动仅叠加相机角度，不改变实际射击方向，并与 CGC 后坐力、归零及光影相机事件兼容。
- 枪械物品 NBT 的 `Extras` 复合标签与玩家扩展数据中的浮点键 `AimShakeXModifier`、`AimShakeYModifier`、`AimShakeFrequencyModifier`（默认均为 `1.0`）按“枪械值 × 玩家值”缩放对应方向的幅度与频率。

### 枪械护盾 `shield`

- 格挡条件 `blocking_condition`：`when_aiming`（完全进入瞄准）、`when_not_aiming`（未瞄准且瞄准进度为 0）、`always`。
- 攻击方向需位于 `blocking_angle` 定义的正面范围内（默认 `90` 度）；`blocking_power` 为威力上限，可被枪械 `Extras` 中的浮点键 `OverrideBlockingPower` 覆盖。枪射物按子弹当前剩余 `extras.penetration`（穿透方块后会扣除并衰减）与此上限比较：小于上限可格挡，达到或超过上限不格挡。
- 每次格挡按 `base_durability_damage + extra_durability_damage_on_blocked`（有效格挡因子大于 0 时）增加枪械的 `Extras.DurabilityDamage`；当 `extras.durability` 大于 0 且 `DurabilityDamage` 达到上限时护盾失效（`durability` 为 `0` 表示不限耐久）。
- 手持斧类武器正面攻击正在格挡的护盾时，若 `can_be_disabled_by_axes` 为真，枪械进入 `cooldown` tick 的物品冷却，冷却期间无法格挡；投射物攻击不会触发该冷却。

### 手电筒 `flashlight`

- 配件 `extras.flashlight.enable` 为真时，枪械 `Extras.Flashlight`（默认受服务端 `defaultFlashlightState` 影响）开启后启用；解析按配件分类顺序取首个启用配置，并在附件模型节点 `flashlight` 处渲染。
- 客户端使用 CGC 既有加色渲染管线绘制灯头光晕与分段半透明光锥（视觉长度上限 32 格），第三人称经屏幕眩光覆盖层模拟镜头眩光；关闭 `enableRenderFunc` 或进入 Iris 阴影阶段时跳过。
- 本构建不新增 shader/贴图资源，未实现上游依赖深度 FBO 与后处理 shader 的受遮挡体积光、真实场景照明及 Embeddium/Iris 管线；光影兼容仅保留能力探测与降级接口，详见 [Iris / 光影兼容](https://github.com/XColorful/CGC-Mixin-Overrider/wiki/Iris-compatibility) 与分支记录。
- 切换状态写入 `Extras.Flashlight` 并触发 `ON_SWITCH_FLASHLIGHT`；按键/指令见[服务端指令](https://github.com/XColorful/CGC-Mixin-Overrider/wiki/Server-commands)。

### 瞄具高级渲染 `advanced_rendering`

- `advanced_rendering` 为空时回退客户端 `enableAdvancedRenderingByDefault`；`night_vision`、`thermal_imaging`、`monochrome` 读取 SCOPE 已安装/内置配件配置。
- 枪械 NBT `Extras.OverrideNightVision`、`OverrideThermalImaging`、`OverrideMonochrome` 优先于配件配置；`enableRenderFunc` 关闭时不生效。
- 需在瞄准且使用启用 scope 的瞄具、第一人称、未隐藏 GUI、非旁观/睡眠、相机为本地玩家时生效；当前无后处理 shader，使用屏幕中心圆形半透明染色覆盖层近似（热成像紫蓝、夜视绿、单色灰），不会真正对场景去色或热成像；`ScopeLensComposition`/`ScopeManager` 状态跟踪见分支记录。

### 枪械耐久 `durability`

- `durability > 0` 时启用枪械耐久，当前耐久伤害保存在物品 NBT `Extras.DurabilityDamage`（默认 `0`）；`durability` 为 `0` 表示不限耐久且不会累计伤害。
- 每次通过 CGC 默认开火流程成功射击时，按 `damage_probability`（默认 `1.0`）随机判定是否增加 1 点耐久伤害；耐久伤害达到 `durability` 后枪械损坏，无法继续开火（取消开火并在默认开火流程入口拦截，连发后续子弹也会停止）。F07 护盾格挡产生的耐久扣除共用同一套耐久与损坏判定。
- `show_vanilla_damage_bar: true` 且 `durability > 0`、`DurabilityDamage > 0` 时显示原版耐久条；宽度为 `round(13 - DurabilityDamage * 13 / durability)`，颜色按剩余耐久比例由绿变红。
- 任意 `durability > 0` 的枪械物品 Tooltip 会追加灰色剩余耐久文本 `Durability: remaining / max`（中文 `耐久：剩余 / 上限`），不受 `show_vanilla_damage_bar` 开关影响。
- `remove_on_damaged: true` 时，玩家主手持有已损坏枪械会在服务端按 `remove_delay` tick（默认 `0`）延迟消耗 1 件枪械物品；玩家登出或服务端停止时取消未执行的延迟移除任务。
- 耐久变化会通过 Overrider 内部事件总线发布 `GunDurabilityEvent`（`ON_GUN_DAMAGED` / `ON_GUN_BROKEN` / `ON_GUN_REMOVED`），供后续技能系统接入；当前没有新增配置项。

### 枪械 NBT 属性修饰与行为开关

- 枪械物品 `Extras` 复合标签与玩家扩展数据支持同名浮点乘数键，最终效果为“枪械值 × 玩家值”（默认 `1.0`）：
  - `RPMModifier`：缩放枪械射速（属性缓存，限制在 `1–1200`）。
  - `AimTimeModifier`：缩放瞄准时间（属性缓存 ADS 值）。
  - `ReloadTimeModifier` / `BoltSpeedModifier`：缩放默认换弹/拉栓各阶段时长；脚本自定义换弹/拉栓可通过[枪械脚本 API](https://github.com/XColorful/CGC-Mixin-Overrider/wiki/Gun-script-API)读取对应乘数。
  - `DrawSpeedModifier`：缩放服务端切枪冷却与收枪时长。
  - `JumpSpreadModifier`：与 `extras.jump_spread_modifier` 基础值一起叠乘空中散布（非地面/游泳/鞘翅/骑乘/攀爬时）。
  - `Stand` / `Move` / `Sneak` / `Lie` / `Aim` / `All` 前缀的 `RecoilModifier` 与 `SpreadModifier`：按当前射击状态分别缩放后坐力与散布；CGC 趴下状态使用 `Lie`，`RIDE`/`LEVITATE` 缺失时回退 `All` 键，状态键未配置时也回退 `All`。
- 行为开关：
  - `disable_scroll_on_aim`：瞄准时拦截滚轮（避免同时切换倍镜/快捷栏）。
  - `only_bolt_on_release`：按住开火键期间不自动拉栓，松开后再拉栓。
  - `block_aim_while_reloading`：换弹期间禁止瞄准；枪械显式配置优先，未配置时使用服务端 `defaultBlockAimWhileReloading`；客户端与服务端同时执行。
  - `jump_spread_modifier`：空中额外散布倍率，与 NBT 的 `JumpSpreadModifier` 相乘。
  - `apply_builtin_attachments_modifiers`：显式 `false` 时不应用 CGC 内置配件属性修饰；未配置时保持 CGC 默认（应用）。

### 多弹种与临时切换弹药 `ammo_types`

- 可选弹种为主弹药（`extras.ammo_types` 中 `override_gun_base_ammo: true` 的 `ammo_id`，否则为枪械默认弹药）加上枪械与已安装/内置配件 `extras.ammo_types` 中非 `inherit`、未隐藏（`hide` 或 `override_gun_base_ammo` 视为隐藏）且 `ammo_id` 非空的去重条目；外部 `reference` 尚未接入。
- `switch_ammo_condition` 在枪械与已安装/内置配件间取最高优先级：`not_full` 要求当前弹匣未满，`empty` 要求弹匣为空（闭膛枪还要求枪管无已上膛弹），`none` 不限制。主手未持枪、换弹/拉栓中、弹种无效或与当前相同、非创造模式且库存不足时拒绝切换；创造模式跳过库存检查。
- 默认按 `K`（`key.cgcmoverrider.switch_ammo`，可在按键设置修改）打开环形选弹界面；鼠标移动高亮扇区，左键或再次按 `K` 确认并发送切弹请求。切弹成功后服务端下发 S2C 状态，客户端在主手 NBT 同步为目标弹种后触发一次 CGC 切枪/动画刷新。
- 库存统计背包内弹药箱与匹配弹药（沿用 CGC 无限供弹配置），全类型创造弹药箱视为全弹种可用。非创造模式或全类型创造弹药箱且 `returnAmmoAllTypeCreativeAmmoBox: true` 时调用 CGC 卸弹归还旧弹药并清零旧弹匣；闭膛枪原有的 1 发枪管弹在非创造且归还时退回库存。创造模式切入新弹种会补满新弹匣并在需要时补 1 发枪管弹（与上游清空弹匣不同，避免 CGC 创造模式仍消耗弹匣导致切弹后无法射击）。
- 当前弹种写入 `Extras.ExtraAmmo`（等于默认弹药时移除），作用于弹药匹配、备弹上限、换弹/卸弹/掉落、弹丸数据与数量、枪声距离与消音；`Extras.OverrideBulletAmount` 大于 0 时覆盖单发弹丸数量。
- 枪械 Tooltip 扩展：当前弹种的弹药名称/图标随 `Extras.ExtraAmmo` 更新，基础信息显示当前弹种伤害、弹丸数（受 `Extras.OverrideBulletAmount` 覆盖）、弹速、穿透与点火；`Extras.HideAmmoCount`（布尔）隐藏弹药数量，`Extras.OverrideAmmoCount`（整数，`< 0` 清除）覆盖显示数量（NORMAL 模式保留 `/上限` 后缀）。配件 Tooltip 显示 `extras.ammo_types` 与 `switch_ammo_condition`，弹药 Tooltip 显示数量、等级、最大堆叠及无限供弹/全类型弹药状态。
- `hidden_attachment`、`trigger_base_ammo_reload_event`、`auto_model_control`、`change_model_delay` 目前仅解析并写入 `GunAmmoSwitchEvent`，不驱动自动切换配件、基础弹药换弹事件或客户端模型切换/延迟；事件供后续技能系统订阅。

### 下挂枪械 `under_barrel`

- 下挂配置按“握把已安装配件 -> 枪械内置握把配件 -> 枪械自身”的顺序读取；`gun` 对应枪械资源存在时有效。`gun_display_namespace` / `gun_display_prefix`（默认 `sub_`）生成下挂显示资源 ID，客户端资源缺失时回退主枪原显示。
- 手持带下挂的主枪按 `I`（`key.cgcmoverrider.switch_under_barrel`）或使用 `/cgcmoverrider gun underbarrel on|off|toggle` 切换主枪/下挂；换弹/拉栓中或下挂无效时拒绝，切换时取消瞄准并重置射手动作属性。
- 使用下挂时，CGC 的枪械位置/显示位置、弹匣与枪管弹、开火模式、热量/过热/附件锁、激光颜色、Tooltip、虚拟弹药、弹药模式、经验、配件安装/卸下与配件自定义数据等状态读写全部路由到下挂枪。这些状态保存在物品 NBT 的 `Extras.UnderBarrelRoot`，主枪状态保留在原物品根标签，两者通过 `Extras.UsingUnderBarrel` 切换；下挂初始化时保留有效的 `fire_mode`，否则使用默认/首个可用开火模式。
- 下挂的弹药、换弹、开火与后坐力等通过 CGC 现有动作流程自动使用下挂 `GunData`；F03 的弹种解析与切弹同样按当前启用的枪械读取。
- `ignore_silencer` 为真时进入下挂会按枪械声音数据恢复普通枪声距离并关闭消音；`animation_lock_time`（秒）在进入下挂时下发客户端，锁定期间阻止本地玩家瞄准/开火/蓄力/换弹/拉栓/倍率切换/切换开火模式，并强制退出当前瞄准。
- 客户端通过切换枪械显示位置使用下挂外观，未额外实现切枪淡出、枪口焰或独立模型特效；卸下握把不会自动清理已完成的下挂状态；`animation_lock_time` 未配套服务端动作锁；`UnderBarrelRoot` 缺少 `manager_group` 时使用默认管理组。切换事件 `UnderBarrelSwitchEvent` 已发布供后续技能订阅。

### 子弹弹道与命中效果 `extras`

- 方块抗性判定先匹配子弹 `extras.block_table.table` 内联条目，再匹配服务端配置 `blockResistanceTable` 的全局条目；键支持方块 ID 与 `#` 开头的方块标签。未命中抗性条目的方块保持 CGC 默认方块命中流程。
- 穿透值 `penetration` 足够（≥ 方块 `resistance`）时触发可取消的 `ON_BULLET_PENETRATE` 事件并扣除对应抗性值；`penetration_decay: true` 时按剩余穿透与初始穿透的比例缩放速度（速度低于阈值时停止）与后续伤害。方块 `destroyable` 为真且配置允许破坏时直接破坏方块（`shouldDestroyBlock` 为 `false` 时仅 `bypass_global_destroy_limit: true` 的内联条目可破坏）；未破坏时按 `show_particle` 播放穿透粒子，并按 `render_penetration_bullet_hole` 显示穿透弹孔（含反向出口弹孔）。
- 穿透值不足但方块 `destroyable` 且允许破坏时，按 `penetration / resistance` 向 F29 破坏进度累积伤害；进度打满后破坏方块并按剩余伤害继续穿透。`accumulate_damage` 字段已解析，但当前与上游一致在子弹流程中始终累积进度。
- 偏转：方块 `deflectable`、子弹 `deflection: true` 且未超过 `max_deflection_count`、入射角不小于 `min_incidence_angle` 时反射速度（乘 `deflection_speed_factor`）、后续伤害乘 `deflection_damage_factor`、偏转次数 +1，并触发可取消的 `ON_BULLET_DEFLECT` 事件；`render_deflection_bullet_hole` 控制偏转弹孔。
- 近炸引信：子弹 `proximity_fuze_range > 0` 且 CGC 爆炸数据启用爆炸时，满足 `proximity_fuze_arming_ticks` / `proximity_fuze_arming_distance`（同时读取 `missile` 同名字段取较大值）且速度不低于 `proximity_fuze_min_speed` 后，在本 tick 弹道线段附近寻找实体并作为命中目标处理；未解锁或未启用爆炸时不生效。
- `start_explosion_delay_on_impact: true` 时，引信超时爆炸会等到子弹命中实体或方块后才允许触发；命中前不会在空中起爆。
- 普通弹孔由 `render_normal_bullet_hole` 控制。子弹爆炸伤害触发可取消且可修改伤害的 `ON_BULLET_EXPLOSION_HURT`，爆炸伤害造成击杀时触发 `ON_BULLET_EXPLOSION_KILL`；子弹生成与丢弃分别触发 `ON_BULLET_SPAWN`、`ON_BULLET_DISCARD`。以上事件通过 Overrider 事件总线以 `BulletEvent` 分发（`BulletTriggerType`）。

### 方块破坏进度可视化

- 子弹对可破坏方块累积伤害时，服务端通过原版方块破坏进度协议（裂纹阶段 0–9）向跟踪该区块的玩家同步裂纹显示，不新增自定义网络消息。
- 进度打满时破坏方块并清理进度；超过 100 tick 未再受击的进度每 50 tick 检查并清除一次；服务端停止时清空全部进度。进度不持久化，重进世界或重启服务器后从零开始。
- `shouldDestroyBlock: false` 时不会累积或破坏方块（`bypass_global_destroy_limit: true` 的内联抗性条目除外）。

### 钩爪弹 `hook`

- 子弹 `extras.hook.is_hook: true` 时成为抓钩：命中生物会取消 CGC 本次命中伤害并丢弃子弹，按 `type` 建立连接（`pulling` 将目标拉向射手，`chasing` 将射手拉向目标，`converging` 双方以半力相向拉拽）；命中方块时 `chasing` / `converging` 建立方块锚点连接并将射手拉向命中点，`pulling` 不建立方块连接；子弹同样被丢弃并取消默认方块命中效果。
- 连接每服务端 tick 更新：距离超过 `max_length`、视线被方块阻挡、目标死亡/移除/跨维度、接触目标（目标包围盒膨胀 2 格与射手相交）、锚点方块变为空气/液体或主动释放时自动断开；`force` 控制拉拽力度，`acceleration` 字段虽保留同步但当前不参与拉拽计算。
- 连接的建立与断开通过 S2C 消息同步附近及射手本人客户端，客户端绘制绳索与线框钩头；绳索起点使用实体绳索持有点（非第一人称枪口），且不绘制仍在飞行的子弹绳索。
- 连接建立/断开通过 Overrider 事件总线发布 `HookEvent`（`HookTriggerType`：`ON_HOOK_ATTACH_ENTITY` / `ON_HOOK_ATTACH_BLOCK` / `ON_HOOK_DETACH_ENTITY` / `ON_HOOK_DETACH_BLOCK`），供后续技能系统订阅。
- `run_lock` / `jump_lock` / `reload_lock` / `inspect_lock` / `move_lock` / `inventory_lock` 随连接数据同步保留，钩爪锁字段与动作/动作锁的联动仍待后续接入；释放动作接口为服务端 `HookManager.release` 与客户端 `ClientHookManager.requestRelease()`，当前未绑定按键。

### 导弹 `missile`

- 子弹 `extras.missile.is_missile: true` 时成为制导导弹：按 `guidance_type` 支持 `none`、`semi_active_laser` / `semi_active_laser_2`（玩家瞄准解析锁定目标或准星落点）、`active_radar`（按服务端 `radarCheckDelay` 在 `max_locking_distance` 与 `max_off_axis_angle_on_locking` 内搜索最近的 `targetable_entity_types` 目标）、`tv`（相机视线引导，忽略锁定目标）与 `drone`（键盘移动输入引导）；`targetable_entity_types` 支持实体 ID、`#` 标签与内置条件 `any` / `otherteamplayers` / `offtheground` / `riding` / `isnotdragonparts`。
- 制导从发射后 `guidance_delay` tick 开始，持续 `fuel` tick；`max_speed`、`thrust`、`acceleration_limit` 控制加速与转向能力。`flight_profile_type` 选择飞行剖面：`pure_pursuit`、`height_offset_pure_pursuit`（附加 `height_offset`）、`proportional_navigation`（按 `navigation_gain` 提前量）与 `top_attack`（`climb_distance`、`ascent_angle`、`strike_angle`）。
- 简单锁定：瞄准并位于 `max_locking_distance` 内时锁定目标并累计 `locking_time`，失去瞄准后目标保留 `locking_remaining_time` tick；`is_simple_locking: false` 时使用技能锁定目标（F12 预留，可按 `otherteamplayers` 等条件解析）。`must_locking: true` 时未满足锁定时不能发射，并加入 F15 `MISSILE_FIRE` 内部锁；TV/无人机引导期间也会暂时锁定再次发射，且引导期间再次开火会被取消。
- 干扰：按 `ServerConfig.jammingCheckDelay` 检查导弹周围 `jammable_angle` / `max_jammable_distance` 内且符合全局 `ServerConfig.jammingEntities` 或枪械 `extras.jamming_entities`（`实体类型或#标签,efficiency,radius`，全局优先）规则的实体；被遮挡的目标会提高干扰概率，`guidance_stability` 越高越抗干扰，成功干扰后导弹转向干扰实体。
- 枪械物品 NBT 覆盖：`Extras.MissileFlightProfileType`（整数 `0`–`3`，`-1` 清除）覆盖本次发射的飞行剖面；`Extras.EnforcingSimpleLockMode`（布尔）强制使用简单锁定（覆盖 `is_simple_locking`）。
- 近炸：导弹 `proximity_fuze_range` / `proximity_fuze_arming_ticks` / `proximity_fuze_arming_distance` 在满足解锁条件且接近目标时触发 CGC 爆炸（沿用 `extras` 子弹爆炸与 `ON_BULLET_EXPLOSION_HURT` / `KILL` 事件）；导弹丢弃或命中时清理运行时状态并解除 TV/无人机相机绑定。
- TV/无人机引导会通过 F17 远程相机跟随导弹，并通过 `S2CMessageMissileSync`（1023）同步位置、速度与旋转限制，复用 F24 `TVOverlay` 显示速度/高度/罗盘（`tv_overlay_texture` 为背景贴图）；`tv_rotation_lock` / `tv_rotation_clamp` / `tv_rotation_clamp_modifier` 控制相机视角锁定与偏转钳制。完整锁定目标/进度 HUD 同步尚未接入。

### 动态音效、动画与贴图扩展

- 静态贴图覆盖：物品 NBT `Extras.OverrideTexture` 为资源位置字符串；客户端校验资源存在后覆盖枪械基础显示贴图（`GunItemRenderer` 物品栏/第一人称与基模型渲染）；LOD 独立贴图与涂装系统已接入，静态覆盖优先于涂装。
- 涂装：MODULE 配件涂装状态保存在配件自定义标签 `Extras.Paint{Version:2,Q:int[15]}`（`Q` 依次为 R/G/B 的 H/S/V/纹样混合与纹样缩放，`-1` 表示使用配方预设，其余为 `0..65535`；兼容读取 v1 的 12 项数组），枪械实例 UUID 保存在枪械 `Extras.GunUUID`（兼容迁移旧键 `Gun_UUID`）。枪械/配件显示 JSON 的 `paint` 字段提供表面（`mask`、`uv_repeat`、`lod_mask`、`region_labels`、`pbr`/`lod_pbr`、`bases`）与配方（`channels`、`switch_pbr`、`base`），缺失时回退 `paint_defaults/<guns|attachments>/<path>.json`；受资源限制不新增 shader 贴图，仅替换枪械与已安装配件的普通/LOD 贴图；光影包启用时 F32 会注册涂装 PBR 加载器提供合成法线/高光或 `_n`/`_s` 伴随贴图（独立配件物品不应用涂装 PBR）。详见 [Iris / 光影兼容](https://github.com/XColorful/CGC-Mixin-Overrider/wiki/Iris-compatibility)。
- 动画时间修饰：`ReloadTimeModifier` / `AimTimeModifier` / `BoltSpeedModifier` / `DrawSpeedModifier`（枪械 `Extras` × 玩家扩展数据）除了驱动默认换弹/瞄准/拉栓/切枪流程外，还会按状态机动画名（含 `reload` / `aim` 或 `ads` / `bolt` / `draw`）缩放对应 CGC 动画运行器速度（倍率 `1 / modifier`）；`sub_` 下挂动画前缀与 F24 动画重定向 `GunContextManager.getRedirect` 在状态机 `runAnimation` 时应用，下挂模式下的常态/移动/近战/滑铲等旁路动画不添加前缀。
- 状态机脚本 API：`GunAnimStateContext` 可直接调用 `getPlayerScoreInt` / `getPlayerScoreFloat` / `getPlayerScoreString`，返回值复用 F11/F30 计分板与变量读取。
- 动态音效：CGC 枪声/动画声统一入口 `SoundPlayManager#playClientSound` 支持自定义声音替换（含下挂主枪声音回退规则）；服务端可通过 F25 `DynamicSoundService` 与 `S2CMessageDynamicSound`（1025）向客户端播放分组动态音效，按组限制最多 8 个实例并按距离衰减，停止组或断开连接时清理。
- 默认状态机替换：`enableDefaultStateMachineReplacement` 开启时，默认枪包状态机脚本可由 `config/cgcmoverrider/default_state_machine.lua`、资源包 `cgcmoverrider:default_state_machine` 或显式 API 替换；均缺失或无效时记录警告并回退原脚本。

## 索引元数据

枪械索引、配件索引与弹药索引支持以下顶层字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `hidden` / `hide_in_game` | 布尔 | 从创造模式物品栏与 JEI 中隐藏（沿用 CGC 已有字段） |
| `misc` | 布尔 | 归类为杂项物品（枪械/配件从原分类页移至杂项页） |
| `preview` | 布尔 | 启用物品预览（F27 已接入界面渲染） |
| `preview_scale` | 小数 | 预览缩放，枪械默认 `40`、弹药默认 `30` |
| `preview_offset_x` / `preview_offset_y` / `preview_offset_z` | 小数 | 预览偏移 |
| `preview_title` | 字符串 | 预览标题 |
| `preview_detail` | 字符串 | 预览详情 |
| `tooltip_hide_flags` | 字符串数组 | 需要隐藏的 Tooltip 项 |

### 物品元数据与模块配件

- `hidden` / `hide_in_game` 继续沿用 CGC 既有逻辑从创造模式物品栏与 JEI 隐藏。
- `misc: true` 的枪械与配件不再显示于 CGC 对应分类创造页，改为显示在新增的 `cgcmoverrider:misc`（杂项）创造页；按 `slot_sort` 排序，枪械以首个开火模式与默认弹匣构建，隐藏物品不显示。弹药索引的 `misc` 目前不消费（上游没有弹药杂项页），`hidden` 仍由 CGC 隐藏。
- 配件支持 `category: "module"`：`MODULE` 分类追加在 CGC `AttachmentCategory` 末尾（`NONE` 之后），可用于索引解析、`allow_attachment_types` 与 `attachment_module` NBT 键；`cgcmoverrider:module`（模块）创造页收集未隐藏、未 misc 的模块配件。
- 模块配件安装关系沿用 CGC 的 `allow_attachment_types`（需包含 `"module"`）及 `attachment_tags` / `gun_attachments` modtags；上游 `gunpack_allow_attachments.json` 未单独移植。改装界面模块槽位复用未知配件图标，可选配件列表对齐已修正；安装弹匣卸载弹药沿用 CGC 现有行为。
- 枪械索引 `tooltip_hide_flags` 可填写 CGC 枪械 Tooltip 部分名（`description`、`state_info`、`base_info`、`enchantment_info`、`guide_tip`、`detail_info`，大小写不敏感），对应部分会从枪械 Tooltip 隐藏；未知项忽略。配件/弹药 Tooltip 暂不支持该字段。
- `preview: true` 的枪械、配件或弹药在容器界面悬停槽位时，于界面左侧显示预览面板：按 `preview_scale` 缩放、`preview_offset_x/y/z` 偏移渲染旋转模型，并显示 `preview_title` / `preview_detail`（支持 JSON Component 或翻译键，缺失时显示占位文本）；面板使用纯色绘制，不包含额外贴图资产。

# English
> wiki version: `0.0.0`.14

This mod additionally parses the following extension fields on top of CGC's gunpack data format. They are transmitted between server and client through CGC resource sync. The behavior of `shield`, `aim_shake`, `durability`, gun NBT attribute modifiers and behavior switches, extra ammo types and switching (`ammo_types`), under-barrel guns (`under_barrel`), bullet `extras` (penetration, deflection, proximity fuze, bullet holes, explosion delay and hook), missiles (`missile`), static texture overrides and animation/sound hooks, flashlight (`flashlight`), scope advanced rendering (`advanced_rendering`/`night_vision`/`thermal_imaging`/`monochrome`), paint (`paint`), and the index metadata `misc` / `tooltip_hide_flags` / `preview` / `module` categorization and preview behavior is active now (see "Active extension behavior" and "Item metadata and module attachment"); other fields take effect as the remaining features are ported.

Fields with a wrong type log a `[cgcmoverrider] Malformed extras field ...` warning and fall back to their defaults; other fields and the whole pack still load. The original JSON is preserved and sent back as-is through resource sync.

## `extras` in data files

Gun data (`GunData`), attachment data (`AttachmentData`) and bullet data (`_BulletData`) may contain an `extras` object.

### Gun `extras`

| Field | Type | Default | Description |
| --- | --- | --- | --- |
| `switch_ammo_condition` | `none` / `not_full` / `empty` | `none` | Condition required to switch ammo |
| `ammo_types` | object array | none | Extra ammo types; entries described under "extra ammo" |
| `under_barrel` | object | none | Under-barrel gun configuration |
| `apply_builtin_attachments_modifiers` | boolean | CGC default (`true`) when omitted | Apply built-in attachment modifiers; explicitly `false` skips them |
| `durability` | int | `0` | Gun maximum durability (`0` means unlimited) |
| `damage_probability` | number | `1.0` | Probability each shot damages durability (`0` never, `1` always) |
| `show_vanilla_damage_bar` | boolean | `false` | Show vanilla durability bar (only when damaged) |
| `remove_on_damaged` | boolean | `false` | Remove from main hand when broken |
| `remove_delay` | int | `0` | Delay before removal (ticks) |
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

> Only inline entries are supported for now; external `AMMO_DATA` / `RESISTANCE_TABLE_DATA` files referenced through `reference` are not wired yet (entries whose `ammo_id` cannot be resolved are skipped).

## Active extension behavior

### Aim shake `aim_shake`

- While aiming with a main-hand gun that has `aim_shake`, the camera shakes continuously according to `amplitude_y_rot`, `amplitude_x_rot`, `frequency_hz`, `randomness`, `dynamic_phase_offset`, `phase_offset_y_rot`, `phase_offset_x_rot` and `delay`; it stops immediately when aiming ends or the item is switched.
- Shake only offsets camera angles and does not change the actual shooting direction, staying compatible with CGC recoil, zeroing and shader camera events.
- Float keys `AimShakeXModifier`, `AimShakeYModifier` and `AimShakeFrequencyModifier` (default `1.0`) in the gun item's `Extras` compound tag and in the player extras data scale the corresponding amplitude/frequency by `gun value × player value`.

### Gun shield `shield`

- `blocking_condition`: `when_aiming` (fully aiming), `when_not_aiming` (not aiming and aiming progress is 0), `always`.
- The attack direction must fall inside the frontal `blocking_angle` (default `90` degrees). `blocking_power` is the power limit and can be overridden by the float key `OverrideBlockingPower` in the gun's `Extras`. On gun projectiles, the bullet's current remaining `extras.penetration` (reduced and decayed after penetrating blocks) is compared against the limit: below it blocks, at or above it does not block.
- Each block adds `base_durability_damage + extra_durability_damage_on_blocked` (when the blocking factor is greater than 0) to the gun's `Extras.DurabilityDamage`. When `extras.durability` is greater than 0 and `DurabilityDamage` reaches it, the shield stops working (`durability` of `0` means unlimited durability).
- Striking a blocking shield in melee with an axe (when `can_be_disabled_by_axes` is true) puts the gun on a `cooldown`-tick item cooldown during which it cannot block; projectile hits do not trigger this cooldown.

### Flashlight `flashlight`

- Enabled when an attachment's `extras.flashlight.enable` is true and the gun's `Extras.Flashlight` state is on (defaulting to server `defaultFlashlightState` when absent); the first enabled attachment flashlight configuration is used and rendered at the attachment model's `flashlight` locator node.
- The client draws a lamp glow and segmented translucent cone with CGC's existing additive render type (visual length capped at 32 blocks), plus a screen glare overlay for third-person views; skipped when `enableRenderFunc` is off or during the Iris shadow pass.
- No shader/texture assets are added; upstream depth-FBO/post-process occluded volumetrics, real scene lighting, and Embeddium/Iris pipelines are not implemented; shader compatibility keeps capability probes and degradation interfaces only; see [Iris compatibility](https://github.com/XColorful/CGC-Mixin-Overrider/wiki/Iris-compatibility#English) and the branch record for details.
- Toggling writes `Extras.Flashlight` and triggers `ON_SWITCH_FLASHLIGHT`; key/command usage is documented in [Server commands](https://github.com/XColorful/CGC-Mixin-Overrider/wiki/Server-commands#English).

### Scope advanced rendering `advanced_rendering`

- When `advanced_rendering` is absent it falls back to client `enableAdvancedRenderingByDefault`; `night_vision`, `thermal_imaging`, and `monochrome` are read from the installed/built-in SCOPE attachment.
- Gun NBT `Extras.OverrideNightVision`, `OverrideThermalImaging`, and `OverrideMonochrome` take precedence over attachment config; all are disabled when `enableRenderFunc` is off.
- Active only while aiming with a scope attachment whose scope is enabled, in first person, GUI visible, not spectator/sleeping, and camera on the local player. Without post-process shaders, a circular translucent screen tint approximates the effect (purple-blue thermal, green night vision, gray monochrome) and does not truly desaturate or map thermal scene data; see the branch record for `ScopeLensComposition`/`ScopeManager` state tracking.

### Gun durability `durability`

- Durability is enabled when `durability > 0`. Current durability damage is stored in the item NBT key `Extras.DurabilityDamage` (default `0`); `durability` of `0` means unlimited durability and no damage is accumulated.
- Each shot that succeeds through CGC's default firing flow rolls `damage_probability` (default `1.0`) and adds 1 durability damage on success. Once durability damage reaches `durability`, the gun is broken and cannot fire (firing events are cancelled and the default fire flow is blocked, including remaining burst shots). Durability damage from F07 shield blocking shares the same durability and broken checks.
- The vanilla durability bar is shown when `show_vanilla_damage_bar: true`, `durability > 0` and `DurabilityDamage > 0`; its width is `round(13 - DurabilityDamage * 13 / durability)` and its color shifts from green to red with remaining durability.
- Every gun item with `durability > 0` appends a gray remaining-durability tooltip line `Durability: remaining / max` (Chinese `耐久：剩余 / 上限`), independent of `show_vanilla_damage_bar`.
- With `remove_on_damaged: true`, holding a broken gun in the main hand consumes 1 gun item after `remove_delay` ticks (default `0`) on the server; pending removal tasks are cancelled when the player logs out or the server stops.
- Durability changes are published on the Overrider internal event bus as `GunDurabilityEvent` (`ON_GUN_DAMAGED` / `ON_GUN_BROKEN` / `ON_GUN_REMOVED`) for future skill integration. No new configuration options are added.

### Gun NBT attribute modifiers and behavior switches

- The gun item's `Extras` compound tag and the player extras data support float multiplier keys with the same names; the final effect is `gun value × player value` (default `1.0`):
  - `RPMModifier`: scales gun fire rate (modifier cache, clamped to `1–1200`).
  - `AimTimeModifier`: scales aim time (modifier cache ADS value).
  - `ReloadTimeModifier` / `BoltSpeedModifier`: scale the stages of the default reload/bolt timing; custom reload/bolt scripts can read these multipliers through the [Gun script API](https://github.com/XColorful/CGC-Mixin-Overrider/wiki/Gun-script-API#English).
  - `DrawSpeedModifier`: scales server-side draw cooldown and put-away time.
  - `JumpSpreadModifier`: multiplied with the base `extras.jump_spread_modifier` for airborne spread (not on ground, swimming, elytra flying, riding or climbing).
  - `RecoilModifier` and `SpreadModifier` prefixed with `Stand` / `Move` / `Sneak` / `Lie` / `Aim` / `All`: scale recoil and spread per shoot state; CGC prone maps to `Lie`, `RIDE`/`LEVITATE` and unconfigured state keys fall back to the `All` key.
- Behavior switches:
  - `disable_scroll_on_aim`: blocks mouse scrolling while aiming (preventing simultaneous scope/hotbar switching).
  - `only_bolt_on_release`: does not auto-bolt while the shoot key is held; bolts after release.
  - `block_aim_while_reloading`: blocks aiming while reloading; an explicit gun value overrides the server `defaultBlockAimWhileReloading`; enforced on both client and server.
  - `jump_spread_modifier`: extra airborne spread multiplier, multiplied with the NBT `JumpSpreadModifier`.
  - `apply_builtin_attachments_modifiers`: explicit `false` skips CGC built-in attachment modifier application; keeping it omitted preserves the CGC default (applied).

### Extra ammo types and switching (`ammo_types`)

- Selectable ammo types are the base ammo (`ammo_id` of an `extras.ammo_types` entry with `override_gun_base_ammo: true`, otherwise the gun's default ammo) plus deduplicated entries from the gun's and installed/built-in attachments' `extras.ammo_types` that are not `inherit`, not hidden (`hide` or `override_gun_base_ammo` count as hidden), and have a non-empty `ammo_id`; external `reference` is not wired yet.
- `switch_ammo_condition` takes the highest priority across the gun and its installed/built-in attachments: `not_full` requires the current magazine not to be full, `empty` requires an empty magazine (and no chambered barrel round for closed-bolt guns), and `none` imposes no restriction. Switching is rejected without a main-hand gun, while reloading/bolting, when the target ammo is invalid or already active, or (outside creative) when no stock is available; creative mode skips the stock check.
- Press `K` by default (`key.cgcmoverrider.switch_ammo`, configurable in key bindings) to open the radial ammo selection screen; move the mouse to highlight a sector and left-click or press `K` again to confirm and send the switch request. After a successful switch the server sends the S2C state, and the client triggers one CGC draw/animation refresh once the main-hand NBT reflects the target ammo.
- Stock counts ammo boxes and matching ammo in the inventory (following CGC infinite-feed settings); the All Type Creative Ammo Box counts as available for every ammo type. Outside creative mode, or with the All Type Creative Ammo Box and `returnAmmoAllTypeCreativeAmmoBox: true`, CGC unloading returns old ammo and clears the old magazine; the old chambered barrel round of closed-bolt guns is returned to the inventory when outside creative and returning. Switching in creative mode fills the new magazine and adds 1 barrel round when needed (differs from upstream clearing the magazine, because CGC still consumes magazine ammo in creative and switching would otherwise leave the gun unable to fire).
- The current ammo type is stored in `Extras.ExtraAmmo` (removed when it equals the default ammo) and applies to ammo matching, reserve limits, reload/unload/drop, projectile data and count, and gun sound distance/silencing; `Extras.OverrideBulletAmount` greater than 0 overrides the per-shot projectile count.
- Gun tooltip extensions: the ammo name/icon follows `Extras.ExtraAmmo`, and base info shows current damage, projectile count (overridden by `Extras.OverrideBulletAmount`), bullet speed, penetration, and fire aspect; `Extras.HideAmmoCount` (boolean) hides the ammo count and `Extras.OverrideAmmoCount` (integer, `< 0` clears) overrides the displayed count (NORMAL mode keeps the `/limit` suffix). Attachment tooltips show `extras.ammo_types` and `switch_ammo_condition`; ammo tooltips show count, level, max stack, and infinite-feed/all-type status.
- `hidden_attachment`, `trigger_base_ammo_reload_event`, `auto_model_control`, and `change_model_delay` are currently only parsed and written to `GunAmmoSwitchEvent`; they do not drive automatic attachment changes, base-ammo reload events, or client model switching/delay. The event is available for future skill integration.

### Under-barrel gun (`under_barrel`)

- Under-barrel configuration is resolved in the order "installed grip attachment -> built-in grip attachment of the gun -> the gun itself"; it is valid when the gun resource named by `gun` exists. `gun_display_namespace` / `gun_display_prefix` (default `sub_`) produce the under-barrel display resource ID; the client falls back to the original main-gun display when that resource is missing.
- Press `I` (`key.cgcmoverrider.switch_under_barrel`) with a main-hand gun that has an under-barrel, or use `/cgcmoverrider gun underbarrel on|off|toggle`, to switch between the main gun and under-barrel; switching is rejected while reloading/bolting or when no valid under-barrel exists. Switching cancels aiming and resets shooter action properties.
- While the under-barrel is active, CGC reads and writes of gun location/display location, magazine and barrel ammo, fire mode, heat/overheat/attachment locks, laser color, tooltip mask, dummy ammo, ammo mode, gun experience, attachment install/remove, and attachment custom data are all routed to the under-barrel gun. This state is stored in the item NBT `Extras.UnderBarrelRoot`, while the main gun state stays in the original item root tag; `Extras.UsingUnderBarrel` selects between them. Initialization keeps a valid existing `fire_mode`, otherwise it uses the default/first available fire mode.
- Under-barrel ammo, reload, firing, recoil, etc. automatically use the under-barrel `GunData` through CGC's existing action flow; F03 ammo resolution and switching also read the currently active gun.
- With `ignore_silencer: true`, entering the under-barrel restores the normal gun sound distance from the gun's sound data and turns silencing off; `animation_lock_time` (seconds) is sent to the client when entering the under-barrel, during which the local player cannot aim/fire/charge/reload/bolt/toggle zoom/switch fire mode and any active aim is cancelled.
- The client uses the under-barrel appearance by switching the gun display location; dedicated draw fade-out, muzzle flash, or independent model effects are not implemented. Removing the grip does not automatically clean existing under-barrel state; `animation_lock_time` has no matching server action lock; a missing `manager_group` in `UnderBarrelRoot` falls back to the default manager group. `UnderBarrelSwitchEvent` is published for future skill integration.

### Bullet ballistics and hit effects (`extras`)

- Block resistance is resolved first from the bullet's inline `extras.block_table.table` entries, then from the server config `blockResistanceTable` global entries; keys accept block IDs or `#`-prefixed block tags. Blocks without a matching resistance entry keep CGC's default block hit flow.
- When `penetration` is sufficient (≥ the block's `resistance`), the cancelable `ON_BULLET_PENETRATE` event fires and the resistance is consumed. With `penetration_decay: true`, speed (stopping below a small threshold) and subsequent damage are scaled by remaining / initial penetration. If the block's `destroyable` is true and destruction is allowed, the block is destroyed directly (`shouldDestroyBlock: false` only allows inline entries with `bypass_global_destroy_limit: true`); otherwise `show_particle` controls the penetration particles and `render_penetration_bullet_hole` controls penetration bullet holes (including the reverse exit hole).
- When `penetration` is insufficient but the block is `destroyable` and destruction is allowed, `penetration / resistance` is added to F29 break progress. Once progress reaches 1, the block breaks and the remaining damage continues penetrating. The `accumulate_damage` field is parsed, but bullet flow currently always accumulates progress, matching upstream.
- Deflection: when the block is `deflectable`, the bullet has `deflection: true` and has not exceeded `max_deflection_count`, and the incidence angle is at least `min_incidence_angle`, velocity is reflected (times `deflection_speed_factor`), subsequent damage is multiplied by `deflection_damage_factor`, the deflection count increments, and the cancelable `ON_BULLET_DEFLECT` event fires; `render_deflection_bullet_hole` controls deflection bullet holes.
- Proximity fuze: when the bullet has `proximity_fuze_range > 0` and CGC explosion data enables exploding, and `proximity_fuze_arming_ticks` / `proximity_fuze_arming_distance` (taking the larger value with `missile` fields of the same names) are satisfied while speed is at least `proximity_fuze_min_speed`, nearby entities along the current tick's clipped segment are injected as hit targets; it does not apply before arming or without enabled explosion data.
- With `start_explosion_delay_on_impact: true`, fuse timeout explosions wait until the bullet has hit an entity or block; the bullet does not explode in mid-air before impact.
- `render_normal_bullet_hole` controls normal bullet holes. Bullet explosion damage fires cancelable `ON_BULLET_EXPLOSION_HURT` with modifiable damage, and a kill caused by explosion damage fires `ON_BULLET_EXPLOSION_KILL`. Bullet spawn and discard fire `ON_BULLET_SPAWN` and `ON_BULLET_DISCARD`. All of these events are posted on the Overrider event bus as `BulletEvent` (`BulletTriggerType`).

### Visual block break progress

- When bullets accumulate damage on a destroyable block, the server syncs crack stages 0–9 to players tracking the chunk using the vanilla block destruction progress protocol; no custom network message is added.
- Reaching full progress breaks the block and clears its progress; progress untouched for more than 100 ticks is checked every 50 ticks and cleared; all progress is cleared when the server stops. Progress is not persisted and starts from zero after rejoining or restarting the server.
- With `shouldDestroyBlock: false`, progress is not accumulated and blocks are not destroyed (except inline resistance entries with `bypass_global_destroy_limit: true`).

### Hook projectile `hook`

- A bullet with `extras.hook.is_hook: true` becomes a hook. On an entity hit, CGC's normal hit damage is cancelled and the bullet is discarded; a link is created according to `type` (`pulling` pulls the target toward the shooter, `chasing` pulls the shooter toward the target, `converging` pulls both toward each other with half force). On a block hit, `chasing` / `converging` create a block anchor link and pull the shooter toward the hit point while `pulling` does not create a block link; the bullet is discarded and the default block hit is cancelled as well.
- Links update every server tick and detach when distance exceeds `max_length`, line of sight is blocked by blocks, the target dies/is removed/changes dimension, the shooter touches the target (target bounding box inflated by 2 blocks intersecting the shooter), the anchor block becomes air/liquid, or the link is released. `force` controls pull strength; `acceleration` is kept in sync but is not consumed by the current pull calculation.
- Link attach/detach is synced through an S2C message to nearby players and the shooter, and clients draw a rope and a wireframe hook head. The rope starts at the entity rope-hold position (not the first-person gun muzzle), and ropes for in-flight bullets are not drawn.
- Attach/detach events are published on the Overrider event bus as `HookEvent` (`HookTriggerType`: `ON_HOOK_ATTACH_ENTITY` / `ON_HOOK_ATTACH_BLOCK` / `ON_HOOK_DETACH_ENTITY` / `ON_HOOK_DETACH_BLOCK`) for future skill subscriptions.
- `run_lock` / `jump_lock` / `reload_lock` / `inspect_lock` / `move_lock` / `inventory_lock` are synced with the link data; wiring the hook lock fields to actions/action locks is still pending. Release entry points are server `HookManager.release` and client `ClientHookManager.requestRelease()`; no key binding is assigned yet.

### Missile `missile`

- A bullet with `extras.missile.is_missile: true` becomes a guided missile: `guidance_type` supports `none`, `semi_active_laser` / `semi_active_laser_2` (the player's aimed lock-on target or look hit point), `active_radar` (every `radarCheckDelay` ticks, searches for the nearest `targetable_entity_types` target within `max_locking_distance` and `max_off_axis_angle_on_locking`), `tv` (steered by camera view, ignoring the locked target), and `drone` (steered by keyboard movement input); `targetable_entity_types` accepts entity IDs, `#` tags, and built-in conditions `any` / `otherteamplayers` / `offtheground` / `riding` / `isnotdragonparts`.
- Guidance starts `guidance_delay` ticks after launch and lasts `fuel` ticks; `max_speed`, `thrust`, and `acceleration_limit` control acceleration and turning. `flight_profile_type` selects the profile: `pure_pursuit`, `height_offset_pure_pursuit` (offset by `height_offset`), `proportional_navigation` (lead by `navigation_gain`), and `top_attack` (`climb_distance`, `ascent_angle`, `strike_angle`).
- Simple locking: while aiming, a target within `max_locking_distance` is locked and `locking_time` accumulates; after aiming ends the target is kept for `locking_remaining_time` ticks. With `is_simple_locking: false`, the skill locking target is used (F12 placeholder; resolved with conditions such as `otherteamplayers`). With `must_locking: true`, firing is blocked without a valid lock and an internal F15 `MISSILE_FIRE` lock is applied; TV/drone guidance also temporarily blocks firing and cancels a second shot during guidance.
- Jamming: every `ServerConfig.jammingCheckDelay` ticks, entities within `jammable_angle` / `max_jammable_distance` matching the global `ServerConfig.jammingEntities` or gun `extras.jamming_entities` rules (`entity_type_or_#tag,efficiency,radius`; global rules take precedence) are checked; occluded targets increase jamming probability, higher `guidance_stability` resists jamming, and a successful jam makes the missile turn toward the jamming entity.
- Gun item NBT overrides: `Extras.MissileFlightProfileType` (integer `0`–`3`; `-1` clears) overrides the flight profile for the next launch; `Extras.EnforcingSimpleLockMode` (boolean) forces simple locking (overriding `is_simple_locking`).
- Proximity fuze: when `proximity_fuze_range` / `proximity_fuze_arming_ticks` / `proximity_fuze_arming_distance` are armed and the missile closes on the target, CGC explosion is triggered (using the bullet `extras` explosion and `ON_BULLET_EXPLOSION_HURT` / `KILL` events); discarding or hitting a missile clears its runtime state and releases the TV/drone camera binding.
- TV/drone guidance follows the missile through the F17 remote camera, syncs position, velocity, and rotation limits via `S2CMessageMissileSync` (1023), and reuses the F24 `TVOverlay` for speed/height/compass (`tv_overlay_texture` is the background texture); `tv_rotation_lock` / `tv_rotation_clamp` / `tv_rotation_clamp_modifier` control camera view locking and deviation clamping. Full HUD sync for lock target/progress is not wired yet.

### Dynamic sound, animation, and texture extensions

- Static texture override: the item NBT key `Extras.OverrideTexture` is a resource location string; after the client verifies the resource exists, it overrides the gun's base display texture (inventory/first-person and base-model rendering in `GunItemRenderer`); separate LOD textures and the paint system are active, and static override takes precedence over paint.
- Paint: MODULE attachment paint state is stored in the attachment custom tag as `Extras.Paint{Version:2,Q:int[15]}` (`Q` holds H/S/V/pattern-mix and pattern-scale for R/G/B; `-1` means the recipe preset, otherwise `0..65535`; 12-element v1 arrays are read compatibly), and the gun instance UUID is stored in gun `Extras.GunUUID` (legacy `Gun_UUID` is migrated on read). The gun/attachment display JSON `paint` field defines the surface (`mask`, `uv_repeat`, `lod_mask`, `region_labels`, `pbr`/`lod_pbr`, `bases`) and recipe (`channels`, `switch_pbr`, `base`), falling back to `paint_defaults/<guns|attachments>/<path>.json` when absent. Under the no-new-assets restriction no shader textures are added; only gun and installed-attachment normal/LOD textures are replaced. When a shader pack is active, F32 registers paint PBR loaders providing composed normal/specular maps or `_n`/`_s` companion textures (standalone attachment items do not apply painted PBR maps). See [Iris compatibility](https://github.com/XColorful/CGC-Mixin-Overrider/wiki/Iris-compatibility#English).
- Animation time modifiers: `ReloadTimeModifier` / `AimTimeModifier` / `BoltSpeedModifier` / `DrawSpeedModifier` (`gun Extras × player extras`) drive the default reload/aim/bolt/draw flow and also scale the corresponding CGC animation runner speed by state-machine animation name (containing `reload` / `aim` or `ads` / `bolt` / `draw`; multiplier `1 / modifier`); the `sub_` under-barrel animation prefix and F24 animation redirect `GunContextManager.getRedirect` are applied in state-machine `runAnimation`, while under-barrel bypass animations (idle/movement/melee/slide, etc.) get no prefix.
- State-machine script API: `GunAnimStateContext` can call `getPlayerScoreInt` / `getPlayerScoreFloat` / `getPlayerScoreString` directly, reusing F11/F30 scoreboard and variable lookup.
- Dynamic sound: CGC's unified gun/animation sound entry `SoundPlayManager#playClientSound` supports custom sound replacement (including the under-barrel main-gun sound fallback rule); the server can play grouped dynamic sounds on the client through F25 `DynamicSoundService` and `S2CMessageDynamicSound` (1025), limited to 8 instances per group with distance attenuation, and clears them on group stop or disconnect.
- Default state machine replacement: when `enableDefaultStateMachineReplacement` is enabled, the default pack state machine script can be replaced by `config/cgcmoverrider/default_state_machine.lua`, the resource-pack script `cgcmoverrider:default_state_machine`, or an explicit API registration; when none is valid, a warning is logged and the original script is kept.

## Index metadata

Gun, attachment and ammo indexes support the following top-level fields:

| Field | Type | Description |
| --- | --- | --- |
| `hidden` / `hide_in_game` | boolean | Hide from creative inventory and JEI (existing CGC field) |
| `misc` | boolean | Categorize as a misc item (guns/attachments move from category tabs to the Misc tab) |
| `preview` | boolean | Enable item preview (UI rendering active since F27) |
| `preview_scale` | number | Preview scale; defaults to `40` for guns and `30` for ammo |
| `preview_offset_x` / `preview_offset_y` / `preview_offset_z` | number | Preview offset |
| `preview_title` | string | Preview title |
| `preview_detail` | string | Preview detail |
| `tooltip_hide_flags` | string array | Tooltip parts to hide |

### Item metadata and module attachment

- `hidden` / `hide_in_game` keeps using CGC's existing behavior to hide items from creative tabs and JEI.
- Guns and attachments with `misc: true` are removed from their CGC category creative tabs and shown in the new `cgcmoverrider:misc` (Misc) tab instead, sorted by `slot_sort`; guns are built with the first fire mode and default magazine, and hidden items are excluded. The ammo index `misc` field is parsed but not consumed (upstream has no ammo misc tab); `hidden` still hides ammo through CGC.
- Attachments support `category: "module"`: the `MODULE` category is appended to the end of CGC's `AttachmentCategory` (after `NONE`) and works with index parsing, `allow_attachment_types`, and the `attachment_module` NBT key; the `cgcmoverrider:module` (Module) tab lists non-hidden, non-misc module attachments.
- Module attachment installability uses CGC's existing `allow_attachment_types` (must include `"module"`) and `attachment_tags` / `gun_attachments` modtags; upstream `gunpack_allow_attachments.json` is not ported separately. The refit screen module slot reuses the unknown-attachment icon and its selectable attachment list is aligned; magazine-install ammo unloading keeps CGC's current behavior.
- Gun index `tooltip_hide_flags` accepts CGC gun tooltip part names (`description`, `state_info`, `base_info`, `enchantment_info`, `guide_tip`, `detail_info`, case-insensitive) and hides those parts from the gun tooltip; unknown flags are ignored. Attachment/ammo tooltips do not support this field yet.
- Guns, attachments, or ammo with `preview: true` show a preview panel on the left side of container screens while hovering a slot: the model rotates using `preview_scale` and `preview_offset_x/y/z`, with `preview_title` / `preview_detail` (JSON Component or translation key; placeholder text when missing). The panel uses solid-color drawing and bundles no extra texture assets.
