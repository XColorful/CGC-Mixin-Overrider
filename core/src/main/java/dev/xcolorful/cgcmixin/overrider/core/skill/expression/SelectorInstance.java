package dev.xcolorful.cgcmixin.overrider.core.skill.expression;

import com.mojang.brigadier.StringReader;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.config.ServerConfig;
import dev.xcolorful.cgcmixin.overrider.core.missile.MissileManager;
import dev.xcolorful.cgcmixin.overrider.core.skill.context.SkillContext;
import dev.xcolorful.customgun.CustomGun;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.commands.arguments.selector.EntitySelectorParser;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * 选择器运行时实例（对应上游 {@code SelectorInstance}）：按参数解析目标实体列表。
 * <p>
 * 支持 {@code self}/{@code raw_target}/{@code target}/{@code bullet}/{@code bullet_predicate}/
 * {@code raycast}/{@code entity}/{@code fixed_pos}/{@code vanilla}/{@code null}/{@code locking_target}。
 * 上游依赖的子弹命中历史在本实现中不可用，{@code bullet} 的 {@code at} 参数与命中历史相关模式
 * 退化为按当前子弹位置搜索，已在分支记录说明。
 */
@NeedHumanReview
@PureAiGenerated
public final class SelectorInstance {

    private final SelectorData data;
    private final @Nullable SelectorInstance source;
    private List<ExpressionInstance> args = List.of();
    private @Nullable List<Entity> cachedList;

    public SelectorInstance(SelectorData data) {
        this.data = data;
        this.source = data.getSource() == null ? null : new SelectorInstance(data.getSource());
    }

    @NeedHumanReview
    @PureAiGenerated
    public SelectorData getData() {
        return this.data;
    }

    @NeedHumanReview
    @PureAiGenerated
    public void prepare(SkillContext context) {
        this.args = ExpressionData.createList(this.data.getArgs(), context);
        if (this.source != null) {
            this.source.prepare(context);
        }
        if (this.cachedList == null && this.data.isInstant()) {
            this.cachedList = this.internalGetTargets(context);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable String parseArg(SkillContext context, String name) {
        String template = this.data.getParameters().get(name);
        if (template == null) {
            return null;
        }
        return ExpressionHelper.parseNew(template, this.args, context, null);
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable Entity getTarget(SkillContext context) {
        List<Entity> targets = this.getTargets(context);
        return targets.isEmpty() ? null : targets.get(0);
    }

    @NeedHumanReview
    @PureAiGenerated
    public List<Entity> getTargets(SkillContext context) {
        if (this.cachedList != null) {
            return this.cachedList;
        }
        if (this.data.isCacheOnGet()) {
            this.cachedList = this.internalGetTargets(context);
            return this.cachedList;
        }
        return this.internalGetTargets(context);
    }

    @NeedHumanReview
    @PureAiGenerated
    private List<Entity> internalGetTargets(SkillContext context) {
        Entity sourceEntity = this.source != null ? this.source.getTarget(context) : null;
        if (sourceEntity == null) {
            sourceEntity = context.getSelf();
        }
        boolean requireSameTeam = "true".equalsIgnoreCase(this.parseArg(context, "isSameTeam"));
        Entity finalSource = sourceEntity;
        switch (this.data.getName()) {
            case NULL -> {
                return Collections.emptyList();
            }
            case SELF -> {
                return List.of(finalSource);
            }
            case RAW_TARGET -> {
                Entity target = context.getTarget();
                if (target == null) {
                    return Collections.emptyList();
                }
                return this.matchesTeam(finalSource, target, requireSameTeam)
                        ? List.of(target) : Collections.emptyList();
            }
            case ENTITY -> {
                return this.selectEntities(context, finalSource, requireSameTeam);
            }
            case TARGET -> {
                return this.selectTargets(context, finalSource, requireSameTeam);
            }
            case BULLET -> {
                return this.selectBullet(context, finalSource, requireSameTeam, false);
            }
            case BULLET_PREDICATE -> {
                return this.selectBullet(context, finalSource, requireSameTeam, true);
            }
            case RAYCAST -> {
                return this.selectRaycast(context, finalSource, requireSameTeam);
            }
            case FIXED_POS -> {
                return this.selectFixedPos(context, finalSource, requireSameTeam);
            }
            case VANILLA -> {
                return this.selectVanilla(context, finalSource, requireSameTeam);
            }
            case LOCKING_TARGET -> {
                return this.selectLockingTarget(context, requireSameTeam);
            }
        }
        return Collections.emptyList();
    }

    @NeedHumanReview
    @PureAiGenerated
    private List<Entity> selectEntities(SkillContext context, Entity sourceEntity, boolean requireSameTeam) {
        String type = this.data.getParameters().getOrDefault("type", "all");
        String limitText = this.parseArg(context, "limit");
        Integer limit = parseIntOrNull(limitText);
        String radiusText = this.parseArg(context, "radius");
        double radius = radiusText == null ? 5.0 : parseDoubleOr(radiusText, 5.0);
        List<Entity> result = new ArrayList<>();
        if (radius < 0.0 && !"all".equals(type)) {
            MinecraftServer server = CustomGun.getMinecraftServer();
            if (server != null) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    if (player.level() == sourceEntity.level() && this.matchesType(player, type)
                            && this.matchesTeam(sourceEntity, player, requireSameTeam)) {
                        result.add(player);
                    }
                }
            }
        } else {
            AABB box = new AABB(sourceEntity.getX() - radius, sourceEntity.getY() - radius, sourceEntity.getZ() - radius,
                    sourceEntity.getX() + radius, sourceEntity.getY() + radius, sourceEntity.getZ() + radius);
            for (Entity entity : sourceEntity.level().getEntities(sourceEntity, box)) {
                if (this.matchesType(entity, type) && this.matchesTeam(sourceEntity, entity, requireSameTeam)) {
                    result.add(entity);
                }
            }
        }
        return applyLimit(result, limit);
    }

    @NeedHumanReview
    @PureAiGenerated
    private List<Entity> selectTargets(SkillContext context, Entity sourceEntity, boolean requireSameTeam) {
        String type = this.data.getParameters().getOrDefault("type", "all");
        Integer limit = parseIntOrNull(this.parseArg(context, "limit"));
        List<Entity> result = new ArrayList<>();
        Entity target = context.getTarget();
        if (target != null && this.matchesType(target, type) && this.matchesTeam(sourceEntity, target, requireSameTeam)) {
            result.add(target);
        }
        return applyLimit(result, limit);
    }

    @NeedHumanReview
    @PureAiGenerated
    private List<Entity> selectBullet(SkillContext context, Entity sourceEntity, boolean requireSameTeam, boolean predicateMode) {
        Entity bullet = context.getBullet();
        if (bullet == null) {
            return Collections.emptyList();
        }
        String type = this.data.getParameters().getOrDefault("type", "all");
        Integer limit = parseIntOrNull(this.parseArg(context, "limit"));
        String radiusText = this.parseArg(context, "radius");
        double radius = radiusText == null ? 5.0 : parseDoubleOr(radiusText, 5.0);
        Vec3 bulletPos = context.getPos() != null ? context.getPos() : bullet.position();
        AABB box;
        if (predicateMode) {
            box = bullet.getBoundingBox().inflate(radius)
                    .expandTowards(bullet.getDeltaMovement().scale(-1.0)).inflate(1.0);
        } else {
            box = new AABB(bulletPos.x - radius, bulletPos.y - radius, bulletPos.z - radius,
                    bulletPos.x + radius, bulletPos.y + radius, bulletPos.z + radius);
        }
        List<Entity> result = new ArrayList<>();
        for (Entity entity : bullet.level().getEntities(bullet, box)) {
            if (!this.matchesType(entity, type) || !this.matchesTeam(sourceEntity, entity, requireSameTeam)) {
                continue;
            }
            if (radius < 0.0 || entity.distanceToSqr(bulletPos) <= radius * radius) {
                if (hasLineOfSight(bullet.level(), bulletPos, entity)) {
                    result.add(entity);
                }
            }
        }
        return applyLimit(result, limit);
    }

    @NeedHumanReview
    @PureAiGenerated
    private List<Entity> selectRaycast(SkillContext context, Entity sourceEntity, boolean requireSameTeam) {
        String type = this.data.getParameters().getOrDefault("type", "all");
        String ray = this.data.getParameters().getOrDefault("ray", "line");
        Integer limit = parseIntOrNull(this.parseArg(context, "limit"));
        double maxDistance = parseDoubleOr(this.parseArg(context, "maxDistance"), ServerConfig.getRayTraceDistance());
        double fov = parseDoubleOr(this.parseArg(context, "fov"), 45.0);
        if (!Double.isFinite(maxDistance) || maxDistance <= 0.0 || !Double.isFinite(fov) || fov <= 0.0 || fov > 180.0) {
            return Collections.emptyList();
        }
        if ("line".equals(ray)) {
            Entity target = findTargetInLineOfSight(sourceEntity, maxDistance,
                    entity -> this.matchesType(entity, type) && this.matchesTeam(sourceEntity, entity, requireSameTeam));
            return target == null ? Collections.emptyList() : List.of(target);
        }
        if ("cone".equals(ray)) {
            List<Entity> result = new ArrayList<>();
            for (Entity entity : getEntitiesInConeFromEyes(sourceEntity, maxDistance, fov)) {
                if (this.matchesType(entity, type) && this.matchesTeam(sourceEntity, entity, requireSameTeam)
                        && hasLineOfSight(sourceEntity.level(), sourceEntity.getEyePosition(), entity)) {
                    result.add(entity);
                }
            }
            return applyLimit(result, limit);
        }
        return Collections.emptyList();
    }

    @NeedHumanReview
    @PureAiGenerated
    private List<Entity> selectFixedPos(SkillContext context, Entity sourceEntity, boolean requireSameTeam) {
        String type = this.data.getParameters().getOrDefault("type", "all");
        Integer limit = parseIntOrNull(this.parseArg(context, "limit"));
        double x = requireDouble(context, "x");
        double y = requireDouble(context, "y");
        double z = requireDouble(context, "z");
        float yaw = (float) requireDouble(context, "yaw");
        float pitch = (float) requireDouble(context, "pitch");
        double fov = requireDouble(context, "fov");
        double radius = requireDouble(context, "radius");
        float aspect = (float) parseDoubleOr(this.parseArg(context, "aspect"), 1.0);
        Vec3 pos = new Vec3(x, y, z);
        Frustum frustum = new Frustum(pos, yaw, pitch, fov, aspect, radius);
        AABB searchBox = new AABB(pos, pos).inflate(Math.max(0.0, radius));
        List<Entity> result = new ArrayList<>();
        for (Entity entity : context.getSelf().level().getEntities(null, searchBox)) {
            if (!this.matchesType(entity, type) || !this.matchesTeam(sourceEntity, entity, requireSameTeam)) {
                continue;
            }
            Vec3 center = entity.getBoundingBox().getCenter();
            if (frustum.isInFrustum(center) && hasLineOfSight(context.getSelf().level(), pos, entity)) {
                result.add(entity);
            }
        }
        return applyLimit(result, limit);
    }

    @NeedHumanReview
    @PureAiGenerated
    private List<Entity> selectVanilla(SkillContext context, Entity sourceEntity, boolean requireSameTeam) {
        String selectorText = this.parseArg(context, "selector");
        if (selectorText == null || selectorText.isBlank()) {
            return Collections.emptyList();
        }
        try {
            EntitySelector selector = new EntitySelectorParser(new StringReader(selectorText), true).parse();
            List<? extends Entity> found = selector.findEntities(sourceEntity.createCommandSourceStack().withPermission(4));
            List<Entity> result = new ArrayList<>();
            for (Entity entity : found) {
                if (this.matchesTeam(sourceEntity, entity, requireSameTeam)) {
                    result.add(entity);
                }
            }
            return result;
        } catch (Exception exception) {
            throw new IllegalArgumentException("Invalid vanilla selector '" + selectorText + "': " + exception.getMessage(), exception);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private List<Entity> selectLockingTarget(SkillContext context, boolean requireSameTeam) {
        Entity sourceEntity = context.getSelf();
        if (!(sourceEntity instanceof ServerPlayer player)) {
            return Collections.emptyList();
        }
        boolean requireAiming = "true".equalsIgnoreCase(this.parseArg(context, "requireAiming"));
        Entity target = MissileManager.getPlayerLockingTarget(player, !requireAiming);
        if (target == null) {
            target = MissileManager.getSkillLockingTarget(player);
        }
        if (target == null) {
            return Collections.emptyList();
        }
        return this.matchesTeam(sourceEntity, target, requireSameTeam) ? List.of(target) : Collections.emptyList();
    }

    @NeedHumanReview
    @PureAiGenerated
    private double requireDouble(SkillContext context, String name) {
        String text = this.parseArg(context, name);
        if (text == null) {
            throw new IllegalArgumentException("Missing selector parameter: " + name);
        }
        return Double.parseDouble(text);
    }

    @NeedHumanReview
    @PureAiGenerated
    private boolean matchesType(Entity entity, String type) {
        return switch (type.toLowerCase(Locale.ROOT)) {
            case "living" -> entity instanceof LivingEntity;
            case "player" -> entity instanceof ServerPlayer;
            default -> true;
        };
    }

    @NeedHumanReview
    @PureAiGenerated
    private boolean matchesTeam(Entity source, Entity target, boolean requireSameTeam) {
        if (!requireSameTeam) {
            return true;
        }
        var sourceTeam = source.getTeam();
        var targetTeam = target.getTeam();
        if (sourceTeam == null) {
            return targetTeam == null;
        }
        return sourceTeam.equals(targetTeam);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static List<Entity> applyLimit(List<Entity> entities, @Nullable Integer limit) {
        if (limit == null || limit >= entities.size()) {
            return entities;
        }
        if (limit <= 0) {
            return Collections.emptyList();
        }
        return new ArrayList<>(entities.subList(0, limit));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable Integer parseIntOrNull(@Nullable String text) {
        if (text == null) {
            return null;
        }
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static double parseDoubleOr(@Nullable String text, double fallback) {
        if (text == null) {
            return fallback;
        }
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean hasLineOfSight(net.minecraft.world.level.Level level, Vec3 from, Entity target) {
        Vec3 to = target.getBoundingBox().getCenter();
        ClipContext context = new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, target);
        return level.clip(context).getType() == HitResult.Type.MISS;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable Entity findTargetInLineOfSight(Entity source, double maxDistance,
                                                            java.util.function.Predicate<Entity> predicate) {
        Vec3 origin = source.getEyePosition();
        Vec3 direction = source.getLookAngle().normalize();
        if (maxDistance <= 0.0 || !Double.isFinite(maxDistance) || direction.lengthSqr() < 1.0e-12) {
            return null;
        }
        Vec3 end = origin.add(direction.scale(maxDistance));
        BlockHitResult blockHit = source.level().clip(new ClipContext(
                origin, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, source));
        Vec3 entityEnd = blockHit.getType() == HitResult.Type.BLOCK ? blockHit.getLocation() : end;
        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(source, origin, entityEnd,
                new AABB(origin, entityEnd).inflate(1.0),
                entity -> entity != source && !entity.isSpectator() && entity.isPickable() && predicate.test(entity),
                origin.distanceToSqr(entityEnd));
        return entityHit == null ? null : entityHit.getEntity();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static List<Entity> getEntitiesInConeFromEyes(Entity source, double maxDistance, double fov) {
        Vec3 eyes = source.getEyePosition();
        Vec3 look = source.getLookAngle().normalize();
        double cosHalfFov = Math.cos(Math.toRadians(fov / 2.0));
        AABB area = new AABB(eyes, eyes).inflate(maxDistance);
        List<Entity> result = new ArrayList<>();
        for (Entity entity : source.level().getEntities(source, area)) {
            Vec3 center = entity.getBoundingBox().getCenter();
            Vec3 offset = center.subtract(eyes);
            double distance = offset.length();
            if (distance <= 0.0 || distance > maxDistance) {
                continue;
            }
            if (offset.scale(1.0 / distance).dot(look) >= cosHalfFov) {
                result.add(entity);
            }
        }
        return result;
    }
}
