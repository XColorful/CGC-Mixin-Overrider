# 分支处理记录：fix/review-infrastructure

> 本文件保存 `fix/review-infrastructure` 分支对跨版本基础设施 review 清单（对照 CGC-Mixin-Addon `9525afe` 的 24 项处理）的审计结论、修改内容与验证结果。
> 测试主清单仍见根目录 [TESTING.md](../../../TESTING.md)；本分支未新增游戏内测试项。

## 基本信息

- 分支：`fix/review-infrastructure`（基于 `core1.20.1` 最新 `63896b1 Merge pull request #20 from XColorful/feature/iris-compat`）
- PR：https://github.com/XColorful/CGC-Mixin-Overrider/pull/21（待审查）
- 基线：`63896b1`
- 参考：`D:\Github\CGC-Mixin-Addon`（`9525afe`，只读）、`D:\Github\CGC-Tactical-Addon`、`D:\Github\Custom-Gun-Continued`（`core1.20.1`）、`.claude/skills/ai-generation-convention/SKILL.md`、CGC `resource-location-usage-convention`
- 范围：14 类基础设施检查项、同类全局问题清理、平台隔离与 AI 标注规则同步
- 构建验证：`JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" JAVA_TOOL_OPTIONS="-Dfile.encoding=UTF-8" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`，退出码 `0`，输出 `BUILD SUCCESSFUL`
- 运行时验证：**未执行**（仅编译、reobf 与静态检查）

## 逐项审计结论与修复

1. **主类 `CgcmOverrider` 与初始化流程**
   - 已修：`MOD_ID` 保持 `cgcmoverrider`。经 `git log` 检查本项目历史，初始提交即为 `cgcmoverrider`，未发现旧 modid（`MOD_ID_OLD1` 不适用于 Overrider，未添加）。
   - 已修：`CgcmOverrider.init(McSide, INetworkAdapter)` 对齐 CGC/Tactical 结构，接收 `McSide` 与 `INetworkAdapter`，初始化 `NetworkHandler`，并保留 `PlayerExtrasServer`、`GunScriptApiServer`、`CustomDisplayManager` 初始化；新增 `getMcSide()`。
   - 已修：`CgcmOverriderForge` 用 `CustomGunForge.getDist()` 判定 side，创建 `ForgeNetworkAdapter(CustomGunForge.mcRegistry, CgcmOverrider.MOD_ID, NetworkHandler.protocol_version)`，设置 `ForgeModInfoProvider`、`ForgeCompatBootstrap`、`BukkitHelper` 平台实现后调用 `CgcmOverrider.init`。

2. **Forge 事件隔离**
   - 已确认：core 内无 `net.minecraftforge.*`/`net.neoforged.*` import，无 `@SubscribeEvent`/Forge 事件类引用。
   - 已修：服务器与客户端 Forge 事件监听全部位于 `forge/init` 与 `forgeclient/init`，调用 core 逻辑；core 侧事件处理器通过 CGC `IEventHandler`/`CoreEventHandlers` 注册或在 `ForgeCommonSetup` 中注册。
   - 已修：原根包 `ForgeOverriderEvents`、`ForgeOverriderConfigEvents` 迁入 `forge/init` 并改名为 `ForgeServerEvent`、`ForgeModConfigEvent`；原 `ForgeOverriderSetup` 迁入 `forge/init/ForgeCommonSetup`；`ForgeCustomDisplayEvents` 迁入 `forge/init`；客户端对应类迁入 `forgeclient/init`。

3. **配置**
   - 已修：core 配置已使用 CGC `IModConfigSpecBuilder`/`ModConfigType`，全仓 core/forge-compat 无裸 `ForgeConfigSpec`。
   - 已修：`ServerConfig`、`ClientConfig`、`PreLoadConfig`、`PaintUiConfig`、`ScopeShaderConfig` 的配置路径、键与注释集中到 `core/api/config/ModConfigTag`、`ClientModConfigTag`。
   - 保持/已修：review 提交 `a2cca72` 指出平台侧 `ForgeOverriderConfig` 注册方式与 CGC 不一致；已改为 core `core/init/ModConfig` 与 `client/init/ClientModConfig` 在核心初始化阶段注册（见下节），删除 `ForgeOverriderConfig`，配置加载/重载监听保留在 `forge/init/ForgeModConfigEvent` 并委托 core `ModConfig.Event`。

4. **按键**
   - 已修：删除旧 Forge `KeyMapping` 逻辑类 `OverriderKeyMappings`。
   - 已修：新增 `client/api/minecraft/input/CustomInputKey`、`CustomInputCategory` 与 `core/api/minecraft/input/CustomInputKeyTag`、`CustomInputCategoryTag`；`SwitchAmmoKey`、`SwitchUnderBarrelKey`、`ToggleFlashlightKey` 改为继承 CGC `InputKey` 并实现 `IKeyMapping.Creator`，行为与原快捷键一致（`K` 选弹、`I` 下挂、`L` 手电筒）。
   - 已修：新增 `ClientKeyMappingRegistry`、`ClientInputCategory` 与 `forgeclient/init/ForgeClientKeyMappingRegistry`（结构对齐 Tactical/Addon），由 Forge `RegisterKeyMappingsEvent` 注册；core 不再监听 Forge 按键注册事件。`GunSwitchClientEventHandlers` 仅保留客户端 tick 锁定处理。
   - 已修：语言键从旧 `key.cgcmoverrider` 分类键改为 `key.category.cgcmoverrider.player`，三个快捷键语言键保持不变。

5. **网络**
   - 已修：新增 `core/network/NetworkHandler extends dev.xcolorful.customgun.core.network.NetworkHandler`（`protocol_version = 5`），通过 `ForgeNetworkAdapter` 初始化；删除旧 `forge/ForgeNetworkRegistry` 与重复 `SimpleChannel`/`NetworkRegistry` 逻辑。
   - 已修：32 个网络消息全部迁入 `core/network/message/{config,player,gun,camera,rotation,hud,skill,sound,projectile,hook,paint,shake}` 子包，客户端接收镜像迁入 `client/network/message/<category>`；消息注册集中在 `NetworkHandler#registerMessages`，ID 改为从 0 递增（不再使用旧 1000+ 硬编码 ID）。
   - 已修：可变长字符串与 `ResourceLocation` 编解码统一改用 CGC `NetworkUtils`（有界 `MAX` 字段保留原上限）；服务端槽位读取全部由 `inventory.selected` 改为 `InventoryUtils.getSelectedSlot(...)`。
   - 已修：`C2SMessageSwitchAmmo.ammoLocation` 等 RL 字段/变量按规范改为 `*Location` 命名。

6. **SendUtils**
   - 已修：新增 `core/util/SendUtils`（仿 Addon/Tactical），所有 Overrider 消息发送改走本 mod 的 `core.network.NetworkHandler`；CGC 的 `C2SMessageShooterAim` 发送保留在 `LocalShooterAimMixin` 中，继续走 CGC `SendUtils` 全限定名，避免协议混用。

7. **命令**
   - 已修：core 全部命令参数从原版 `EntityArgument`/`StringArgumentType` 等改为 CGC `CommandArgument`，权限判断改为 `CommandLevel.hasPermission(2)`。
   - 已修：新增 `core/init/CommandRegistry`、`client/init/ClientCommandRegistry`，Forge 侧由 `forge/init/ForgeCommandRegistry` 与 `forgeclient/init/ForgeClientCommandRegistry` 监听注册事件并委托 core；`SurfaceCommand` 从 `client/render/surface` 迁至 `client/command`。
   - 保持：`OverriderCommands` 根指令仍为 `cgcmoverrider`，未新增别名。

8. **Tag**
   - 已修：配置键/注释集中到 `core/api/config/{ModConfigTag,ClientModConfigTag}`；Tooltip 键集中到 `core/api/text/tooltip/TooltipTag`；按键分类/键名集中到 `core/api/minecraft/input/{CustomInputKeyTag,CustomInputCategoryTag}`。
   - 已确认：相关语言键在中英文 `lang` 文件中保持同步；用户可见文本未变，wiki 无需同步。

9. **日志**
   - 已确认/已修：`LogUtils.getLogger()` 仅保留在 `CgcmOverrider.LOGGER`；core 与 forge-compat 其余代码统一使用 `CgcmOverrider.LOGGER`，无重复 logger 创建。

10. **命名与 `@Nullable`**
    - 已修：`IGunGetter`/`IAmmoBoxGetter` 等 getter 结果在 core 局部声明处补充 `@Nullable`（约 30 处，按编译器与调用点核对）；`CustomGunHudOverlay` 等 `ammoStack` 改为 `ammoItem`。
    - 已修：`UnderBarrel.gunId`→`gunLocation`、`GunExtraAmmo.ammoId`→`ammoLocation`、`GunAmmoSwitchEvent.previousAmmoId/currentAmmoId`→`*Location`、`PaintUpdate.moduleId`→`moduleLocation` 等 RL 字段改名；`getDisplayId`→`getDisplayLocation`、`getCurrentAmmoId`→`getCurrentAmmoLocation`、`getSelectableAmmoIds`→`getSelectableAmmoLocations`、`isValidAmmoId`→`isValidAmmoLocation`、`getCurrentExtraAmmoId`/`setCurrentExtraAmmoId`→`*ExtraAmmoLocation`、`getAvailableAmmoIds`→`getAvailableAmmoLocations` 等内部方法同步改名；局部 `ResourceLocation` 变量统一 `var` 与 `Location` 后缀。
    - 保持：脚本 API 公开方法名 `getCurrentExtraAmmoId`、`setCurrentExtraAmmoId`、`getCurrentAmmoId`、`getAvailableAmmoIds` 及 `getUnderBarrelGunId` 按 wiki 契约保留原名，只把内部实现指向 `*Location` 版本。

11. **物品栏能力**
    - 已确认：core/forge-compat 无 `IItemHandler`、`CapabilityManager`、`net.minecraftforge.common.capabilities` 直接引用；本 mod 无外部容器访问路径，未引入新的能力封装。若后续接入外部容器，须使用 CGC `IInventoryCapability`。

12. **平台隔离（第三方兼容层）**
    - 已修：`BukkitForge`、`MythicMobsForge`、`PlaceholderAPIForge` 改为 core facade + backend 接口（`IBukkitBridge`、`IMythicMobsBackend`、`IPlaceholderAPIBackend`），core 不再含反射/平台字符串实现；反射实现迁至 `forge/compat/{bukkit,mythicmobs,placeholderapi}`，由 `forge/compat/ForgeCompatBootstrap` 注入。
    - 已修：`ForgeModInfoProvider` 迁至 `forge/compat`，由 `CgcmOverriderForge` 注册；core 无 `net.minecraftforge`/`net.neoforged`/`org.bukkit` import。
    - 已确认：core 仍引用的非 MC 第三方 API 仅为既有 `org.objectweb.asm`（`RendererCapabilitiesContract`）与 `io.netty.buffer.Unpooled`（`PaintUpdate` 字节读写），不属于平台/loader 事件 API，未扩大范围。

13. **注册时机**
    - 已修：网络消息注册与 CGC 事件处理器注册移入 `forge/init/ForgeCommonSetup` 的 `FMLCommonSetupEvent`（`enqueueWork`），core 逻辑由 `core/init/CommonSetup` 承接；不再在模组构造阶段注册事件/网络。
    - 保持：`CustomDisplayEntities`、`OverriderCreativeTabs` 的 DeferredRegister 按 Forge 要求在构造阶段注册到 mod bus；配置注册同第 3 项说明，属构造期必需。

14. **包分类与旧文件清理**
    - 已修：网络消息按类别子包、命令与初始化类归入 `init`/`command`/`api`，与 Addon/Tactical 结构一致。
    - 已修：删除旧 `ForgeNetworkRegistry`、`OverriderKeyMappings` 及迁移后的旧路径文件；无重复旧类残留。
    - 已确认：Mixin 配置与迁移后的 Mixin 包名未受影响（延续 `fix/mixin-config-audit` 结论），本分支未新增/移动 Mixin。

## 文档与标注规则

- `.claude/skills/ai-generation-convention/SKILL.md`：补充规则“若类本身已添加 `@PureAiGenerated`，类内方法不再重复添加 `@PureAiGenerated` / `@NeedHumanReview`；仅当类上没有 `@PureAiGenerated` 时方法才单独添加”，作为独立文档提交。
- 本次新增代码按新规则仅在类级标注：新建的 25 个顶层类/接口/枚举以及 4 个内部/嵌套类型均只保留类级 `@NeedHumanReview` + `@PureAiGenerated`（内部类自身独立标注）；已存在类的新增方法不重复加方法级注解。

## 构建与静态检查

- Gradle 构建：`:forge-compat:compileJava :forge-compat:reobfJar --offline` 退出码 `0`，`BUILD SUCCESSFUL`（核心编译、jar、reobfJar 均成功；告警为既有 `ResourceLocation` 构造器弃用与少量无关告警，无错误）。
- 剩余 `@NeedHumanReview(todo = ...)`：`0` 处。
- core 平台 import：`grep -rn "^import .*\\(net\\.minecraftforge\\|net\\.neoforged\\|org\\.bukkit\\)" core/src/main/java` 无结果；core 无 `net.minecraftforge`/`net.neoforged`/`org.bukkit` 文本引用。
- 其它静态检查：`LogUtils.getLogger` 仅 `CgcmOverrider`；`inventory.selected`、`ForgeConfigSpec`、core 内 `SubscribeEvent`/`RegisterKeyMappingsEvent`/`SimpleChannel`/`NetworkRegistry`/`IItemHandler` 均为 `0` 处；`@NeedHumanReview(todo` 为 `0` 处。
- 资源变更：仅修改 `core/src/main/resources/assets/cgcmoverrider/lang/{en_us,zh_cn}.json`（替换键分类键名），未新增贴图/模型/音频资源。
- 新增 AI 标记统计：新增代码共 `@PureAiGenerated` 30 处、`@NeedHumanReview` 30 处（25 个新顶层类型 + 4 个新内部/嵌套类型各 1 对，加 `CgcmOverrider` 类级新增 1 对）；迁移的既有文件保留原有注解不变。

## Review 提交 a2cca72 处理与全仓同类自查

- 处理 `ForgeOverriderConfig` 上 `@NeedHumanReview(todo = "注册方式跟CGC不一致")`：
  - 新增 `core/init/ModConfig`（SERVER 配置）与 `client/init/ClientModConfig`（CLIENT 配置），使用 `CustomGun.getModConfigSpecBuilder()` / `IModConfigSpecBuilder` / `ModConfigType` 在核心初始化流程中注册；`CgcmOverrider.init` 调用 `ModConfig.init()`，`CgcmOverriderClient.init` 调用 `ClientModConfig.init()`，配置项、键与生成文件保持不变。
  - 删除 `forge/ForgeOverriderConfig.java`；`ForgeModConfigEvent` 改用 CGC `ModConfigTypeHelper.convert(...)` 并将加载/重载委托给 core `ModConfig.Event`（保持 modid 与逻辑服务端过滤，仅 SERVER 配置触发在线玩家重发），平台层不再手动 `buildAndRegister`。
  - `ServerConfig` 类注释同步为由 core `ModConfig` 注册。
- 全仓同类自查结论：
  - `forge-compat` 根包仅保留模组入口 `CgcmOverriderForge`，`forgeclient` 根包仅保留 `CgcmOverriderForgeClient`；事件/按键/命令/配置/兼容实现分别位于 `forge/init`、`forge/compat/**`、`forgeclient/init`；`core` 根包仅保留 `CgcmOverrider` 与 `CgcmOverriderClient`，与 CGC/Tactical/Addon 布局一致。
  - Forge 事件监听均使用 `@Mod.EventBusSubscriber` + `@SubscribeEvent`；实体与创造页使用 CGC `IRegistrar` 并在模组构造阶段 `registerAll`，与 Tactical 主类一致；未发现模组主类散落手动事件/按键/命令/网络注册，也未发现与 core `CommonSetup`/`CgcmOverrider.init` 重复注册。
  - 按键、命令、网络与兼容层保持上一轮修复结果不变。
- 全仓冗余 AI 标注清理（用户追加要求）：
  - 按 Java AST 逐文件扫描，清理 520 个文件中类级已有 `@PureAiGenerated` 的方法级冗余 `@PureAiGenerated`/`@NeedHumanReview` 共 6126 处注解节点；类级无 `@PureAiGenerated` 的 6 处方法级标注（`VariableService.VariableResolver#resolve`、`CustomDisplayEntity.EntityDelegate#accept`、`CustomDisplayEntity.BroadcastDelegate#test`）保留。
  - 新增类型 `ModConfig`、`ModConfig.Event`、`ClientModConfig` 各按类级标注 1 对 `@NeedHumanReview` + `@PureAiGenerated`（新增 `@PureAiGenerated` 3 处、`@NeedHumanReview` 3 处），类内方法不重复标注。
- 公开文档：配置文件路径、键与行为未变，无需同步 Wiki。

## 构建与静态检查（补充）

- review 处理后重跑 `:forge-compat:compileJava :forge-compat:reobfJar --offline`：退出码 `0`，`BUILD SUCCESSFUL`（`core:compileJava`、`forge-compat:compileJava`、`reobfJar` 通过；仅有既有弃用/Shadow 告警）。
- `@NeedHumanReview(todo` 为 `0`；core 平台 import 为 `0`；无新增美术/音频资源或第三方依赖；AST 复查无类级 `@PureAiGenerated` 下的冗余方法标注（仅保留上述 6 处）。

## 未验证项与后续注意

- 未启动游戏客户端/专用服务端实机验证：双方同时更新后的 `ForgeNetworkAdapter` 握手、32 个消息按新包/ID 收发、配置加载与重载同步、命令 `/cgcmoverrider` 与客户端指令、键位注册及 `K`/`I`/`L` 行为、重新归类后的兼容层（Bukkit/MythicMobs/PlaceholderAPI）反射调用。
- 网络协议号仍为 `5`，但旧 `ForgeNetworkRegistry` 的 1000+ 硬编码 ID 已改为 `NetworkHandler` 顺序 ID；客户端与服务端必须同步更新，不保证旧版单侧兼容。
- 配置注册仍在模组构造阶段（Forge 要求），其余事件/网络注册已移入 `ForgeCommonSetup`；具体加载顺序需在实机日志确认无 CGC 初始化前调用。
- `ForgeCommonSetup` 注册的 CGC 事件处理器覆盖情况（护盾/耐久/破坏进度/子弹/钩爪/冲刺/动作锁/旋转/相机/导弹/涂装/技能）需在对应游戏玩法回归中确认事件触发正常。
- 按键 `RegisterKeyMappingsEvent` 的 `registerInputCategories` 在 1.20.1 Forge 为无操作回调（与 Addon 一致），需确认客户端按键分类显示与原版一致。
