# 分支处理记录：feature/paint-system

> 本文件保存 `feature/paint-system` 分支的处理记录、待测试项、测试状态与 PR 进度。
> 后续测试与 PR 进展请直接更新本文件，不要只留在对话记录中。
> 游戏内测试主清单见根目录 [TESTING.md](../../../TESTING.md)（可直接勾选）；本文件的测试项为分支备份记录。
> Wiki 位于 `docs/wiki/` 并已同步到本地 `../CGC-Mixin-Overrider.wiki/`（CC-BY-SA-4.0）。

## 基本信息

- 分支：`feature/paint-system`
- 基线：`bd8c737 Merge pull request #17 from XColorful/fix/mixin-config-audit`（`core1.20.1`）
- 范围：`TODO.md` 中 F20 涂装系统
- 提交：
  - `939f070` feat: implement F20 paint system with degraded paths
  - 本次文档提交：TODO / TESTING / F20 待办文档 / 分支记录 / docs/wiki 同步
  - 本地 wiki 提交：`acf9e1c` wiki: document F20 paint system config, commands and NBT（`D:\Github\CGC-Mixin-Overrider.wiki`，已推送）
- 编译验证：执行 `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`（配合 `JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8`）
  - 结果：退出码 `0`，`BUILD SUCCESSFUL in 44s`
  - 警告：编译输出 19 条警告，其中本分支新增 9 条 `ResourceLocation(String, String)` 构造器弃用警告（与仓库既有写法一致）、以及既有的 `AttachmentCategoryMixin @Shadow`、`FMLJavaModLoadingContext.get()` 与旧文件弃用告警；无本分支编译错误
  - `reobfJar` 产出的 `forge-compat/build/libs/cgcmoverrider-0.0.0-forge-1.20.1.jar` 已包含 F20 新增类与更新后的 `cgcmoverriderclient.mixins.json`
- 静态检查：
  - `core/src/main/java` 无 `net.minecraftforge.*` / `net.neoforged.*` / Bukkit 等平台 import
  - 资源仅修改 `en_us.json` / `zh_cn.json` 与 `cgcmoverriderclient.mixins.json`（两个语言文件 JSON 解析通过，各 140 个键）；**未新增 shader/美术/音频资源文件**
  - 网络消息 ID：既有 1000–1029 未改动；F20 新增 `C2SMessagePaintUpdate = 1030`，无冲突
  - 新增 AI 标记：`@PureAiGenerated` 390 处、`@NeedHumanReview` 390 处（新类型/新方法及已修改文件中新增方法；record 紧凑构造器与普通构造器按注解 `Target` 未标注）
- 运行时验证：未执行（未启动服务端/客户端，未做游戏内验证；下列行为均为静态实现与编译验证，**未运行时验证/待测试**）
- 修改已有代码：
  - `core`：`CgcmOverriderClient`（调用 `PaintClient.init()`）、`RuntimeConfig`（新增 `enablePaintSystem` 运行时值/重置）、`GunItemRendererMixin`（普通与 LOD 贴图接入 `PaintResolver`）、`_S2CMessageConfig`（应用 `enablePaintSystem`）、`GunCommand`（`gun paint info|clear` 与 `gun info` 的 `uuid`/`paint` 字段）、`ServerConfig`（新增 `enablePaintSystem` 与安全读取）、`GunExtrasNbt`（`GunUUID` 读写/兼容读取）、`GunKeys`（新增 `GUN_UUID`）、`OverriderSyncService`（同步 `enablePaintSystem`）、`S2CMessageConfig`（追加布尔字段）、中英文语言文件、`cgcmoverriderclient.mixins.json`
  - `forge-compat`：`ForgeNetworkRegistry`（注册 ID 1030）、`ForgeOverriderEvents`（登录分配/同步枪械 UUID）、`ForgeOverriderSetup`（注册 `PaintServerEventHandlers`）、`ForgeClientOverriderEvents`（登录重载/登出清理涂装资源）、`ForgeClientOverriderSetup`（注册 `PaintClient` 渲染帧事件）
- 依赖与资产：无新增编译期/运行时第三方依赖；未新增 shader/贴图/模型/音频资源；新增 1 个服务端配置项 `enablePaintSystem`（默认 `true`），计入既有 `S2CMessageConfig` 同步并新增客户端运行时 `RuntimeConfig.enablePaintSystem`
- 待审查平台 API 使用：
  - `core` 新代码使用的 Minecraft 原版 API：`CompoundTag`/`Tag`、`FriendlyByteBuf`/`Unpooled`、`ResourceLocation`、`ItemStack`、`ServerPlayer`、`Minecraft`、`Screen`/`GuiGraphics`/`AbstractWidget`/`Button`/`ContainerEventHandler`、`DynamicTexture`/`NativeImage`/`AbstractTexture`、`ResourceManager`、`RenderSystem`/`Lighting`、`ItemRenderer`、`ItemDisplayContext`/`OverlayTexture`、`LocalPlayer` 等
  - `core` 新代码使用的 CGC API：`IGun`/`IGunGetter`/`IAttachment`/`IAttachmentGetter`/`AttachmentCategory`、`ClientResourceApi`、`GunDisplay`/`AttachmentDisplay`/`_LodDisplay`、`ClientAttachmentIndexInstance`、`GunDisplayInstance`、`RefitScreenTransformState`、`SendUtils`、`CustomGun.getEventRegister()`、`C2S/S2C` 消息接口
  - 平台/事件/Mixin：`ForgeNetworkRegistry` 通过 `CustomGunForge.networkAdapter` 注册 1030；新增 `GunRefitScreenPaintMixin`（`@Mixin(GunRefitScreen.class, remap = false)`，实现宿主操作、焦点、指针释放、`removed` 清理）、`PaintAttachmentRenderMixin`（`AttachmentRender.renderAttachment` HEAD/RETURN + 普通/LOD 贴图 `@Redirect`）、`AssetsInstanceManagerPaintMixin`（`_AssetsInstanceManager.clear/reload` HEAD/TAIL）；修改既有 `GunItemRendererMixin` 追加 LOD `_LodDisplay.getTextureLocation()` `@Redirect`
  - 上述 API 是否需要兼容封装请审查确认
- 推送状态：已推送 `origin/feature/paint-system`
- PR：https://github.com/XColorful/CGC-Mixin-Overrider/pull/18（已合并）

## 提交记录

| 顺序 | commit | 编号 | 功能 | 主要新增/修改 |
| --- | --- | --- | --- | --- |
| 1 | `939f070` | F20 | 涂装系统（含降级路径） | `core/paint/*`（`PaintState`/`PaintUpdate`/`PaintUpdateHandler`/`PaintUuidService`/`PaintServerEventHandlers`/`PaintConstants`）、`C2SMessagePaintUpdate`(1030)、`client/paint/*`、`client/render/paint/*`、`client/gui/paint/*`、`PaintRefitScreenHost`、3 个新 Mixin、修改 `GunItemRendererMixin` 与配置/网络/指令/客户端生命周期、语言文件 |
| 2 | 本次提交 | 文档 | F20 状态、测试项与 Wiki | 更新 `TODO.md`、`docs/todo/F20-paint-system.md`、`TESTING.md`，新增本分支记录，更新 `docs/wiki/config/Configuration.md`、`docs/wiki/command/Server commands.md`、`docs/wiki/gunpack/Extras data.md` 并同步本地 wiki |

## 实现摘要

### 数据、协议与服务端

- **`PaintState`**：15 维量化状态（R/G/B × H/S/V/纹样混合 + R/G/B 纹样缩放；`-1` 使用预设，`0..65535` 量化），NBT 位于 MODULE 配件自定义标签的 `Extras.Paint{Version:2,Q:int[15]}`；默认状态不写入并在 `write` 时移除 `Paint` 且保留 `Extras` 同级标签；`read` 兼容 v1 12 项数组（补 `-1`）并忽略非法长度/版本/越界。
- **`PaintUpdate`**：record type 3 / protocol v2，字节布局为版本、槽位、最多 64 字符 UUID、模块 `ResourceLocation`、15 个整数；配 `MAX_BYTES=100000` 与解码校验，非法负载返回 `null`。
- **`C2SMessagePaintUpdate`（1030）**：承载上述字节负载，varint 长度限制 `MAX_BYTES`；服务端在回调中解码并调用 `PaintUpdateHandler.apply`。
- **服务端校验与写入**：依次检查 `ServerConfig.getEnablePaintSystem()`、主手选中槽位、`IGunGetter.fromItemStack`、枪械 UUID 与 update 一致、`IndexMetadata.getModuleCategory()` 非空、MODULE 配件非空且位置一致、配件自定义标签存在；合法时写入 `Extras.Paint`，经 `IGun#setAttachmentCustomDataTag` 持久化并 `setChanged` + `containerMenu.broadcastChanges()`；默认状态或相同状态有早退处理；各拒绝/应用分支写 `[cgcmoverrider-debug] paint update ...` 日志。
- **UUID 维护**：`GunKeys.GUN_UUID = "GunUUID"`；`GunExtrasNbt` 新增 `getGunUuid`（兼容旧键 `"Gun_UUID"`）、`hasGunUuidKey`、`setGunUuid`；`PaintUuidService.ensureGunUuid` 生成 UUID 或迁移旧键并写 `[cgcmoverrider-debug] paint uuid assigned|migrated ...`；服务端登录事件与 `SERVER_PLAYER_TICK_EVENT` 调用，变更后同步物品栏。
- **配置与同步**：`ServerConfig.enablePaintSystem` 默认 `true`，`S2CMessageConfig` 追加 `enablePaintSystem` 布尔并同步到 `RuntimeConfig`；客户端断开重置为 `true`。
- **指令**：`/cgcmoverrider gun paint info|clear`；`gun info` 追加 `uuid` 与 `paint`（默认标记、MODULE 位置、15 维数组）；日志前缀 `[cgcmoverrider-debug]`；中英文提示键已补。

### 客户端合成、资源与缓存

- **合成核心**：`PaintConfig` 解析表面/配方（`mask`、`uv_repeat`、`lod_mask`、`region_labels`、`pbr`/`lod_pbr`、`bases`、`channels`、`switch_pbr`、`base` 与缺失/越界诊断）；`PaintParameters` 将量化值与配方预设解析为 HSV/混合/缩放；`PaintPbr` 选择/组合法线高光来源；`PaintCompositor` 构建模板、纹样与线性空间涂装合成，并提供 PBR 贴图合成。
- **输入与预算**：`PaintInput`/`PaintInputs` 复用上游 2 线程异步准备、128 MiB 空闲预算与 5 秒回收逻辑；`PaintBudget` 每渲染帧结束安装已完成贴图并按 1 GiB / 256 条正式贴图上限逐出未使用项；`PaintMaterialKeys` 管理组合材质键。
- **资源编译**：`PaintResources` 从 `ClientResourceApi.getAllGunDisplay()` / `getAllClientAttachmentIndexInstance()` 构建枪械与配件表面；直接读取 `cgc_display/<guns|attachments>/<path>.json` 的 `paint` 字段、兼容旧 `display/` 目录并回退 `paint_defaults/<guns|attachments>/<path>.json`；仅 `IndexMetadata.isModuleCategory` 的配件位置生成涂装配方；`reload` 先清理并递增 epoch 再重建，输出 `[cgcmoverrider-debug] paint reload epoch=...` 诊断；`clear` 释放输入/贴图/缓存与映射。
- **贴图与缓存**：`PaintTexture`/`PaintResidentTexture` 异步合成颜色/法线/高光并用 `DynamicTexture` 上传，关闭时释放 GL 资源；`PaintTextureCache` 以 epoch/表面/配方/参数为键；`PaintPreviewCache` 为编辑器预览提供可变隔离贴图；`PaintResolver` 解析枪械（静态覆盖优先、独立 LOD 规则）与配件普通/LOD 表面；`PaintQueries` 提供 MODULE 配方、可编辑区域与区域标签。
- **生命周期**：`PaintClient` 注册 `RENDER_FRAME_EVENT` 推进预算/准备；`ForgeClientOverriderEvents` 在登出清理、登录重载；`AssetsInstanceManagerPaintMixin` 在 CGC 客户端索引 `clear`/`reload` 时同步清理/重建；`PaintClient.init` 注册编辑器入口并调用 `PaintIrisPbr.register()` 降级日志。

### 渲染接入与编辑器

- **渲染**：扩展 `GunItemRendererMixin` 让 `getTextureLocation`、第一人称与物品渲染（含 LOD `_LodDisplay.getTextureLocation()`）使用涂装解析；新增 `PaintAttachmentRenderMixin` 维护 `AttachmentRender.renderAttachment` 上下文栈并重定向普通/LOD 配件贴图；贴图替换利用 CGC 静态烘焙缓存以 `RenderType` 为键的特性，无需改写模型材质。
- **编辑器**：`PaintRefitEditor` 实现 F27 `PaintEditorEntry`，在 `onRefitInit` 创建并初始化 `PaintEditorController`，`onRefitRender` 校验，`beforeRefit` 在 MODULE 安装/卸载前失效，`onRefitClose` 关闭提交并清理；控制器管理私有草稿、复制枪械写草稿标签的预览、200ms 防抖与关闭提交（`C2SMessagePaintUpdate` 1030）、模块切换失效；`PaintEditorPanel`/`PaintButton`/`PaintColorPicker`/`PaintSlider`（自实现 `AbstractWidget`，替代 ForgeSlider）/`PaintTheme`/`PaintThumbnails` 已适配 CGC 与 `PaintUiConfig`；`GunRefitScreenPaintMixin` 提供组件增删/重建/焦点/指针释放/`removed` 清理。
- **操作方式**：改装界面切到 MODULE 分类后显示涂装开关按钮，点击展开面板；布局由 `paintEditorLayout` 选择左侧/右侧，风格由 `paintEditorStyle` 读取。

## 暂缓与限制（降级/未完成项）

- 运行时行为全部未验证（未启动客户端/服务端，未实机测试 Mixin 应用、贴图合成/上传、缓存回收、编辑器交互、网络同步、指令与配置；下列需实机确认）。
- **资源限制**：未新增任何 shader/贴图/模型/音频资源；未创建独立涂装 shader 管线，仅替换 CGC 现有 `RenderType` 使用的贴图；无上游 shader PBR、法线/高光着色或后处理。
- **Iris PBR（F32）**：`PaintIrisPbr.register()` 仅输出 `[cgcmoverrider-debug] paint Iris PBR loader is not registered (F32 pending); ...`；`PaintResidentTexture#normal()/specular()/pbr()` 保留合成结果，但未注册 `PBRTextureLoader`，原版/Iris 均不消费涂装 PBR 贴图。
- **配件适配降级**：CGC 无 TaCZ 的配件变体/槽位适配器与外部展示网格快照；`PaintAttachmentSelection` 仅按 `AttachmentCategory` 枚举已安装/内置配件位置；`PaintAttachmentMaterials.textureKey` 为轻量组合键；`PaintExternalOwners.inputsReady/clear` 为空操作；`AttachmentItemRenderer` 独立渲染无枪械上下文，配件物品展示不应用涂装。
- **LOD 限制**：独立配件/枪械 LOD 贴图缺少 `paint.lod_mask` 时保留原贴图并输出诊断日志；LOD 判定复用 CGC 显示配置的模型/贴图比较，可能与 CGC 运行时 `ClientRenderDistance` 绘制距离不完全一致。
- **资源读取限制**：涂装定义直接从资源管理器读取 JSON 的 `paint` 字段与 `paint_defaults/`，未扩展 F01 显示 POJO 字段；`PaintConfig` 的 `uv_repeat`/`pbr`/`bases` 支持范围与上游可能存在细节差异，需按实际枪包校验。
- **编辑器限制**：未迁移 TaCZ 的属性示意图列，面板固定在 `PaintUiConfig` 左侧或右侧；展开面板会隐藏与其重叠的改装界面组件（收起/关闭恢复）；预览渲染改走 `RenderSystem.applyModelViewMatrix()`/`Lighting`/`ItemRenderer.renderStatic`/`buffers.endBatch()`，光照与裁剪效果需实机确认；面板高度/控件布局与滚动依赖 `PaintEditorPanel` 实机校验。
- **生命周期/同步**：`PaintResources.reload` 会先 `clear()` 再重建（资源同步与客户端资源重载时可能连续触发两次清理/epoch 递增），已避免旧表面/贴图复用但需确认不影响 CGC/F27 交互；UUID 分配到同步可能有一 tick 延迟；`enablePaintSystem=false` 在配置同步前客户端按默认 `true` 处理（仅在服务端拒绝更新，客户端仍可打开编辑器直至同步）。
- **预览/测试**：仅完成编译与静态检查；无网络/C++/GL 层测试或自动化测试；所有 `TESTING.md` 中的 F20 测试项均待实机验证。

## 待测试项与测试状态

> 状态说明：`[ ]` 未测试 / 待测试；`[x]` 已测试通过；`[!]` 测试失败（请在条目下附现象）。
> 以下测试项同时写入根目录 `TESTING.md` 的 `## 当前测试`；通过后从根清单移除并归档到本节。

### F20 涂装系统（待测试）

> 需要客户端与服务端同时使用本分支构建；准备含涂装定义（`paint.mask` / `paint.channels` / `paint.bases`）的枪械或 MODULE 配件，以及 `category: "module"` 且配置了涂装配方/蒙版的 MODULE 配件与匹配的枪械显示贴图/蒙版 PNG。可用 `/cgcmoverrider gun paint info|clear` 与 `gun info` 辅助观察。全部仅完成编译与静态检查，**未运行时验证**。

- [ ] 启动日志无 `Mixin apply failed`（重点确认新增 `GunRefitScreenPaintMixin`、`PaintAttachmentRenderMixin`、`AssetsInstanceManagerPaintMixin` 及修改后的 `GunItemRendererMixin` 成功注入）；服务端生成 `enablePaintSystem` 配置（默认 `true`）；`core` 无平台 import；网络 ID 1030 无编解码错误
- [ ] UUID 与 NBT：首次登录/主手持有枪械后 `Extras.GunUUID` 生成并同步到客户端，日志出现 `[cgcmoverrider-debug] paint uuid assigned ...`；已有 `Gun_UUID` 的旧物品迁移为 `GunUUID` 并保留值，日志出现 `paint uuid migrated ...`；重启后 UUID 不变化；`/cgcmoverrider gun info` 显示 `uuid` 与 `paint` 字段
- [ ] 服务端校验：`enablePaintSystem=false` 时客户端涂装更新被拒绝并记录 `paint update rejected reason=disabled`；切换槽位后提交被 `reason=slot` 拒绝；非枪械/无 MODULE 配件/UUID 不匹配/配件位置不匹配/缺少配件标签分别按对应 reason 拒绝且不写入 NBT；合法更新写入 MODULE 配件标签 `Extras.Paint`（`Version:2`、15 项 `Q`）并同步到其他观察者，恢复默认后移除 `Paint` 且保留其他 `Extras` 标签
- [ ] 服务端配置同步：服务端修改 `enablePaintSystem` 并触发配置重载/重新登录后，客户端 `RuntimeConfig` 同步该值；为 `false` 时改装界面不显示涂装入口/面板不打开（同步前客户端按默认 `true` 处理，需重新登录或重载后确认）
- [ ] 指令：`/cgcmoverrider gun paint info` 输出涂装状态并记录 `[cgcmoverrider-debug] gun paint info ...`；`/cgcmoverrider gun paint clear` 清除涂装、同步物品栏并记录 `gun paint cleared ...`；主手非枪械或无 MODULE 配件时给出对应中英文提示；`paint clear` 后涂装恢复原贴图
- [ ] 涂装渲染合成：枪械与已安装配件按 `cgc_display/<guns|attachments>/<path>.json` 的 `paint.mask`/`channels`/`scale`/`mix`/`bases` 与 `paint_defaults/` 回退生成涂装贴图（生成位置 `cgcmoverrider:paint/generated/N`），切换 R/G/B 区域颜色/纹样/缩放后第一人称、第三人称与物品栏显示对应变化；`Extras.OverrideTexture` 仍优先于涂装；默认状态（无 `Extras.Paint` 或 `clear`）不生成贴图、保持原贴图
- [ ] LOD 与配件：普通/LOD 贴图切换时涂装正确跟随；独立 LOD 配置 `paint.lod_mask` 时远距离使用 LOD 蒙版与贴图，未配置时保留原贴图并记录诊断日志；配件 `AttachmentRender` 普通/LOD 路径应用涂装；独立配件物品模型（无枪械上下文）保持原贴图且不崩溃
- [ ] 编辑器入口与布局：主手持有带 MODULE 配件且涂装配方至少有一个可编辑区域的枪械，打开改装界面切换到 MODULE 分类后出现涂装开关；点击展开面板（`paintEditorLayout` 为 `LEFT`/`RIGHT` 时分别位于左右侧），面板覆盖区域的改装界面组件被隐藏且收起/关闭后恢复；点击其他分类、切枪、关闭界面后编辑器正确会话失效/提交/清理
- [ ] 编辑器编辑与提交：拖动 R/G/B 区域颜色/HSV/混合/缩放滑块与颜色选择器实时刷新预览物品模型；修改停止约 200ms 或关闭面板/界面时提交一次（ID 1030），重复相同值不重复提交；重置按钮清空涂装；预览仅作用于复制的 `ItemStack`，不污染实际手持物品 NBT；安装/卸载 MODULE 配件前草稿提交或失效，不出现错配提交
- [ ] 资源生命周期与性能：资源重载（F3+T/枪包重载）后日志出现 `paint reload epoch=...`，旧生成贴图释放、涂装按新资源重建；多次切换颜色/枪械后 GPU 贴图与预算回收无无限增长/崩溃；退出世界/重新登录后资源清空并重建，无异常日志
- [ ] 降级与限制确认：Iris/Oculus 环境日志出现 `paint Iris PBR loader is not registered (F32 pending)`（无 PBR 法线/高光渲染，不要求兼容）；`PaintExternalOwners` 无外部快照行为；无新增 shader/美术/音频资源；编辑器无 TaCZ 属性示意图列且预览渲染正常不崩溃
