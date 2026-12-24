[English](#English)

# 配置项
> wiki 版本：`0.0.0`.6

首次启动后 Forge 会按模组 ID 生成配置文件：

- 服务端：`config/cgcmoverrider-server.toml`
- 客户端：`config/cgcmoverrider-client.toml`

部分配置项对应尚未迁移的功能，当前仅保存配置值，对应行为会随功能接入生效。

## 服务端配置

### Bullet Settings

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `shouldDestroyBlock` | 布尔 | `true` | 配置抗性表后允许子弹破坏方块 |
| `blockResistanceTable` | 字符串列表 | 空 | 子弹全局方块抗性表（`bullet: block_table`） |

`blockResistanceTable` 每行格式为 `键,resistance,destroyable,showParticle,accumulateDamage,deflectable`（6 个逗号分隔字段；键可为方块 ID 或 `#` 开头的方块标签；条目内空格会被去除；非法条目会输出日志警告并忽略）。自 F08 起 `shouldDestroyBlock` 与 `blockResistanceTable` 均已生效。

### Missile Settings

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `jammingCheckDelay` | 整数（≥0） | `20` | 每隔 X tick 检查导弹干扰 |
| `jammingEntities` | 字符串列表 | 空 | 导弹干扰实体表 |
| `radarCheckDelay` | 整数（≥0） | `5` | 每隔 X tick 检查导弹主动雷达目标 |

### Other Settings

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `rayTraceDistance` | 整数 | `128` | 默认最大射线追踪距离 |
| `defaultLaserState` | 布尔 | `false` | 默认开启激光指示器 |
| `defaultBlockAimWhileReloading` | 布尔 | `false` | 换弹时默认禁止瞄准；枪械 `extras.block_aim_while_reloading` 可覆盖；通过 S2CConfig 在登录、重生、切换维度及服务端配置重载时下发客户端 |
| `returnAmmoAllTypeCreativeAmmoBox` | 布尔 | `false` | 使用全类型创造弹药箱切换弹种时是否归还原弹药（自 F03 起生效） |

## 客户端配置

### Visual Settings

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `enableRenderFunc` | 布尔 | `true` | 启用自定义渲染功能 |
| `enableAdvancedRenderingByDefault` | 布尔 | `false` | 默认启用高级渲染（配件 `advanced_rendering`） |
| `defaultFovControl` | 布尔 | `true` | 对默认高级渲染的瞄具应用模型 FOV 缩放 |
| `hudAmmoFadeOut` | 整数（ms） | `0` | 弹药 HUD 淡出延迟（自 F24 起生效，`0` 表示不淡出） |
| `enableAdvancedBeamRendering` | 布尔 | `true` | 启用高级光束渲染 |
| `showOverheatBarByDefault` | 布尔 | `true` | 默认显示过热条（枪械 `extras.show_overheat_bar` 可覆盖；自 F24 起生效） |
| `coplanarFaceSeparation` | 小数（0–0.1） | `0.002` | 模型共面重叠面分离深度（模型像素），下次资源重载生效 |
| `coplanarFaceSeparationNamespaces` | 字符串列表 | `["tacz"]` | 参与共面分离的模型命名空间（精确匹配），空列表表示全部禁用 |

### Other Settings

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `enableModsCompatibilityCheck` | 布尔 | `true` | 加入时显示兼容性提示 |

### PreLoad Settings

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `enableDefaultStateMachineReplacement` | 布尔 | `false` | 替换默认枪包的默认状态机 lua 脚本 |

### Paint Editor Settings

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `paintEditorStyle` | 枚举 `WORKSHOP` / `TACZ` | `WORKSHOP` | 涂装编辑器风格 |
| `paintEditorLayout` | 枚举 `LEFT` / `RIGHT` | `LEFT` | 涂装编辑器布局 |

### Scope Shader Settings

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `enableScopeShaderFlickerFix` | 布尔 | `true` | 主视图与放大瞄具使用独立 shader 历史以减少闪烁；需要重启生效 |
| `preloadScopeShaderResources` | 布尔 | `true` | 进入世界或维度时预加载瞄具 shader；需要重启生效 |

## 运行时配置

客户端运行时配置不落盘：`defaultBlockAimWhileReloading` 由服务端通过 S2CConfig 同步，退出世界/断开连接时重置为 `false`。

## 待接入功能说明

- 客户端视觉/涂装/瞄具/预加载配置的消费逻辑随 F20（涂装）、F22（手电筒）、F23（瞄具夜视/热成像/单色）、F25（动态音效/状态机）、F26（模型渲染增强）接入。
- 服务端导弹干扰/雷达、激光等配置的消费逻辑随 F09/F15 等功能接入；`defaultBlockAimWhileReloading` 已随 F11 生效，`returnAmmoAllTypeCreativeAmmoBox` 已随 F03 生效。

# English
> wiki version: `0.0.0`.6

After the first launch Forge generates config files from the mod ID:

- Server: `config/cgcmoverrider-server.toml`
- Client: `config/cgcmoverrider-client.toml`

Some options correspond to features that have not been ported yet; they currently only store values, and their behavior will take effect as those features are ported.

## Server config

### Bullet Settings

| Option | Type | Default | Description |
| --- | --- | --- | --- |
| `shouldDestroyBlock` | boolean | `true` | Allow bullets to destroy blocks when a resistance table is configured |
| `blockResistanceTable` | string list | empty | Global block resistance table for bullets (`bullet: block_table`) |

Each `blockResistanceTable` line has the format `key,resistance,destroyable,showParticle,accumulateDamage,deflectable` (6 comma-separated fields; the key is a block ID or a `#`-prefixed block tag; spaces are stripped; invalid entries are ignored with a warning log). Both `shouldDestroyBlock` and `blockResistanceTable` are active since F08.

### Missile Settings

| Option | Type | Default | Description |
| --- | --- | --- | --- |
| `jammingCheckDelay` | int (≥0) | `20` | Check missile jamming every X ticks |
| `jammingEntities` | string list | empty | Missile jamming entity table |
| `radarCheckDelay` | int (≥0) | `5` | Check missile active radar targets every X ticks |

### Other Settings

| Option | Type | Default | Description |
| --- | --- | --- | --- |
| `rayTraceDistance` | int | `128` | Default maximum raytrace distance |
| `defaultLaserState` | boolean | `false` | Enable laser by default |
| `defaultBlockAimWhileReloading` | boolean | `false` | Block aiming while reloading by default; overridden by gun `extras.block_aim_while_reloading`; sent to the client via S2CConfig on login, respawn, dimension change, and server config reload |
| `returnAmmoAllTypeCreativeAmmoBox` | boolean | `false` | Return the original ammo when switching ammo types while the ammo source is the All Type Creative Ammo Box (active since F03) |

## Client config

### Visual Settings

| Option | Type | Default | Description |
| --- | --- | --- | --- |
| `enableRenderFunc` | boolean | `true` | Enable custom rendering functions |
| `enableAdvancedRenderingByDefault` | boolean | `false` | Enable advanced rendering by default (attachment `advanced_rendering`) |
| `defaultFovControl` | boolean | `true` | Apply model FOV scaling to scopes enabled by the default advanced rendering setting |
| `hudAmmoFadeOut` | int (ms) | `0` | Ammo HUD fadeout delay (active since F24; `0` disables fading) |
| `enableAdvancedBeamRendering` | boolean | `true` | Enable advanced beam rendering |
| `showOverheatBarByDefault` | boolean | `true` | Show overheat bar by default (overridden by gun `extras.show_overheat_bar`; active since F24) |
| `coplanarFaceSeparation` | double (0–0.1) | `0.002` | Depth gap in model pixels for overlapping flush faces; takes effect on next resource reload |
| `coplanarFaceSeparationNamespaces` | string list | `["tacz"]` | Model namespaces eligible for coplanar face separation (exact matches); empty list disables it for all models |

### Other Settings

| Option | Type | Default | Description |
| --- | --- | --- | --- |
| `enableModsCompatibilityCheck` | boolean | `true` | Show compatibility message on join |

### PreLoad Settings

| Option | Type | Default | Description |
| --- | --- | --- | --- |
| `enableDefaultStateMachineReplacement` | boolean | `false` | Replace the default pack's default state machine lua script |

### Paint Editor Settings

| Option | Type | Default | Description |
| --- | --- | --- | --- |
| `paintEditorStyle` | enum `WORKSHOP` / `TACZ` | `WORKSHOP` | Paint editor style |
| `paintEditorLayout` | enum `LEFT` / `RIGHT` | `LEFT` | Paint editor layout |

### Scope Shader Settings

| Option | Type | Default | Description |
| --- | --- | --- | --- |
| `enableScopeShaderFlickerFix` | boolean | `true` | Keep separate shader histories for the main view and magnified scopes to reduce flickering; requires restart |
| `preloadScopeShaderResources` | boolean | `true` | Preload scope shaders on world/dimension entry; requires restart |

## Runtime config

Client runtime config is not written to disk: `defaultBlockAimWhileReloading` is synchronized from the server via S2CConfig and resets to `false` when leaving the world/disconnecting.

## Pending features

- Client visual/paint/scope/preload options are consumed as F20 (paint), F22 (flashlight), F23 (scope night vision/thermal/monochrome), F25 (dynamic sound/state machine), and F26 (model render enhancements) are ported.
- Server missile jamming/radar and laser options are consumed as F09/F15 and related features are ported; `defaultBlockAimWhileReloading` is active since F11 and `returnAmmoAllTypeCreativeAmmoBox` is active since F03.
