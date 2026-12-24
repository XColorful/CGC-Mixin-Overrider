package dev.xcolorful.cgcmixin.overrider.core.skill.expression;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.camera.CameraTraceResult;
import dev.xcolorful.cgcmixin.overrider.core.camera.CameraViewStateManager;
import dev.xcolorful.cgcmixin.overrider.core.durability.GunDurabilityManager;
import dev.xcolorful.cgcmixin.overrider.core.extras.BulletExtraHolder;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtraAmmoResolver;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunKeys;
import dev.xcolorful.cgcmixin.overrider.core.extras.MissileData;
import dev.xcolorful.cgcmixin.overrider.core.extras.Shield;
import dev.xcolorful.cgcmixin.overrider.core.missile.MissileManager;
import dev.xcolorful.cgcmixin.overrider.core.shield.ShieldManager;
import dev.xcolorful.cgcmixin.overrider.core.signal.SignalManager;
import dev.xcolorful.cgcmixin.overrider.core.skill.context.SkillContext;
import dev.xcolorful.cgcmixin.overrider.core.underbarrel.GunUnderBarrelResolver;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.ShooterProperty;
import dev.xcolorful.customgun.core.api.entity.ShootState;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.entity.projectile.IGunProjectileGetter;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.BoltType;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.api.resource.ResourceTag;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.customgun.core.resource.data.data.gun._BulletData;
import dev.xcolorful.customgun.core.resource.data.data.gun.bullet._ExplosionData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * F13 表达式内置变量注册表（对应上游 {@code Variables} 与 {@code AmmoVariables}）。
 * <p>
 * 变量名大小写不敏感；未接入的数据源（如 F23 夜视/热成像覆盖、导弹飞行剖面）返回上游约定的缺省值。
 * CGC 适配差异在分支记录中列出。
 */
@NeedHumanReview
@PureAiGenerated
public final class Variables {

    @NeedHumanReview
    @PureAiGenerated
    @FunctionalInterface
    public interface VariableGetter {
        ExpressionValue get(SkillContext context, @Nullable Entity target);
    }

    private static final Map<String, VariableGetter> VARIABLES = new HashMap<>();

    static {
        registerAll();
    }

    private Variables() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register(String name, VariableGetter getter) {
        VARIABLES.put(name.toLowerCase(Locale.ROOT), getter);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean has(String name) {
        return name != null && VARIABLES.containsKey(name.toLowerCase(Locale.ROOT));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ExpressionValue get(String name, SkillContext context, @Nullable Entity target) {
        if (name == null || context == null) {
            return ExpressionValue.nullValue();
        }
        VariableGetter getter = VARIABLES.get(name.toLowerCase(Locale.ROOT));
        if (getter == null) {
            return ExpressionValue.nullValue();
        }
        try {
            return getter.get(context, target);
        } catch (RuntimeException exception) {
            return ExpressionValue.nullValue();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void registerAll() {
        register("Damage", (context, target) -> ExpressionValue.of(context.getDamageAmount()));
        register("HitPos", (context, target) -> {
            Vec3 pos = context.getPos();
            return pos == null ? emptyArray() : ExpressionValue.ofNullable(new Double[]{pos.x, pos.y, pos.z});
        });
        register("HitBlockPos", (context, target) -> {
            var pos = context.getBlockPos();
            return pos == null ? emptyArray() : ExpressionValue.ofNullable(new Integer[]{pos.getX(), pos.getY(), pos.getZ()});
        });
        register("HitBlockFace", (context, target) ->
                ExpressionValue.of(context.getBlockHitResult() == null ? "none" : context.getBlockHitResult().getDirection().getName()));
        register("HitBlockID", (context, target) -> {
            if (context.getBlockPos() == null) {
                return ExpressionValue.of("unknown");
            }
            Entity bullet = context.getBullet();
            Entity levelEntity = bullet != null ? bullet : context.getSelf();
            var key = CustomGun.getMcRegistry().getBlockRl(levelEntity.level().getBlockState(context.getBlockPos()).getBlock());
            return ExpressionValue.of(key == null ? "unknown" : key.toString());
        });
        register("HitPart", (context, target) -> ExpressionValue.of(context.getHitPart()));
        register("TicksElapsed", (context, target) -> {
            MinecraftServer server = CustomGun.getMinecraftServer();
            return ExpressionValue.of(server == null ? 0 : server.getTickCount() - context.getServerTick());
        });
        register("Name", (context, target) -> ExpressionValue.of(resolveEntity(context, target).getName().getString()));
        register("UUID", (context, target) -> ExpressionValue.of(resolveEntity(context, target).getUUID().toString()));
        register("ID", (context, target) -> ExpressionValue.of(resolveEntity(context, target).getId()));
        register("HP", (context, target) -> {
            Entity entity = resolveEntity(context, target);
            return ExpressionValue.of(entity instanceof LivingEntity living ? living.getHealth() : 0.0f);
        });
        register("MaxHP", (context, target) -> {
            Entity entity = resolveEntity(context, target);
            return ExpressionValue.of(entity instanceof LivingEntity living ? living.getMaxHealth() : 0.0f);
        });
        register("Hunger", (context, target) -> {
            Entity entity = resolveEntity(context, target);
            return ExpressionValue.of(entity instanceof Player player ? player.getFoodData().getFoodLevel() : 0);
        });
        register("Language", (context, target) -> {
            Entity entity = resolveEntity(context, target);
            return ExpressionValue.of(entity instanceof ServerPlayer player ? player.getLanguage() : "en_us");
        });
        register("Pos", (context, target) -> {
            Entity entity = resolveEntity(context, target);
            Vec3 pos = entity.position();
            return ExpressionValue.ofNullable(new Double[]{pos.x, pos.y, pos.z, (double) entity.getYRot(), (double) entity.getXRot()});
        });
        register("DeltaSpeed", (context, target) ->
                ExpressionValue.of(resolveEntity(context, target).getDeltaMovement().length()));
        register("Crouching", (context, target) -> ExpressionValue.of(resolveEntity(context, target).isCrouching()));
        register("OnGround", (context, target) -> ExpressionValue.of(resolveEntity(context, target).onGround()));
        register("Moving", (context, target) ->
                ExpressionValue.of(resolveEntity(context, target).getDeltaMovement().lengthSqr() > 1.0e-4));
        register("Sprinting", (context, target) -> ExpressionValue.of(resolveEntity(context, target).isSprinting()));

        register("MaxAmmoCount", (context, target) -> {
            ItemStack gunItem = mainHand(context, target);
            @Nullable IGun iGun = IGunGetter.fromItemStack(gunItem);
            return ExpressionValue.of(iGun == null ? -1 : iGun.getMagAmmoLimit(gunItem));
        });
        register("AmmoCount", (context, target) -> {
            ItemStack gunItem = mainHand(context, target);
            @Nullable IGun iGun = IGunGetter.fromItemStack(gunItem);
            return ExpressionValue.of(iGun == null ? -1 : iGun.getMagAmmoCount(gunItem));
        });
        register("AmmoID", (context, target) -> {
            ItemStack gunItem = mainHand(context, target);
            @Nullable IGun iGun = IGunGetter.fromItemStack(gunItem);
            if (iGun == null) {
                return ExpressionValue.of("unknown");
            }
            var ammoLocation = GunExtraAmmoResolver.getCurrentAmmoLocation(gunItem);
            return ExpressionValue.of(ammoLocation == null ? "unknown" : ammoLocation.toString());
        });
        register("FireMode", (context, target) -> {
            ItemStack gunItem = mainHand(context, target);
            @Nullable IGun iGun = IGunGetter.fromItemStack(gunItem);
            return ExpressionValue.of(iGun == null ? -1 : iGun.getFireModeType(gunItem).index);
        });
        register("CurrentDurabilityDamage", (context, target) -> {
            ItemStack gunItem = mainHand(context, target);
            return ExpressionValue.of(IGunGetter.fromItemStack(gunItem) == null ? 0 : GunExtrasNbt.getDurabilityDamage(gunItem));
        });
        register("Durability", (context, target) -> {
            ItemStack gunItem = mainHand(context, target);
            if (IGunGetter.fromItemStack(gunItem) == null) {
                return ExpressionValue.of(0);
            }
            return ExpressionValue.of(dev.xcolorful.cgcmixin.overrider.core.extras.ExtrasLookup.getGunExtras(gunItem).durability());
        });
        register("WheelScrollDelta", (context, target) -> ExpressionValue.of(context.getScrollDelta() == null ? 0 : context.getScrollDelta()));
        register("Aiming", (context, target) -> {
            Entity entity = resolveEntity(context, target);
            if (!(entity instanceof LivingEntity living)) {
                return ExpressionValue.of(false);
            }
            return ExpressionValue.of(ILivingShooterGetter.cgc$fromLivingEntity(living).cgc$getShooterProperty().isAiming);
        });
        register("AimingProgress", (context, target) -> {
            Entity entity = resolveEntity(context, target);
            if (!(entity instanceof LivingEntity living)) {
                return ExpressionValue.of(0.0);
            }
            return ExpressionValue.of(ILivingShooterGetter.cgc$fromLivingEntity(living).cgc$getSynAimingProgress());
        });
        register("ChargeProgress", (context, target) -> {
            Entity entity = resolveEntity(context, target);
            if (!(entity instanceof LivingEntity living)) {
                return ExpressionValue.of(0.0);
            }
            return ExpressionValue.of(ILivingShooterGetter.cgc$fromLivingEntity(living).cgc$getShooterProperty().chargeProgress);
        });
        register("EXP", (context, target) -> {
            Entity entity = resolveEntity(context, target);
            return ExpressionValue.of(entity instanceof Player player ? player.totalExperience : 0);
        });
        register("UsingUnderBarrel", (context, target) -> {
            ItemStack gunItem = mainHand(context, target);
            return ExpressionValue.of(GunUnderBarrelResolver.isUsingUnderBarrel(gunItem));
        });
        register("Locking", (context, target) -> {
            Entity entity = resolveEntity(context, target);
            return ExpressionValue.of(entity instanceof ServerPlayer player && MissileManager.getLockingTarget(player) != null);
        });
        register("LockingTime", (context, target) -> {
            Entity entity = resolveEntity(context, target);
            return ExpressionValue.of(entity instanceof ServerPlayer player ? MissileManager.getLockingTime(player) : 0);
        });
        register("ZoomLevel", (context, target) -> ExpressionValue.of(context.getZoom() == null ? -1 : context.getZoom()));
        register("IsBlocked", (context, target) -> ExpressionValue.of(Boolean.TRUE.equals(context.getBlocked())));
        register("BlockingFactor", (context, target) -> ExpressionValue.of(context.getBlockingFactor()));

        registerModifierVariables();
        registerBulletVariables();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void registerModifierVariables() {
        register("RPMModifier", (context, target) -> gunModifierValue(context, target, 1.0,
                (shooter, gunItem) -> GunExtrasNbt.getRpmModifier(shooter, gunItem)));
        register("AllRecoilModifier", (context, target) -> gunModifierValue(context, target, 1.0,
                (shooter, gunItem) -> GunExtrasNbt.getRecoilModifier(shooter, gunItem, null)));
        register("StandRecoilModifier", (context, target) -> gunModifierValue(context, target, 1.0,
                (shooter, gunItem) -> GunExtrasNbt.getRecoilModifier(shooter, gunItem, ShootState.STAND)));
        register("MoveRecoilModifier", (context, target) -> gunModifierValue(context, target, 1.0,
                (shooter, gunItem) -> GunExtrasNbt.getRecoilModifier(shooter, gunItem, ShootState.MOVE)));
        register("SneakRecoilModifier", (context, target) -> gunModifierValue(context, target, 1.0,
                (shooter, gunItem) -> GunExtrasNbt.getRecoilModifier(shooter, gunItem, ShootState.SNEAK)));
        register("LieRecoilModifier", (context, target) -> gunModifierValue(context, target, 1.0,
                (shooter, gunItem) -> GunExtrasNbt.getRecoilModifier(shooter, gunItem, ShootState.PRONE)));
        register("AimRecoilModifier", (context, target) -> gunModifierValue(context, target, 1.0,
                (shooter, gunItem) -> GunExtrasNbt.getRecoilModifier(shooter, gunItem, ShootState.AIM)));
        register("AllSpreadModifier", (context, target) -> gunModifierValue(context, target, 1.0,
                (shooter, gunItem) -> GunExtrasNbt.getSpreadModifier(shooter, gunItem, null)));
        register("StandSpreadModifier", (context, target) -> gunModifierValue(context, target, 1.0,
                (shooter, gunItem) -> GunExtrasNbt.getSpreadModifier(shooter, gunItem, ShootState.STAND)));
        register("MoveSpreadModifier", (context, target) -> gunModifierValue(context, target, 1.0,
                (shooter, gunItem) -> GunExtrasNbt.getSpreadModifier(shooter, gunItem, ShootState.MOVE)));
        register("SneakSpreadModifier", (context, target) -> gunModifierValue(context, target, 1.0,
                (shooter, gunItem) -> GunExtrasNbt.getSpreadModifier(shooter, gunItem, ShootState.SNEAK)));
        register("LieSpreadModifier", (context, target) -> gunModifierValue(context, target, 1.0,
                (shooter, gunItem) -> GunExtrasNbt.getSpreadModifier(shooter, gunItem, ShootState.PRONE)));
        register("AimSpreadModifier", (context, target) -> gunModifierValue(context, target, 1.0,
                (shooter, gunItem) -> GunExtrasNbt.getSpreadModifier(shooter, gunItem, ShootState.AIM)));
        register("JumpSpreadModifier", (context, target) -> gunModifierValue(context, target, 1.0,
                (shooter, gunItem) -> GunExtrasNbt.getJumpSpreadModifier(shooter, gunItem)));
        register("ReloadTimeModifier", (context, target) -> gunModifierValue(context, target, 1.0,
                (shooter, gunItem) -> GunExtrasNbt.getReloadTimeModifier(shooter, gunItem)));
        register("AimTimeModifier", (context, target) -> gunModifierValue(context, target, 1.0,
                (shooter, gunItem) -> GunExtrasNbt.getAimTimeModifier(shooter, gunItem)));
        register("DrawTimeModifier", (context, target) -> gunModifierValue(context, target, 1.0,
                (shooter, gunItem) -> GunExtrasNbt.getDrawTimeModifier(shooter, gunItem)));
        register("BoltTimeModifier", (context, target) -> gunModifierValue(context, target, 1.0,
                (shooter, gunItem) -> GunExtrasNbt.getBoltTimeModifier(shooter, gunItem)));

        String[] modifierKeys = {
                GunKeys.RPM_MODIFIER, GunKeys.AIM_SHAKE_X_MODIFIER, GunKeys.AIM_SHAKE_Y_MODIFIER,
                GunKeys.AIM_SHAKE_FREQUENCY_MODIFIER, GunKeys.RELOAD_TIME_MODIFIER, GunKeys.AIM_TIME_MODIFIER,
                GunKeys.DRAW_TIME_MODIFIER, GunKeys.BOLT_TIME_MODIFIER, GunKeys.JUMP_SPREAD_MODIFIER,
                "AllRecoilModifier", "StandRecoilModifier", "MoveRecoilModifier", "SneakRecoilModifier",
                "LieRecoilModifier", "AimRecoilModifier", "AllSpreadModifier", "StandSpreadModifier",
                "MoveSpreadModifier", "SneakSpreadModifier", "LieSpreadModifier", "AimSpreadModifier"
        };
        for (String key : modifierKeys) {
            register("Gun" + key, (context, target) -> {
                ItemStack gunItem = mainHand(context, target);
                if (IGunGetter.fromItemStack(gunItem) == null) {
                    return ExpressionValue.of(-1.0);
                }
                return ExpressionValue.of(GunExtrasNbt.getGunFloat(gunItem, key, 1.0f));
            });
            register("Player" + key, (context, target) -> {
                Entity entity = resolveEntity(context, target);
                if (!(entity instanceof LivingEntity living)) {
                    return ExpressionValue.of(-1.0);
                }
                return ExpressionValue.of(GunExtrasNbt.getPlayerFloat(living, key, 1.0f));
            });
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void registerBulletVariables() {
        register("RequestedAmmoId", AmmoVariables::requestedAmmoId);
        register("BulletAmmoId", AmmoVariables::bulletAmmoId);
        register("BulletPos", (context, target) -> {
            Entity bullet = context.getBullet();
            Vec3 pos = context.getPos();
            if (bullet == null || pos == null) {
                return emptyArray();
            }
            return ExpressionValue.ofNullable(new Double[]{pos.x, pos.y, pos.z, (double) bullet.getYRot(), (double) bullet.getXRot()});
        });
        register("AimDistance", (context, target) -> {
            CameraTraceResult result = CameraTraceEvaluation.trace(context, resolveEntity(context, target));
            return ExpressionValue.of(result.type() == HitResult.Type.MISS ? -1.0 : result.distance());
        });
        register("AimBlockPos", (context, target) -> {
            CameraTraceResult result = CameraTraceEvaluation.trace(context, resolveEntity(context, target));
            if (result.type() == HitResult.Type.BLOCK && result.blockPos() != null) {
                return ExpressionValue.ofNullable(new Integer[]{result.blockPos().getX(), result.blockPos().getY(), result.blockPos().getZ()});
            }
            return emptyArray();
        });
        register("CameraLockingPos", (context, target) -> {
            CameraTraceResult result = CameraTraceEvaluation.trace(context, resolveEntity(context, target));
            return result.location() == null ? emptyArray()
                    : ExpressionValue.ofNullable(new Double[]{result.location().x, result.location().y, result.location().z});
        });
        register("CameraLockingBlockPos", (context, target) -> {
            CameraTraceResult result = CameraTraceEvaluation.trace(context, resolveEntity(context, target));
            return result.blockPos() == null ? emptyArray()
                    : ExpressionValue.ofNullable(new Integer[]{result.blockPos().getX(), result.blockPos().getY(), result.blockPos().getZ()});
        });
        register("CameraLockingDistance", (context, target) -> {
            CameraTraceResult result = CameraTraceEvaluation.trace(context, resolveEntity(context, target));
            return ExpressionValue.of(result.type() == HitResult.Type.MISS ? -1.0 : result.distance());
        });
        register("AimBlockID", (context, target) -> {
            CameraTraceResult result = CameraTraceEvaluation.trace(context, resolveEntity(context, target));
            if (result.type() == HitResult.Type.BLOCK && result.blockPos() != null) {
                Entity viewer = resolveEntity(context, target);
                var key = CustomGun.getMcRegistry().getBlockRl(viewer.level().getBlockState(result.blockPos()).getBlock());
                return ExpressionValue.of(key == null ? "none" : key.toString());
            }
            return ExpressionValue.of("none");
        });
        register("BulletIsGenerated", (context, target) -> ExpressionValue.of(context.getBullet() != null));
        register("BulletDistance", (context, target) -> {
            Entity bullet = context.getBullet();
            Vec3 pos = context.getPos();
            if (bullet == null || pos == null) {
                return ExpressionValue.of(-1.0);
            }
            return ExpressionValue.of(resolveEntity(context, target).position().distanceTo(pos));
        });
        register("BulletLife", (context, target) ->
                ExpressionValue.of(context.getBullet() == null ? 0 : context.getBullet().tickCount));
        register("BulletAlive", (context, target) ->
                ExpressionValue.of(context.getBullet() != null && !context.getBullet().isRemoved()));
        register("IsMissileGun", (context, target) -> {
            Entity entity = resolveEntity(context, target);
            if (!(entity instanceof LivingEntity living)) {
                return ExpressionValue.of(false);
            }
            ItemStack gunItem = living.getMainHandItem();
            if (IGunGetter.fromItemStack(gunItem) == null) {
                return ExpressionValue.of(false);
            }
            BulletExtraHolder extras = MissileManager.getGunBulletExtras(gunItem);
            return ExpressionValue.of(extras != null && extras.missileData().isMissile());
        });
        register("BulletIsMissile", (context, target) -> {
            Entity bullet = context.getBullet();
            IGunProjectile projectile = IGunProjectileGetter.fromEntity(bullet);
            if (projectile == null) {
                return ExpressionValue.of(false);
            }
            if (bullet != null) {
                var ammoLocation = projectile.getAmmoLocation(bullet);
                if (ammoLocation == null || ammoLocation.equals(ResourceTag.NULL_LOCATION)) {
                    return ExpressionValue.of(false);
                }
            }
            return ExpressionValue.of(false);
        });
        register("GunMonochrome", (context, target) -> {
            ItemStack gunItem = mainHand(context, target);
            Boolean value = IGunGetter.fromItemStack(gunItem) == null ? null : GunExtrasNbt.getOverrideMonochrome(gunItem);
            return ExpressionValue.of(value == null ? -1 : value ? 1 : 0);
        });
        register("GunThermalImaging", (context, target) -> {
            ItemStack gunItem = mainHand(context, target);
            Boolean value = IGunGetter.fromItemStack(gunItem) == null ? null : GunExtrasNbt.getOverrideThermalImaging(gunItem);
            return ExpressionValue.of(value == null ? -1 : value ? 1 : 0);
        });
        register("GunNightVision", (context, target) -> {
            ItemStack gunItem = mainHand(context, target);
            Boolean value = IGunGetter.fromItemStack(gunItem) == null ? null : GunExtrasNbt.getOverrideNightVision(gunItem);
            return ExpressionValue.of(value == null ? -1 : value ? 1 : 0);
        });
        register("GunShieldBlockingPower", (context, target) -> {
            ItemStack gunItem = mainHand(context, target);
            if (IGunGetter.fromItemStack(gunItem) == null) {
                return ExpressionValue.of(0.0);
            }
            Float override = GunExtrasNbt.getOverrideBlockingPower(gunItem);
            if (override != null) {
                return ExpressionValue.of(override);
            }
            Entity entity = resolveEntity(context, target);
            if (entity instanceof LivingEntity living) {
                Shield shield = ShieldManager.getShield(living);
                return ExpressionValue.of(shield == null ? 0.0 : shield.blockingPower());
            }
            return ExpressionValue.of(0.0);
        });
        register("GunBulletAmount", (context, target) -> {
            ItemStack gunItem = mainHand(context, target);
            if (IGunGetter.fromItemStack(gunItem) == null) {
                return ExpressionValue.of(-1);
            }
            return ExpressionValue.of(GunExtrasNbt.getOverrideBulletAmount(gunItem));
        });
        register("GunIsSimpleLocking", (context, target) -> {
            ItemStack gunItem = mainHand(context, target);
            if (IGunGetter.fromItemStack(gunItem) == null) {
                return ExpressionValue.of(true);
            }
            if (GunExtrasNbt.getEnforcingSimpleLocking(gunItem)) {
                return ExpressionValue.of(true);
            }
            BulletExtraHolder extras = MissileManager.getGunBulletExtras(gunItem);
            return ExpressionValue.of(extras == null || extras.missileData().isSimpleLocking());
        });
        register("GunEnforcingSimpleLocking", (context, target) -> {
            ItemStack gunItem = mainHand(context, target);
            return ExpressionValue.of(IGunGetter.fromItemStack(gunItem) != null && GunExtrasNbt.getEnforcingSimpleLocking(gunItem));
        });
        register("GunFlightProfileType", (context, target) -> {
            ItemStack gunItem = mainHand(context, target);
            if (IGunGetter.fromItemStack(gunItem) == null) {
                return ExpressionValue.of(-1);
            }
            Integer type = GunExtrasNbt.getMissileFlightProfileType(gunItem);
            return ExpressionValue.of(type == null ? -1 : type);
        });
        register("GunBaseDamage", (context, target) -> {
            ItemStack gunItem = mainHand(context, target);
            GunData gunData = GunExtraAmmoResolver.getGunData(gunItem);
            if (gunData == null) {
                return ExpressionValue.of(-1.0);
            }
            _BulletData bulletData = GunExtraAmmoResolver.getCurrentBulletData(gunData, gunItem);
            return ExpressionValue.of(bulletData == null ? -1.0 : bulletData.getDisplayDamage());
        });
        register("GunBaseBPM", (context, target) -> {
            ItemStack gunItem = mainHand(context, target);
            GunData gunData = GunExtraAmmoResolver.getGunData(gunItem);
            return ExpressionValue.of(gunData == null || gunData.getBurstData() == null ? -1 : gunData.getBurstData().getBpm());
        });
        register("CameraRotation", (context, target) -> {
            Entity entity = resolveEntity(context, target);
            if (entity instanceof ServerPlayer player) {
                Vec3 direction = CameraViewStateManager.resolve(player).direction();
                float yaw = (float) Math.toDegrees(Math.atan2(-direction.x, direction.z));
                float pitch = (float) Math.toDegrees(-Math.asin(Math.max(-1.0, Math.min(1.0, direction.y))));
                return ExpressionValue.ofNullable(new Double[]{(double) yaw, (double) pitch});
            }
            return ExpressionValue.ofNullable(new Double[]{(double) entity.getYRot(), (double) entity.getXRot()});
        });
        register("GunBaseRecoil", (context, target) -> ExpressionValue.mapOf(Map.of()));
        register("GunBaseInaccuracy", (context, target) -> ExpressionValue.mapOf(Map.of()));
        register("BulletFlightProfileType", (context, target) -> ExpressionValue.of(MissileManager.getBulletFlightProfileType(context.getBullet())));
        register("BulletSpeed", (context, target) -> bulletFloat(context, (projectile, bullet) -> projectile.getBulletSpeed(bullet)));
        register("BulletDeltaSpeed", (context, target) -> {
            Entity bullet = context.getBullet();
            return ExpressionValue.of(bullet == null ? -1.0 : bullet.getDeltaMovement().length());
        });
        register("BulletGravity", (context, target) -> bulletFloat(context, (projectile, bullet) -> projectile.getGravity(bullet)));
        register("BulletFriction", (context, target) -> bulletFloat(context, (projectile, bullet) -> projectile.getFriction(bullet)));
        register("BulletExplosion", (context, target) -> {
            _ExplosionData explosion = bulletExplosion(context);
            return ExpressionValue.of(explosion != null && explosion.getEnableExplode());
        });
        register("BulletExplosionDamage", (context, target) -> {
            _ExplosionData explosion = bulletExplosion(context);
            return ExpressionValue.of(explosion == null ? -1.0 : explosion.getExplodeDamage());
        });
        register("BulletExplosionRadius", (context, target) -> {
            _ExplosionData explosion = bulletExplosion(context);
            return ExpressionValue.of(explosion == null ? -1.0 : explosion.getExplodeScale());
        });
        register("BulletExplosionDelay", (context, target) -> {
            _ExplosionData explosion = bulletExplosion(context);
            return ExpressionValue.of(explosion == null ? 0.0 : explosion.getMaxDelaySeconds());
        });
        register("CurrentSignalName", (context, target) ->
                ExpressionValue.of(context.getSignal() == null ? "null" : context.getSignal()));
        register("SignalLife", (context, target) ->
                ExpressionValue.of(context.getSignal() == null ? -1 : SignalManager.getSignalLife(context.getSignal())));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static ExpressionValue emptyArray() {
        return ExpressionValue.arrayOf(java.util.List.of());
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Entity resolveEntity(SkillContext context, @Nullable Entity target) {
        return target != null ? target : context.getSelf();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static ItemStack mainHand(SkillContext context, @Nullable Entity target) {
        Entity entity = resolveEntity(context, target);
        return entity instanceof LivingEntity living ? living.getMainHandItem() : ItemStack.EMPTY;
    }

    @NeedHumanReview
    @PureAiGenerated
    @FunctionalInterface
    private interface GunModifierGetter {
        float get(@Nullable LivingEntity shooter, ItemStack gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static ExpressionValue gunModifierValue(SkillContext context, @Nullable Entity target,
                                                    double missingValue, GunModifierGetter getter) {
        Entity entity = resolveEntity(context, target);
        if (!(entity instanceof LivingEntity living)) {
            return ExpressionValue.of(missingValue);
        }
        ItemStack gunItem = living.getMainHandItem();
        if (IGunGetter.fromItemStack(gunItem) == null) {
            return ExpressionValue.of(missingValue);
        }
        return ExpressionValue.of(getter.get(living, gunItem));
    }

    @NeedHumanReview
    @PureAiGenerated
    @FunctionalInterface
    private interface BulletFloatGetter {
        float get(IGunProjectile projectile, Entity bullet);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static ExpressionValue bulletFloat(SkillContext context, BulletFloatGetter getter) {
        Entity bullet = context.getBullet();
        IGunProjectile projectile = IGunProjectileGetter.fromEntity(bullet);
        if (bullet == null || projectile == null) {
            return ExpressionValue.of(-1.0);
        }
        return ExpressionValue.of(getter.get(projectile, bullet));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable _ExplosionData bulletExplosion(SkillContext context) {
        Entity bullet = context.getBullet();
        IGunProjectile projectile = IGunProjectileGetter.fromEntity(bullet);
        if (bullet == null || projectile == null) {
            return null;
        }
        return projectile.getExplosionData(bullet);
    }
}
