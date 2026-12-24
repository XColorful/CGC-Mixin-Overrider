[English](#English)

# 配置项
> wiki 版本：`0.0.0`.11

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
| `jammingCheckDelay` | 整数（≥0） | `20` | 每隔 X tick 检查导弹干扰（自 F09 起生效） |
| `jammingEntities` | 字符串列表 | 空 | 导弹全局干扰实体表（自 F09 起生效） |
| `radarCheckDelay` | 整数（≥0） | `5` | 每隔 X tick 检查导弹主动雷达目标（自 F09 起生效） |

`jammingEntities` 每行格式为 `实体类型或#标签,efficiency,radius`（逗号分隔，空格会被去除；`efficiency` 与 `radius` 为非负小数）。全局规则优先于枪械 `extras.jamming_entities`，非法行会被忽略。

### Other Settings

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `rayTraceDistance` | 整数 | `128` | 默认最大射线追踪距离 |
| `defaultLaserState` | 布尔 | `false` | 默认开启激光指示器 |
| `defaultFlashlightState` | 布尔 | `false` | 未写入 `Extras.Flashlight` 时的默认手电筒开关（自 F22 起生效） |
| `enablePaintSystem` | 布尔 | `true` | 允许客户端提交 MODULE 配件涂装更新（服务端校验开关，经 S2CConfig 同步客户端；自 F20 起生效） |
| `enableSurfaceSystem` | 布尔 | `true` | 允许屏幕相机覆盖/技能动作并通过 S2CConfig 下发（自 F21 起生效；关闭时客户端屏幕画面渲染/HUD Feed 也停用） |
| `defaultBlockAimWhileReloading` | 布尔 | `false` | 换弹时默认禁止瞄准；枪械 `extras.block_aim_while_reloading` 可覆盖；通过 S2CConfig 在登录、重生、切换维度及服务端配置重载时下发客户端 |
| `returnAmmoAllTypeCreativeAmmoBox` | 布尔 | `false` | 使用全类型创造弹药箱切换弹种时是否归还原弹药（自 F03 起生效） |

## 客户端配置

### Visual Settings

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `enableRenderFunc` | 布尔 | `true` | 启用自定义渲染功能；作为高级光束、枪口焰/弹壳/弹药渲染扩展与渲染钩子的总开关，同时控制 F22 手电筒与 F23 瞄具高级渲染（自 F25 起同时作为登录提示条件） |
| `enableAdvancedRenderingByDefault` | 布尔 | `false` | 默认启用高级渲染（配件 `advanced_rendering` 为空时的回退值；自 F23 起生效） |
| `defaultFovControl` | 布尔 | `true` | 对默认高级渲染的瞄具应用模型 FOV 缩放 |
| `hudAmmoFadeOut` | 整数（ms） | `0` | 弹药 HUD 淡出延迟（自 F24 起生效，`0` 表示不淡出） |
| `enableAdvancedBeamRendering` | 布尔 | `true` | 启用高级光束渲染（自 F26 起控制 `BeamRendererOverride`，需同时开启 `enableRenderFunc`） |
| `showOverheatBarByDefault` | 布尔 | `true` | 默认显示过热条（枪械 `extras.show_overheat_bar` 可覆盖；自 F24 起生效） |
| `coplanarFaceSeparation` | 小数（0–0.1） | `0.002` | 模型共面重叠面分离深度（模型像素），下次资源重载生效（自 F26 起生效） |
| `coplanarFaceSeparationNamespaces` | 字符串列表 | `["tacz"]` | 参与共面分离的模型命名空间（精确匹配），空列表表示全部禁用（自 F26 起生效） |

### Other Settings

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `enableModsCompatibilityCheck` | 布尔 | `true` | 加入时显示兼容性提示（自 F25 起检测 `tacztweaks` 3.0 及以上版本） |

`enableRenderFunc: false` 时，玩家登录后会收到高级渲染已关闭的提示；`enableModsCompatibilityCheck: true` 且检测到不兼容的 `tacztweaks`（主版本 ≥3）时，登录后提示降级相关模组版本。

### PreLoad Settings

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `enableDefaultStateMachineReplacement` | 布尔 | `false` | 替换默认枪包的默认状态机 lua 脚本（自 F25 起生效） |

启用后，当枪械显示使用 CGC 默认状态机脚本时，会依次尝试显式 API 注册的脚本、`config/cgcmoverrider/default_state_machine.lua`、资源包脚本 `cgcmoverrider:default_state_machine` 作为替代；本模组不内置替代 Lua 文本，均缺失或无效时记录警告并回退原默认状态机。

### Paint Editor Settings

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `paintEditorStyle` | 枚举 `WORKSHOP` / `TACZ` | `WORKSHOP` | 涂装编辑器风格（自 F20 起供改装界面涂装编辑器消费） |
| `paintEditorLayout` | 枚举 `LEFT` / `RIGHT` | `LEFT` | 涂装编辑器布局（自 F20 起供改装界面涂装编辑器消费） |

### Scope Shader Settings

| 配置项 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `enableScopeShaderFlickerFix` | 布尔 | `true` | 读取并上报瞄具渲染状态；当前构建不内置瞄具 shader 资源，F23 降级为屏幕覆盖层，无 shader 历史可切换 |
| `preloadScopeShaderResources` | 布尔 | `true` | 进入世界时记录一次瞄具着色器降级初始化日志；不内置 shader 资源，不实际编译或预加载 shader |

## 运行时配置

客户端运行时配置不落盘：`defaultBlockAimWhileReloading`、`enablePaintSystem` 与 `enableSurfaceSystem` 由服务端通过 S2CConfig 同步，退出世界/断开连接时分别重置为 `false`、`true` 与 `true`。

## 待接入功能说明

- F20 已消费服务端 `enablePaintSystem` 与客户端 `paintEditorStyle`/`paintEditorLayout`（涂装合成/渲染在受限资源下为降级实现，Iris PBR 加载器由 F32 在光影包启用时反射注册，详见分支记录与 [Iris / 光影兼容](https://github.com/XColorful/CGC-Mixin-Overrider/wiki/Iris-compatibility)）；F22/F23 已消费 `enableRenderFunc`、`enableAdvancedRenderingByDefault`、瞄具 shader 配置与新增服务端 `defaultFlashlightState`（F22 手电筒与 F23 瞄具均为无新增 shader 的降级实现，详见分支记录）；F25 已接入 `enableDefaultStateMachineReplacement`、`enableRenderFunc` 登录提示与 `enableModsCompatibilityCheck`；F26 已消费 `enableRenderFunc`、`enableAdvancedBeamRendering`、`coplanarFaceSeparation` 与 `coplanarFaceSeparationNamespaces`；F27 的物品预览、Tooltip 与改装界面扩展不新增配置项；F21 已消费服务端 `enableSurfaceSystem`（屏幕相机离屏渲染在光影包启用时光降级为纯色/HUD 回退，屏幕 PBR 自发光由 F32 注册，`night`/`thermal` 仅为 HUD 染色近似，详见分支记录与 [Iris / 光影兼容](https://github.com/XColorful/CGC-Mixin-Overrider/wiki/Iris-compatibility)）。
- 服务端导弹干扰/雷达配置已随 F09 生效，激光等配置的消费逻辑仍待后续功能接入；`defaultBlockAimWhileReloading` 已随 F11 生效，`returnAmmoAllTypeCreativeAmmoBox` 已随 F03 生效。

## 技能定义文件

F12/F13 使用以下本地文件（无需数据包也可运行）：

- `config/cgcmoverrider/skills/*.yml|yaml`：技能定义（`Name`/`Lore`/`Guns`/`Attachments`/`Trigger`/`Flags`/`Conditions`/`Actions`/`ReverseActions`）
- `config/cgcmoverrider/conditions/*.yml|yaml`：命名条件组（`Name`/`Conditions`）
- `config/cgcmoverrider/actions/*.yml|yaml`：命名动作组（`Name`/`Actions`）
- `config/cgcmoverrider/values.yml`：全局值（`Val_` 前缀），与数据包 `values.json` 共同提供值变量
- `config/cgcmoverrider/volatile_variables.yml`：易变变量列表（当前仅解析保留，待后续消费）

数据包可使用 `expansions/{skills,conditions,actions}/*.yaml` 或 `cgcmoverrider/{skills,conditions,actions}/*.yaml`；根目录 `gunpack_skills.json` 将枪械 ID 映射到技能名列表。修改后可执行 `/cgcmoverrider skill reload` 或触发数据包重载事务刷新。


# English
> wiki version: `0.0.0`.11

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
| `jammingCheckDelay` | int (≥0) | `20` | Check missile jamming every X ticks (active since F09) |
| `jammingEntities` | string list | empty | Global missile jamming entity table (active since F09) |
| `radarCheckDelay` | int (≥0) | `5` | Check missile active radar targets every X ticks (active since F09) |

Each `jammingEntities` line has the format `entity_type_or_#tag,efficiency,radius` (comma-separated, spaces stripped; `efficiency` and `radius` are non-negative decimals). Global rules take precedence over the gun's `extras.jamming_entities`; invalid lines are ignored.

### Other Settings

| Option | Type | Default | Description |
| --- | --- | --- | --- |
| `rayTraceDistance` | int | `128` | Default maximum raytrace distance |
| `defaultLaserState` | boolean | `false` | Enable laser by default |
| `defaultFlashlightState` | boolean | `false` | Default flashlight state when `Extras.Flashlight` is absent (active since F22) |
| `enablePaintSystem` | boolean | `true` | Allow clients to submit MODULE attachment paint updates (server validation switch, synchronized to clients via S2CConfig; active since F20) |
| `enableSurfaceSystem` | boolean | `true` | Allow surface camera overrides/skill actions and synchronize the toggle via S2CConfig (active since F21; when disabled, clients also stop surface rendering/HUD feeds) |
| `defaultBlockAimWhileReloading` | boolean | `false` | Block aiming while reloading by default; overridden by gun `extras.block_aim_while_reloading`; sent to the client via S2CConfig on login, respawn, dimension change, and server config reload |
| `returnAmmoAllTypeCreativeAmmoBox` | boolean | `false` | Return the original ammo when switching ammo types while the ammo source is the All Type Creative Ammo Box (active since F03) |

## Client config

### Visual Settings

| Option | Type | Default | Description |
| --- | --- | --- | --- |
| `enableRenderFunc` | boolean | `true` | Enable custom rendering functions; master switch for advanced beam, muzzle-flash/shell/ammo rendering extensions, render hooks, F22 flashlight and F23 scope advanced rendering (also the login notice condition since F25) |
| `enableAdvancedRenderingByDefault` | boolean | `false` | Enable advanced rendering by default when attachment `advanced_rendering` is absent (active since F23) |
| `defaultFovControl` | boolean | `true` | Apply model FOV scaling to scopes enabled by the default advanced rendering setting |
| `hudAmmoFadeOut` | int (ms) | `0` | Ammo HUD fadeout delay (active since F24; `0` disables fading) |
| `enableAdvancedBeamRendering` | boolean | `true` | Enable advanced beam rendering (controls `BeamRendererOverride` since F26; requires `enableRenderFunc`) |
| `showOverheatBarByDefault` | boolean | `true` | Show overheat bar by default (overridden by gun `extras.show_overheat_bar`; active since F24) |
| `coplanarFaceSeparation` | double (0–0.1) | `0.002` | Depth gap in model pixels for overlapping flush faces; takes effect on next resource reload (active since F26) |
| `coplanarFaceSeparationNamespaces` | string list | `["tacz"]` | Model namespaces eligible for coplanar face separation (exact matches); empty list disables it for all models (active since F26) |

### Other Settings

| Option | Type | Default | Description |
| --- | --- | --- | --- |
| `enableModsCompatibilityCheck` | boolean | `true` | Show compatibility message on join (since F25 detects `tacztweaks` 3.0 and newer) |

With `enableRenderFunc: false`, players receive a notice after login that advanced rendering is disabled; with `enableModsCompatibilityCheck: true` and an incompatible `tacztweaks` (major version ≥3) detected, players receive a notice after login to downgrade the related mod.

### PreLoad Settings

| Option | Type | Default | Description |
| --- | --- | --- | --- |
| `enableDefaultStateMachineReplacement` | boolean | `false` | Replace the default pack's default state machine lua script (active since F25) |

When enabled, if a gun display uses CGC's default state machine script, the replacement is resolved in order from an explicitly API-registered script, `config/cgcmoverrider/default_state_machine.lua`, and the resource-pack script `cgcmoverrider:default_state_machine`. No replacement Lua text is bundled; when none is valid, a warning is logged and the original default state machine is kept.

### Paint Editor Settings

| Option | Type | Default | Description |
| --- | --- | --- | --- |
| `paintEditorStyle` | enum `WORKSHOP` / `TACZ` | `WORKSHOP` | Paint editor style (consumed by the refit paint editor since F20) |
| `paintEditorLayout` | enum `LEFT` / `RIGHT` | `LEFT` | Paint editor layout (consumed by the refit paint editor since F20) |

### Scope Shader Settings

| Option | Type | Default | Description |
| --- | --- | --- | --- |
| `enableScopeShaderFlickerFix` | boolean | `true` | Read and reported for scope rendering; this build bundles no scope shader assets and falls back to a screen overlay, so no shader history exists to switch |
| `preloadScopeShaderResources` | boolean | `true` | Logs one degraded scope-shader initialization when entering a world; no shader assets are bundled or compiled/preloaded |

## Runtime config

Client runtime config is not written to disk: `defaultBlockAimWhileReloading`, `enablePaintSystem`, and `enableSurfaceSystem` are synchronized from the server via S2CConfig and reset to `false`, `true`, and `true` respectively when leaving the world/disconnecting.

## Pending features

- F20 consumes server `enablePaintSystem` and client `paintEditorStyle`/`paintEditorLayout` (paint compositing/rendering is a degraded implementation under asset restrictions; Iris PBR loaders are registered by F32 when a shader pack is active; see the branch record and [Iris compatibility](https://github.com/XColorful/CGC-Mixin-Overrider/wiki/Iris-compatibility#English)); F22/F23 consume `enableRenderFunc`, `enableAdvancedRenderingByDefault`, the scope shader settings, and the new server `defaultFlashlightState` (both flashlight and scope vision are degraded implementations without shader assets; see the branch record); F25 has wired `enableDefaultStateMachineReplacement`, the `enableRenderFunc` login notice, and `enableModsCompatibilityCheck`; F26 consumes `enableRenderFunc`, `enableAdvancedBeamRendering`, `coplanarFaceSeparation`, and `coplanarFaceSeparationNamespaces`; F27 item preview, tooltips, and refit UI extensions add no config options; F21 consumes server `enableSurfaceSystem` (offscreen camera rendering degrades to solid-color/HUD fallback when an Iris/Oculus shader pack is active, screen PBR emission is registered by F32, and `night`/`thermal` vision is only approximated with a HUD tint; see the branch record and [Iris compatibility](https://github.com/XColorful/CGC-Mixin-Overrider/wiki/Iris-compatibility#English)).
- Server missile jamming/radar options are active since F09; laser and related options await later features. `defaultBlockAimWhileReloading` is active since F11 and `returnAmmoAllTypeCreativeAmmoBox` is active since F03.

## Skill definition files

F12/F13 support these local files (no data pack required):

- `config/cgcmoverrider/skills/*.yml|yaml`: skill definitions (`Name`/`Lore`/`Guns`/`Attachments`/`Trigger`/`Flags`/`Conditions`/`Actions`/`ReverseActions`)
- `config/cgcmoverrider/conditions/*.yml|yaml`: named condition groups (`Name`/`Conditions`)
- `config/cgcmoverrider/actions/*.yml|yaml`: named action groups (`Name`/`Actions`)
- `config/cgcmoverrider/values.yml`: global values (`Val_` prefix), together with data-pack `values.json`
- `config/cgcmoverrider/volatile_variables.yml`: volatile variable list (parsed and retained; consumption pending)

Data packs may use `expansions/{skills,conditions,actions}/*.yaml` or `cgcmoverrider/{skills,conditions,actions}/*.yaml`; root `gunpack_skills.json` maps gun IDs to skill name lists. After editing, run `/cgcmoverrider skill reload` or trigger a data-pack reload transaction.

## 屏幕画面文件

- 资源包：`assets/<namespace>/expansions/surfaces/<path>.json` 或 `assets/<namespace>/surfaces/<path>.json`，顶层 `{"feeds": {"<namespace>:<id>": {width,height,fps,camera,hud}}}`；模型面绑定写在枪械/配件显示 JSON 顶层 `faces` 数组（`bone`/`cube`/`face`/`feed`/`rotation`/`mirror`）。
- 本地覆盖：`config/cgcmoverrider-surfaces.json`（兼容 `config/arcana-surfaces.json`），结构同为 `{"feeds": {...}}`，覆盖同名 Feed。
- 修改后执行 `/cgcmoverrider_surface reload` 或资源重载（F3+T）；场景相机覆盖由 `/cgcmoverrider surface camera ...` 或 F14 `SetSurfaceCamera` 动作下发。

## Surface files

- Resource packs: `assets/<namespace>/expansions/surfaces/<path>.json` or `assets/<namespace>/surfaces/<path>.json` with top-level `{"feeds": {"<namespace>:<id>": {width,height,fps,camera,hud}}}`; model face bindings live in the gun/attachment display JSON top-level `faces` array (`bone`/`cube`/`face`/`feed`/`rotation`/`mirror`).
- Local overrides: `config/cgcmoverrider-surfaces.json` (compatible with `config/arcana-surfaces.json`) with the same `{"feeds": {...}}` schema, overriding same-named feeds.
- Reload with `/cgcmoverrider_surface reload` or a resource reload (F3+T); camera overrides are sent by `/cgcmoverrider surface camera ...` or the F14 `SetSurfaceCamera` action.
