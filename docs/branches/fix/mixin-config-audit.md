# 分支处理记录：fix/mixin-config-audit

> 本文件保存 `fix/mixin-config-audit` 分支的 Mixin 放置与 Mixin 配置审计结论、修改内容与验证结果。
> 测试主清单仍见根目录 [TESTING.md](../../../TESTING.md)；本分支未新增游戏内测试项。

## 基本信息

- 分支：`fix/mixin-config-audit`（基于 `core1.20.1` 最新 `e62515d Merge pull request #16 from XColorful/feature/flashlight-and-scope-rendering`）
- PR：https://github.com/XColorful/CGC-Mixin-Overrider/pull/17（已合并）
- 基线：`e62515d`（已包含 F22/F23 `feature/flashlight-and-scope-rendering`）
- CGC 参考：`D:\Github\Custom-Gun-Continued` 的 `core1.20.1`（`f0991ebbb`）
- 范围：审计本仓库全部 Mixin 的模块归属、包名与 mixin 配置登记，按 CGC 的 core / forge 双侧结构修复
- 运行时验证：**未执行**（仅编译、reobfJar 与 jar 内容校验）

## 审计发现

对照 CGC：通用 Mixin 放 `core/.../core.mixin`、客户端 Mixin 放 `core/.../client.mixin`，登记在 `core/src/main/resources/*.mixins.json`（`mixin_config_file`）；引用 Forge API 的 Mixin 放 `forge-compat/.../forge.mixin` 或 `forgeclient.mixin`，登记在 `forge-compat/src/main/resources/*forge*.mixins.json`（`mixin_config_file_forge`）；`forge-compat/build.gradle` 的 manifest `MixinConfigs` 拼接两组配置。

审计前状态与发现：

1. **90 个 Mixin 全部放在 forge 侧，且均不依赖 Forge。**
   - `forge-compat/src/main/java/dev/xcolorful/cgcmixin/overrider/forge/mixin/` 下 38 个通用 Mixin；
   - `forge-compat/src/main/java/dev/xcolorful/cgcmixin/overrider/forgeclient/mixin/` 下 52 个客户端 Mixin；
   - 全量检查 90 个文件的 import 与引用：无任何 `net.minecraftforge.*`、`net.neoforged.*`、Forge 事件、`IForge*` 扩展接口、`MinecraftForge`/`ForgeHooks`/`ForgeRegistries`/`FML*` 等引用；目标全部为 CGC（`dev.xcolorful.customgun.*`）或 Minecraft 原版类；注释中出现 "Forge" 仅为说明文字。
   - F22/F23 新增的 `AttachmentModelRenderMixin` 仅引用 CGC `_AttachmentModelRender`、`ScopeManager`/`ScopeLensComposition`、原版 `PoseStack`/`RenderType`/`ItemDisplayContext`/`ItemStack` 与 Mixin API，无 Forge 依赖，同样属于 core 侧客户端 Mixin。
   - 按放置规则，90 个 Mixin 全部应归 `core` 侧：通用进 `...core.mixin`，客户端进 `...client.mixin`。
2. **core 侧 mixin 配置的 `package` 指向 forge 包。**
   - `core/src/main/resources/cgcmoverrider.mixins.json` 的 `package` 原为 `dev.xcolorful.cgcmixin.overrider.forge.mixin`（38 条 `mixins`）；
   - `core/src/main/resources/cgcmoverriderclient.mixins.json` 的 `package` 原为 `dev.xcolorful.cgcmixin.overrider.forgeclient.mixin`（52 条 `client`）；
   - 两份配置位于 `core` 资源中却引用 `forge-compat` 的类，属于模块归属错位。
3. **forge 侧 mixin 配置缺失。**
   - `forge-compat/src/main/resources/` 目录不存在，没有 `cgcmoverriderforge.mixins.json` / `cgcmoverriderforgeclient.mixins.json`；
   - `gradle.properties` 缺少 `mixin_config_file_forge`；
   - `forge-compat/build.gradle` 的 manifest `MixinConfigs` 只写 `mixin_config_file`，未拼接 forge 侧配置。
4. **其余项核对正常。**
   - `cgcmoverrider.mixins.json` 38 条 `mixins` 与 `forge/mixin` 下 38 个类一一对应；`cgcmoverriderclient.mixins.json` 52 条 `client` 与 `forgeclient/mixin` 下 52 个类一一对应；无遗漏、无重复、无多余条目、无 `server` 条目；
   - 两份配置均含 `minVersion: 0.8`、`compatibilityLevel: JAVA_17`、`refmap: cgcmoverrider.refmap.json`、`injectors.defaultRequire: 1`；
   - `forge-compat/build.gradle` 已启用 Mixin Gradle 插件、`add sourceSets.main, "cgcmoverrider.refmap.json"`、`annotationProcessor` 使用 `org.spongepowered:mixin:0.8.5:processor`，并合并 `core` 的源码与资源；`core/build.gradle` 不配置 Mixin 注解处理器，与 CGC 一致；
   - 其它源码无对旧 `forge.mixin` / `forgeclient.mixin` 包的直接类型引用（仅注释提及类名）。

## 修改内容

- 将 38 个通用 Mixin 从 `forge-compat/src/main/java/dev/xcolorful/cgcmixin/overrider/forge/mixin/` 迁移到 `core/src/main/java/dev/xcolorful/cgcmixin/overrider/core/mixin/`，package 改为 `dev.xcolorful.cgcmixin.overrider.core.mixin`；保留原有 `@PureAiGenerated` / `@NeedHumanReview` 注解与方法实现不变。
  - 迁移清单：`AmmoIndexMixin`、`AttachmentCategoryMixin`、`AttachmentDataMixin`、`AttachmentIndexMixin`、`AttachmentTabMixin`、`BulletDataMixin`、`DefaultGunActionTimingMixin`、`DefaultGunAttackMixin`、`DefaultGunFireMixin`、`EntityProjectileDiscardMixin`、`EntitySkillCompatMixin`、`GunAttackManagerMixin`、`GunDataMixin`、`GunExtraAmmoMixin`、`GunIndexMixin`、`GunInventoryAmmoMixin`、`GunItemUnderBarrelMixin`、`GunProjectileConstructorMixin`、`GunProjectileProcessMixin`、`GunScriptApiMixin`、`GunTabMixin`、`LivingEntityBlindMixin`、`LivingShooterAimMixin`、`LivingShooterAspectAccessor`、`LivingShooterBoltLockMixin`、`LivingShooterDrawMixin`、`LivingShooterProneMixin`、`LivingShooterZoomLockMixin`、`LivingShooterZoomMixin`、`MobBlindMixin`、`ProjectileImpactManagerMixin`、`ProjectileMissileMixin`、`ProjectilePhysicsManagerMixin`、`ResourcePojoMixin`、`ServerGamePacketListenerImplMixin`、`ShooterGunModifierCacheMixin`、`TempExplodeMixin`、`TempExplodeProjectileExplosionMixin`
- 将 52 个客户端 Mixin 从 `forge-compat/src/main/java/dev/xcolorful/cgcmixin/overrider/forgeclient/mixin/` 迁移到 `core/src/main/java/dev/xcolorful/cgcmixin/overrider/client/mixin/`，package 改为 `dev.xcolorful.cgcmixin.overrider.client.mixin`；保留原有注解与方法实现不变。
  - 迁移清单：`AmmoEnchantmentInfoPartMixin`、`AmmoParticleSpawnerMixin`、`AnimatedModelObjectMixin`、`AnimationStateContextMixin`、`AttachmentBaseInfoPartMixin`、`AttachmentCategorySlotMixin`、`AttachmentModelRenderMixin`、`AttachmentRenderMixin`、`BeamRenderMixin`、`BedrockCubeBoxMixin`、`BedrockCubePerFaceMixin`、`BedrockPartMixin`、`CameraAccessMixin`、`ClientAmmoTooltipExtensionMixin`、`ClientAttachmentTooltipExtensionMixin`、`ClientGunTooltipContextMixin`、`ClientGunTooltipExtensionMixin`、`ClientResourceApiMixin`、`DefaultGunHudMixin`、`EntityTurnMixin`、`FunctionalBedrockPartMixin`、`GunAnimationStateContextMixin`、`GunBaseInfoPartMixin`、`GunCameraHelperMixin`、`GunDisplayInstanceMixin`、`GunFirstPersonRenderMixin`、`GunItemRendererMixin`、`GunProjectileRendererMixin`、`GunRefitScreenExtensionMixin`、`GunRefitScreenMixin`、`GunStateInfoPartMixin`、`GunTooltipMixin`、`InventorySwapPaintMixin`、`ItemDurabilityBarMixin`、`KeyboardInputMixin`、`LocalShooterAimLockMixin`、`LocalShooterAimMixin`、`LocalShooterAspectAccessor`、`LocalShooterBoltLockMixin`、`LocalShooterBoltMixin`、`LocalShooterInspectLockMixin`、`LocalShooterReloadLockMixin`、`LocalShooterShootLockMixin`、`LocalShooterSprintLockMixin`、`LocalShooterSwitchFireModeLockMixin`、`LocalShooterZoomLockMixin`、`MinecraftKeybindMixin`、`ModelObjectMixin`、`MuzzleFlashRenderMixin`、`ObjectAnimationRunnerMixin`、`ShellRenderMixin`、`SoundPlayManagerMixin`
- `core/src/main/resources/cgcmoverrider.mixins.json`：`package` 改为 `dev.xcolorful.cgcmixin.overrider.core.mixin`，38 条 `mixins` 条目保持不变。
- `core/src/main/resources/cgcmoverriderclient.mixins.json`：`package` 改为 `dev.xcolorful.cgcmixin.overrider.client.mixin`，52 条 `client` 条目保持不变。
- 新增 `forge-compat/src/main/resources/cgcmoverriderforge.mixins.json`（`package: dev.xcolorful.cgcmixin.overrider.forge.mixin`，`mixins: []`，作为后续 Forge 通用 Mixin 的配置入口）。
- 新增 `forge-compat/src/main/resources/cgcmoverriderforgeclient.mixins.json`（`package: dev.xcolorful.cgcmixin.overrider.forgeclient.mixin`，`client: []`，作为后续 Forge 客户端 Mixin 的配置入口）。
- `gradle.properties`：新增 `mixin_config_file_forge=cgcmoverriderforge.mixins.json,cgcmoverriderforgeclient.mixins.json`。
- `forge-compat/build.gradle`：jar manifest `MixinConfigs` 改为 `mixin_config_file + "," + mixin_config_file_forge`，与 CGC 对齐。
- 无新增依赖、无新增资产；未改动 F22/F23 既有实现逻辑与 AI 标注。

## 验证结果

- `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :core:clean :forge-compat:clean --offline`：退出码 0，`BUILD SUCCESSFUL in 15s`，2 个任务执行。
- `JAVA_HOME="E:/Software/Minecraft/JDK/jdk-17" ./gradlew :forge-compat:compileJava :forge-compat:reobfJar --offline`：退出码 0，`BUILD SUCCESSFUL in 35s`，12 actionable tasks（10 executed，2 up-to-date）；`:core:compileJava`、`:core:jar`、`:forge-compat:compileJava`、`:forge-compat:reobfJar` 均成功，Mixin 注解处理器生成 refmap。告警均为既有告警（`AttachmentCategoryMixin` 的 `@Shadow` 字段告警、`FMLJavaModLoadingContext.get()` 弃用、若干 `ResourceLocation` 构造器移除告警），无错误。
- 检查 `forge-compat/build/libs/cgcmoverrider-0.0.0-forge-1.20.1.jar`：
  - `META-INF/MANIFEST.MF` 的 `MixinConfigs` 包含四个配置（`cgcmoverrider.mixins.json`、`cgcmoverriderclient.mixins.json`、`cgcmoverriderforge.mixins.json`、`cgcmoverriderforgeclient.mixins.json`，manifest 按规范折行）；
  - 根目录包含四份 mixins json 与 `cgcmoverrider.refmap.json`；refmap 中的键已变为迁移后的 `dev.xcolorful.cgcmixin.overrider.core.mixin` / `client.mixin` 包名；
  - 38 个通用 Mixin 类位于 `dev/xcolorful/cgcmixin/overrider/core/mixin/`（另含 `DefaultGunActionTimingMixin$1` 内部类，共 39 个 class），52 个客户端 Mixin 类位于 `dev/xcolorful/cgcmixin/overrider/client/mixin/`；
  - `dev/xcolorful/cgcmixin/overrider/forge/mixin/` 与 `forgeclient/mixin/` 无残留 class；jar 内无重复条目（共 776 条）。
- 检查 `core/build/libs/cgcmoverrider-0.0.0-core.jar`：包含两份 core mixin 配置、迁移后的 39 个 core.mixin class 与 52 个 client.mixin class，无旧 forge 包 Mixin class。

## 未验证项与后续注意

- 未启动游戏/专用服务端验证 Mixin 在 Forge 运行时实际应用（含 `AttachmentModelRenderMixin` 等多处注入）、客户端专用加载与 CGC 渲染/输入/技能行为；`TESTING.md` 中手动测试项仍未执行。
- 迁移后需在实机启动日志确认无 `Mixin apply failed` / `NoClassDefFoundError`，重点留意 Mixin 配置包名切换与客户端 Mixin 在专用服务端不加载。
- `cgcmoverriderforge.mixins.json` / `cgcmoverriderforgeclient.mixins.json` 当前为空数组占位；后续新增引用 Forge 的 Mixin 时必须放入 `forge-compat/.../forge.mixin` 或 `forgeclient.mixin`，并登记到对应 forge 配置，不要放回 core。
- 同级 Mixin 扩展仓库中尚未审计的仓库可按相同判据检查（Mesh/GunLib/Addon 已完成同类修复）。
