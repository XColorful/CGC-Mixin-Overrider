# 分支处理记录：feature/extras-data-sync

> 本文件保存 `feature/extras-data-sync` 分支的处理记录、待测试项、测试状态与 PR 进度。
> 后续测试与 PR 进展请直接更新本文件，不要只留在对话记录中。
> 游戏内测试主清单见根目录 [TESTING.md](../../../TESTING.md)（可直接勾选）；本文件的测试项为分支备份记录。
> Wiki 位于 `docs/wiki/` 并已同步到本地 `../CGC-Mixin-Overrider.wiki/`（CC-BY-SA-4.0）。

## 基本信息

- 分支：`feature/extras-data-sync`
- 基线：`5265eac Merge pull request #2 from XColorful/feature/config-commands-scoreboard`（已包含 F30 与 F34）
- 范围：`TODO.md` 中 F01 扩展枪包数据解析与同步（extras 数据解析与同步挂载、索引元数据字段；`AMMO_DATA` / `RESISTANCE_TABLE_DATA` 资源管理与同步暂缓）
- 提交数：2 个（功能提交 `8da15ba` + 本文件所在文档提交）
- 编译验证：提交前执行 `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`，`BUILD SUCCESSFUL`（`reobfJar` 产出的 `cgcmoverrider-0.0.0-forge-1.20.1.jar` 含 7 个 Mixin 类、更新后的 `cgcmoverrider.mixins.json` 与 `cgcmoverrider.refmap.json`）
- 运行时验证：未执行（未启动服务端/客户端，未做游戏内验证）
- 新增 AI 标记：`@PureAiGenerated` 126 处、`@NeedHumanReview` 126 处（30 个新文件，覆盖 31 个新类型/嵌套类型与 95 个新方法/注入处理器；record 组件自动生成的 accessor 未额外标注，构造器受注解 Target 限制未标注）
- 修改已有代码：`core/src/main/resources/cgcmoverrider.mixins.json`（Mixin 包名由 `dev.xcolorful.cgcmixin.overrider.mixin` 调整为 `dev.xcolorful.cgcmixin.overrider.forge.mixin` 并登记 7 个 Mixin）
- 依赖变更：无新增编译期/运行时依赖；沿用既有 CGC `compileOnly` 依赖与 Minecraft/CGC 自带 Gson、`org.jetbrains:annotations`
- 待审查平台 API：Mixin 注入 CGC `ResourcePojo#readCustomKey` / `writeCustomValue` 以及 `GunData`、`AttachmentData`、`_BulletData`、`GunIndex`、`AttachmentIndex`、`AmmoIndex` 的 `fromJsonReader` / `copyTo`；`core` 未引入平台 import，`ResourceLocation` 使用 CGC `CustomGun.getMcRegistry().createResourceLocation` 兼容封装
- 推送状态：已推送 `origin/feature/extras-data-sync`
- PR 状态：https://github.com/XColorful/CGC-Mixin-Overrider/pull/3（待审查）

## 提交记录

| 顺序 | commit | 编号 | 功能 | 主要新增/修改 |
| --- | --- | --- | --- | --- |
| 1 | `8da15ba` | F01 | 扩展枪包数据解析与同步挂载 | `core/extras/`：`GunExtraHolder` / `AttachmentExtraHolder` / `BulletExtraHolder` / `IndexExtraHolder` 及嵌套数据模型、枚举、`ExtrasJson` 容错读取、`ExtrasCapture` 解析帧、`PojoExtrasHolder`、`Extras` 查询入口；`forge/mixin/`：`ResourcePojoMixin` 与 6 个数据/索引类型 Mixin；更新 `cgcmoverrider.mixins.json` |
| 2 | 本次提交 | 文档 | F01 状态、测试项与 Wiki | 更新 `TODO.md`、`docs/todo/F01-extras-data-sync.md`、`TESTING.md`、新增本分支记录、更新 `docs/wiki/` 并同步本地 wiki |

## 实现摘要

- 数据模型：枪械/配件/子弹 `extras` 字段与嵌套对象（`ammo_types`、`under_barrel`、`shield`、`aim_shake`、`flashlight`、`missile`、`hook`、`block_table`、`block_table.table` 条目、`GunExtraAmmo` 内嵌 `bullet` / `hidden_attachment`）按 Arcana 字段语义建模与解析；原始 JSON 保留在 holder 中。
- 容错解析：`ExtrasJson` 逐字段校验类型，缺失使用默认值，类型错误/未知枚举值/非法 ResourceLocation 记录 `[cgcmoverrider] Malformed extras field ...` 警告并继续加载其余字段；嵌套 `bullet` / `hidden_attachment` 使用 CGC 现有 `_BulletData::fromJson` / `AttachmentData::fromJson` 并执行 `validate()`，失败时记录警告并置空。
- 挂载与同步：CGC 数据类的 `fromJsonReader` 实际在静态 `PARSER` 上调用 `readCustomKey`（并非新建 Pojo），因此 `ResourcePojoMixin` 将读取到的 `extras` 与索引元数据暂存到线程局部解析帧，在对应类型 `fromJsonReader` 返回时挂载到真正 Pojo（`ExtrasCapture`），`copyTo` 返回时复制扩展数据；`writeCustomValue` 写回原始 JSON，使 CGC 现有 `S2CMessageSyncDataPack` 双端同步自动携带这些字段。
- 索引元数据：`misc`、`preview`、`preview_scale`（枪械/配件默认 40、弹药默认 30）、`preview_offset_x/y/z`、`preview_title`、`preview_detail`、`tooltip_hide_flags` 以相同机制解析、保留原始键值并同步；`hidden` 复用 CGC `_DataIndex` 既有 `hide_in_game`（旧键 `hidden`）解析，`Extras.isHidden(index)` 统一读取，不重复建模。
- 查询入口：`Extras.getGunExtras` / `getAttachmentExtras` / `getBulletExtras` / `getIndexExtras` 对未声明扩展的数据返回共享默认值对象。
- 范围边界：未修改 CGC 类，未新增网络消息或平行网络通道，未包含原项目资产，`core` 无平台 import。

## 暂缓与限制

- `AMMO_DATA` 与 `RESISTANCE_TABLE_DATA` 资源管理器与双端同步暂缓：CGC `SyncDataType` 为编译期枚举，`S2CMessageSyncDataPack` 通过 `NetworkUtils.writeEnumMap`（`FriendlyByteBuf::writeEnum`，按 ordinal 序列化），客户端 `SyncDataCache.rebuildFromNetworkAsync` 对该枚举做穷举 switch；不改 CGC 类时，仅靠 Mixin 扩展枚举需同步改写 `_AllDataManager` 私有缓存列表与客户端 switch 映射，属推测性侵入改动，另建同步通道又违反“不建平行网络系统”约定，因此留待 CGC 提供扩展同步类型。
- `GunExtraAmmo.reference` 与 `ResistanceTable.reference` 仅保存引用标识；内联 `ammo_types` 与 `block_table.table` 条目可正常解析并随 `extras` 同步，引用外部文件待上述资源管理器接入。
- 未移植 TaCZ `CommonGunIndex` / `CommonAttachmentIndex` 的 `checkData` 强校验；当前以字段级容错解析 + 警告替代，避免单个错误字段导致整个枪包失效；语义校验可按下游玩法需要在 F03–F10 补充。
- 解析结果暂未被 F02–F10 消费，游戏内暂无可见行为变化。

## 待测试项与测试状态

> 状态说明：`[ ]` 未测试 / 待测试；`[x]` 已测试通过；`[!]` 测试失败（请在条目下附现象）。
> 以下为分支创建时的原始测试清单备份；通过项请从根目录 `TESTING.md` 移出并归档到本节。

### 扩展数据解析

- [ ] 服务端加载含合法 `extras` 的枪械/配件/子弹数据（如 `durability`、`shield`、`deflection`、`block_table.table` 内联条目）后无异常/无 Mixin 应用失败，枪械可正常使用
- [ ] `extras` 字段类型错误（如 `durability: "abc"`、`shield.blocking_angle: "x"`、未知枚举值）时，日志出现 `[cgcmoverrider] Malformed extras field ...` 警告，其余字段与该枪包仍正常加载
- [ ] 枪械/配件/弹药索引加入 `misc`、`preview`、`preview_scale`、`preview_offset_x/y/z`、`preview_title`、`preview_detail`、`tooltip_hide_flags` 及 `hidden`/`hide_in_game`：服务端与客户端加载/重载无报错（展示效果待 F02/F27）
- [ ] `ammo_types` 内嵌 `bullet` / `hidden_attachment` 与 `block_table.table` 内联条目在服务端、客户端同步解析无报错；仅填写 `reference` 的条目当前不会加载外部 `AMMO_DATA`/`RESISTANCE_TABLE_DATA` 文件（暂缓项）
- [ ] 服务端执行资源重载或客户端重连后，客户端通过 CGC 数据包同步获得 extras 且无解析错误/无 `extras` 丢失告警
